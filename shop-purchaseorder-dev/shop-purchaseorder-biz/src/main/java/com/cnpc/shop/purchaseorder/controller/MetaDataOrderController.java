package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.dto.AfterSalesOrderQueryDTO;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrder;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.service.MetaAfterSalesOrderService;
import com.cnpc.shop.purchaseorder.vo.AfterSalesOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 部门与编号关联表
 *
 * @author yangmingquan
 * @date 2025-05-23 14:00:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/metaData")
@Api(value = "metaData", tags = "元数据")
public class MetaDataOrderController {

    private final MetaAfterSalesOrderService metaAfterSalesOrderService;

    private final EsPurchaseOrderMapper esPurchaseOrderMapper;

    @ApiOperation(value = "元数据售后订单分页", notes = "元数据售后订单分页")
    @GetMapping("/afterSalesOrderPage")
    public R<IPage<AfterSalesOrderVO>> afterSalesOrderPage(Page<MetaAfterSalesOrder> page, AfterSalesOrderQueryDTO queryDTO) {
        Page<AfterSalesOrderVO> afterSalesOrderPage = metaAfterSalesOrderService.afterSalesOrderPage(page, queryDTO);
        List<AfterSalesOrderVO> records = afterSalesOrderPage.getRecords();
        if (CollectionUtils.isNotEmpty(records)) {
            List<String> orderNoList = records.stream().map(AfterSalesOrderVO::getPurchaseOrderNo).distinct().collect(Collectors.toList());
            List<EsPurchaseOrder> esPurchaseOrders = esPurchaseOrderMapper.selectList(EsWrappers.lambdaQuery(EsPurchaseOrder.class)
                    .in(EsPurchaseOrder::getPurchaseOrderNo, orderNoList)
            );
            records.forEach(record -> {
                for (EsPurchaseOrder esPurchaseOrder : esPurchaseOrders) {
                    if (esPurchaseOrder.getPurchaseOrderNo().equals(record.getPurchaseOrderNo()) && record.getItemCode().equals(esPurchaseOrder.getMaterialCode())) {
                        record.setLineItemNo(esPurchaseOrder.getLineItemNo());
                        record.setSupplierCode(esPurchaseOrder.getSupplierCode());
                        record.setSupplierName(esPurchaseOrder.getSupplierName());
                        record.setMaterialDescription(esPurchaseOrder.getMaterialDescription());
                    }
                }
            });
        }
        return R.ok(afterSalesOrderPage);
    }

    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(HttpServletRequest req, HttpServletResponse resp, AfterSalesOrderQueryDTO query) throws Exception {
        metaAfterSalesOrderService.export(req, resp, query);
    }

}
