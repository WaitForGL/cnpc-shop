package com.cnpc.shop.notify.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Author: yangmingquan
 * Date: 2020/7/13
 * Time: 17:12
 * Desc:
 */

/**
 * @author yangmingquan
 * @ClassName MyMetaObjectHandler.java
 * @date 2020/7/13
 * @Description 处理创建、更新数据人
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

	@Override
	public void insertFill(MetaObject metaObject) {
		log.info("start insert fill ....");
		String username = null != SecurityUtils.getUser() && StringUtils.isNotBlank(SecurityUtils.getUser().getFullname()) ? SecurityUtils.getUser().getFullname() : (null != SecurityUtils.getUser() && StringUtils.isNotBlank(SecurityUtils.getUser().getFullname()) ? SecurityUtils.getUser().getFullname() : "JOB");

		this.strictInsertFill(metaObject, "createdTime", LocalDateTime.class, LocalDateTime.now());
		this.strictInsertFill(metaObject, "updatedTime", LocalDateTime.class, LocalDateTime.now());

		this.setFieldValByName("createdUser", username, metaObject);
		this.setFieldValByName("updatedUser", username, metaObject);

	}

	@Override
	public void updateFill(MetaObject metaObject) {
		log.info("start update fill ....");
		String username = null != SecurityUtils.getUser() && StringUtils.isNotBlank(SecurityUtils.getUser().getFullname()) ? SecurityUtils.getUser().getFullname() : (null != SecurityUtils.getUser() && StringUtils.isNotBlank(SecurityUtils.getUser().getFullname()) ? SecurityUtils.getUser().getFullname() : "JOB");
		this.strictUpdateFill(metaObject, "updatedTime", LocalDateTime.class, LocalDateTime.now());
		this.setFieldValByName("updatedUser", username, metaObject);
	}
}
