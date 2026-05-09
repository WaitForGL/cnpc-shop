package com.cnpc.shop.admin.config;

import cn.hutool.core.date.DateUtil;
import com.cnpc.shop.common.sequence.range.BizName;

/**
 * @author ruanchanglong
 * @ClassName CpmcbiddingBizName.java
 * @date 2021/1/13
 * @Description 发号器生成规则
 */
public class ShopBizName implements BizName {
	@Override
	public String create() {
		return DateUtil.today();
	}
}
