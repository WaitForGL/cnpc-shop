package com.cnpc.shop.notify.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.notify.entity.PrivateMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 小程序审核通知
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@Mapper
public interface PrivateMessageMapper extends ShopBaseMapper<PrivateMessage> {

	/**
	 * 根据条件查询列表
	 * @param privateMessage 查询条件
	 * @return List<ApproveMessage>
	 */
	List<PrivateMessage> getList(PrivateMessage privateMessage);

	/**
	 * 修改处理状态根据业务代码
	 * @param approveStatus 状态
	 * @param businessCode 业务代码
	 */
	void updateHandleFlagByCode(@Param("businessCode") String businessCode, @Param("approveStatus") String approveStatus);


}
