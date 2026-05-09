package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.UserOperationLog;
import com.cnpc.shop.standardcommodity.mapper.UserOperationLogMapper;
import com.cnpc.shop.standardcommodity.service.UserOperationLogService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户操作记录表
 *
 * @author yangmingquan
 * @date 2025-08-12 10:59:18
 */
@Service
@AllArgsConstructor
public class UserOperationLogServiceImpl extends ServiceImpl<UserOperationLogMapper, UserOperationLog> implements UserOperationLogService {

}
