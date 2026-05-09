package com.cnpc.shop.standardcommodity.controller;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProductPrice;
import com.cnpc.shop.standardcommodity.query.ProductPriceEsQuery;
import com.cnpc.shop.standardcommodity.service.CnpcProductPriceService;
import com.cnpc.shop.standardcommodity.vo.CnpcProductPriceExcelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description Es商品价格库控制层
 * @date Created in 2024/12/18 8:42
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/cnpcProductPrice")
@Api(value = "cnpcProductPrice", tags = "Es商品价格库")
public class CnpcProductPriceController {

    private final CnpcProductPriceService cnpcProductPriceService;

    @ApiOperation(value = "商品价格库查询", notes = "商品价格库查询")
    @GetMapping("/getCnpcProductPricePage")
    public R<SAPageInfo<CnpcProductPrice>> getCnpcProductPricePage(ProductPriceEsQuery query){
        return R.ok(cnpcProductPriceService.getCnpcProductPricePage(query));
    }

    @ApiOperation(value = "导出商品价格库列表", notes = "导出商品价格库列表")
    @PostMapping("/exportExcel")
    public void exportExcel(@RequestBody ProductPriceEsQuery query, HttpServletRequest req, HttpServletResponse resp){
        //获取列表
        List<CnpcProductPriceExcelVO> supplierList = cnpcProductPriceService.exportExcelList(query);
        writeExcel(req, resp, supplierList, "数据列表.xlsx", "数据", CnpcProductPriceExcelVO.class);
    }

    /**
     *  单个sheet页导出
     */
    @SneakyThrows
    private void writeExcel(HttpServletRequest req, HttpServletResponse resp, List<?> data, String fileName, String sheetName, Class<?> clazz) {
        EasyExcelFactory.write(FileUtils.initDownload(req, resp, fileName), clazz)
                .excelType(ExcelTypeEnum.XLSX).sheet(sheetName)
                .registerWriteHandler(getCellStyle()).doWrite(data);
    }

    /**
     * 设置样式
     */
    private HorizontalCellStyleStrategy getCellStyle(){
        //表头样式
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        //设置表头居中对齐
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        //内容样式
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        //设置内容靠左对齐
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        return new HorizontalCellStyleStrategy(headWriteCellStyle,contentWriteCellStyle);
    }
}
