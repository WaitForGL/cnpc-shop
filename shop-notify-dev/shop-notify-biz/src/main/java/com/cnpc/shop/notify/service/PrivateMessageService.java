package com.cnpc.shop.notify.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.notify.dto.MarkMessageReadDTO;
import com.cnpc.shop.notify.dto.NoticeDTO;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.query.NoticeQuery;
import com.cnpc.shop.notify.vo.AppNoticeInfo;
import com.cnpc.shop.notify.vo.AppNoticeListVO;
import com.cnpc.shop.notify.vo.NoticePushDataVO;
import com.cnpc.shop.notify.vo.NotificationVO;

import java.util.List;

/**
 * @author wuzhenyong
 * ClassName:PrivateMessageService.java
 * date:2021-08-19 15:40
 * Description:
 */
public interface PrivateMessageService extends IService<PrivateMessage> {


    /**
     * 电商消息
     * @param page
     * @param privateMessage
     * @return
     */
    IPage<PrivateMessage> getMyMessage(Page page, PrivateMessage privateMessage);



    /**
     *查询当前消息总数量
     *
     */
    PrivateMessage getEntity();


    /**
     *根据Id查询当前消息
     *@param id
     *
     */
    PrivateMessage getMessageById(Long id);

    /**
     * 获取人事测评计数
     * @return 流程数
     */
    List<NotificationVO> getGroupApproveCount(String mobilePhone,String sendSys);

    /**
     * 标记消息已读
     * @param dto dto
     */
    Boolean markMessageRead(MarkMessageReadDTO dto);



    /**
     * 阿米巴消息列表
     * @param page
     * @param privateMessage
     * @return
     */
    IPage<PrivateMessage> selectAmbPage(Page page, PrivateMessage privateMessage);


    IPage<PrivateMessage> allPage(Page page, PrivateMessage privateMessage);

    IPage<PrivateMessage> getMyMessageWorkOrder(Page page, PrivateMessage privateMessage);
}
