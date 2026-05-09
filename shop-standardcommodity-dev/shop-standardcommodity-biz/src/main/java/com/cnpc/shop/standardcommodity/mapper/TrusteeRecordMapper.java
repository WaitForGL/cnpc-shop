package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.TrusteeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 委托记录表(品类专员、运营专员使用)
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Mapper
public interface TrusteeRecordMapper extends ShopBaseMapper<TrusteeRecord> {


    List<TrusteeRecord> selectNeedsRequestIds(@Param("mandateUserName") String mandateUserName);

}
