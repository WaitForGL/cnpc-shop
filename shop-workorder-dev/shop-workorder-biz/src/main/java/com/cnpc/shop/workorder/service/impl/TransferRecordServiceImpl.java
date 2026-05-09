package com.cnpc.shop.workorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.workorder.dto.TransferRecordDTO;
import com.cnpc.shop.workorder.entity.TransferRecord;
import com.cnpc.shop.workorder.mapper.TransferRecordMapper;
import com.cnpc.shop.workorder.service.TransferRecordService;
import org.springframework.stereotype.Service;

/**
 * 转单记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Service
public class TransferRecordServiceImpl extends ServiceImpl<TransferRecordMapper, TransferRecord> implements TransferRecordService {

    /**
     * 新增转单记录表
     * @param transferRecordDTO 转单记录表
     * @return R
     */
    @Override
    public Boolean saveTransferRecord(TransferRecordDTO transferRecordDTO) {
        // 进行必填校验
        if (transferRecordDTO.getWorkOrderId() == null) {
            throw new IllegalArgumentException("关联工单id不能为空");
        }
        if (transferRecordDTO.getTransferRer() == null) {
            throw new IllegalArgumentException("转单人不能为空");
        }
        if (transferRecordDTO.getTransferee() == null) {
            throw new IllegalArgumentException("被转单人不能为空");
        }

        TransferRecord transferRecord = new TransferRecord();
        BeanUtil.copyProperties(transferRecordDTO, transferRecord);
        // 这里假设 this.save 是保存数据到数据库的方法
        this.save(transferRecord);
        return Boolean.TRUE;
    }
}
