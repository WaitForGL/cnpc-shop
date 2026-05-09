package com.cnpc.shop.purchaseorder.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.dto.FailExportYmzAftermarketDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.FailExportYmzAfterSetLineItemNoDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.YmzAfterSetLineItemNoExportDTO;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.query.SeYmzAftermarketQuery;
import com.cnpc.shop.purchaseorder.service.SeYmzAftermarketService;
import com.cnpc.shop.purchaseorder.vo.ImportSeYmzAftermarketResultVO;
import com.cnpc.shop.purchaseorder.vo.YmzAftermarketExportVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.ImportYmzAfterSetLineItemNoResultVO;
import com.cnpc.shop.purchaseorder.vo.ymzAftermarket.YmzAfterExportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


/**
 * 云梦泽售后订单表
 *
 * @author yangmingquan
 * @date 2025-08-20 13:42:21
 */
@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/seymzaftermarket" )
@Api(value = "seymzaftermarket", tags = "云梦泽售后订单表管理")
public class SeYmzAftermarketController {

    private final  SeYmzAftermarketService seYmzAftermarketService;

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


    /**
     * 分页查询
     * @param page 分页对象
     * @param query 云梦泽售后订单表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<IPage<SeYmzAftermarket>> getSeYmzAftermarketPage(Page<SeYmzAftermarket> page, SeYmzAftermarketQuery query) {
        return R.ok(seYmzAftermarketService.getSeYmzAftermarketPage(page, query));
    }

//    /**
//     * 导入商品
//     * @param file  货位信息
//     * @return
//     */
//    @PostMapping("/exportSeYmzAftermarket")
//    @ApiOperation(value = "批量导入云梦泽售后信息", notes = "批量导入云梦泽售后信息")
//    public R<ImportSeYmzAftermarketResultVO> exportGoodsAllocation(@RequestParam("file") MultipartFile file){
//        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //设置必需校验
//            importParams.setNeedVerify(true);
//            // 设置表头行数为2行（前两行作为表头或需要跳过的行），数据从第三行开始读取
//            importParams.setHeadRows(1);
//            //从excel表格中提取数据
//            ExcelImportResult<SeYmzAftermarketExportDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), SeYmzAftermarketExportDTO.class, importParams);
//            //导入
//            return R.ok(seYmzAftermarketService.excelImport(result));
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//    }

    @ApiOperation(value = "修改云梦泽售后订单", notes = "修改云梦泽售后订单")
    @SysLog("修改云梦泽售后订单" )
    @PostMapping("/editById")
    public R<Boolean> editById(@RequestBody SeYmzAftermarket seYmzAftermarket) {
        if (ObjectUtils.isEmpty(seYmzAftermarket.getId())) {
            return R.failed("请选择要修改的数据！");
        }
        return R.ok(seYmzAftermarketService.editById(seYmzAftermarket));
    }

    @ApiOperation(value = "批量删除", notes = "批量删除")
    @SysLog("批量删除" )
    @PostMapping("/batchDelete" )
    public R<Boolean> batchDelete(@RequestBody List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return R.failed("请选择要删除的数据！");
        }
        return R.ok(seYmzAftermarketService.batchDelete(ids));
    }

