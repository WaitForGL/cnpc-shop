package com.cnpc.shop.workorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.workorder.dto.TransferRecordDTO;
import com.cnpc.shop.workorder.service.TransferRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 转单记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@RestController
@AllArgsConstructor
@RequestMapping("/transferRecord" )
@Api(value = "transferRecord", tags = "转单记录表管理")
public class TransferRecordController {

    private final TransferRecordService transferRecordService;

    /**
     * 新增转单记录表
     * @param transferRecordDTO 转单记录表
     * @return R
     */
    @ApiOperation(value = "新增转单记录表", notes = "新增转单记录表")
    @SysLog("新增转单记录表" )
    @PostMapping("/saveTransferRecord")
    public R<Boolean> saveTransferRecord(@RequestBody TransferRecordDTO transferRecordDTO) {
        return R.ok(transferRecordService.saveTransferRecord(transferRecordDTO));
    }


}
