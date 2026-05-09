package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProductPrice;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcProductPriceMapper;
import com.cnpc.shop.standardcommodity.query.ProductPriceEsQuery;
import com.cnpc.shop.standardcommodity.service.CnpcProductPriceService;
import com.cnpc.shop.standardcommodity.vo.CnpcProductPriceExcelVO;
import lombok.RequiredArgsConstructor;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  Es商品价格库
 * @date Created in 2024/12/18 8:44
 * @modified by ***
 */
@Service
@RequiredArgsConstructor
public class CnpcProductPriceServiceImpl implements CnpcProductPriceService {

    private final EsCnpcProductPriceMapper esCnpcProductPriceMapper;

    @Override
    public SAPageInfo<CnpcProductPrice> getCnpcProductPricePage(ProductPriceEsQuery query) {
        SAPageInfo<CnpcProductPrice> saPage = null;
        if("0".equals(query.getNxtPage())){
            saPage = esCnpcProductPriceMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())){
                return new SAPageInfo<>();
            }
        }else if("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())){
            SAPageInfo<CnpcProductPrice> next = esCnpcProductPriceMapper.searchAfterPage(lambdaEsBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if(CollUtil.isEmpty(next.getList())){
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()){
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esCnpcProductPriceMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
            return next;
        }
        return saPage;
    }

    @Override
    public List<CnpcProductPriceExcelVO> exportExcelList(ProductPriceEsQuery query) {
        LambdaEsQueryWrapper<CnpcProductPrice> wrapper = new LambdaEsQueryWrapper<>();
        //编码 分类编码名称模糊查询
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgSku()), CnpcProductPrice::getMdgSku, query.getMdgSku());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmSku()), CnpcProductPrice::getMdmSku, query.getMdmSku());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgCatCode()), CnpcProductPrice::getMdgCatCode, query.getMdgCatCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatCode()), CnpcProductPrice::getMdmCatCode, query.getMdmCatCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgCatName()), CnpcProductPrice::getMdgCatName, query.getMdgCatName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), CnpcProductPrice::getMdmCatName, query.getMdmCatName());
        //id列表
        wrapper.in(ObjectUtil.isNotEmpty(query.getIds()), CnpcProductPrice::getId, query.getIds());
        List<CnpcProductPrice> productPriceList = esCnpcProductPriceMapper.selectList(wrapper);
        if(ObjectUtil.isEmpty(productPriceList)){
            return new ArrayList<>();
        }
        //遍历组装
        List<CnpcProductPriceExcelVO> excelVoList = new ArrayList<>();
        for (CnpcProductPrice productPrice : productPriceList) {
            CnpcProductPriceExcelVO ev = new CnpcProductPriceExcelVO();
            BeanUtil.copyProperties(productPrice, ev);
            //日期处理
            String adjustDateStr = ObjectUtil.isEmpty(productPrice.getPriceAdjustmentDate()) ? "":productPrice.getPriceAdjustmentDate().toString();
            ev.setPriceAdjustmentDateStr(adjustDateStr);
            excelVoList.add(ev);
        }
        return excelVoList;
    }

    private LambdaEsQueryWrapper<CnpcProductPrice> lambdaEsBuildWrapper(ProductPriceEsQuery query){
        LambdaEsQueryWrapper<CnpcProductPrice> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())){
            wrapper.orderByAsc(CnpcProductPrice::getId);
        } else {
            wrapper.orderByDesc(CnpcProductPrice::getId);
        }
        //编码 分类编码名称模糊查询
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgSku()), CnpcProductPrice::getMdgSku, query.getMdgSku());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmSku()), CnpcProductPrice::getMdmSku, query.getMdmSku());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgCatCode()), CnpcProductPrice::getMdgCatCode, query.getMdgCatCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatCode()), CnpcProductPrice::getMdmCatCode, query.getMdmCatCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgCatName()), CnpcProductPrice::getMdgCatName, query.getMdgCatName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), CnpcProductPrice::getMdmCatName, query.getMdmCatName());
        //定价时间
        return wrapper;
    }
}
