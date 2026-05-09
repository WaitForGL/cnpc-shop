package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.dto.CnpcSupplierExcelDTO;
import com.cnpc.shop.standardcommodity.entity.CnpcSupplierSku;
import com.cnpc.shop.standardcommodity.enums.SupplierEnum;
import com.cnpc.shop.standardcommodity.mapper.CnpcSupplierSkuMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.service.CnpcSupplierSkuService;
import com.cnpc.shop.standardcommodity.vo.CnpcSupplierSkuImport;
import com.cnpc.shop.standardcommodity.vo.SupplierSkuVO;
import lombok.AllArgsConstructor;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 *
 * @author wq
 * @date 2025-12-23
 */
@Service
@AllArgsConstructor
public class CnpcSupplierSkuServiceImpl extends ServiceImpl<CnpcSupplierSkuMapper, CnpcSupplierSku> implements CnpcSupplierSkuService {

    private final CnpcSupplierSkuMapper cnpcSupplierSkuMapper;

    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;

    private static final int BATCH_SIZE = 1000; // 每批拉取的文档数（平衡性能与内存）


    /**
     * 根据CNPC编码查询供应商SKU列表
     *
     * @param cnpcCode CNPC编码
     * @return 供应商SKU列表
     */
    @Override
    public IPage<CnpcSupplierSku> listByCnpcCode(Page<CnpcSupplierSku> page, String cnpcCode) {
        return cnpcSupplierSkuMapper.selectPage(page, new LambdaQueryWrapper<CnpcSupplierSku>()
                .eq(CnpcSupplierSku::getCnpcCode, cnpcCode));
    }

    /**
     * 更新供应商SKU
     *
     * @param cnpcSupplierSku 供应商SKU
     */
    @Override
    public void update(CnpcSupplierSku cnpcSupplierSku) {
        Assert.notNull(cnpcSupplierSku.getId(), "主键不能为空");
        CnpcSupplierSku exist = cnpcSupplierSkuMapper.selectById(cnpcSupplierSku.getId());
        Assert.notNull(exist, "记录不存在");
        exist.setSupplierCode(cnpcSupplierSku.getSupplierCode());
        exist.setSupplierName(cnpcSupplierSku.getSupplierName());
        exist.setSupplierSku(cnpcSupplierSku.getSupplierSku());
        cnpcSupplierSkuMapper.updateById(exist);
    }

    @Override
    public void delete(Long id) {
        CnpcSupplierSku exist = cnpcSupplierSkuMapper.selectById(id);
        if(ObjectUtil.isNotNull(exist)){
            cnpcSupplierSkuMapper.deleteById(exist.getId());
        }
    }

    @Override
    public void importSku(MultipartFile file) throws IOException {
        List<CnpcSupplierExcelDTO> excelDTOList = EasyExcel.read(file.getInputStream())
                .head(CnpcSupplierExcelDTO.class)
                .sheet()
                .doReadSync();
        List<CnpcSupplierSku> cnpcSupplierSkuList = new ArrayList<>();
        for (CnpcSupplierExcelDTO dto : excelDTOList) {
            CnpcSupplierSkuImport target = getCnpcSupplierSkuImport(dto);
            if (target != null) {
                target.getSupplierSkuList().forEach(item -> {
                    CnpcSupplierSku cnpcSupplierSku = new CnpcSupplierSku();
                    cnpcSupplierSku.setCnpcCode(target.getCnpcCode());
                    cnpcSupplierSku.setSupplierCode(item.getSupplierCode());
                    cnpcSupplierSku.setSupplierName(item.getSupplierName());
                    cnpcSupplierSku.setSupplierSku(item.getSupplierSku());
                    cnpcSupplierSkuList.add(cnpcSupplierSku);
                });
            }
        }
        if(CollectionUtils.isNotEmpty(cnpcSupplierSkuList)){
            //this.saveBatch(cnpcSupplierSkuList);
            cnpcSupplierSkuMapper.batchInsertOrUpdate(cnpcSupplierSkuList);
        }
    }

