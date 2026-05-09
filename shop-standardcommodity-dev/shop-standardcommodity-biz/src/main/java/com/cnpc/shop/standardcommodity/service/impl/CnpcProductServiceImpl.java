package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.EsCombinationField;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestEsCheckDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProduct;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcProductMapper;
import com.cnpc.shop.standardcommodity.query.CnpcProductQuery;
import com.cnpc.shop.standardcommodity.service.CnpcMdmProductService;
import com.cnpc.shop.standardcommodity.service.CnpcProductService;
import com.cnpc.shop.standardcommodity.service.EsCommonQueryService;
import com.cnpc.shop.standardcommodity.vo.CnpcProductExportVO;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.search.SearchHit;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 商品字段（将存储到es）
 *
 * @author yangmingquan
 * @date 2024-12-03 14:30:10
 */
@Service
@AllArgsConstructor
public class CnpcProductServiceImpl implements CnpcProductService {

    private final EsCnpcProductMapper esCnpcProductMapper;

    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;

    private final CnpcMdmProductService cnpcMdmProductService;

    private final EsCommonQueryService esCommonQueryService;

    private static final String COLUMN_PURCHASE_RECORD = "purchaseRecord";

    @Override
    public Long queryMdgSkuAndMdmSkuNum(String mdgSku, String mdmSku) {
        LambdaEsQueryWrapper<CnpcProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.eq(CnpcProduct::getMdgSku, mdgSku)
                .or(o -> o.eq(CnpcProduct::getMdmSku, mdmSku));
        return esCnpcProductMapper.selectCount(wrapper);
    }

    /**
     * 校验商品在商品库存在
     *
     * @param needsRequest
     */
    @Override
    public List<String> checkInMdmProduct(NeedsRequest needsRequest) {
        List<String> msgList = new ArrayList<>();
        NeedsRequestEsCheckDTO needsRequestEsCheckDTO = new NeedsRequestEsCheckDTO();
        BeanUtil.copyProperties(needsRequest, needsRequestEsCheckDTO);
        //填充空字段
        fillFiled(needsRequestEsCheckDTO);
        //查询es数据的具体信息
        List<CnpcMdmProduct> product = getMdmProduct(needsRequestEsCheckDTO);
        product.forEach(mdmProduct -> {
            String info = mdmProduct.getMaterialClass() + "|"
                    + mdmProduct.getMdmCatCode() + "|"
                    + mdmProduct.getMdmCatName() + "|"
                    + mdmProduct.getProdInfoName() + "|"
                    + mdmProduct.getMdmCode();
            msgList.add(info);
        });
        return msgList;
    }

    /**
     * 校验 商品在限制库存在
     *
     * @param needsRequest
     */
    @Override
    public List<String> checkInRejectedProduct(NeedsRequest needsRequest) {
        List<NeedsRequest> needsRequests = new ArrayList<>();
        needsRequests.add(needsRequest);
        List<List<EsCombinationField>> exists = countOperationAuditRejectSimple(needsRequests);
        if (!exists.isEmpty()) {
            throw new ValidateCodeException("所填报商品已纳入限制商品库，禁止进行填报操作");
        }
        return new ArrayList<>();
    }

    /**
     * 一级采购单位提报商品校验
     *
     * @param needsRequest
     */
    @Override
    public R<List<ProductInMdmInfoVO>> checkNeedsRequestHaveAudit(NeedsRequest needsRequest) {
        List<NeedsRequest> needsRequests = new ArrayList<>();
        needsRequests.add(needsRequest);
        return checkNeedsRequestHaveAudit(needsRequests);
    }

    /**
     * 一级采购单位提报商品校验
     *
     * @param needsRequests
     */
    @Override
    public R<List<ProductInMdmInfoVO>> checkNeedsRequestHaveAudit(List<NeedsRequest> needsRequests) {
        List<ProductInMdmInfoVO> mdmInfolist = checkInMdmProduct(needsRequests);
        if (!mdmInfolist.isEmpty()) {
            R<List<ProductInMdmInfoVO>> result = R.failed(mdmInfolist, "您目前提交的采购需求在第三方超市已经存在相关商品，商品26码如下：");
            result.setCode(StandardCommodityConstant.MDM_INFO_CODE);
            return result;
        }
        List<ProductInMdmInfoVO> rejectedList = checkInRejectedProduct(needsRequests);
        if (!rejectedList.isEmpty()) {
            R<List<ProductInMdmInfoVO>> result = R.failed(rejectedList, "以下提报单号的采购需求在拒绝库已存在：");
            result.setCode(StandardCommodityConstant.MDM_INFO_CODE);
            return result;
        }
        return R.ok();
    }

