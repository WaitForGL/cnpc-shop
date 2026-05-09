package com.cnpc.shop.purchaseorder.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

@Getter
public enum EditLogOperationTypeEnum {
    IMPORT("1", "导入"),
    SETTING("2", "运营设置"),
    AUDIT("3", "审批"),
    MATCH("4", "匹配");
    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String des;


    EditLogOperationTypeEnum(String code, String des) {
        this.code = code;
        this.des = des;
    }

    /**
     * 根据code 得到对应的 周（几）描述
     *
     * @param code 编号
     * @return 描述
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (EditLogOperationTypeEnum order : EditLogOperationTypeEnum.values()) {
            if (StringUtils.equals(order.getCode(), code)) {
                result = order.getDes();
                break;
            }
        }
        return result;
    }

    /**
     * 根据描述 得到对应的code
     *
     * @param desc
     * @return
     */
    public static String getCodeByDes(String desc) {
        String result = null;
        for (EditLogOperationTypeEnum order : EditLogOperationTypeEnum.values()) {
            if (StringUtils.equals(order.getDes(), desc)) {
                result = order.getCode();
                break;
            }
        }
        return result;
    }

    /**
     * 根据code 得到枚举
     *
     * @param code 编号
     * @return 枚举
     */
    public static EditLogOperationTypeEnum getEnumByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (EditLogOperationTypeEnum trans : values()) {
            if (StringUtils.equals(code, trans.getCode())) {
                return trans;
            }
        }
        return null;
    }
}
