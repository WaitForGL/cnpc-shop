package com.cnpc.shop.standardcommodity.enums;

import com.cnpc.shop.common.core.exception.ValidateCodeException;
import lombok.Getter;

/**
 * 评审状态枚举类型
 */
@Getter
public enum EvaluationStateEnumImport {
    PASS("通过", "1"),
    QUESTION("存疑", "2"),
    UNDERWAY("处理中", "0");

    private final String chineseName;
    private final String dbCode;

    EvaluationStateEnumImport(String chineseName, String dbCode) {
        this.chineseName = chineseName;
        this.dbCode = dbCode;
    }

    public static String getDbCodeByChineseName(String chineseName) {
        for (EvaluationStateEnumImport state : EvaluationStateEnumImport.values()) {
            if (state.getChineseName().equals(chineseName)) {
                return state.getDbCode();
            }
        }
        throw new ValidateCodeException("评审状态不合法，仅支持「通过」「存疑」");
    }
}
