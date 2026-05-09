package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.UserOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户操作记录表
 *
 * @author yangmingquan
 * @date 2025-08-12 10:59:18
 */
@Mapper
public interface UserOperationLogMapper extends ShopBaseMapper<UserOperationLog> {

}
