package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.purchaseorder.enums.UnitPlateEnum;
import com.cnpc.shop.purchaseorder.handler.ColumnRowHeightHandler;
import com.cnpc.shop.purchaseorder.handler.FormulaCalculateHandler;
import com.cnpc.shop.purchaseorder.handler.FullDynamicMergeHandler;
import com.cnpc.shop.purchaseorder.mapper.DepartmentMapMapper;
import com.cnpc.shop.purchaseorder.query.PurchaseTransactionQuery;
import com.cnpc.shop.purchaseorder.service.PurchaseTransactionService;
import com.cnpc.shop.purchaseorder.vo.PurchaseTransactionVO;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.OrderUserCountVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.filter.Filter;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Sum;
import org.elasticsearch.search.aggregations.metrics.SumAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
@Service
@AllArgsConstructor
@Slf4j
public class PurchaseTransactionServiceImpl implements PurchaseTransactionService {

    private final RestHighLevelClient restHighLevelClient;

    private final DepartmentMapMapper departmentMapMapper;

    private final RemoteDeptService remoteDeptService;

    @Override
    public List<PurchaseTransactionVO> transactionVolumeStatistics(PurchaseTransactionQuery query) throws IOException {
        //获取地区公司信息
        List<DepartmentMap> departmentMap = departmentMapMapper.selectList(Wrappers.<DepartmentMap>lambdaQuery());
        //按departmentId分组
        Map<Integer, List<DepartmentMap>> departmentMapGroup = departmentMap.stream().collect(Collectors.groupingBy(DepartmentMap::getDepartmentId));
        Map<String, String> regionCompanyMap = new HashMap<>();
        List<PurchaseTransactionVO> purchaseTransactionVOList = new ArrayList<>();
        try {
            String indexName = "purchase_order";

            //计算时间参数
            DateTime now = DateUtil.date();
            String lastMonth = DateUtil.format(DateUtil.offsetMonth(now, -1), "yyyy-MM");
            if(StrUtil.isNotEmpty(query.getQueryMonth())){
                lastMonth =  query.getQueryMonth();
            }

            String lastDayEndTime =  DateUtil.format(DateUtil.endOfMonth(DateUtil.offsetMonth(now, -1).toJdkDate()), "yyyy-MM-dd");
            String startDay = lastDayEndTime.substring(0, 4) + "-01-01";
                    //构建聚合：regionCompany分组
            TermsAggregationBuilder regionAgg = AggregationBuilders.terms("group_by_region_company")
                    .field("regionCompany") // 直接按地区公司编码分组
                    .size(400) // 分组数量
                    .shardSize(500); // 分片级聚合数，避免结果不全
            List<String> validPurchaseOrderStatuses = Arrays.asList("待发货", "待结算", "待收货", "交易完成");
            //子聚合-上月交易额（过滤orderConfirmationMonth=上月）
            BoolQueryBuilder lastMonthBoolQuery = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.termQuery("orderConfirmationMonth", lastMonth))
                    .filter(QueryBuilders.termsQuery("purchaseOrderStatus", validPurchaseOrderStatuses));
            FilterAggregationBuilder lastMonthFilter = AggregationBuilders.filter("last_month_filter",
                    lastMonthBoolQuery);
            lastMonthFilter.subAggregation(AggregationBuilders.sum("last_month_trading").field("lineItemTotalPrice"));
            regionAgg.subAggregation(lastMonthFilter);

            //子聚合2-累计交易额（过滤orderConfirmationDate ≤ 上月最后一天）
            BoolQueryBuilder cumulativeFilterQuery = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                            .gte(startDay)
                            .lte(lastDayEndTime)
                            .format("yyyy-MM-dd"))
                    .filter(QueryBuilders.termsQuery("purchaseOrderStatus", validPurchaseOrderStatuses));
            FilterAggregationBuilder cumulativeFilter = AggregationBuilders.filter("cumulative_filter", cumulativeFilterQuery);
            SumAggregationBuilder cumulativeTradingAgg = AggregationBuilders.sum("cumulative_trading").field("lineItemTotalPrice");
            cumulativeFilter.subAggregation(cumulativeTradingAgg);
            //子聚合3-去重用户数（creator字段去重）
            TermsAggregationBuilder creatorAgg = AggregationBuilders.terms("distinct_creator")
                    .field("creator.keyword")
                    .size(10000)
                    .shardSize(50000);
            cumulativeFilter.subAggregation(creatorAgg);
            regionAgg.subAggregation(cumulativeFilter);
            //构建搜索请求
            SearchRequest searchRequest = new SearchRequest(indexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(0);
            sourceBuilder.aggregation(regionAgg);
            searchRequest.source(sourceBuilder);

            //执行查询并解析结果
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Terms regionTerms = response.getAggregations().get("group_by_region_company");

            // 输出统计结果
            for (Terms.Bucket regionBucket : regionTerms.getBuckets()) {
                // 地区公司编码
                String regionName = regionBucket.getKeyAsString();

                //上月交易额
                Filter lastMonthFilterResult = regionBucket.getAggregations().get("last_month_filter");
                Sum lastMonthTrading = lastMonthFilterResult.getAggregations().get("last_month_trading");
                double lastMonthAmount = lastMonthTrading.getValue();

                //累计交易额
                Filter cumulativeFilterResult = regionBucket.getAggregations().get("cumulative_filter");
                Sum cumulativeTrading = cumulativeFilterResult.getAggregations().get("cumulative_trading");
                double cumulativeAmount = cumulativeTrading.getValue();

                //去重用户数
                Terms creatorTerms = cumulativeFilterResult.getAggregations().get("distinct_creator");
                long userCount = creatorTerms.getBuckets().size();
                System.out.println(regionName + " - 上月交易额: " + lastMonthAmount + ", 累计交易额: " + cumulativeAmount + ", 去重用户数: " + userCount);
                regionCompanyMap.put(regionName, lastMonthAmount +"|"+ cumulativeAmount +"|"+ userCount);
            }

            departmentMapGroup.forEach((k, v) -> {
                PurchaseTransactionVO purchaseTransactionVO = new PurchaseTransactionVO();
                purchaseTransactionVO.setTotalAmt(new BigDecimal(0));
                purchaseTransactionVO.setTxnAmt(new BigDecimal(0));
                purchaseTransactionVO.setUserCount(new BigDecimal(0));
                v.forEach(item -> {
                    String statics = regionCompanyMap.get(item.getRelatedCode());
                    if(statics!=null){
                        String[] staticsArr = statics.split("\\|");
                        purchaseTransactionVO.setTxnAmt(purchaseTransactionVO.getTxnAmt().add(new BigDecimal(staticsArr[0])).setScale(2, RoundingMode.HALF_UP));
                        purchaseTransactionVO.setTotalAmt(purchaseTransactionVO.getTotalAmt().add(new BigDecimal(staticsArr[1])).setScale(2, RoundingMode.HALF_UP));
                        purchaseTransactionVO.setUserCount(purchaseTransactionVO.getUserCount().add(new BigDecimal(staticsArr[2])).setScale(0, RoundingMode.DOWN));
                    }
                });
//                Optional<DepartmentMap> departmentMap1 = v.stream().filter(item -> item.getType().equals("2")).findFirst();
//                if(departmentMap1.isPresent()){
//                    purchaseTransactionVO.setPurchasingUnit(StrUtil.isNotEmpty(departmentMap1.get().getRelatedCode()) ? departmentMap1.get().getDeptAbbreviationName() : departmentMap1.get().getDepartmentName());
//                }else{
//                    purchaseTransactionVO.setPurchasingUnit(v.get(0).getDepartmentName());
//                }
                purchaseTransactionVO.setPurchasingUnit(k.toString());
                //purchaseTransactionVO.setPlatName(UnitPlateEnum.getPlateByDeptName(purchaseTransactionVO.getPurchasingUnit()));
                purchaseTransactionVOList.add(purchaseTransactionVO);
            });
            dealAbbreviationName(departmentMap, purchaseTransactionVOList);
            return sortDataByPlate(purchaseTransactionVOList);
        } catch (Exception e) {
            log.info("查询采购交易统计信息失败",e);
        }
        dealAbbreviationName(departmentMap, purchaseTransactionVOList);
        return sortDataByPlate(purchaseTransactionVOList);
    }

    /**
     * 获取部门信息并赋值
     * @param departmentMapList 映射部门
     * @param orderUserCountVos 结果列表
     */
    private void dealAbbreviationName(List<DepartmentMap> departmentMapList, List<PurchaseTransactionVO> orderUserCountVos) {
        if(CollUtil.isEmpty(orderUserCountVos)){
            return;
        }
        String deptIds = departmentMapList.stream().map(d -> d.getDepartmentId().toString()).collect(Collectors.joining(","));
        List<SysDept> depts = remoteDeptService.getDeptListByDeptIds(deptIds, SecurityConstants.FROM_IN).getData();
        if(CollUtil.isNotEmpty(depts)){
            Map<String, SysDept> deptMap = depts.stream().collect(Collectors.toMap(d -> d.getDeptId().toString(), d -> d));
            orderUserCountVos.forEach(o -> {
                SysDept sysDept = deptMap.get(o.getPurchasingUnit());
                if(ObjectUtil.isNotNull(sysDept)){
                    o.setPlatName(sysDept.getPlatName());
                    if(CharSequenceUtil.isNotBlank(sysDept.getDeptAbbreviationName())){
                        o.setPurchasingUnit(sysDept.getDeptAbbreviationName());
                    }else {
                        o.setPurchasingUnit(sysDept.getName());
                    }
                }
            });
        }
    }

    @Override
    public void export(PurchaseTransactionQuery query, HttpServletResponse response) throws IOException {
        DateTime now = DateUtil.date();
        String lastMonth = DateUtil.format(DateUtil.offsetMonth(now, -1), "yyyy-MM");
        List<PurchaseTransactionVO> list = transactionVolumeStatistics(query);

        List<List<String>> dynamicHead = getDynamicHead(lastMonth.substring(5));
        List<List<Object>> exportData = convertToExportData(list);
        WriteSheet writeSheet = createDefaultWriteSheet();
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = "采购交易统计_" + lastMonth.replace("-", ""); //文件名
        String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"" + encodedFileName + ".xlsx\"; filename*=UTF-8''" + encodedFileName + ".xlsx");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(response.getOutputStream())
                    .head(dynamicHead)
                    .registerWriteHandler(new FullDynamicMergeHandler())
                    .registerWriteHandler(new FormulaCalculateHandler())
                    .registerWriteHandler(new ColumnRowHeightHandler())
                    .registerWriteHandler(getGlobalStyle())
                    .build();
            excelWriter.write(exportData, writeSheet);
            excelWriter.finish();
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("导出采购交易统计信息失败",e);
        } finally {
            if (excelWriter != null) {
                try {
                    excelWriter.close();
                } catch (Exception e) {
                    log.error("关闭ExcelWriter失败",e);
                }
            }
            if (response.getOutputStream() != null) {
                try {
                    response.getOutputStream().close();
                } catch (Exception e) {
                    log.error("关闭响应输出流失败",e);
                }
            }
        }
    }
    private static WriteSheet createDefaultWriteSheet() {
        return EasyExcel.writerSheet(0, "采购交易统计").build();
    }

    private static List<PurchaseTransactionVO> sortDataByPlate(List<PurchaseTransactionVO> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return new ArrayList<>();
        }
        return dataList.stream()
                .sorted(Comparator.comparing(
                        vo -> Optional.ofNullable(vo.getPlatName()).orElse(""),
                        Comparator.nullsFirst(String::compareTo)
                ))
                .collect(Collectors.toList());
    }

    private static List<List<String>> getDynamicHead(String queryMonth) {
        List<List<String>> head = new ArrayList<>();
        head.add(Collections.singletonList("序号"));
        head.add(Collections.singletonList("所属板块"));
        head.add(Collections.singletonList("采购单位"));
        head.add(Collections.singletonList(queryMonth + "月交易额（元）"));
        head.add(Collections.singletonList("累计交易额（元）"));
        head.add(Collections.singletonList("累计用户数"));
        head.add(Collections.singletonList("累计交易额（万元）"));
        return head;
    }

    private static List<List<Object>> convertToExportData(List<PurchaseTransactionVO> sortedData) {
        List<List<Object>> exportData = new ArrayList<>();
        for (int i = 0; i < sortedData.size(); i++) {
            PurchaseTransactionVO vo = sortedData.get(i);
            List<Object> row = new ArrayList<>();
            row.add(i + 1); // 序号（自增）
            row.add(vo.getPlatName()); // 所属板块（合并列）
            row.add(vo.getPurchasingUnit()); // 采购单位
            row.add(vo.getTxnAmt() == null ? "" : vo.getTxnAmt());
            row.add(vo.getTotalAmt() == null ? "" : vo.getTotalAmt());
            row.add(vo.getUserCount() == null ? "" : vo.getUserCount());
            row.add("");
            exportData.add(row);
        }
        return exportData;
    }

    /**
     *全局样式策略
     */
    private static HorizontalCellStyleStrategy getGlobalStyle() {
        // 1. 表头字体配置（
        WriteFont headWriteFont = new WriteFont();
        headWriteFont.setFontName("宋体"); // 字体名称
        headWriteFont.setFontHeightInPoints((short)12); // 字体大小
        headWriteFont.setBold(true); // 加粗
        headWriteFont.setColor(IndexedColors.BLACK.getIndex()); // 字体颜色

        //表头样式
        WriteCellStyle headCellStyle = new WriteCellStyle();
        headCellStyle.setWriteFont(headWriteFont); //字体配置
        headCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER); // 水平居中
        headCellStyle.setVerticalAlignment(VerticalAlignment.CENTER); // 垂直居中
        //headCellStyle.setFillForegroundColor(); // 背景
        headCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
        setBorder(headCellStyle); // 表头边框

        //内容字体配置
        WriteFont contentWriteFont = new WriteFont();
        contentWriteFont.setFontName("宋体"); // 字体名称
        contentWriteFont.setFontHeightInPoints((short)11); // 字体大小
        contentWriteFont.setBold(false);
        contentWriteFont.setColor(IndexedColors.BLACK.getIndex()); // 字体颜色

        // 内容样式（关联内容字体）
        WriteCellStyle contentCellStyle = new WriteCellStyle();
        contentCellStyle.setWriteFont(contentWriteFont); // 绑定字体配置
        contentCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER); // 水平居中
        contentCellStyle.setVerticalAlignment(VerticalAlignment.CENTER); // 垂直居中
        setBorder(contentCellStyle); // 内容边框

        return new HorizontalCellStyleStrategy(headCellStyle, contentCellStyle);
    }

    /**
     * 单元格样式添加边框
     */
    private static void setBorder(WriteCellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
    }
}
