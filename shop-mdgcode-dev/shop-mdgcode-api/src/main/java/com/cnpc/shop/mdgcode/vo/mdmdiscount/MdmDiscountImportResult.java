package com.cnpc.shop.mdgcode.vo.mdmdiscount;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description   折扣率导入结果
 * @date Created in 2024/12/24 14:03
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class MdmDiscountImportResult {

    /**
     * 成功记录数
     */
    private Integer successSize;

    /**
     * 失败记录数
     */
    private Integer failSize;

    /**
     * 重复记录数
     */
    private Integer repetitionSize;

    /**
     * 失败信息
     */
    private String errorMsg;

    /**
     * 成功集合
     */
    private List<MdmDiscountImportExcelVO> successList;

    /**
     * 失败集合
     */
    private List<MdmDiscountImportExcelVO> errorList;
}