//    @ApiOperation(value = "批量导入云梦泽售后信息", notes = "批量导入云梦泽售后信息")
//    @SysLog("批量导入云梦泽售后信息")
//    @PostMapping("/importYmzAftermarket")
//    public R<ImportSeYmzAftermarketResultVO> importYmzAftermarket(@RequestParam("file") MultipartFile file) {
//        try {
//            //导入参数
//            ImportParams importParams = new ImportParams();
//            //设置必需校验
////            importParams.setNeedVerify(true);
//            importParams.setHeadRows(1);
//            //从excel表格中提取数据
//            ExcelImportResult<SeYmzAftermarketExportDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), SeYmzAftermarketExportDTO.class, importParams);
//            //导入
//            return R.ok(seYmzAftermarketService.excelImport(result));
//        } catch (Exception e) {
//            log.info(e.getMessage(), e);
//            return R.failed(e.getMessage());
//        }
//    }

    @ApiOperation(value = "批量导入云梦泽售后信息", notes = "批量导入云梦泽售后信息")
    @SysLog("批量导入云梦泽售后信息")
    @PostMapping("/importYmzAftermarket")
    public R<ImportSeYmzAftermarketResultVO> importYmzAftermarket(@RequestParam("file") MultipartFile file) {
        try {
            return R.ok(seYmzAftermarketService.importYmzAftermarket(file));
        } catch (IOException e) {
            return R.failed("读取文件失败！");
        }
    }

    @ApiOperation(value = "云梦泽售后信息失败数据导出", notes = "云梦泽售后信息失败数据导出")
    @SysLog("云梦泽售后信息失败数据导出")
    @PostMapping("/failExportYmzAftermarket")
    public void failExportYmzAftermarket(@RequestBody FailExportYmzAftermarketDTO dto, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "云梦泽售后信息失败数据" + ".xlsx");
        //获取导出列表
        List<YmzAftermarketExportVO> voList = seYmzAftermarketService.failExportYmzAftermarket(dto);
        //导出到excel
        try (Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("云梦泽售后信息失败数据", "数据"),
                YmzAftermarketExportVO.class, voList)) {
            //写入信息
            workbook.write(outputStream);
        }
    }

    @ApiOperation(value = "云梦泽售后信息导出", notes = "云梦泽售后信息导出")
    @SysLog("云梦泽售后信息导出")
    @PostMapping("/exportYmzAftermarket")
    public void exportYmzAftermarket(@RequestBody SeYmzAftermarketQuery query, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "云梦泽售后信息" + ".xlsx");
        //获取导出列表
        List<YmzAfterExportVO> voList = seYmzAftermarketService.exportYmzAftermarket(query);
        //导出到excel
        try (Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("云梦泽售后信息", "数据"),
                YmzAfterExportVO.class, voList)) {
            //写入信息
            workbook.write(outputStream);
        }
    }

    @ApiOperation(value = "导入设置商品行项目", notes = "导入设置商品行项目")
    @SysLog("导入设置商品行项目")
    @PostMapping("/importSetLineItemNo")
    public R<ImportYmzAfterSetLineItemNoResultVO> importSetLineItemNo(@RequestParam("file") MultipartFile file) {
        try {
            //导入参数
            ImportParams importParams = new ImportParams();
            //设置必需校验
            importParams.setNeedVerify(true);
            importParams.setHeadRows(2);
            //从excel表格中提取数据
            ExcelImportResult<YmzAfterSetLineItemNoExportDTO> result = ExcelImportUtil.importExcelMore(file.getInputStream(), YmzAfterSetLineItemNoExportDTO.class, importParams);
            //导入
            return R.ok(seYmzAftermarketService.importSetLineItemNo(result));
        } catch (Exception e) {
            log.info(e.getMessage(), e);
            return R.failed(e.getMessage());
        }
    }

    @ApiOperation(value = "设置商品行项目失败导出", notes = "设置商品行项目失败导出")
    @SysLog("设置商品行项目失败导出")
    @PostMapping("/failExportSetLineItemNo")
    public void failExportSetLineItemNo(@RequestBody FailExportYmzAfterSetLineItemNoDTO dto, HttpServletRequest req, HttpServletResponse resq) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resq, "设置商品行项目失败数据" + ".xlsx");
        //获取导出列表
        List<YmzAfterExportVO> voList = seYmzAftermarketService.failExportSetLineItemNo(dto);
        //导出到excel
        try (Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("设置商品行项目失败数据", "数据"),
                YmzAfterExportVO.class, voList)) {
            //写入信息
            workbook.write(outputStream);
        }
    }

    @ApiOperation(value = "根据批次号查询争议订单的售后数据", notes = "根据批次号查询争议订单的售后数据")
    @GetMapping("/queryYmzAfterByBatchCode")
    public R<IPage<SeYmzAftermarket>> queryYmzAfterPageByBatchCode(Page<SeYmzAftermarket> page, @RequestParam("batchCode") String batchCode, @RequestParam(value = "startImportTime", required = false) LocalDateTime startImportTime, @RequestParam(value = "endImportTime", required = false) LocalDateTime endImportTime) {
        return R.ok(seYmzAftermarketService.queryYmzAfterPageByBatchCode(page, batchCode, startImportTime, endImportTime));
    }

//    @ApiOperation(value = "争议订单的售后数据导出", notes = "争议订单的售后数据导出")
//    @SysLog("争议订单的售后数据导出")
//    @PostMapping("/ymzAfterByBatchCodeExport")
//    public void ymzAfterByBatchCodeExport(@RequestParam("batchCode") String batchCode, @RequestParam(value = "startImportTime", required = false) LocalDateTime startImportTime, @RequestParam(value = "endImportTime", required = false) LocalDateTime endImportTime, HttpServletRequest req, HttpServletResponse resq) throws IOException {
//        //初始化文件下载
//        OutputStream outputStream = FileUtils.initDownload(req, resq, "售后数据" + ".xlsx");
//        //获取导出列表
//        Page<SeYmzAftermarket> aftermarketPage = new Page<>(-1, -1);
//        IPage<SeYmzAftermarket> aftermarketIPage = seYmzAftermarketService.queryYmzAfterPageByBatchCode(aftermarketPage, batchCode, startImportTime, endImportTime);
//        List<YmzAfterByBatchCodeExportVO> dateList = new ArrayList<>();
//        if (CollectionUtils.isNotEmpty(aftermarketIPage.getRecords())) {
//            int num = 1;
//            for (SeYmzAftermarket record : aftermarketIPage.getRecords()) {
//                YmzAfterByBatchCodeExportVO vo = new YmzAfterByBatchCodeExportVO();
//                BeanUtils.copyProperties(record, vo);
//                vo.setRowNumber(num);
//                if (!ObjectUtils.isEmpty(record.getImportTime())) {
//                    vo.setImportTime(record.getImportTime().format(dateTimeFormatter));
//                }
//                if (!ObjectUtils.isEmpty(record.getInitiationTime())) {
//                    vo.setInitiationTime(record.getInitiationTime().format(dateTimeFormatter));
//                }
//                num++;
//                dateList.add(vo);
//            }
//        }
//        //导出到excel
//        try (Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("售后数据", "数据"),
//                YmzAfterByBatchCodeExportVO.class, dateList)) {
//            //写入信息
//            workbook.write(outputStream);
//        }
//    }
}
