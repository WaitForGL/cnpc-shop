package com.cnpc.shop.notify.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.notify.entity.MsgNotifyRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 私有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@Mapper
public interface MsgNotifyRecordMapper extends ShopBaseMapper<MsgNotifyRecord> {

	/**
	 * 批量更新已读状态
	 *
	 * @param ids id
	 */
	void updateReadStatusByIds(@Param("ids") List<String> ids);

	/**
	 * 根据查询条件获取信息列表
	 * @param msgNotifyRecord 查询条件
	 * @return List<MsgNotifyRecord>
	 */
	List<MsgNotifyRecord> getList(MsgNotifyRecord msgNotifyRecord);

	/**
	 * 根据业务代码修改处理状态
	 * @param businessCode 业务代码
	 */
	void updateHandleFlagByCode(@Param("businessCode") String businessCode);
}
