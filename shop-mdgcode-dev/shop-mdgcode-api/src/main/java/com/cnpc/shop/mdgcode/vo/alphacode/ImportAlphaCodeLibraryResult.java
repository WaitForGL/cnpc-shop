package com.cnpc.shop.mdgcode.vo.alphacode;

import lombok.Data;

import java.util.List;

@Data
public class ImportAlphaCodeLibraryResult {
    private Integer successSize;
    private Integer failSize;
    private Integer repetitionSize;
    private String errorMsg;
    private List<ImportAlphaCodeLibraryAdd> successList;
    private List<ImportAlphaCodeLibraryAdd> errorList;

}