    @Override
    public void exportSku(MdmProductEsQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // ========== 1. 配置响应头（不变） ==========
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("CNPC供应商数据", StandardCharsets.UTF_8.name()).replace("+", "%20");
        resp.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");

        // ========== 2. 初始化ExcelWriter和WriteSheet（改为final/有效final） ==========
        try {
            // 关键：直接初始化，且仅赋值一次（确保有效final）
            final ExcelWriter excelWriter = EasyExcelFactory.write(resp.getOutputStream(), CnpcSupplierExcelDTO.class)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .build();
            // 同理，WriteSheet也设为final
            final WriteSheet writeSheet = EasyExcel.writerSheet("供应商数据").build();

            // ========== 3. 执行查询+写入 ==========
            streamQueryProduct(query, (Set<String> batchCnpcCodeSet) -> {
                List<List<String>> aSubBatchList = splitBatch(new ArrayList<>(batchCnpcCodeSet), BATCH_SIZE);
                for (List<String> aSubBatch : aSubBatchList) {
                    // Lambda中引用final的excelWriter和writeSheet，不会报错
                    streamQueryByAField(aSubBatch, (CnpcSupplierExcelDTO dto) -> {
                        // 此处不再报错
                        excelWriter.write(Collections.singletonList(dto), writeSheet);
                    });
                }
            });

            // 4. 完成写入+关闭资源
            excelWriter.finish();
            resp.getOutputStream().flush();

        } catch (Exception e) {
            throw new RuntimeException("Excel导出失败", e);
        } finally {
            if (resp.getOutputStream() != null) {
                resp.getOutputStream().close();
            }
        }
    }

    public void streamQueryByAField(List<String> aBatch, Consumer<CnpcSupplierExcelDTO> dataConsumer) {
        List<CnpcSupplierSku> cnpcSupplierSkus = cnpcSupplierSkuMapper.selectList(Wrappers.<CnpcSupplierSku>lambdaQuery()
                .in(CollectionUtils.isNotEmpty(aBatch), CnpcSupplierSku :: getCnpcCode, aBatch));
        //按CNPC编码分组
        Map<String, List<CnpcSupplierSku>> cnpcCodeMap = cnpcSupplierSkus.stream()
                .collect(Collectors.groupingBy(CnpcSupplierSku::getCnpcCode));
        cnpcCodeMap.forEach((s, list) -> {
            CnpcSupplierExcelDTO dto = new CnpcSupplierExcelDTO();
            dto.setCnpcCode(s);
            list.forEach(item -> {
                try {
                    SupplierEnum supplierEnum = SupplierEnum.getBySupplierName(item.getSupplierName());
                    if(ObjectUtil.isNotNull(supplierEnum)){
                        Field field = dto.getClass().getDeclaredField(supplierEnum.getFieldName());
                        field.setAccessible(true);
                        field.set(dto, item.getSupplierSku());
                    }
                } catch (Exception e) {
                    throw new RuntimeException("处理供应商SKU失败", e);
                }
            });
            dataConsumer.accept(dto);
        });
    }

