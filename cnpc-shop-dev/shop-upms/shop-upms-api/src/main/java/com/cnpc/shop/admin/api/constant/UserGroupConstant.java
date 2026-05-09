package com.cnpc.shop.admin.api.constant;

/**
 * @title: UserGroupConstant
 * @Author: wangyangyang
 * @Data: 2023/7/24 10:28
 * @Version 1.0
 */
public class UserGroupConstant {

    private UserGroupConstant(){
        throw new IllegalStateException("常量不允许被实例化");
    }

    /**
     * 用户组可见范围1:所有成员不可见
     */
    public static final  String INVISIBLE = "1";

    /**
     * 用户组可见范围2:所有成员可见
     */
    public static final  String VISIBLE = "2";

    /**
     * 用户组可见范围3:组内成员可见
     */
    public static final  String GROUP_VISIBILITY = "3";

    /**
     * 用户组可见范围4:指定成员可见
     */
    public static final  String SPECIFY_VISIBILITY = "4";

    /**
     * 用户组成员类型1:成员
     */
    public static final  String MEMBER_TYPE_USER = "1";

    /**
     * 用户组成员类型2:部门
     */
    public static final  String MEMBER_TYPE_DEPT = "2";

    /**
     * 多级部门分割符
     */
    public static final String ATTACHMENT_SEPARATOR = "|";

    /**
     *用户组异常
     */
    public static final String GROUP_ABNORMAL = "用户组不存在请刷新后重试!!!";

    /**
     * 用户所属类型1:用户组
     */
    public static final  String TYPE_OF_OWNERSHIP_USER_GROUP = "1";

    /**
     * 用户所属类型1:用户组
     */
    public static final  String TYPE_OF_OWNERSHIP_DEPT = "2";

}