    /**
     * 提交时校验mdm商品库
     *
     * @param needsRequests
     */
    @Override
    public List<ProductInMdmInfoVO> checkInMdmProduct(List<NeedsRequest> needsRequests) {
        List<ProductInMdmInfoVO> productInMdmInfoVOS = new ArrayList<>();
        List<NeedsRequestEsCheckDTO> needsRequestEsCheckDTOList = new ArrayList<>();
        needsRequests.forEach(needsRequest -> {
            NeedsRequestEsCheckDTO needsRequestEsCheckDTO = new NeedsRequestEsCheckDTO();
            BeanUtil.copyProperties(needsRequest, needsRequestEsCheckDTO);
            fillFiled(needsRequestEsCheckDTO);
            needsRequestEsCheckDTOList.add(needsRequestEsCheckDTO);
        });
        Map<String, List<CnpcMdmProduct>> productMap = cnpcMdmProductService.queryMatchedDataByProperty(needsRequestEsCheckDTOList);
        productMap.forEach((key, list) -> {
            ProductInMdmInfoVO productInMdmInfoVO = new ProductInMdmInfoVO();
            productInMdmInfoVO.setPurchaseRecord(key);
            List<String> productInfo = new ArrayList<>();
            list.forEach(mdmProduct -> {
                String info = mdmProduct.getMaterialClass() + "|"
                        + mdmProduct.getMdmCatCode() + "|"
                        + mdmProduct.getMdmCatName() + "|"
                        + mdmProduct.getProdInfoName() + "|"
                        + mdmProduct.getMdmCode();
                productInfo.add(info);
            });
            productInMdmInfoVO.setProductInfos(productInfo);
            productInMdmInfoVOS.add(productInMdmInfoVO);
        });
        return productInMdmInfoVOS;
    }

    /**
     * 校验 商品在限制库存在
     *
     * @param needsRequests
     */
    @Override
    public List<ProductInMdmInfoVO> checkInRejectedProduct(List<NeedsRequest> needsRequests) {
        List<List<EsCombinationField>> exists = countOperationAuditRejectSimple(needsRequests);
        List<ProductInMdmInfoVO> productInMdmInfoVOS = new ArrayList<>();
        if (!exists.isEmpty()) {
            for (List<EsCombinationField> list : exists) {
                ProductInMdmInfoVO productInMdmInfoVO = new ProductInMdmInfoVO();
                for (EsCombinationField field : list) {
                    if (field.getFieldName().equals(COLUMN_PURCHASE_RECORD)) {
                        productInMdmInfoVO.setPurchaseRecord(field.getFieldValue());
                        break;
                    }
                }
                productInMdmInfoVOS.add(productInMdmInfoVO);
            }
        }
        return productInMdmInfoVOS;
    }

    public List<CnpcMdmProduct> getMdmProduct(NeedsRequestEsCheckDTO needsRequest) {
        LambdaEsQueryWrapper<CnpcMdmProduct> wrapper = new LambdaEsQueryWrapper<>();
        //物资分类
        wrapper.eq("materialClass.keyword", needsRequest.getProdInfoGoodsType())
                //mdm编码
                .eq("mdmCatCode.keyword", needsRequest.getProdInfoGoodsTypeCode())
                //mdm名称
                .eq("mdmCatName.keyword", needsRequest.getProdInfoGoodsTypeName())
                //商品名
                .eq("prodInfoName.keyword", needsRequest.getProdInfoName())
                //品牌
                .eq("prodInfoBrand.keyword", needsRequest.getProdInfoBrand())
                //型号
                .eq("prodInfoModel.keyword", needsRequest.getProdInfoModel())
                //产品规格
                .eq("prodInfoSpecifications.keyword", needsRequest.getProdInfoSpecifications())
                //计量单位
                .eq("prodInfoUnit.keyword", needsRequest.getProdInfoUnit())
                //包装规格
                .eq("prodInfoPackingSize.keyword", needsRequest.getProdInfoPackingSize())
                //颜色
                .eq("prodInfoColor.keyword",needsRequest.getProdInfoColor())
        ;
        return esCnpcMdmProductMapper.selectList(wrapper);
    }

