package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestAlphaCodeRecord;
import com.cnpc.shop.standardcommodity.query.alphacoderecord.AlphaCodeRecordQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAlphaCodeRecordService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.vo.RpaWaterRecordVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * rpa系统A码查询记录表
 *
 * @author yangmingquan
 * @date 2025-06-25 16:51:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/alphaCodeRecord")
@Api(value = "alphaCodeRecord", tags = "rpa系统A码查询记录表管理")
public class NeedsRequestAlphaCodeRecordController {

    private final NeedsRequestAlphaCodeRecordService needsRequestAlphaCodeRecordService;

    private final NeedsRequestService needsRequestService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query rpa系统A码查询记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<Page<NeedsRequestAlphaCodeRecord>> getNeedsRequestAlphaCodeRecordPage(Page<NeedsRequestAlphaCodeRecord> page, AlphaCodeRecordQuery query) {
        return R.ok(needsRequestAlphaCodeRecordService.getRecordPage(page, query));
    }


    /**
     * 通过id查询rpa系统A码查询记录表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}")
    public R getById(@PathVariable("id") Long id) {
        return R.ok(needsRequestAlphaCodeRecordService.getById(id));
    }


    @ApiOperation(value = "流水记录", notes = "流水记录")
    @GetMapping("/waterRecord")
    public R<RpaWaterRecordVO> waterRecord(@RequestParam("needsRequestId") Long needsRequestId) {
        RpaWaterRecordVO result = new RpaWaterRecordVO();
        NeedsRequest needsRequest = needsRequestService.getById(needsRequestId);
        result.setAlphaCode(needsRequest.getAlphaCode());
        if (ObjectUtils.isEmpty(needsRequest)) {
            return R.failed("参数有误，业务查询不到！");
        }

        List<NeedsRequestAlphaCodeRecord> list = needsRequestAlphaCodeRecordService.list(Wrappers.<NeedsRequestAlphaCodeRecord>lambdaQuery()
                .eq(NeedsRequestAlphaCodeRecord::getNeedsRequestId, needsRequestId)
                .orderByDesc(NeedsRequestAlphaCodeRecord::getStartTime)
        );
        result.setRecordList(list);
        if (CollectionUtils.isNotEmpty(list)) {
            result.setStatus(list.get(0).getStatus());
            if ("0".equals(result.getStatus())) {
                // 抓取中，赋值排队数
                NeedsRequestAlphaCodeRecord lastCodeRecord = list.get(0);
                int count = needsRequestAlphaCodeRecordService.count(Wrappers.<NeedsRequestAlphaCodeRecord>lambdaQuery()
                        .le(NeedsRequestAlphaCodeRecord::getStartTime, lastCodeRecord.getStartTime())
                        .eq(NeedsRequestAlphaCodeRecord::getStatus, "0")
                );
                lastCodeRecord.setQueueNumber(count);
            }
        }
        return R.ok(result);
    }
}
