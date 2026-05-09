package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.ProductImportBatch;
import com.cnpc.shop.standardcommodity.entity.es.MdmProductImportErrorMsg;
import com.cnpc.shop.standardcommodity.mapper.ProductImportBatchMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsMdmProductImportErrorMsgMapper;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.service.ProductImportBatchService;
import lombok.RequiredArgsConstructor;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;

/**
 * 商品导入批次
 *
 * @author yangmingquan
 * @date 2024-12-28 16:47:14
 */
@Service
@RequiredArgsConstructor
public class ProductImportBatchServiceImpl extends ServiceImpl<ProductImportBatchMapper, ProductImportBatch> implements ProductImportBatchService {

    private final EsMdmProductImportErrorMsgMapper esMdmProductImportErrorMsgMapper;

    @Override
    public SAPageInfo<MdmProductImportErrorMsg> getBatchImportErrorPage(MdmProductEsQuery query) {
        SAPageInfo<MdmProductImportErrorMsg> saPage = null;
        if("0".equals(query.getNxtPage())){
            saPage = esMdmProductImportErrorMsgMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())){
                return new SAPageInfo<>();
            }
        }else if("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())){
            SAPageInfo<MdmProductImportErrorMsg> next = esMdmProductImportErrorMsgMapper.searchAfterPage(lambdaEsBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if(CollUtil.isEmpty(next.getList())){
                return next;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()){
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esMdmProductImportErrorMsgMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
            return next;
        }
        return saPage;
    }

    private LambdaEsQueryWrapper<MdmProductImportErrorMsg> lambdaEsBuildWrapper(MdmProductEsQuery query){
        LambdaEsQueryWrapper<MdmProductImportErrorMsg> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())){
            wrapper.orderByAsc(MdmProductImportErrorMsg::getId);
        } else {
            wrapper.orderByDesc(MdmProductImportErrorMsg::getId);
        }
        //导入批次号查询
        wrapper.eq(MdmProductImportErrorMsg::getImportBatchCode, query.getImportBatchCode());
        //编码 分类编码名称模糊查询
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatCode()), MdmProductImportErrorMsg::getMdmCatCode, query.getMdmCatCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), MdmProductImportErrorMsg::getMdmCatName, query.getMdmCatName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCode()), MdmProductImportErrorMsg::getMdmCode, query.getMdmCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getBatchCode()), MdmProductImportErrorMsg::getBatchCode, query.getBatchCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdRemark()), MdmProductImportErrorMsg::getProdRemark, query.getProdRemark());
        //定价时间
        return wrapper;
    }
}
