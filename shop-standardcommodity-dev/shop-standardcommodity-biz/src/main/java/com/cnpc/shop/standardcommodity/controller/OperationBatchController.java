package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.operationbatch.OperationBatchSuggestionDTO;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchQuery;
import com.cnpc.shop.standardcommodity.query.StartPublicityExportQuery;
import com.cnpc.shop.standardcommodity.service.OperationBatchService;
import com.cnpc.shop.standardcommodity.vo.ImportStartPublicityResultVO;
import com.cnpc.shop.standardcommodity.vo.OperationBatchVO;
import com.cnpc.shop.standardcommodity.vo.StartPublicityExportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * 操作批次
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@RestController
@AllArgsConstructor
@RequestMapping("/operationBatch" )
@Api(value = "operationBatch", tags = "操作批次管理")
public class OperationBatchController {

    private final  OperationBatchService operationBatchService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param operationBatchQuery 查询条件
     * @return R<IPage<OperationBatchVO>>
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<IPage<OperationBatchVO>> getOperationBatchPage(Page<OperationBatch> page, OperationBatchQuery operationBatchQuery) {
        return R.ok(operationBatchService.pageList(page, operationBatchQuery));
    }

    /**
     * 管理小组提交专家意见
     * @param operationBatchSuggestionDTO  评审意见
     * @return R<Boolean>
     */
    @ApiOperation(value = "管理小组提交专家意见", notes = "管理小组提交专家意见")
    @PostMapping("/setBatchSuggestion" )
    public R<Boolean> setBatchSuggestion(OperationBatchSuggestionDTO operationBatchSuggestionDTO) {
        return R.ok(operationBatchService.setBatchSuggestion(operationBatchSuggestionDTO));
    }

    /**
     * 组长单位导出公示中数据
     * @param startPublicityExportQuery 查询条件
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException
     */
    @ApiOperation(value = "组长单位导出公示中数据", notes = "组长单位导出公示中数据")
    @PostMapping("/export")
    public void export(@RequestBody StartPublicityExportQuery startPublicityExportQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //构建内容
        operationBatchService.exportStartPublicity(startPublicityExportQuery,req,resp);
    }

     /**
     * 组长单位导入公示数据
     * @param file 上传文件
     * @return R<ImportStartPublicityResultVO>
     */
    @ApiOperation(value = "组长单位导入公示数据", notes = "组长单位导入公示数据")
    @PostMapping("/import")
    public R<ImportStartPublicityResultVO> importStartPublicity(@RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(operationBatchService.importStartPublicity(file));
    }

     /**
     * 上传公示证明材料
     * @param operationBatch 操作批次
     * @return R<Object>
     */
    @ApiOperation(value = "上传公示证明材料", notes = "上传公示证明材料")
    @PostMapping("/uploadPublicityProve")
    public R<Object> uploadPublicityProve(@RequestBody OperationBatch operationBatch){
        operationBatchService.uploadPublicityProve(operationBatch);
        return R.ok();
    }
}
