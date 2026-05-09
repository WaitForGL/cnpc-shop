package com.cnpc.shop.standardcommodity.dto.operationbatchpublish;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Created by liu2yuan
 * @description  企业导入结果
 * @date Created in 2023/2/14 9:51
 * @modified by ***
 */
@Setter
@Getter
public class ImportPublishProductAddCodeResult {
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
    private List<ImportPublishProductAddCode> successList;

    /**
     * 失败集合
     */
    private List<ImportPublishProductAddCode> errorList;


}
