package com.cnpc.shop.purchaseorder.service.impl;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.FailExportYmzAftermarketDTO;
import com.cnpc.shop.purchaseorder.dto.SeYmzAftermarketExportDTO;
import com.cnpc.shop.purchaseorder.dto.SeYmzAftermarketQuantityDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.FailExportYmzAfterSetLineItemNoDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.YmzAfterSetLineItemNoExportDTO;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.entity.Supplier;
import com.cnpc.shop.purchaseorder.listener.ExcelBatchReadListener;
import com.cnpc.shop.purchaseorder.mapper.SeReconciliationOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.SeYmzAftermarketMapper;
import com.cnpc.shop.purchaseorder.mapper.SupplierMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.SeYmzAftermarketQuery;
import com.cnpc.shop.purchaseorder.service.SeYmzAftermarketService;
import com.cnpc.shop.purchaseorder.vo.ImportSeYmzAftermarketResultVO;
import com.cnpc.shop.purchaseorder.vo.YmzAftermarketExportVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.ImportYmzAfterSetLineItemNoResultVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.YmzAfterExportVO;
import lombok.RequiredArgsConstructor;
import org.apache.axis.utils.StringUtils;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 云梦泽售后订单表
 *
 * @author yangmingquan
 * @date 2025-08-20 13:42:21
 */
@Service
@RequiredArgsConstructor
public class SeYmzAftermarketServiceImpl extends ServiceImpl<SeYmzAftermarketMapper, SeYmzAftermarket> implements SeYmzAftermarketService {

    /**
     * 采购订单Mapper
     */
    private final EsPurchaseOrderMapper esPurchaseOrderMapper;

    private final RemoteDictService remoteDictService;

    private final SeReconciliationOrderMapper seReconciliationOrderMapper;

