package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.ReferencePriceEditLog;
import com.cnpc.shop.standardcommodity.mapper.ReferencePriceEditLogMapper;
import com.cnpc.shop.standardcommodity.service.ReferencePriceEditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/10/14 17:09
 * @description: 价格链接修改记录
 */
@Service
@RequiredArgsConstructor
public class ReferencePriceEditLogServiceImpl extends ServiceImpl<ReferencePriceEditLogMapper, ReferencePriceEditLog> implements ReferencePriceEditLogService {

    @Override
    public List<ReferencePriceEditLog> getList(LambdaQueryWrapper<ReferencePriceEditLog> queryWrapper) {
        return this.list(queryWrapper);
    }
}
