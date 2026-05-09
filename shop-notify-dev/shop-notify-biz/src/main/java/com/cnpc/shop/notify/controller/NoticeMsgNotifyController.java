package com.cnpc.shop.notify.controller;


import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.notify.constant.NotifyConstant;
import com.cnpc.shop.notify.dto.ExportReadCountDetailDTO;
import com.cnpc.shop.notify.service.NoticeMsgNotifyService;
import com.cnpc.shop.notify.utils.FileUtils;
import com.cnpc.shop.notify.vo.ExportReadCountDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * @author zhangshuai
 * @ClassName NoticeMsgNotifyController.java
 * @date 2022/9/27
 * @Description 公告消息通知管理
 */

@RestController
@AllArgsConstructor
@RequestMapping("/noticeMsgNotify")
@Api(value = "noticeMsgNotify", tags = "公告消息通知管理")
public class NoticeMsgNotifyController {


    /**
     * 公告消息通知服务
     */
    private final NoticeMsgNotifyService noticeMsgNotifyService;

    /**
     * 获取阅读统计
     *
     * @param orderCode 关联单号
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getNoticeReadCount")
    public R getNoticeReadCount(@RequestParam String orderCode) {
        return R.ok(noticeMsgNotifyService.getNoticeReadCount(orderCode));
    }


    /**
     * 导出阅读统计明细
     *
     * @param dto 阅读统计DTO
     * @return excel
     */
    @ApiOperation(value = "导出阅读统计明细", notes = "导出阅读统计明细")
    @PostMapping("/exportReadCountDetail")
    public void exportReadCountDetail(@RequestBody ExportReadCountDetailDTO dto, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, dto.getNoticeTitle() + NotifyConstant.EXCEL_EXPORT_PREFIX_FORMAT + dto.getSendTime() + NotifyConstant.EXCEL_EXPORT_FORMAT);
        //构建内容
        List<ExportReadCountDetailVO> exportList = noticeMsgNotifyService.exportReadCountDetail(dto);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(dto.getNoticeTitle() + NotifyConstant.EXCEL_EXPORT_PREFIX_FORMAT + dto.getSendTime(), NotifyConstant.EXCEL_EXPORT_SHEET_NAME),
                ExportReadCountDetailVO.class, exportList);
        //写入信息
        workbook.write(outputStream);
    }
}
