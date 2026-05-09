package com.cnpc.shop.purchaseorder.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.dto.AfterSalesOrderQueryDTO;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrder;
import com.cnpc.shop.purchaseorder.mapper.MetaAfterSalesOrderMapper;
import com.cnpc.shop.purchaseorder.service.MetaAfterSalesOrderService;
import com.cnpc.shop.purchaseorder.vo.AfterSalesOrderExportVO;
import com.cnpc.shop.purchaseorder.vo.AfterSalesOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单的售后单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetaAfterSalesOrderServiceImpl extends ServiceImpl<MetaAfterSalesOrderMapper, MetaAfterSalesOrder> implements MetaAfterSalesOrderService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpSalesOrderIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpSalesOrderIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaAfterSalesOrder> metaAfterSalesOrderList) {
        if (CollectionUtils.isEmpty(metaAfterSalesOrderList)) {
            return;
        }
        List<String> allSourceIds = metaAfterSalesOrderList.stream().map(MetaAfterSalesOrder::getSourceEcpSalesOrderId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaAfterSalesOrder> list = this.list(Wrappers.<MetaAfterSalesOrder>lambdaQuery()
                .in(MetaAfterSalesOrder::getSourceEcpSalesOrderId, allSourceIds)
                .select(MetaAfterSalesOrder::getSourceEcpSalesOrderId, MetaAfterSalesOrder::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaAfterSalesOrder::getSourceEcpSalesOrderId,
                    MetaAfterSalesOrder::getId
            ));
            // 更新数据
            List<MetaAfterSalesOrder> updateDatas = metaAfterSalesOrderList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpSalesOrderId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpSalesOrderId()));
            });
            this.updateBatchById(updateDatas);
            metaAfterSalesOrderList = metaAfterSalesOrderList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpSalesOrderId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(metaAfterSalesOrderList);
    }

    @Override
    public Page<AfterSalesOrderVO> afterSalesOrderPage(Page<MetaAfterSalesOrder> page, AfterSalesOrderQueryDTO queryDTO) {
        return this.baseMapper.afterSalesOrderPage(page, queryDTO);
    }

    @SneakyThrows
    @Override
    public void export(HttpServletRequest req, HttpServletResponse resp, AfterSalesOrderQueryDTO query) {
        Page<MetaAfterSalesOrder> queryPage = new Page<>(-1, -1);
        Page<AfterSalesOrderVO> page = this.baseMapper.afterSalesOrderPage(queryPage, query);
        List<AfterSalesOrderVO> list = page.getRecords();
        List<AfterSalesOrderExportVO> exportList = new ArrayList<>();
        int count = 1;
        if (!list.isEmpty()) {
            for (AfterSalesOrderVO vo : list) {
                AfterSalesOrderExportVO exportVO = new AfterSalesOrderExportVO();
                BeanUtil.copyProperties(vo, exportVO);
                exportVO.setNumber(count);
                exportList.add(exportVO);
                count++;
            }
        }
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "售后订单" + ".xlsx");
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("售后订单", "数据"),
                AfterSalesOrderExportVO.class, exportList);
        //写入信息
        workbook.write(outputStream);
    }
}
