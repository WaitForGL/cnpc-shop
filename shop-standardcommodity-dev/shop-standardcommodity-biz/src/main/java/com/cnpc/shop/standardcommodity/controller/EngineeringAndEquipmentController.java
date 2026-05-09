package com.cnpc.shop.standardcommodity.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.OperationBatchDetailDTO;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchQuery;
import com.cnpc.shop.standardcommodity.service.OperationBatchService;
import com.cnpc.shop.standardcommodity.vo.OperationBatchDetailVO;
import com.cnpc.shop.standardcommodity.vo.OperationBatchVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 集团工程和物装管理部审批审核
 *
 * @author：wq
 * @date：2025/2/18/周二 17:22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/engineeringAndEquipment")
@Api(value = "engineeringAndEquipment", tags = "集团工程和物装管理部审批审核")
public class EngineeringAndEquipmentController {

    private final OperationBatchService operationBatchService;


    /**
     * 分页查询批次
     * @param page           分页对象
     * @param operationBatchQuery 操作批次
     * @return OperationBatchVO
     */
    @ApiOperation(value = "分页查询批次", notes = "分页查询批次")
    @GetMapping("/page")
    public R<IPage<OperationBatchVO>> getOperationBatchPage(Page<OperationBatch> page, OperationBatchQuery operationBatchQuery) {
        return R.ok(operationBatchService.pageList(page, operationBatchQuery));
    }

    /**
     * 分页查询批次详情
     * @param page           分页对象
     * @param operationBatchDetailQuery 查询条件
     * @return
     */
    @ApiOperation(value = "分页查询批次详情", notes = "分页查询批次详情")
    @GetMapping("/detail")
    public R<IPage<OperationBatchDetailVO>> getDetail(Page<OperationBatchDetailVO> page, OperationBatchDetailQuery operationBatchDetailQuery) {
        if(CharSequenceUtil.isEmpty(operationBatchDetailQuery.getSubmitState())){
            operationBatchDetailQuery.setSubmitState(NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode());
        }
        return R.ok(operationBatchService.operationBatchDetailPage(page, operationBatchDetailQuery));
    }

    /**
     * 商品存疑
     * @param operationBatchDetailDTO 请求数据
     */
    @ApiOperation(value = "商品存疑", notes = "商品存疑")
    @PostMapping("/review")
    public R<Object> review(@RequestBody OperationBatchDetailDTO operationBatchDetailDTO){
        operationBatchService.review(operationBatchDetailDTO);
        return R.ok();
    }

    /**
     * 结果最终提交
     * @param operationBatchDetailDTO 请求数据
     */
    @ApiOperation(value = "结果最终提交", notes = "结果最终提交")
    @PostMapping("/confirm")
    public R<Object> confirm(@RequestBody OperationBatchDetailDTO operationBatchDetailDTO){
        operationBatchService.confirm(operationBatchDetailDTO);
        return R.ok();
    }

    /**
     * 商品最终评审结果导出
     *
     * @param operationBatchDetailQuery
     * @param req
     * @param resp
     * @throws IOException
     */
    @ApiOperation(value = "商品最终评审结果导出", notes = "商品最终评审结果导出")
    @PostMapping("/export")
    public void export(@RequestBody OperationBatchDetailQuery operationBatchDetailQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //构建内容
        operationBatchService.export(operationBatchDetailQuery,req,resp);
    }

    @ApiOperation(value = "开始公示", notes = "开始公示")
    @PostMapping("/startPublicity")
    public R<Object> startPublicity(@RequestBody OperationBatchDetailDTO operationBatchDetailDTO){
        operationBatchService.startPublicity(operationBatchDetailDTO);
        return R.ok();
    }
}
