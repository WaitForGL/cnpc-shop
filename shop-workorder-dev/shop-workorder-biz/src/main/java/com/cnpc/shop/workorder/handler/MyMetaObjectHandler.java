package com.cnpc.shop.workorder.handler;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.common.security.service.ShopUser;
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

        this.strictInsertFill(metaObject, "createdTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updatedTime", LocalDateTime.class, LocalDateTime.now());
        Integer tenantId = null;
        Integer deptId = null;
        String userName = null;
        try {
            ShopUser user = SecurityUtils.getUser();
            if (ObjectUtil.isNotEmpty(user)) {
                tenantId = user.getTenantId();
                deptId = user.getDeptId();
                userName = user.getUsername();
            }
        } catch (Exception e) {
                log.info("数据新增异常");
        }
        this.strictInsertFill(metaObject, "tenantId", Integer.class, tenantId);
        this.strictInsertFill(metaObject, "deptId", Integer.class, deptId);
        if (CharSequenceUtil.isBlank(userName)) {
            userName = "JOB";
        }
        this.setFieldValByName("createdBy", userName, metaObject);
        this.setFieldValByName("updatedBy", userName, metaObject);

    }

    @Override
    public void updateFill(MetaObject metaObject) {
        log.info("start update fill ....");

        String username = null != metaObject.getValue("updatedBy") ? String.valueOf(metaObject.getValue("updatedBy")) : "";
        try {
            if (CharSequenceUtil.isBlank(username)) {

                username = null != SecurityUtils.getUser() && StringUtils.isNotBlank(SecurityUtils.getUser().getUsername()) ?
                        SecurityUtils.getUser().getUsername() : null != SecurityUtils.getCustomerUser() && CharSequenceUtil.isNotBlank(SecurityUtils.getCustomerUser().getUserName()) ?
                        SecurityUtils.getCustomerUser().getUserName() : "JOB";
            }
        } catch (Exception e) {
            log.info("更新异常");
        }
        if (CharSequenceUtil.isBlank(username)) {
            username = "JOB";
        }
        this.strictUpdateFill(metaObject, "updatedTime", LocalDateTime.class, LocalDateTime.now());
        this.setFieldValByName("updatedBy", username, metaObject);
    }
}