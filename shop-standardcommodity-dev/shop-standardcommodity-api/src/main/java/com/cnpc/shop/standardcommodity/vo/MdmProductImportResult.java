package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.dto.mdmproduct.CnpcMdmProductImport;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description   mdm商品导入结果
 * @date Created in 2024/12/24 14:03
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class MdmProductImportResult {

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
    private List<CnpcMdmProductImport> successList;

    /**
     * 失败集合
     */
    private List<CnpcMdmProductImport> errorList;
}
