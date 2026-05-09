package com.cnpc.shop.standardcommodity.handler;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author LXT
 */
@Setter
@Getter
public class ListProperty {
    private String title;
    private String type;
    private Integer dataRow;
    private Integer dataCol;
    private List<String> dataValidationDescList;
}