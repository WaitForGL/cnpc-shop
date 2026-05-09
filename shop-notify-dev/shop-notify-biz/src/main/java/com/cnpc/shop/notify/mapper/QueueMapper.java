package com.cnpc.shop.notify.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cnpc.shop.notify.entity.BiddingQueueConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author wuzhenyong
 * ClassName:QueueMapper.java
 * date:2021-04-25 16:56
 * Description:
 */
@Mapper
public interface QueueMapper extends BaseMapper<BiddingQueueConfig> {
}
