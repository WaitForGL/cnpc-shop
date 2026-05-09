package com.cnpc.shop.workorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.workorder.dto.TransferRecordDTO;
import com.cnpc.shop.workorder.entity.TransferRecord;

/**
 * 转单记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
public interface TransferRecordService extends IService<TransferRecord> {


    /**
     * 新增转单记录表
     * @param transferRecordDTO 转单记录表
     * @return R
     */
    Boolean saveTransferRecord(TransferRecordDTO transferRecordDTO);
}