    public List<List<String>> splitBatch(List<String> list, int batchSize) {
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            int end = Math.min(i + batchSize, list.size());
            result.add(list.subList(i, end));
        }
        return result;
    }

    public void streamQueryProduct(MdmProductEsQuery query, Consumer<Set<String>> consumer){
        final String INDEX_NAME = "cnpc_mdm_product";
        final long MAX_TOTAL_PULL = 1000000;
        final int MAX_LOOP_COUNT = 10000;
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        buildQueryParam(query, boolQuery);
        // ========== 2. 构建SearchSourceBuilder（核心：唯一排序） ==========
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQuery);
        sourceBuilder.fetchSource(new String[]{"cnpcProductCode"}, new String[]{});
        sourceBuilder.size(BATCH_SIZE);
        // 关键：使用业务唯一主键排序（必须唯一，避免重复拉取）
        // 若需按业务字段排序，叠加唯一主键（如 createTime + id）
        sourceBuilder.sort("_id", SortOrder.ASC);

        // ========== 3. 死循环防护变量 ==========
        Object[] lastSortValues = null;
        Set<String> batchAFieldSet = new HashSet<>(BATCH_SIZE);
        boolean hasMoreData = true;
        long totalPulled = 0; // 已拉取总条数
        int loopCount = 0;    // 已循环次数
        List<String> lastSortValueStrList = new ArrayList<>(); // 记录上一次sort值，防重复

        while (hasMoreData) {
            // 兜底终止1：超过最大拉取条数
            if (totalPulled >= MAX_TOTAL_PULL) {
                hasMoreData = false;
                System.out.println("触发最大拉取条数兜底，终止循环（已拉取：" + totalPulled + "）");
                break;
            }
            // 兜底终止2：超过最大循环次数
            if (loopCount >= MAX_LOOP_COUNT) {
                hasMoreData = false;
                System.out.println("触发最大循环次数兜底，终止循环（已循环：" + loopCount + "）");
                break;
            }
            loopCount++;
            batchAFieldSet.clear();
            try {
                // ========== 4. 设置searchAfter并校验有效性 ==========
                if (lastSortValues != null) {
                    // 校验：当前sort值是否与上一次重复（重复则终止，避免死循环）
                    String currentSortStr = Arrays.toString(lastSortValues);
                    if (lastSortValueStrList.contains(currentSortStr)) {
                        hasMoreData = false;
                        System.out.println("检测到重复的searchAfter值，终止循环（sort值：" + currentSortStr + "）");
                        break;
                    }
                    lastSortValueStrList.add(currentSortStr);
                    sourceBuilder.searchAfter(lastSortValues);
                }

                // ========== 5. 执行查询 ==========
                SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
                searchRequest.source(sourceBuilder);
                SearchResponse response = esCnpcMdmProductMapper.search(searchRequest, RequestOptions.DEFAULT);
                SearchHit[] searchHits = response.getHits().getHits();
                int currentBatchSize = searchHits.length;
                totalPulled += currentBatchSize;

                // ========== 6. 解析数据 ==========
                for (SearchHit hit : searchHits) {
                    Map<String, Object> sourceMap = hit.getSourceAsMap();
                    String cnpcProductCode = (String) sourceMap.get("cnpcProductCode");
                    if (cnpcProductCode != null && !cnpcProductCode.isEmpty()) {
                        batchAFieldSet.add(cnpcProductCode);
                    }
                }

                // ========== 7. 回调处理 ==========
                if (!batchAFieldSet.isEmpty()) {
                    consumer.accept(batchAFieldSet);
                }

                // ========== 8. 严格终止条件（核心） ==========
                // 条件1：当前批次不足BATCH_SIZE → 无更多数据
                if (currentBatchSize < BATCH_SIZE || currentBatchSize == 0) {
                    hasMoreData = false;
                    break;
                }
                // 条件2：获取sort值并校验非空
                lastSortValues = searchHits[currentBatchSize - 1].getSortValues();
                if (lastSortValues == null || lastSortValues.length == 0) {
                    hasMoreData = false;
                    System.out.println("sort值为空，终止循环");
                    break;
                }
            } catch (Exception e) {
                // 异常兜底：捕获所有异常，强制终止循环
                hasMoreData = false;
                System.err.println("循环异常，终止循环（已拉取：" + totalPulled + "，循环次数：" + loopCount + "）：" + e.getMessage());
                throw new RuntimeException("ES流式查询失败", e);
            }
        }
    }

    public void buildQueryParam(MdmProductEsQuery query, BoolQueryBuilder boolQuery){
        if(CollectionUtils.isNotEmpty(query.getIds())){
            boolQuery.filter(QueryBuilders.termsQuery("_id", query.getIds()));
        }else{
            if (StrUtil.isNotEmpty(query.getCnpcProductCode())) {
                boolQuery.must(QueryBuilders.wildcardQuery("cnpcProductCode.keyword", "*" + query.getCnpcProductCode() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getPackageName())){
                boolQuery.must(QueryBuilders.wildcardQuery("packageName.keyword", "*" + query.getPackageName() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getMaterialClass())){
                boolQuery.must(QueryBuilders.wildcardQuery("materialClass.keyword", "*" + query.getMaterialClass() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getMdmCatCode())){
                boolQuery.must(QueryBuilders.termQuery("mdmCatCode.keyword", query.getMdmCatCode()));
            }
            if(StrUtil.isNotEmpty(query.getMdmCatName())){
                boolQuery.must(QueryBuilders.wildcardQuery("mdmCatName.keyword", "*" + query.getMdmCatName() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoName())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoName.keyword", "*" + query.getProdInfoName() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoBrand())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoBrand.keyword", "*" + query.getProdInfoBrand() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoModel())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoModel.keyword", "*" + query.getProdInfoModel() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoSpecifications())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoSpecifications.keyword", "*" + query.getProdInfoSpecifications() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoUnit())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoUnit.keyword", "*" + query.getProdInfoUnit() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoPackingSize())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoPackingSize.keyword", "*" + query.getProdInfoPackingSize() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoColor())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoColor.keyword", "*" + query.getProdInfoColor() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoWeight())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoWeight.keyword", "*" + query.getProdInfoWeight() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoMaterial())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoMaterial.keyword", "*" + query.getProdInfoMaterial() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoPower())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoPower.keyword", "*" + query.getProdInfoPower() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoVoltage())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoVoltage.keyword", "*" + query.getProdInfoVoltage() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoCapacity())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoCapacity.keyword", "*" + query.getProdInfoCapacity() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoOtherRequirements())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoOtherRequirements.keyword", "*" + query.getProdInfoOtherRequirements() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getProdInfoDescription())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodInfoDescription.keyword", "*" + query.getProdInfoDescription() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getStandardPrice())){
                boolQuery.must(QueryBuilders.termQuery("standardPrice", query.getStandardPrice()));
            }
            if(StrUtil.isNotEmpty(query.getState())){
                boolQuery.must(QueryBuilders.termQuery("state", query.getState()));
            }
            if(StrUtil.isNotEmpty(query.getMdmCode())){
                boolQuery.must(QueryBuilders.termQuery("mdmCode.keyword", query.getMdmCode()));
            }
            if(StrUtil.isNotEmpty(query.getProdRemark())){
                boolQuery.must(QueryBuilders.wildcardQuery("prodRemark.keyword", "*" + query.getProdRemark() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getPurchaseRecord())){
                boolQuery.must(QueryBuilders.wildcardQuery("purchaseRecordCode.keyword", "*" + query.getPurchaseRecord() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getMdgSku())){
                boolQuery.must(QueryBuilders.wildcardQuery("mdgSku.keyword", "*" + query.getMdgSku() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getAlphaWhetherFreeze())){
                boolQuery.must(QueryBuilders.wildcardQuery("alphaWhetherFreeze", "*" + query.getAlphaWhetherFreeze() + "*"));
            }
            if(StrUtil.isNotEmpty(query.getCnpcProductCode())){
                boolQuery.must(QueryBuilders.wildcardQuery("cnpcProductCode.keyword", "*" + query.getCnpcProductCode() + "*"));
            }
        }
    }

    private static CnpcSupplierSkuImport getCnpcSupplierSkuImport(CnpcSupplierExcelDTO dto) {
        if (dto.getCnpcCode() == null || dto.getCnpcCode().trim().isEmpty()) {
            return null;
        }
        CnpcSupplierSkuImport target = new CnpcSupplierSkuImport();
        target.setCnpcCode(dto.getCnpcCode().trim());
        List<SupplierSkuVO> supplierSkuList = new ArrayList<>();
        for (SupplierEnum supplierEnum : SupplierEnum.values()) {
            String fieldName = supplierEnum.getFieldName();
            try {
                Field field = CnpcSupplierExcelDTO.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                String supplierSku = (String) field.get(dto);
                if (supplierSku != null && !supplierSku.trim().isEmpty()) {
                    SupplierSkuVO skuVO = new SupplierSkuVO();
                    skuVO.setSupplierCode(supplierEnum.getSupplierCode());
                    skuVO.setSupplierName(supplierEnum.getSupplierName());
                    skuVO.setSupplierSku(supplierSku.trim());
                    supplierSkuList.add(skuVO);
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("转换供应商编码失败：" + fieldName, e);
            }
        }
        target.setSupplierSkuList(supplierSkuList);
        return target;
    }
}