    /**
     * 供应商表
     */
    private final SupplierMapper supplierMapper;

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportSeYmzAftermarketResultVO excelImport(ExcelImportResult<SeYmzAftermarketExportDTO> result) {
        //创建返回值vo
        ImportSeYmzAftermarketResultVO importSeYmzAftermarketResultVO = new ImportSeYmzAftermarketResultVO();
        //获得成功数
        List<SeYmzAftermarketExportDTO> list = result.getList();
        //创建失败数据集合
        List<SeYmzAftermarketExportDTO> failList = new ArrayList<>();
        //添加失败集合
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            importSeYmzAftermarketResultVO.setFailSize(failList.size());
            //设置失败数据
            importSeYmzAftermarketResultVO.setErrorList(failList);
            //设置成功条数
            importSeYmzAftermarketResultVO.setSuccessSize(0);
            //设置成功数据
            importSeYmzAftermarketResultVO.setSuccessList(null);
            //返回
            return importSeYmzAftermarketResultVO;
        }
        //开始处理数据
        buildSuccessList(list);
        //重新整理数据
        List<SeYmzAftermarketExportDTO> finalSuccessList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<SeYmzAftermarketExportDTO> finalFailList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList.addAll(failList);
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(SeYmzAftermarketExportDTO::getRowNum)).collect(Collectors.toList());
        //设置成功数据
        importSeYmzAftermarketResultVO.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        importSeYmzAftermarketResultVO.setSuccessList(finalSuccessList);
        //设置失败数据
        importSeYmzAftermarketResultVO.setErrorList(finalFailList);
        //设置失败数量
        importSeYmzAftermarketResultVO.setFailSize(finalFailList.size());
        return importSeYmzAftermarketResultVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDelete(List<Long> ids) {
        List<SeYmzAftermarket> ymzAftermarkets = this.list(Wrappers.<SeYmzAftermarket>lambdaQuery()
                .in(SeYmzAftermarket::getId, ids)
        );
        if (CollectionUtils.isEmpty(ymzAftermarkets)) {
            return Boolean.FALSE;
        }
        long count = ymzAftermarkets.stream().filter(o -> "1".equals(o.getStatus())).count();
        if (count > 0) {
            throw new ValidateCodeException("存在售后状态为已售后的数据，不能删除！");
        }
        //批量删除
        baseMapper.delete(Wrappers.<SeYmzAftermarket>lambdaQuery()
                //指标id
                .in(SeYmzAftermarket::getId, ids)
        );
        return Boolean.TRUE;
    }

    @Override
    public List<SeYmzAftermarketQuantityDTO> getSaleQuantityOnSupplierCode(String supplierCode) {
        return baseMapper.getSaleQuantityOnSupplierCode(supplierCode);
    }

    @Override
    public List<SeYmzAftermarketQuantityDTO> getSaleQuantityOnPurchaseOrderNos(List<String> purchaseOrderNos) {
        return baseMapper.getSaleQuantityOnPurchaseOrderNos(purchaseOrderNos);
    }

    @Override
    public List<YmzAftermarketExportVO> failExportYmzAftermarket(FailExportYmzAftermarketDTO dto) {
        //初始化列表
        List<YmzAftermarketExportVO> voList = new ArrayList<>();
        //鉴空
        if (ObjectUtil.isEmpty(dto.getErrorList())) {
            return voList;
        }
        //遍历属性复制
        int num = 1;
        for (SeYmzAftermarketExportDTO e : dto.getErrorList()) {
            //初始化导入vo
            YmzAftermarketExportVO importVo = new YmzAftermarketExportVO();
            //属性复制
            BeanUtil.copyProperties(e, importVo);
            //添加到列表
            importVo.setRowNumber(num);
            BigDecimal quantity = ObjectUtils.isEmpty(importVo.getReturnQuantity()) ? BigDecimal.ZERO : importVo.getReturnQuantity();
            importVo.setReturnQuantity(quantity.setScale(0, RoundingMode.HALF_UP));
            voList.add(importVo);
            num++;
        }
        //返回列表
        return voList;
    }

    @Override
    public Boolean editById(SeYmzAftermarket query) {
        if (StringUtils.isEmpty(query.getLineItemNo())) {
            throw new ValidateCodeException("行项目不能为空！");
        }
        ShopUser user = SecurityUtils.getUser();
        SeYmzAftermarket seYmzAftermarket = this.getById(query.getId());
        if (ObjectUtils.isEmpty(seYmzAftermarket) || "1".equals(seYmzAftermarket.getStatus())) {
            throw new ValidateCodeException("售后状态为已售后的不能修改！");
        }
        SeYmzAftermarket updateDate = new SeYmzAftermarket();
        updateDate.setId(seYmzAftermarket.getId());
        updateDate.setLineItemNo(query.getLineItemNo());
        updateDate.setModifiedLineItemNo(1);
        updateDate.setModifiedUserName(user.getUsername());
        updateDate.setModifiedFullName(user.getFullname());
        updateDate.setModifiedTime(LocalDateTime.now());
        return this.updateById(updateDate);
    }

    @Override
    public List<YmzAfterExportVO> exportYmzAftermarket(SeYmzAftermarketQuery query) {
        //初始化列表
        List<YmzAfterExportVO> voList = new ArrayList<>();
        LambdaQueryWrapper<SeYmzAftermarket> wrapper = Wrappers.lambdaQuery(SeYmzAftermarket.class)
                .in(com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(query.getIds()), SeYmzAftermarket::getId, query.getIds())
                .like(ObjectUtil.isNotEmpty(query.getOrderNo()), SeYmzAftermarket::getOrderNo, query.getOrderNo())
                .like(ObjectUtil.isNotEmpty(query.getSupplierName()), SeYmzAftermarket::getSupplierName, query.getSupplierName())
                .like(ObjectUtil.isNotEmpty(query.getSupplierCode()), SeYmzAftermarket::getSupplierCode, query.getSupplierCode())
                .like(ObjectUtil.isNotEmpty(query.getProductCode()), SeYmzAftermarket::getProductCode, query.getProductCode())
                .like(ObjectUtil.isNotEmpty(query.getProductName()), SeYmzAftermarket::getProductName, query.getProductName())
                .like(ObjectUtil.isNotEmpty(query.getLineItemNo()), SeYmzAftermarket::getLineItemNo, query.getLineItemNo())
                .eq(ObjectUtil.isNotEmpty(query.getLineItemNo()), SeYmzAftermarket::getLineItemNo, query.getLineItemNo())
                // 增加开始时间条件：发起时间 >= 开始时间
                .ge(ObjectUtil.isNotEmpty(query.getStartTime()), SeYmzAftermarket::getInitiationTime, query.getStartTime())
                // 增加结束时间条件：发起时间 <= 结束时间
                .le(ObjectUtil.isNotEmpty(query.getEndTime()), SeYmzAftermarket::getInitiationTime, query.getEndTime())
                .orderByDesc(SeYmzAftermarket::getCreatedTime);
        if (org.springframework.util.StringUtils.hasText(query.getExistLineItemNo())) {
            if ("1".equals(query.getExistLineItemNo())) {
                // 有行项目
                wrapper.isNotNull(SeYmzAftermarket::getLineItemNo)
                        .ne(SeYmzAftermarket::getLineItemNo, "");
            } else if ("0".equals(query.getExistLineItemNo())) {
                // 无行项目
                wrapper.and(o->o.isNull(SeYmzAftermarket::getLineItemNo)
                        .or().eq(SeYmzAftermarket::getLineItemNo, ""));
            }
        }
        List<SeYmzAftermarket> ymzAftermarkets = this.list(wrapper);
        if (CollectionUtils.isEmpty(ymzAftermarkets)) {
            return voList;
        }
        //遍历属性复制
        int num = 1;
        for (SeYmzAftermarket e : ymzAftermarkets) {
            //初始化导入vo
            YmzAfterExportVO importVo = new YmzAfterExportVO();
            //属性复制
            BeanUtil.copyProperties(e, importVo, "initiationTime");
            importVo.setInitiationTime(e.getInitiationTime().format(dateTimeFormatter));
            //添加到列表
            importVo.setRowNumber(num);
            BigDecimal quantity = ObjectUtils.isEmpty(importVo.getReturnQuantity()) ? BigDecimal.ZERO : importVo.getReturnQuantity();
            importVo.setReturnQuantity(quantity.setScale(0, RoundingMode.HALF_UP));
            voList.add(importVo);
            num++;
        }
        //返回列表
        return voList;
    }

    @Override
    public IPage<SeYmzAftermarket> getSeYmzAftermarketPage(Page<SeYmzAftermarket> page, SeYmzAftermarketQuery query) {
        LambdaQueryWrapper<SeYmzAftermarket> wrapper = Wrappers.lambdaQuery(SeYmzAftermarket.class)
                .in(com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(query.getIds()), SeYmzAftermarket::getId, query.getIds())
                .like(ObjectUtil.isNotEmpty(query.getOrderNo()), SeYmzAftermarket::getOrderNo, query.getOrderNo())
                .like(ObjectUtil.isNotEmpty(query.getSupplierName()), SeYmzAftermarket::getSupplierName, query.getSupplierName())
                .like(ObjectUtil.isNotEmpty(query.getSupplierCode()), SeYmzAftermarket::getSupplierCode, query.getSupplierCode())
                .like(ObjectUtil.isNotEmpty(query.getMaterialCode()), SeYmzAftermarket::getMaterialCode, query.getMaterialCode())
                .like(ObjectUtil.isNotEmpty(query.getProductCode()), SeYmzAftermarket::getProductCode, query.getProductCode())
                .like(ObjectUtil.isNotEmpty(query.getProductName()), SeYmzAftermarket::getProductName, query.getProductName())
                .like(ObjectUtil.isNotEmpty(query.getLineItemNo()), SeYmzAftermarket::getLineItemNo, query.getLineItemNo())
                .eq(ObjectUtil.isNotEmpty(query.getLineItemNo()), SeYmzAftermarket::getLineItemNo, query.getLineItemNo())
                .eq(ObjectUtil.isNotEmpty(query.getStatus()), SeYmzAftermarket::getStatus, query.getStatus())
                // 增加开始时间条件：发起时间 >= 开始时间
                .ge(ObjectUtil.isNotEmpty(query.getStartTime()), SeYmzAftermarket::getInitiationTime, query.getStartTime())
                // 增加结束时间条件：发起时间 <= 结束时间
                .le(ObjectUtil.isNotEmpty(query.getEndTime()), SeYmzAftermarket::getInitiationTime, query.getEndTime())
                // 导入时间
                .ge(ObjectUtil.isNotEmpty(query.getStartImportTime()), SeYmzAftermarket::getImportTime, query.getStartImportTime())
                .le(ObjectUtil.isNotEmpty(query.getEndImportTime()), SeYmzAftermarket::getImportTime, query.getEndImportTime())

                .orderByDesc(SeYmzAftermarket::getCreatedTime);
        if (org.springframework.util.StringUtils.hasText(query.getExistLineItemNo())) {
            if ("1".equals(query.getExistLineItemNo())) {
                // 有行项目
                wrapper.isNotNull(SeYmzAftermarket::getLineItemNo)
                        .ne(SeYmzAftermarket::getLineItemNo, "");
            } else if ("0".equals(query.getExistLineItemNo())) {
                // 无行项目
                wrapper.and(o->o.isNull(SeYmzAftermarket::getLineItemNo)
                        .or().eq(SeYmzAftermarket::getLineItemNo, ""));
            }
        }
        return this.page(page, wrapper);
    }

    @Override
    public ImportYmzAfterSetLineItemNoResultVO importSetLineItemNo(ExcelImportResult<YmzAfterSetLineItemNoExportDTO> result) {
        //创建返回值vo
        ImportYmzAfterSetLineItemNoResultVO importSeYmzAftermarketResultVO = new ImportYmzAfterSetLineItemNoResultVO();
        //获得成功数
        List<YmzAfterSetLineItemNoExportDTO> list = result.getList();
        //创建失败数据集合
        List<YmzAfterSetLineItemNoExportDTO> failList = new ArrayList<>();
        //添加失败集合
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            importSeYmzAftermarketResultVO.setFailSize(failList.size());
            //设置失败数据
            importSeYmzAftermarketResultVO.setErrorList(failList);
            //设置成功条数
            importSeYmzAftermarketResultVO.setSuccessSize(0);
            //设置成功数据
            importSeYmzAftermarketResultVO.setSuccessList(null);
            //返回
            return importSeYmzAftermarketResultVO;
        }
        //开始处理数据
        buildSetLineItemNoSuccessList(list);
        //重新整理数据
        List<YmzAfterSetLineItemNoExportDTO> finalSuccessList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<YmzAfterSetLineItemNoExportDTO> finalFailList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        finalFailList.addAll(failList);
        finalFailList = finalFailList.stream().sorted(Comparator.comparingInt(YmzAfterSetLineItemNoExportDTO::getRowNum)).collect(Collectors.toList());
        //设置成功数据
        importSeYmzAftermarketResultVO.setSuccessSize(finalSuccessList.size());
        //设置成功数量
        importSeYmzAftermarketResultVO.setSuccessList(finalSuccessList);
        //设置失败数据
        importSeYmzAftermarketResultVO.setErrorList(finalFailList);
        //设置失败数量
        importSeYmzAftermarketResultVO.setFailSize(finalFailList.size());
        return importSeYmzAftermarketResultVO;
    }

    @Override
    public List<YmzAfterExportVO> failExportSetLineItemNo(FailExportYmzAfterSetLineItemNoDTO dto) {
        //初始化列表
        List<YmzAfterExportVO> voList = new ArrayList<>();
        //鉴空
        if (ObjectUtil.isEmpty(dto.getErrorList())) {
            return voList;
        }
        //遍历属性复制
        int num = 1;
        for (YmzAfterSetLineItemNoExportDTO e : dto.getErrorList()) {
            //初始化导入vo
            YmzAfterExportVO importVo = new YmzAfterExportVO();
            //属性复制
            BeanUtil.copyProperties(e, importVo);
            //添加到列表
            importVo.setRowNumber(num);
            BigDecimal quantity = ObjectUtils.isEmpty(importVo.getReturnQuantity()) ? BigDecimal.ZERO : importVo.getReturnQuantity();
            importVo.setReturnQuantity(quantity.setScale(0, RoundingMode.HALF_UP));
            voList.add(importVo);
            num++;
        }
        //返回列表
        return voList;
    }

    @Override
    public IPage<SeYmzAftermarket> queryYmzAfterPageByBatchCode(Page<SeYmzAftermarket> page, String batchCode, LocalDateTime startImportTime, LocalDateTime endImportTime) {
        if (StringUtils.isEmpty(batchCode)) {
            throw new ValidateCodeException("批次号不能为空！");
        }
        List<SeReconciliationOrder> orders = seReconciliationOrderMapper.selectList(Wrappers.<SeReconciliationOrder>lambdaQuery()
                .eq(SeReconciliationOrder::getReconciliationBatchCode, batchCode)
                .isNotNull(SeReconciliationOrder::getDisputeQuantity)
                .ne(SeReconciliationOrder::getDisputeQuantity, "0")
        );
        List<String> orderNoAndLineNos = new ArrayList<>();
        Map<String, BigDecimal> orderPriceMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(orders)) {
            orders.forEach(o->{
                String orderNo = StringUtils.isEmpty(o.getPurchaseOrderNo()) ? "" : o.getPurchaseOrderNo();
                String lineItemNo = StringUtils.isEmpty(o.getLineItemNo()) ? "" : o.getLineItemNo();
                orderNoAndLineNos.add(orderNo + "-" + lineItemNo);
                orderPriceMap.put(orderNo + "-" + lineItemNo, o.getTaxIncludedUnitPrice());
            });
        }
        Map<String, String> dictMap = getDictSupplierMap(OverdueStatisticConstant.SETTLEMENT_TAX_RATE_DICT);
        Integer rate = null;
        if (!dictMap.isEmpty()) {
            for (String key : dictMap.keySet()) {
                rate = Integer.valueOf(key);
            }
        }
        // 订单号+行项目进行匹配，匹配上的数据展示
        if (!CollectionUtils.isEmpty(orderNoAndLineNos)) {
            String startTime = ObjectUtils.isEmpty(startImportTime) ? null : startImportTime.format(dateTimeFormatter);
            String endTime = ObjectUtils.isEmpty(endImportTime) ? null : endImportTime.format(dateTimeFormatter);
            Page<SeYmzAftermarket> seYmzAftermarketPage = baseMapper.queryYmzAfterPageOnOrderNoLineNo(page, orderNoAndLineNos, startTime, endTime);
            List<SeYmzAftermarket> records = seYmzAftermarketPage.getRecords();
            if (CollectionUtils.isEmpty(records)) {
                return seYmzAftermarketPage;
            } else {
                for (SeYmzAftermarket record : records) {
                    record.setReturnQuantity(record.getReturnQuantity().setScale(0, RoundingMode.HALF_UP));
                    if (orderPriceMap.containsKey(record.getOrderNo() + "-" + record.getLineItemNo())) {
                        BigDecimal bigDecimal = orderPriceMap.get(record.getOrderNo() + "-" + record.getLineItemNo());
                        record.setLineItemTotalPrice(bigDecimal.multiply(record.getReturnQuantity()).setScale(2, RoundingMode.HALF_UP));

                        BigDecimal multiplied = record.getLineItemTotalPrice().multiply(new BigDecimal(rate));
                        BigDecimal amountReceivable = multiplied.divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
                        record.setTransactionFee(amountReceivable);
                    }
                }
            }
            return seYmzAftermarketPage;
        } else {
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }
    }

    @Override
    public List<SeYmzAftermarket> queryYmzAfterListOnOrderNoLineNo(List<String> orderNoAndLineNos, String startImportTime, String endImportTime) {
        return baseMapper.queryYmzAfterListOnOrderNoLineNo(orderNoAndLineNos, startImportTime, endImportTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportSeYmzAftermarketResultVO importYmzAftermarket(MultipartFile file) throws IOException {
        //创建返回值vo
        ImportSeYmzAftermarketResultVO importSeYmzAftermarketResultVO = new ImportSeYmzAftermarketResultVO();
        List<SeYmzAftermarketExportDTO> datas = new ArrayList<>();
        // 使用EasyExcel进行读取，注册分页读取监听器
        EasyExcelFactory.read(file.getInputStream(), SeYmzAftermarketExportDTO.class, new ExcelBatchReadListener<SeYmzAftermarketExportDTO>(datas::addAll)).sheet().doRead();
        // 数据处理
        handlerImportBatchDate(datas);
        //重新整理数据
        List<SeYmzAftermarketExportDTO> finalSuccessList = datas.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        List<SeYmzAftermarketExportDTO> finalFailList = datas.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList());
        int count = 1;
        for (SeYmzAftermarketExportDTO dto : finalFailList) {
            dto.setRowNum(count++);
        }
        //设置成功数量
        importSeYmzAftermarketResultVO.setSuccessSize(finalSuccessList.size());
        //设置成功数据
        importSeYmzAftermarketResultVO.setSuccessList(finalSuccessList);
        //设置失败数据
        importSeYmzAftermarketResultVO.setErrorList(finalFailList);
        //设置失败数量
        importSeYmzAftermarketResultVO.setFailSize(finalFailList.size());
        return importSeYmzAftermarketResultVO;
    }

    private void handlerImportBatchDate(List<SeYmzAftermarketExportDTO> list) {
        //拿到订单号
        List<String> orderNoList = list.stream().map(SeYmzAftermarketExportDTO::getOrderNo).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
//        //拿到供应商名称
//        List<String> supplierList = list.stream().map(SeYmzAftermarketExportDTO::getSupplierName).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
        //拿到物料编码
        List<String> materialCodeList = list.stream().map(SeYmzAftermarketExportDTO::getMaterialCode).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
        List<EsPurchaseOrder> esPurchaseOrders = queryEsDate(orderNoList, materialCodeList);
        //查询供应商表
        List<Supplier> suppliers = supplierMapper.selectList(Wrappers.lambdaQuery());
        Map<String, Supplier> stringSupplierMap = null;
        if(ObjectUtil.isNotEmpty(suppliers)){
            stringSupplierMap = convertToMap(suppliers);
        }
        Map<String, EsPurchaseOrder> purchaseOrderMap = null;
        if(ObjectUtil.isNotEmpty(esPurchaseOrders)){
            purchaseOrderMap = esPurchaseOrders.stream()
                    .filter(Objects::nonNull) // 过滤null元素，避免NPE
                    .collect(Collectors.toMap(
                            // 生成key：purchaseOrderNo + "-" + supplierName + "-" + materialCode
//                            order -> order.getPurchaseOrderNo() + "-" + order.getSupplierName() + "-" + order.getMaterialCode(),
                            order -> order.getPurchaseOrderNo() + "-" + order.getMaterialCode(),
                            // value为对象本身
                            order -> order,
                            // 合并函数：当key重复时，保留第一个值（旧值）
                            (oldValue, newValue) -> oldValue
                    ));
        }
        //开始处理数据
        List<SeYmzAftermarket> seYmzAftermarkets = new ArrayList<>();
        Set<String> uniqueSignSet = new HashSet<>();

        //循环处理数据
        for (SeYmzAftermarketExportDTO e : list) {
            if (null == e.getMaterialCode()) {
                e.setMaterialCode("");
            }
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            // 字段不能为空校验
            if (StringUtils.isEmpty(e.getOrderNo())) {
                sbMsg.append("订单号不能为空；\n");
            }
//            if (StringUtils.isEmpty(e.getMaterialCode())) {
//                sbMsg.append("物料编码不能为空；\n");
//            }
            if (ObjectUtils.isEmpty(e.getReturnQuantity())) {
                sbMsg.append("退回数量不能为空；\n");
            }
            if (ObjectUtils.isEmpty(e.getInitiationTime())) {
                sbMsg.append("发起时间不能为空；\n");
            }
            if (CharSequenceUtil.isNotBlank(sbMsg.toString())) {
                e.setErrorMsg(sbMsg.toString());
                continue;
            }
            String uniqueSign = e.getOrderNo() + "-" + e.getMaterialCode() + "-" + e.getInitiationTime();
            e.setUniqueSign(uniqueSign);
            if (uniqueSignSet.contains(uniqueSign)) {
                e.setErrorMsg("当前行数据的订单号+物料编码+发起时间在本次导入的数据中存在重复的情况！\n");
                continue;
            }
            uniqueSignSet.add(uniqueSign);
            SeYmzAftermarket seYmzAftermarket = new SeYmzAftermarket();
            BeanUtil.copyProperties(e,seYmzAftermarket);
            seYmzAftermarkets.add(seYmzAftermarket);
        }
        // 查询库中已存在的数据
        Map<String, SeYmzAftermarket> uniqueSignMap = null;
        if (!CollectionUtils.isEmpty(uniqueSignSet)) {
            // 存在唯一标识的数据，重复的数据
            List<SeYmzAftermarket> ymzAftermarkets = this.list(Wrappers.<SeYmzAftermarket>lambdaQuery()
                    .in(SeYmzAftermarket::getUniqueSign, uniqueSignSet)
                    .select(SeYmzAftermarket::getId, SeYmzAftermarket::getUniqueSign, SeYmzAftermarket::getStatus)
            );
            if (!CollectionUtils.isEmpty(ymzAftermarkets)) {
                uniqueSignMap = ymzAftermarkets.stream().collect(Collectors.toMap(SeYmzAftermarket::getUniqueSign, o->o));
            }
        }
        // 设置已存在数据的错误信息
//        for (SeYmzAftermarketExportDTO dto : list) {
//            if (!ObjectUtils.isEmpty(uniqueSignMap) && uniqueSignMap.containsKey(dto.getUniqueSign())) {
//                String errorMsg = StringUtils.isEmpty(dto.getErrorMsg()) ? "" : dto.getErrorMsg();
//                dto.setErrorMsg(errorMsg + "当前行数据在系统中已存在！\n");
//            }
//        }

        // 校验结束，处理数据
        for (SeYmzAftermarket seYmzAftermarket : seYmzAftermarkets) {
            //数据处理,同步行项目号和esId
            buildSeYmzAftermarket(purchaseOrderMap,seYmzAftermarket,stringSupplierMap, uniqueSignMap);
        }
        // 对已存在的数据不处理，不存在则新增
        if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
            seYmzAftermarkets = seYmzAftermarkets.stream().filter(o -> ObjectUtils.isEmpty(o.getId())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
                this.saveBatch(seYmzAftermarkets);
            }
        }
//        // 对已存在的数据进行更新，不存在则新增
//        Set<String> afterSalesUniqueSigns = seYmzAftermarkets.stream().filter(o -> "1".equals(o.getStatus())).map(SeYmzAftermarket::getUniqueSign).collect(Collectors.toSet());
//        if (!CollectionUtils.isEmpty(afterSalesUniqueSigns)) {
//            list.forEach(dto -> {
//                if (afterSalesUniqueSigns.contains(dto.getUniqueSign())) {
//                    String errorMsg = StringUtils.isEmpty(dto.getErrorMsg()) ? "" : dto.getErrorMsg();
//                    dto.setErrorMsg(errorMsg + "当前行数据在系统中已存在且状态为已售后！\n");
//                }
//            });
//            seYmzAftermarkets = seYmzAftermarkets.stream().filter(o -> !"1".equals(o.getStatus())).collect(Collectors.toList());
//        }
//        if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
//            this.saveOrUpdateBatch(seYmzAftermarkets);
//        }
    }

    /**
     * 字典map
     *
     * @return map
     */
    private Map<String, String> getDictSupplierMap(String dictCode) {
        List<SysDictItem> supplierDictItem = remoteDictService.getDictByTypeFromIn(dictCode, SecurityConstants.FROM_IN).getData();
        if (CollUtil.isEmpty(supplierDictItem)) {
            return new HashMap<>(4);
        }
        //转字典map
        return supplierDictItem.stream().filter(d -> CharSequenceUtil.isNotBlank(d.getValue())).collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
    }

    /**
     * 处理导入设置行项目逻辑
     * @param list
     */
    private void buildSetLineItemNoSuccessList(List<YmzAfterSetLineItemNoExportDTO> list) {
        ShopUser user = SecurityUtils.getUser();
        List<String> unzqueSignList = list.stream().map(YmzAfterSetLineItemNoExportDTO::getUniqueSign).distinct().collect(Collectors.toList());

        List<SeYmzAftermarket> ymzAftermarkets = this.list(Wrappers.<SeYmzAftermarket>lambdaQuery()
                .in(SeYmzAftermarket::getUniqueSign, unzqueSignList)
        );

        Map<String, SeYmzAftermarket> ymzAftermarketMap = ymzAftermarkets.stream().collect(Collectors.toMap(SeYmzAftermarket::getUniqueSign, o->o));


        //开始处理数据
        List<SeYmzAftermarket> seYmzAftermarkets = new ArrayList<>();

        //循环处理数据
        for (YmzAfterSetLineItemNoExportDTO e : list) {
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            if (StringUtils.isEmpty(e.getUniqueSign()) || !ymzAftermarketMap.containsKey(e.getUniqueSign())) {
                sbMsg.append("唯一签名值为空，请使用导出的excel文件进行修改！；\n");
                e.setErrorMsg(sbMsg.toString());
                continue;
            }
            SeYmzAftermarket aftermarket = ymzAftermarketMap.get(e.getUniqueSign());
            if ("1".equals(aftermarket.getStatus())) {
                sbMsg.append("售后订单状态为已售后，不能进行修改！；\n");
                e.setErrorMsg("当前行数据的订单号+物料编码+发起时间在本次导入的数据中存在重复的情况！\n");
                continue;
            }
            SeYmzAftermarket seYmzAftermarket = new SeYmzAftermarket();
            seYmzAftermarket.setId(aftermarket.getId());
            seYmzAftermarket.setLineItemNo(e.getLineItemNo());
            seYmzAftermarket.setModifiedLineItemNo(1);
            seYmzAftermarket.setModifiedUserName(user.getUsername());
            seYmzAftermarket.setModifiedFullName(user.getFullname());
            seYmzAftermarket.setModifiedTime(LocalDateTime.now());
            seYmzAftermarkets.add(seYmzAftermarket);
        }
        if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
            this.saveOrUpdateBatch(seYmzAftermarkets);
        }
    }

    private void buildSuccessList(List<SeYmzAftermarketExportDTO> list) {
        //拿到订单号
        List<String> orderNoList = list.stream().map(SeYmzAftermarketExportDTO::getOrderNo).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
//        //拿到供应商名称
//        List<String> supplierList = list.stream().map(SeYmzAftermarketExportDTO::getSupplierName).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
        //拿到物料编码
        List<String> materialCodeList = list.stream().map(SeYmzAftermarketExportDTO::getMaterialCode).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
        List<EsPurchaseOrder> esPurchaseOrders = queryEsDate(orderNoList, materialCodeList);
        //查询供应商表
        List<Supplier> suppliers = supplierMapper.selectList(Wrappers.lambdaQuery());
        Map<String, Supplier> stringSupplierMap = null;
        if(ObjectUtil.isNotEmpty(suppliers)){
            stringSupplierMap = convertToMap(suppliers);
        }
        Map<String, EsPurchaseOrder> purchaseOrderMap = null;
        if(ObjectUtil.isNotEmpty(esPurchaseOrders)){
            purchaseOrderMap = esPurchaseOrders.stream()
                    .filter(Objects::nonNull) // 过滤null元素，避免NPE
                    .collect(Collectors.toMap(
                            // 生成key：purchaseOrderNo + "-" + supplierName + "-" + materialCode
//                            order -> order.getPurchaseOrderNo() + "-" + order.getSupplierName() + "-" + order.getMaterialCode(),
                            order -> order.getPurchaseOrderNo() + "-" + order.getMaterialCode(),
                            // value为对象本身
                            order -> order,
                            // 合并函数：当key重复时，保留第一个值（旧值）
                            (oldValue, newValue) -> oldValue
                    ));
        }
        //开始处理数据
        List<SeYmzAftermarket> seYmzAftermarkets = new ArrayList<>();
        Set<String> uniqueSignSet = new HashSet<>();

        //循环处理数据
        for (SeYmzAftermarketExportDTO e : list) {
            if (null == e.getMaterialCode()) {
                e.setMaterialCode("");
            }
            //错误信息校验
            StringBuilder sbMsg = new StringBuilder();
            // 字段不能为空校验
            if (StringUtils.isEmpty(e.getOrderNo())) {
                sbMsg.append("订单号不能为空；\n");
            }
//            if (StringUtils.isEmpty(e.getMaterialCode())) {
//                sbMsg.append("物料编码不能为空；\n");
//            }
            if (ObjectUtils.isEmpty(e.getReturnQuantity())) {
                sbMsg.append("退回数量不能为空；\n");
            }
            if (ObjectUtils.isEmpty(e.getInitiationTime())) {
                sbMsg.append("发起时间不能为空；\n");
            }
            if (CharSequenceUtil.isNotBlank(sbMsg.toString())) {
                e.setErrorMsg(sbMsg.toString());
                continue;
            }
            String uniqueSign = e.getOrderNo() + "-" + e.getMaterialCode() + "-" + e.getInitiationTime();
            e.setUniqueSign(uniqueSign);
            if (uniqueSignSet.contains(uniqueSign)) {
                e.setErrorMsg("当前行数据的订单号+物料编码+发起时间在本次导入的数据中存在重复的情况！\n");
                continue;
            }
            uniqueSignSet.add(uniqueSign);
            SeYmzAftermarket seYmzAftermarket = new SeYmzAftermarket();
            BeanUtil.copyProperties(e,seYmzAftermarket);
            seYmzAftermarkets.add(seYmzAftermarket);
        }
        // 查询库中已存在的数据
        Map<String, SeYmzAftermarket> uniqueSignMap = null;
        if (!CollectionUtils.isEmpty(uniqueSignSet)) {
            // 存在唯一标识的数据，重复的数据
            List<SeYmzAftermarket> ymzAftermarkets = this.list(Wrappers.<SeYmzAftermarket>lambdaQuery()
                    .in(SeYmzAftermarket::getUniqueSign, uniqueSignSet)
                    .select(SeYmzAftermarket::getId, SeYmzAftermarket::getUniqueSign, SeYmzAftermarket::getStatus)
            );
            if (!CollectionUtils.isEmpty(ymzAftermarkets)) {
                uniqueSignMap = ymzAftermarkets.stream().collect(Collectors.toMap(SeYmzAftermarket::getUniqueSign, o->o));
            }
        }
        // 设置已存在数据的错误信息
//        for (SeYmzAftermarketExportDTO dto : list) {
//            if (!ObjectUtils.isEmpty(uniqueSignMap) && uniqueSignMap.containsKey(dto.getUniqueSign())) {
//                String errorMsg = StringUtils.isEmpty(dto.getErrorMsg()) ? "" : dto.getErrorMsg();
//                dto.setErrorMsg(errorMsg + "当前行数据在系统中已存在！\n");
//            }
//        }

        // 校验结束，处理数据
        for (SeYmzAftermarket seYmzAftermarket : seYmzAftermarkets) {
            //数据处理,同步行项目号和esId
            buildSeYmzAftermarket(purchaseOrderMap,seYmzAftermarket,stringSupplierMap, uniqueSignMap);
        }
        // 对已存在的数据不处理，不存在则新增
        if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
            seYmzAftermarkets = seYmzAftermarkets.stream().filter(o -> ObjectUtils.isEmpty(o.getId())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
                this.saveBatch(seYmzAftermarkets);
            }
        }
