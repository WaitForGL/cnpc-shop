package com.cnpc.shop.admin.api.vo;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
/**
* @ClassName QueryUserVO.java
* @author zhangshuai
* @date 2023/9/19
* @Description TODO
*/
@Setter
@Getter
@ToString
public class QueryUserVO {
    /**
     * 总数
     */
    private long total = 0;
    /**
     * 每页显示条数，默认 10
     */
    private long size = 10;

    /**
     * 当前页
     */
    private long current = 1;


    /**
     * 数据
     */
    private List<UserVO> record;

}