    /**
     * 校验在拒绝商品库是否存在
     *
     * @param needsRequests
     * @return
     */
    public List<List<EsCombinationField>> countOperationAuditRejectSimple(List<NeedsRequest> needsRequests) {
        List<List<EsCombinationField>> all = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            List<EsCombinationField> rows = new ArrayList<>();
            NeedsRequestEsCheckDTO needsRequestEsCheckDTO = new NeedsRequestEsCheckDTO();
            BeanUtil.copyProperties(needsRequest, needsRequestEsCheckDTO);
            //填充空字段
            fillFiled(needsRequestEsCheckDTO);
            JSONObject jsonObject = (JSONObject) JSON.toJSON(needsRequestEsCheckDTO);
            jsonObject.forEach((key, value) -> {
                EsCombinationField esCombinationField = new EsCombinationField();
                if (COLUMN_PURCHASE_RECORD.equals(key)) { //流水号不进行校验
                    esCombinationField.setWhetherMatch(Boolean.FALSE);
                }
                esCombinationField.setFieldName(key);
                esCombinationField.setFieldValue((String) value);
                rows.add(esCombinationField);
            });
            //拒绝库未提出的数据
            EsCombinationField esCombinationField = new EsCombinationField();
            esCombinationField.setFieldName("state");
            esCombinationField.setFieldValue(StandardCommodityConstant.REJECTED_PRODUCT_STATE_TAKE_EFFECT);
            esCombinationField.setWhetherKeyword(Boolean.FALSE);
            rows.add(esCombinationField);
            all.add(rows);
        }
        return esCommonQueryService.queryMultiFieldCombinationExists(StandardCommodityConstant.ES_INDEX_REJECTED_PRODUCT, all);
    }

    /**
     * 填充非空字段数据
     * @param dto
     */
    public void fillFiled(NeedsRequestEsCheckDTO dto) {
        //物资分类
        dto.setProdInfoGoodsType(StringUtils.isBlank(dto.getProdInfoGoodsType()) ? "" : dto.getProdInfoGoodsType());
        //分类编码
        dto.setProdInfoGoodsTypeCode(StringUtils.isBlank(dto.getProdInfoGoodsTypeCode()) ? "" : dto.getProdInfoGoodsTypeCode());
        //分类名称
        dto.setProdInfoGoodsTypeName(StringUtils.isBlank(dto.getProdInfoGoodsTypeName()) ? "" : dto.getProdInfoGoodsTypeName());
        //商品名称
        dto.setProdInfoName(StringUtils.isBlank(dto.getProdInfoName()) ? "" : dto.getProdInfoName());
        //品牌
        dto.setProdInfoBrand(StringUtils.isBlank(dto.getProdInfoBrand()) ? "" : dto.getProdInfoBrand());
        //型号
        dto.setProdInfoModel(StringUtils.isBlank(dto.getProdInfoModel()) ? "" : dto.getProdInfoModel());
        //产品规格
        dto.setProdInfoSpecifications(StringUtils.isBlank(dto.getProdInfoSpecifications()) ? "" : dto.getProdInfoSpecifications());
        //计量单位
        dto.setProdInfoUnit(StringUtils.isBlank(dto.getProdInfoUnit()) ? "" : dto.getProdInfoUnit());
        //包装规格
        dto.setProdInfoPackingSize(StringUtils.isBlank(dto.getProdInfoPackingSize()) ? "" : dto.getProdInfoPackingSize());
        //颜色
        dto.setProdInfoColor(StringUtils.isBlank(dto.getProdInfoColor()) ? "" : dto.getProdInfoColor());
    }

    @Override
    public Boolean save(CnpcProduct cnpcProduct) {
        Integer insert = esCnpcProductMapper.insert(cnpcProduct);
        return insert > 0;
    }

    /**
     * es查询标准库商品
     *
     * @param query
     * @return
     */
    @Override
    public SAPageInfo<CnpcProduct> selectProductPage(CnpcProductQuery query) {
        SAPageInfo<CnpcProduct> saPage = null;
        if ("0".equals(query.getNxtPage())) {
            saPage = esCnpcProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())) {
                return new SAPageInfo<>();
            }
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            SAPageInfo<CnpcProduct> next = esCnpcProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if (CollUtil.isEmpty(next.getList())) {
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()) {
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esCnpcProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
            return next;
        }
        return saPage;
    }

    private LambdaEsQueryWrapper<CnpcProduct> lambdaEsBuildWrapper(CnpcProductQuery query) {
        LambdaEsQueryWrapper<CnpcProduct> wrapper = new LambdaEsQueryWrapper<>();
        if (0 != query.getSize()) {
            wrapper.size(query.getSize());
        }
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())) {
            wrapper.orderByAsc(CnpcProduct::getId);
        } else {
            wrapper.orderByDesc(CnpcProduct::getId);
        }
        //mdm规格型号
        if (CharSequenceUtil.isNotBlank(query.getSpecification())) {
            // 使用 nested 查询来查询嵌套字段 attrValueDescriptionZh
            wrapper.nested("mdmCategoryAttributiveJson",
                    nesed ->
                            nesed.like("mdmCategoryAttributiveJson.attrValueDescriptionZh", query.getSpecification())
            );
        }
        //编码 分类编码名称模糊查询
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgSku()), CnpcProduct::getMdgSku, query.getMdgSku());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmSku()), CnpcProduct::getMdmSku, query.getMdmSku());
        //mdg分类编码
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgCatCode()), CnpcProduct::getMdgCatCode, query.getMdgCatCode());
        //MDM分类编码 mdmCatCode
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatCode()), CnpcProduct::getMdmCatCode, query.getMdmCatCode());
        //MDG分类名称 mdgCatName
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgCatName()), CnpcProduct::getMdgCatName, query.getMdgCatName());
        //MDM分类名称mdmCatName
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), CnpcProduct::getMdmCatName, query.getMdmCatName());
        //商品名称prodInfoName
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoName()),
                CnpcProduct::getProdInfoName, query.getProdInfoName());
        //其他要求prodInfoOtherRequirements
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoOtherRequirements()),
                CnpcProduct::getProdInfoOtherRequirements, query.getProdInfoOtherRequirements());
        //短描述prodInfoDescription
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoDescription()),
                CnpcProduct::getProdInfoDescription, query.getProdInfoDescription());
        //基准价格
        if (null != query.getStandardPrice()) {
            wrapper.eq(CnpcProduct::getStandardPrice, query.getStandardPrice());
        }
        return wrapper;
    }

    /**
     * 导出标准库的商品数据
     *
     * @param cnpcProductQuery
     * @return
     */
    @Override
    public List<CnpcProductExportVO> selctExportCnpcProductList(CnpcProductQuery cnpcProductQuery) {
        LambdaEsQueryWrapper<CnpcProduct> wrapper;
        List<CnpcProduct> cnpcProductList = new ArrayList<>();
        List<CnpcProductExportVO> cnpcProductQueryArrayList = new ArrayList<>();
        //条件查询
        wrapper = lambdaEsBuildWrapper(cnpcProductQuery);
        //导出报表的id查询
        if (StringUtils.isNotEmpty(cnpcProductQuery.getIds())) {
            // 将ID字符串拆分成列表
            List<String> ids = Arrays.asList(cnpcProductQuery.getIds().split(","));
            // 创建TermsQueryBuilder查询
            wrapper.in("_id", ids);
        }
        SearchResponse response = esCnpcProductMapper.search(wrapper);

        for (SearchHit hit : response.getHits().getHits()) {
            // 从SearchHit中获取源数据
            String sourceAsString = hit.getSourceAsString();
            // 直接解析单个JSON对象为CnpcProduct
            CnpcProduct product = JSON.parseObject(sourceAsString, CnpcProduct.class);
            // 将解析后的对象添加到列表中
            cnpcProductList.add(product);
        }
        //校验数据，为空返回
        if (ObjectUtil.isEmpty(cnpcProductList)) {
            return cnpcProductQueryArrayList;
        }
        //定义序号
        int serialNumber = 1;
        for (int i = 0; i < cnpcProductList.size(); i++) {
            CnpcProductExportVO cnpcProductExportVO = new CnpcProductExportVO();
            //属性复制
            BeanUtil.copyProperties(cnpcProductList.get(i), cnpcProductExportVO);
            //添加序号
            cnpcProductExportVO.setRowNumber(serialNumber);
            serialNumber++;
            cnpcProductQueryArrayList.add(cnpcProductExportVO);
        }
        return cnpcProductQueryArrayList;
    }
}
