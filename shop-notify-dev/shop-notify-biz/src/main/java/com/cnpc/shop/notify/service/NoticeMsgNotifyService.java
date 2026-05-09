package com.cnpc.shop.notify.service;


import com.cnpc.shop.notify.dto.ExportReadCountDetailDTO;
import com.cnpc.shop.notify.vo.ExportReadCountDetailVO;

import java.util.List;
import java.util.Map;

/**
* @ClassName NoticeMsgNotifyService.java
* @author zhangshuai
* @date 2022/9/27
* @Description 公告消息通知服务
*/

public interface NoticeMsgNotifyService {

    /**
     *获取阅读统计
     *
     * @param orderCode  关联单号
     * @return map key 已读未读 value 数量
     */
    Map<String,Integer> getNoticeReadCount(String orderCode);

    /**
     * 构建阅读统计明细VO
     *
     * @param dto 阅读统计DTO
     * @return  阅读明细VO
     */
    List<ExportReadCountDetailVO> exportReadCountDetail(ExportReadCountDetailDTO dto);
}
