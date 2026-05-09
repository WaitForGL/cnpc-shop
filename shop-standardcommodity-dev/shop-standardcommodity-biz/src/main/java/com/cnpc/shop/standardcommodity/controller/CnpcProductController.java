package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.entity.es.CnpcProduct;
import com.cnpc.shop.standardcommodity.query.CnpcProductQuery;
import com.cnpc.shop.standardcommodity.service.CnpcProductService;
import com.cnpc.shop.standardcommodity.vo.CnpcProductExportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;


/**
 * 商品字段（将存储到es）
 *
 * @author yangmingquan
 * @date 2024-12-03 14:30:10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/cnpcProduct" )
@Api(value = "cnpcProduct", tags = "商品字段（将存储到es）管理")
public class CnpcProductController {

    private final CnpcProductService cnpcProductService;

    /**
     * es查询标准库商品
     *
     * @param cnpcProductQuery
     * @param cnpcProductQuery
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "es查询标准库商品", notes = "es查询标准库商品")
    public R<SAPageInfo<CnpcProduct>> selectProduct(CnpcProductQuery cnpcProductQuery){
        return R.ok(cnpcProductService.selectProductPage(cnpcProductQuery));
    }

    /**
     * 标准库商品导出
     * @param cnpcProductQuery
     * @param request
     * @param response
     */
    @ApiOperation(value = "标准库商品导出", notes = "标准库商品导出")
    @PostMapping("/export")
    public void export(@RequestBody CnpcProductQuery cnpcProductQuery, HttpServletRequest request, HttpServletResponse response) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(request, response, "标准库商品数据" + ".xlsx");
        //构建内容
        List<CnpcProductExportVO> cnpcProductExportVOList =
                cnpcProductService.selctExportCnpcProductList(cnpcProductQuery);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("标准库商品数据", "标准库商品数据"),
                CnpcProductExportVO.class, cnpcProductExportVOList);
        //写入信息
        workbook.write(outputStream);
    }
}
