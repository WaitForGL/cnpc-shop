package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.standardcommodity.dto.ProductSupplierBiddingExcel;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProductSupplierBidding;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcProductSupplierBiddingMapper;
import com.cnpc.shop.standardcommodity.query.ProductSupplierQuery;
import com.cnpc.shop.standardcommodity.service.ProductSupplierBiddingServer;
import com.cnpc.shop.standardcommodity.vo.ImportProductSupplierResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @title: ProductSupplierBiddingServerImpl
 * @Author: wangyangyang
 * @Data: 2024/12/15 11:45
 * @Version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSupplierBiddingServerImpl implements ProductSupplierBiddingServer {

    /**
     * 商品竞价库esMapper
     */
    private final EsCnpcProductSupplierBiddingMapper esCnpcProductSupplierBiddingMapper;

    /**
     * 导入竞价商品库
     * @param result    竞价商品数据
     * @return          导入结果
     */
    @Override
    public ImportProductSupplierResult importProductSupplier(ExcelImportResult<ProductSupplierBiddingExcel> result) {
        ImportProductSupplierResult importProductSupplierResult = new ImportProductSupplierResult();
        List<ProductSupplierBiddingExcel> list = result.getList();
        List<ProductSupplierBiddingExcel> failList = result.getFailList();

        // 直接设置失败列表，避免重复操作
        importProductSupplierResult.setErrorList(failList);

        if (ObjectUtil.isEmpty(list)) {
            importProductSupplierResult.setSuccessSize(0);
            return importProductSupplierResult;
        }

        // 过滤全空数据，这里定义一个方法来判断一行数据是否全空，根据实际的业务对象属性来确定具体的判断逻辑
        List<ProductSupplierBiddingExcel> filteredList = list.stream()
                .filter(this::isNotAllEmpty)
                .collect(Collectors.toList());

        // 使用Stream API批量转换对象，相比传统的循环遍历和逐个复制属性，效率更高且代码更简洁
        List<CnpcProductSupplierBidding> productSuppliers = filteredList.stream()
                .map(this::convertToCnpcProductSupplierBidding)
                .collect(Collectors.toList());

        // 执行批量插入数据库操作，假设esCnpcProductSupplierBiddingMapper的insertBatch方法已经正确实现且高效
        esCnpcProductSupplierBiddingMapper.insertBatch(productSuppliers);

        // 设置成功列表和成功数量，避免重复设置成功列表（因为前面已经设置了失败列表，这里成功列表就是原始的有效数据列表）
        importProductSupplierResult.setSuccessSize(list.size());

        return importProductSupplierResult;
    }


    /**
     * 过滤字段全部为空的数据
     * @param row   行数
     * @return      是否全部为空
     */
    private boolean isNotAllEmpty(ProductSupplierBiddingExcel row) {
        return (row.getBatchName()!= null &&!row.getBatchName().isEmpty())
                || (row.getMdmCatCode()!= null &&!row.getMdmCatCode().isEmpty())
                || (row.getMdmCatName()!= null &&!row.getMdmCatName().isEmpty())
                || (row.getMdmSku()!= null &&!row.getMdmSku().isEmpty())
                || (row.getProdInfoName()!= null &&!row.getProdInfoName().isEmpty())
                || (row.getStandardPrice()!= null)
                || (row.getBiddingPrice()!= null)
                || (row.getSupplier()!= null &&!row.getSupplier().isEmpty())
                || (row.getBiddingState()!= null &&!row.getBiddingState().isEmpty())
                || (row.getApprovalState()!= null &&!row.getApprovalState().isEmpty());
    }


    /**
     * Es竞价商品库分页，支持上一页、下一页功能
     *
     * @param query 查询条件
     * @return IPage<ProductSupplierVO> 分页结果
     */
    @Override
    public SAPageInfo<CnpcProductSupplierBidding> getProductSupplierPage(ProductSupplierQuery query) {
        List<Object> nextSearchAfter = query.getNextSearchAfter();
        //定义方法全局
        SAPageInfo<CnpcProductSupplierBidding> saPageInfo = null;
        if (ObjectUtil.isNotEmpty(nextSearchAfter)){
            nextSearchAfter = convertList(query.getNextSearchAfter());
        }
        //判断是当前页还是下一页
        if("0".equals(query.getNxtPage())){
            saPageInfo = esCnpcProductSupplierBiddingMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPageInfo.getList())){
                return new SAPageInfo<>();
            }
            return saPageInfo;
        }else if("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())){
            // 获取分页
            SAPageInfo<CnpcProductSupplierBidding> next = esCnpcProductSupplierBiddingMapper.searchAfterPage(lambdaEsBuildWrapper(query), nextSearchAfter, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(next.getList())){
                return new SAPageInfo<>();
            }

            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && next.getList().size() < query.getSize()){
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                next = esCnpcProductSupplierBiddingMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
            return next;
        }
        return saPageInfo;
    }

    /**
     * 类型转换
     * @param inputList     被转换集合
     * @return              结果集
     */
    private static List<Object> convertList(List<Object> inputList) {
        List<Object> resultList = new ArrayList<>();
        for (Object obj : inputList) {
            if (obj instanceof String) {
                String str = (String) obj;
                try {
                    // 尝试将字符串解析为long类型，如果成功则添加转换后的long值，否则添加原字符串
                    long longValue = Long.parseLong(str);
                    resultList.add(longValue);
                } catch (NumberFormatException e) {
                    resultList.add(str);
                }
            } else {
                // 如果不是字符串类型，直接添加到结果列表
                resultList.add(obj);
            }
        }
        return resultList;
    }

    /**
     * 构建查询条件
     * @param query 查询条件
     * @return      条件
     */
    private LambdaEsQueryWrapper <CnpcProductSupplierBidding> lambdaEsBuildWrapper(ProductSupplierQuery query) {

        //根据当前登录人查询管理组
        LambdaEsQueryWrapper<CnpcProductSupplierBidding> wrapper = EsWrappers.lambdaQuery(CnpcProductSupplierBidding.class);
        if (ObjectUtil.isEmpty(query.getSize())) {
            wrapper.size(20);
        }
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙

        if ("-1".equals(query.getNxtPage())){
            wrapper.orderByAsc(CnpcProductSupplierBidding::getCreatedTime);
            wrapper.orderByAsc(CnpcProductSupplierBidding::getId);
        } else {
            wrapper.orderByDesc(CnpcProductSupplierBidding::getCreatedTime);
            wrapper.orderByDesc(CnpcProductSupplierBidding::getId);
        }
        wrapper.like(StringUtils.isNotBlank(query.getBatchName()), CnpcProductSupplierBidding::getBatchName, query.getBatchName());
        wrapper.like(StringUtils.isNotBlank(query.getApprovalState()), CnpcProductSupplierBidding::getApprovalState, query.getApprovalState());
        wrapper.like(StringUtils.isNotBlank(query.getBiddingState()), CnpcProductSupplierBidding::getBiddingState, query.getBiddingState());
        wrapper.like(StringUtils.isNotBlank(query.getSupplier()), CnpcProductSupplierBidding::getSupplier, query.getSupplier());
        wrapper.like(StringUtils.isNotBlank(query.getMdmSku()), CnpcProductSupplierBidding::getMdmSku, query.getMdmSku());
        wrapper.like(StringUtils.isNotBlank(query.getMdmCatCode()), CnpcProductSupplierBidding::getMdmCatCode, query.getMdmCatCode());
        wrapper.like(StringUtils.isNotBlank(query.getMdmCatName()), CnpcProductSupplierBidding::getMdmCatName, query.getMdmCatName());
        wrapper.eq(ObjectUtil.isNotEmpty(query.getBiddingPrice()), CnpcProductSupplierBidding::getBiddingPrice, query.getBiddingPrice());
        return wrapper;
    }

    /**
     * 批量复制
     * @param n 源数据
     * @return  实体
     */
    private CnpcProductSupplierBidding convertToCnpcProductSupplierBidding(ProductSupplierBiddingExcel n) {
        CnpcProductSupplierBidding cnpcProductSupplierBidding = new CnpcProductSupplierBidding();
        //设置创建时间
        cnpcProductSupplierBidding.setCreatedTime(LocalDateTime.now());
        //设置更新时间
        cnpcProductSupplierBidding.setUpdatedTime(LocalDateTime.now());
        BeanUtils.copyProperties(n, cnpcProductSupplierBidding);
        return cnpcProductSupplierBidding;
    }
}