//        // 对已存在的数据进行更新，不存在则新增
//        Set<String> afterSalesUniqueSigns = seYmzAftermarkets.stream().filter(o -> "1".equals(o.getStatus())).map(SeYmzAftermarket::getUniqueSign).collect(Collectors.toSet());
//        if (!CollectionUtils.isEmpty(afterSalesUniqueSigns)) {
//            list.forEach(dto -> {
//                if (afterSalesUniqueSigns.contains(dto.getUniqueSign())) {
//                    String errorMsg = StringUtils.isEmpty(dto.getErrorMsg()) ? "" : dto.getErrorMsg();
//                    dto.setErrorMsg(errorMsg + "当前行数据在系统中已存在且状态为已售后！\n");
//                }
//            });
//            seYmzAftermarkets = seYmzAftermarkets.stream().filter(o -> !"1".equals(o.getStatus())).collect(Collectors.toList());
//        }
//        if (!CollectionUtils.isEmpty(seYmzAftermarkets)) {
//            this.saveOrUpdateBatch(seYmzAftermarkets);
//        }
    }


    private List<EsPurchaseOrder> queryEsDate(List<String> orderNoList, List<String> materialCodeList) {
        // 分页参数：每页1000条（避免单次过大），从第1页开始
        List<EsPurchaseOrder> allResults = new ArrayList<>();
        int batchSize = 5000;
        for (int i = 0; i < orderNoList.size(); i += batchSize) {
            List<String> subOrderNoList = orderNoList.subList(i, Math.min(i + batchSize, orderNoList.size()));
            LambdaEsQueryWrapper<EsPurchaseOrder> lambdaEsQueryWrapper = EsWrappers.lambdaQuery(EsPurchaseOrder.class);
            lambdaEsQueryWrapper.size(5000);
            lambdaEsQueryWrapper.in(EsPurchaseOrder::getPurchaseOrderNo, subOrderNoList);
            // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
            lambdaEsQueryWrapper.orderByDesc(EsPurchaseOrder::getId);
            List<Object> nextSearchAfter = null;
            while (true) {
                SAPageInfo<EsPurchaseOrder> saPageInfo = esPurchaseOrderMapper.searchAfterPage(lambdaEsQueryWrapper, nextSearchAfter, 5000);
                if (ObjectUtils.isEmpty(saPageInfo) || CollectionUtils.isEmpty(saPageInfo.getList())) {
                    // 没有更多数据，退出循环
                    break;
                }
                // 累加结果
                allResults.addAll(saPageInfo.getList());
                // 进入下一页
                nextSearchAfter = saPageInfo.getNextSearchAfter();
            }
        }
        return allResults;
    }

    /**
     * 将List<Supplier>转换为Map<String, Supplier>，key为supplierName
     * @param suppliers 源列表
     * @return 转换后的Map
     */
    public Map<String, Supplier> convertToMap(List<Supplier> suppliers) {
        // 处理源列表为null的情况
        if (suppliers == null) {
            return Collections.emptyMap();
        }

        return suppliers.stream()
                // 过滤supplier为null的元素
                .filter(Objects::nonNull)
                // 过滤supplierName为null的元素（避免null作为key，可选）
                .filter(supplier -> supplier.getSupplierName() != null)
                .collect(Collectors.toMap(
                        // key：supplierName
                        Supplier::getSupplierName,
                        // value：Supplier对象本身
                        supplier -> supplier,
                        // 重复key时的处理策略：保留第一个出现的对象
                        (existing, replacement) -> existing,
                        // 指定Map实现（可选，默认是HashMap）
                        HashMap::new
                ));
    }

    private void buildSeYmzAftermarket(Map<String, EsPurchaseOrder> purchaseOrderMap, SeYmzAftermarket seYmzAftermarket, Map<String, Supplier> stringSupplierMap, Map<String, SeYmzAftermarket> uniqueSignMap) {
        if(ObjectUtil.isNotEmpty(purchaseOrderMap) && purchaseOrderMap.containsKey(seYmzAftermarket.getOrderNo() + "-" + seYmzAftermarket.getMaterialCode())){
            //拿到es采购订单信息，然后将数据存储到业务表中
            EsPurchaseOrder esPurchaseOrder = purchaseOrderMap.get(seYmzAftermarket.getOrderNo() + "-" + seYmzAftermarket.getMaterialCode());
            //设置ES主键ID
            seYmzAftermarket.setOrderEsId(esPurchaseOrder.getId());
            //设置行项目号
            seYmzAftermarket.setLineItemNo(esPurchaseOrder.getLineItemNo());
            //设置采购订单号
            seYmzAftermarket.setPurchaseOrderNo(esPurchaseOrder.getPurchaseOrderNo());
        }
        //设置售后订单
        if(ObjectUtil.isNotEmpty(stringSupplierMap) && ObjectUtil.isNotEmpty(stringSupplierMap.get(seYmzAftermarket.getSupplierName()))){
            Supplier supplier = stringSupplierMap.get(seYmzAftermarket.getSupplierName());
            //设置CODE
            seYmzAftermarket.setSupplierCode(supplier.getSupplierCode());
        }
        // 对于已存在且状态不是已售后的售后订单进行更新操作
        if (!ObjectUtils.isEmpty(uniqueSignMap) && uniqueSignMap.containsKey(seYmzAftermarket.getUniqueSign())) {
            SeYmzAftermarket aftermarket = uniqueSignMap.get(seYmzAftermarket.getUniqueSign());
            seYmzAftermarket.setId(aftermarket.getId());
            seYmzAftermarket.setStatus(aftermarket.getStatus());
        }
        seYmzAftermarket.setImportTime(LocalDateTime.now());
    }
}
