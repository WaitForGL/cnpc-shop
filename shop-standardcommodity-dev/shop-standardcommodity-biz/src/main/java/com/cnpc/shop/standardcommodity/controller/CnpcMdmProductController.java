package com.cnpc.shop.standardcommodity.controller;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductDTO;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductUpdateDTO;
import com.cnpc.shop.standardcommodity.entity.ProductBatchLog;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.handler.ListProperty;
import com.cnpc.shop.standardcommodity.handler.MdmProductErrorImportHandler;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.service.CnpcMdmProductService;
import com.cnpc.shop.standardcommodity.service.DictService;
import com.cnpc.shop.standardcommodity.service.ProductBatchLogService;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductErrorImportVO;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductExcelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description 中石油mdm商品库业务
 * @date Created in 2024/12/26 15:19
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/cnpcMdmProduct")
@Api(value = "cnpcMdmProduct", tags = "中石油mdm商品库业务管理")
@Slf4j
public class CnpcMdmProductController {

    private final CnpcMdmProductService cnpcMdmProductService;

    private final ProductBatchLogService productBatchLogService;
    private final DictService dictService;
    @PostMapping("/saveMdmProduct")
    @ApiOperation(value = "新增", notes = "新增")
    public R<Boolean> saveMdmProduct(@RequestBody CnpcMdmProductDTO cnpcMdmProduct) {
        return R.ok(cnpcMdmProductService.saveMdmProduct(cnpcMdmProduct));
    }

    @PutMapping("/editMdmProduct")
    @ApiOperation(value = "编辑", notes = "编辑")
    public R<Boolean> editMdmProduct(@RequestBody CnpcMdmProductDTO cnpcMdmProduct) {
        return R.ok(cnpcMdmProductService.editMdmProduct(cnpcMdmProduct));
    }

    @DeleteMapping("/removeMdmProductById/{id}")
    @ApiOperation(value = "删除", notes = "删除")
    public R<Boolean> removeMdmProductById(@PathVariable("id") String id) {
        return R.ok(cnpcMdmProductService.removeMdmProduct(id));
    }

    @ApiOperation(value = "mdm分页查询", notes = "mdm分页查询")
    @GetMapping("/getCnpcMdmProductPage")
    public R<SAPageInfo<CnpcMdmProduct>> getCnpcMdmProductPage(MdmProductEsQuery query) {
        return R.ok(cnpcMdmProductService.getCnpcMdmProductPage(query));
    }

    @ApiOperation(value = "批量更新MDM列表", notes = "批量更新MDM列表")
    @PostMapping("/batchCnpcMdmProduct")
    public R<Boolean> batchCnpcMdmProduct(@RequestBody CnpcMdmProductUpdateDTO cnpcMdmProductUpdateDTO) {
        return R.ok(cnpcMdmProductService.batchCnpcMdmProduct(cnpcMdmProductUpdateDTO));
    }

    @ApiOperation(value = "导出mdm商品列表", notes = "导出mdm商品列表")
    @PostMapping("/exportExcel")
    public void exportExcel(@RequestBody MdmProductEsQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        //获取列表
        List<CnpcMdmProductExcelVO> supplierList = cnpcMdmProductService.exportExcelList(query);
        //查询下架原因字典
        List<String> delistingRemarkList = dictService.getLableList(StandardCommodityConstant.DELISTING_REMARK);
        List<ListProperty> listProperties =new ArrayList<>();
        ListProperty lp = new ListProperty();
        lp.setType(MdmProductErrorImportHandler.SHELF_OFF_REASON);
        lp.setDataCol(32);
        lp.setDataRow(supplierList.size());
        lp.setDataValidationDescList(delistingRemarkList);
        listProperties.add(lp);

        ListProperty lp2 = new ListProperty();
        lp2.setType(MdmProductErrorImportHandler.SHELF_STATE);
        lp2.setDataCol(31);
        lp2.setDataRow(supplierList.size());
        listProperties.add(lp2);
        //文件下载
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "mdm商品错误导入信息.xlsx")) {
            EasyExcelFactory.write(outputStream, CnpcMdmProductExcelVO.class)
                    .registerWriteHandler(new MdmProductErrorImportHandler(listProperties))
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(supplierList);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @ApiOperation(value = "根据导入批次编号-mdm商品导入错误信息导出", notes = "根据导入批次编号-mdm商品导入错误信息导出")
    @PostMapping("/exportErrorExcel")
    public void exportErrorExcel(@RequestParam("importBatchCode") String importBatchCode, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        List<CnpcMdmProductErrorImportVO> ivList = cnpcMdmProductService.getErrorImportByBatchCode(importBatchCode);
        //获取列表
        FileUtils.writeExcel(req, resp, ivList, "mdm商品错误导入信息.xlsx", "sheet", CnpcMdmProductErrorImportVO.class);
    }


    @ApiOperation(value = "mdm标准商品异步导入excel", notes = "mdm标准商品异步导入excel")
    @SysLog("mdm标准商品异步导入excel")
    @PostMapping("/importMdmProduct")
    public R<Void> importMdmProduct(@RequestPart("importBatchCode") String importBatchCode, @RequestPart("importBatchName") String importBatchName,
                                    @RequestPart("fileUrl") String fileUrl, @RequestPart("fileName") String fileName, @RequestPart("file") MultipartFile upload) {
        cnpcMdmProductService.importMdmProductAsync(upload, importBatchCode, importBatchName, fileUrl, fileName);
        return R.ok();
    }

    @ApiOperation(value = "查询标准库商品历史批次记录", notes = "查询标准库商品历史批次记录")
    @GetMapping("/getBatchCodeList")
    public R<IPage<ProductBatchLog>> getBatchCodeList(Page<ProductBatchLog> page, String productEsId) {
        Page<ProductBatchLog> result = productBatchLogService.page(page, Wrappers.lambdaQuery(ProductBatchLog.class)
                .eq(ProductBatchLog::getMdmEsId, productEsId)
                .orderByDesc(ProductBatchLog::getCreatedTime));
        return R.ok(
                result.convert(vo -> {
                    if (null != vo.getBeforePrice() && null != vo.getAfterPrice() && BigDecimal.ZERO.compareTo(vo.getBeforePrice()) != 0) {
                        BigDecimal subtract = vo.getAfterPrice().subtract(vo.getBeforePrice());
                        BigDecimal rate = subtract.divide(vo.getBeforePrice(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
                        vo.setPriceRate(rate.setScale(2, RoundingMode.HALF_UP) + "%");
                    }
                    return vo;
                })
        );
    }
}
