package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAdminAuditDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAdminPreLevelService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 采购需求管理-需求汇总审核前置多级审核
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@RestController
@AllArgsConstructor
@RequestMapping("/needsRequestAdminPreLevel")
@Api(value = "needsRequestAdminPreLevel", tags = "采购需求管理-需求汇总审核前置多级审核")
public class NeedsRequestAdminPreLevelController {

    private final NeedsRequestAdminPreLevelService levelService;

    /**
     * 分页查询
     *
     * @param page            分页对象
     * @param needsRequestPre
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<NeedsRequestListVO>>getPage(Page<NeedsRequestListVO>page, @Validated NeedsRequestQueryDTO needsRequestPre) {
        return R.ok(levelService.getPage(page, needsRequestPre));
    }

    /**
     * 多级审核通过
     *
     * @param dto 提报id
     * @return R
     */
    @ApiOperation(value = "多级审核通过", notes = "多级审核通过")
    @SysLog("多级审核通过")
    @PostMapping("/pass")
    public R<Boolean> passNeedRequest(@RequestBody @Validated NeedsRequestAdminAuditDTO dto) {
        return R.ok(levelService.passNeedRequest(dto));
    }

    /**
     * 多级审核驳回
     *
     * @param dto 提报id
     * @return R
     */
    @ApiOperation(value = "多级审核驳回", notes = "多级审核驳回")
    @SysLog("多级审核驳回")
    @PostMapping("/return")
    public R<Boolean> returnNeedRequest(@RequestBody @Validated NeedsRequestAdminAuditDTO dto) {
        return R.ok(levelService.returnNeedRequest(dto));
    }
}
