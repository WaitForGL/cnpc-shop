package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestThirdProduct;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.entity.es.RejectedProduct;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.enums.SubmissionTypeEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestThirdProductMapper;
import com.cnpc.shop.standardcommodity.mapper.OperationAuditMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsRejectedProductMapper;
import com.cnpc.shop.standardcommodity.query.RejectedProductQuery;
import com.cnpc.shop.standardcommodity.service.EsCommonQueryService;
import com.cnpc.shop.standardcommodity.service.RejectedProductService;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductErrorImportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.EvaluationInfoExportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestAuditExportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import com.cnpc.shop.standardcommodity.vo.rejectedproduct.RejectedProductExportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Created by liu2Yuan
 * @description 拒绝商品库业务
 * @date Created in 2025/1/6 14:29
 * @modified by ***
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RejectedProductServiceImpl implements RejectedProductService {

    private final EsRejectedProductMapper esRejectedProductMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final EsCommonQueryService esCommonQueryService;

    @Override
    public SAPageInfo<RejectedProduct> getRejectedProductPage(RejectedProductQuery query) {
        SAPageInfo<RejectedProduct> saPage = null;
        // 首页
        if ("0".equals(query.getNxtPage())) {
            saPage = esRejectedProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())) {
                return new SAPageInfo<>();
            }
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            SAPageInfo<RejectedProduct> next = esRejectedProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if (CollUtil.isEmpty(next.getList())) {
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()) {
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esRejectedProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
            buildRejectedProductList(next.getList());
            return next;
        }
        if (null != saPage) {
            buildRejectedProductList(saPage.getList());
        }
        return saPage;
    }

    private void buildRejectedProductList(List<RejectedProduct> rejectedProducts) {
        if (ObjectUtil.isEmpty(rejectedProducts)) {
            return;
        }
        List<Long> preIds = rejectedProducts.stream().map(RejectedProduct::getBusinessKey).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        Map<Long, OperationAudit> mapAudit = new HashMap<>();
        if (!preIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, preIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
            List<OperationAudit> operationAuditList = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery()
                    .in(OperationAudit::getNeedsRequestId, preIds)
            );
            if (ObjectUtil.isNotEmpty(operationAuditList)) {
                mapAudit = operationAuditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, Function.identity()));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        Map<Long, OperationAudit> finalMapAudit = mapAudit;
        rejectedProducts.forEach(e -> {
            if (null == e.getUndertakerFullName()) {//如果运营专员为空，设置采购管理员为审核人
                e.setUndertakerFullName(e.getEnterpriseSubmitUserFullName());//审核人
                e.setUndertakerTime(e.getEnterpriseSubmitDate());//审核时间
                e.setOperationAuditRemark(e.getEnterpriseAuditRemark());//审核备注
            }
            OperationAudit audit = finalMapAudit.get(e.getBusinessKey());
            if (ObjectUtil.isNotEmpty(audit)) {
                e.setUndertakerFullName(audit.getUndertakerFullName());//审核人
                e.setUndertakerTime(audit.getUndertakerTime());//审核时间
                e.setOperationAuditRemark(audit.getAuditRemark());//审核备注
                e.setOperationRemark(audit.getOperationRemark());//运营商品备注
            }
            if (productMap.get(e.getBusinessKey()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getBusinessKey()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
        });
    }

    private LambdaEsQueryWrapper<RejectedProduct> lambdaEsBuildWrapper(RejectedProductQuery query) {
        LambdaEsQueryWrapper<RejectedProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())) {
            wrapper.orderByAsc(RejectedProduct::getId);
        } else {
            wrapper.orderByDesc(RejectedProduct::getId);
        }
        //默认查看生效数据
        wrapper.eq(RejectedProduct::getState, StandardCommodityConstant.REJECTED_PRODUCT_STATE_TAKE_EFFECT);
        //来源
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getReferenceGoodsPlatform()), RejectedProduct::getReferenceGoodsPlatform, query.getReferenceGoodsPlatform());
        //编码 分类编码名称模糊查询
        wrapper.like(CharSequenceUtil.isNotBlank(query.getThirdPartyProductBrand()), RejectedProduct::getThirdPartyProductBrand, query.getThirdPartyProductBrand());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getThirdPartyProductSource()), RejectedProduct::getThirdPartyProductSource, query.getThirdPartyProductSource());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsType()), RejectedProduct::getProdInfoGoodsType, query.getProdInfoGoodsType());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeCode()), RejectedProduct::getProdInfoGoodsTypeCode, query.getProdInfoGoodsTypeCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeName()), RejectedProduct::getProdInfoGoodsTypeName, query.getProdInfoGoodsTypeName());
        //条形码
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoBarCode()), RejectedProduct::getProdInfoBarCode, query.getProdInfoBarCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), RejectedProduct::getMdmCatName, query.getMdmCatName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoName()), RejectedProduct::getProdInfoName, query.getProdInfoName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoBrand()), RejectedProduct::getProdInfoBrand, query.getProdInfoBrand());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoModel()), RejectedProduct::getProdInfoModel, query.getProdInfoModel());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoSpecifications()), RejectedProduct::getProdInfoSpecifications, query.getProdInfoSpecifications());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoUnit()), RejectedProduct::getProdInfoUnit, query.getProdInfoUnit());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoPackingSize()), RejectedProduct::getProdInfoPackingSize, query.getProdInfoPackingSize());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoColor()), RejectedProduct::getProdInfoColor, query.getProdInfoColor());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoWeight()), RejectedProduct::getProdInfoWeight, query.getProdInfoWeight());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoMaterial()), RejectedProduct::getProdInfoMaterial, query.getProdInfoMaterial());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoPower()), RejectedProduct::getProdInfoPower, query.getProdInfoPower());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoVoltage()), RejectedProduct::getProdInfoVoltage, query.getProdInfoVoltage());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoCapacity()), RejectedProduct::getProdInfoCapacity, query.getProdInfoCapacity());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoOtherRequirements()), RejectedProduct::getProdInfoOtherRequirements, query.getProdInfoOtherRequirements());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoDescription()), RejectedProduct::getProdInfoDescription, query.getProdInfoDescription());
        //拒绝原因
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRefusalCause()), RejectedProduct::getRefusalCause, query.getRefusalCause());
        //mdm分类编码集合 mdg编码集合
        if (CharSequenceUtil.isNotBlank(query.getMdmCodes())) {
            List<String> mdmCodeList = Arrays.asList(query.getMdmCodes().split(StrUtil.COMMA));
            wrapper.in(RejectedProduct::getMdmCatCode, mdmCodeList);
        }
        if (CharSequenceUtil.isNotBlank(query.getMdgCodes())) {
            List<String> mdgCodeList = Arrays.asList(query.getMdgCodes().split(StrUtil.COMMA));
            wrapper.in(RejectedProduct::getMdgCatCode, mdgCodeList);
        }
        //定价时间
        return wrapper;
    }

    @Override
    public Boolean removeRejectProduct(List<String> ids) {
        if (ObjectUtil.isEmpty(ids)) {
            throw new ValidateCodeException("请选择限制商品库的商品");
        }
        esRejectedProductMapper.update(null, EsWrappers.lambdaUpdate(RejectedProduct.class)
                .set(RejectedProduct::getState, StandardCommodityConstant.REJECTED_PRODUCT_STATE_REMOVED)
                .in(RejectedProduct::getId, ids)
        );
        return true;
    }

    @Override
    public void export(RejectedProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        LambdaEsQueryWrapper<RejectedProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(10000);
        wrapper.orderByAsc(RejectedProduct::getId);
        //默认查看生效数据
        wrapper.eq(RejectedProduct::getState, StandardCommodityConstant.REJECTED_PRODUCT_STATE_TAKE_EFFECT);
        wrapper.in(RejectedProduct::getId, query.getIds());
        //来源
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getReferenceGoodsPlatform()), RejectedProduct::getReferenceGoodsPlatform, query.getReferenceGoodsPlatform());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getThirdPartyProductBrand()), RejectedProduct::getThirdPartyProductBrand, query.getThirdPartyProductBrand());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getThirdPartyProductSource()), RejectedProduct::getThirdPartyProductSource, query.getThirdPartyProductSource());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsType()), RejectedProduct::getProdInfoGoodsType, query.getProdInfoGoodsType());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeCode()), RejectedProduct::getProdInfoGoodsTypeCode, query.getProdInfoGoodsTypeCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeName()), RejectedProduct::getProdInfoGoodsTypeName, query.getProdInfoGoodsTypeName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoBarCode()), RejectedProduct::getProdInfoBarCode, query.getProdInfoBarCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), RejectedProduct::getMdmCatName, query.getMdmCatName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoName()), RejectedProduct::getProdInfoName, query.getProdInfoName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoBrand()), RejectedProduct::getProdInfoBrand, query.getProdInfoBrand());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoModel()), RejectedProduct::getProdInfoModel, query.getProdInfoModel());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoSpecifications()), RejectedProduct::getProdInfoSpecifications, query.getProdInfoSpecifications());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoUnit()), RejectedProduct::getProdInfoUnit, query.getProdInfoUnit());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoPackingSize()), RejectedProduct::getProdInfoPackingSize, query.getProdInfoPackingSize());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoColor()), RejectedProduct::getProdInfoColor, query.getProdInfoColor());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoWeight()), RejectedProduct::getProdInfoWeight, query.getProdInfoWeight());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoMaterial()), RejectedProduct::getProdInfoMaterial, query.getProdInfoMaterial());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoPower()), RejectedProduct::getProdInfoPower, query.getProdInfoPower());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoVoltage()), RejectedProduct::getProdInfoVoltage, query.getProdInfoVoltage());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoCapacity()), RejectedProduct::getProdInfoCapacity, query.getProdInfoCapacity());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoOtherRequirements()), RejectedProduct::getProdInfoOtherRequirements, query.getProdInfoOtherRequirements());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoDescription()), RejectedProduct::getProdInfoDescription, query.getProdInfoDescription());
        //拒绝原因
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRefusalCause()), RejectedProduct::getRefusalCause, query.getRefusalCause());
        //mdm分类编码集合 mdg编码集合
        if (CharSequenceUtil.isNotBlank(query.getMdmCodes())) {
            List<String> mdmCodeList = Arrays.asList(query.getMdmCodes().split(StrUtil.COMMA));
            wrapper.in(RejectedProduct::getMdmCatCode, mdmCodeList);
        }
        if (CharSequenceUtil.isNotBlank(query.getMdgCodes())) {
            List<String> mdgCodeList = Arrays.asList(query.getMdgCodes().split(StrUtil.COMMA));
            wrapper.in(RejectedProduct::getMdgCatCode, mdgCodeList);
        }
        List<RejectedProduct> rejectedProducts = esRejectedProductMapper.selectList(wrapper);
        buildRejectedProductList(rejectedProducts);
        try {
            List<RejectedProductExportVO> exports = new ArrayList<>();
            //初始化文件下载
            for (RejectedProduct rejectedProduct : rejectedProducts) {
                RejectedProductExportVO exportVO = new RejectedProductExportVO();
                BeanUtil.copyProperties(rejectedProduct, exportVO);
                //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
//                String materialDescription = getDescription(rejectedProduct);
                //审核状态
//                exportVO.setProdInfoDescription(materialDescription);
                String link = "";
                // 商品链接
                if (SubmissionTypeEnum.HAVA_GOODS_SUBMISSION.getCode().equals(rejectedProduct.getSubmissionType())) {
                    if (ObjectUtils.isNotEmpty(rejectedProduct.getNeedsRequestThirdProductListVO())) {
                        if (StringUtils.isNotBlank(rejectedProduct.getNeedsRequestThirdProductListVO().getWareId())) {
                            link = "https://item.jd.com/" + rejectedProduct.getNeedsRequestThirdProductListVO().getWareId() + ".html";
                        }
                    }
                } else {
                    link = rejectedProduct.getReferenceGoodsLink();
                }
                exportVO.setReferenceGoodsLink(link);
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(rejectedProduct.getSubmitState()).getDesc());
                exports.add(exportVO);
            }
            OutputStream outputStream = FileUtils.initDownload(req, resp, "限制商品.xlsx");
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("限制商品", "数据"),
                    RejectedProductExportVO.class, exports);
            //写入信息
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

//    public String getDescription(RejectedProduct rejectedProduct) {
//        return rejectedProduct.getProdInfoName() + StrUtil.C_SPACE +
//                rejectedProduct.getProdInfoBrand() + StrUtil.C_SPACE +
//                rejectedProduct.getProdInfoModel() + StrUtil.C_SPACE +
//                rejectedProduct.getProdInfoSpecifications() + StrUtil.C_SPACE +
//                rejectedProduct.getProdInfoUnit() + StrUtil.C_SPACE +
//                rejectedProduct.getProdInfoColor() + StrUtil.C_SPACE +
//                rejectedProduct.getProdInfoPackingSize();
//    }
}
