package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.query.processaudit.AuditRecordPageQuery;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import com.cnpc.shop.standardcommodity.vo.processaudit.ProcessAuditRecordPageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author Created by lxt
 * @description 需求提报审核记录
 * @date Created in 2025/1/6 14:22
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/auditRecord")
@Api(value = "auditRecord", tags = "需求提报审核记录")
public class ProcessAuditRecordController {

    private final ProcessAuditRecordService processAuditRecordService;

    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<ProcessAuditRecordPageVO>> getAuditRecordPage(Page<ProcessAuditRecordPageVO> page, @Validated AuditRecordPageQuery query) {
        return R.ok(processAuditRecordService.getAuditRecordPage(page, query));
    }

    @ApiOperation(value = "导出", notes = "导出")
    @GetMapping("/export")
    public void export(@Validated AuditRecordPageQuery query, HttpServletRequest req, HttpServletResponse resp) {
        processAuditRecordService.export(query, req, resp);
    }
}
