package com.cnpc.shop.notify.service.impl;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.notify.constant.NotifyConstant;
import com.cnpc.shop.notify.dto.ExportReadCountDetailDTO;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.mapper.PrivateMessageMapper;
import com.cnpc.shop.notify.service.NoticeMsgNotifyService;
import com.cnpc.shop.notify.vo.ExportReadCountDetailVO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangshuai
 * @ClassName NoticeMsgNotifyServiceImpl.java
 * @date 2022/9/27
 * @Description 公告消息通知服务
 */

@Service
@AllArgsConstructor
public class NoticeMsgNotifyServiceImpl implements NoticeMsgNotifyService {


    /**
     * 审核消息Mapper
     */
    private final PrivateMessageMapper privateMessageMapper;

    /**
     * 获取系统用户信息服务
     */
    private final RemoteUserService remoteUserService;

    /**
     * 获取已读未读数量
     *
     * @param orderCode 关联单号
     * @return
     */
    @Override
    public Map<String, Integer> getNoticeReadCount(String orderCode) {
        //创建返回集合
        Map<String, Integer> returnMap = new HashMap<>(NotifyConstant.HASH_MAP_INIT_SIZE);

        //根据消息id查询已读数量
        Integer haveReadCount = privateMessageMapper.selectCount(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getOrderCode, orderCode)
                .eq(PrivateMessage::getReadStatus, NotifyConstant.MESSAGE_READ_STATUS_HAVE_READ)
        );
        //根据消息id查询未读数量
        Integer unreadCount = privateMessageMapper.selectCount(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getOrderCode, orderCode)
                .eq(PrivateMessage::getReadStatus, NotifyConstant.MESSAGE_READ_STATUS_UNREAD)
        );
        //设置已读值
        returnMap.put(NotifyConstant.HAVE_READ_COUNT_STRING, haveReadCount);
        //设置未读值
        returnMap.put(NotifyConstant.UNREAD_COUNT_STRING, unreadCount);

        return returnMap;
    }

    /**
     * 获取阅读统计明细VO
     *
     * @param dto 阅读统计DTO
     * @return 阅读明细VO
     */
    @Override
    public List<ExportReadCountDetailVO> exportReadCountDetail(ExportReadCountDetailDTO dto) {

        //根据消息id查询已读数量
        List<PrivateMessage> privateMessages = privateMessageMapper.selectList(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getOrderCode, dto.getOrderCode())
        );
        //非空校验
        if (CollectionUtils.isEmpty(privateMessages)) {
            return Collections.emptyList();
        }

        return privateMessages.stream().map(p -> buildReadCountDetail(dto.getNoticeTitle(), p)).collect(Collectors.toList());
    }

    /**
     * 构建阅读统计明细VO
     *
     * @param noticeTitle
     * @param p
     * @return
     */
    private ExportReadCountDetailVO buildReadCountDetail(String noticeTitle, PrivateMessage p) {
        //创建vo
        ExportReadCountDetailVO vO = new ExportReadCountDetailVO();
        //设置公告标题
        vO.setNoticeTitle(noticeTitle);
        //获取接收人
        String acceptUserName = p.getAcceptUserName();
        //非空校验
        if (StringUtils.isNotBlank(acceptUserName)) {
            //获取员工信息
            SysUser sysUser = remoteUserService.info(acceptUserName, SecurityConstants.FROM_IN).getData().getSysUser();
            //设置姓名
            vO.setUserName(sysUser.getFullname());
            //设置员工ID
            vO.setUserId(sysUser.getUsernumber());
            //设置所属部门
            vO.setDeptName(sysUser.getDeptName());
        }
        //设置是否已读
        if(NotifyConstant.MESSAGE_READ_STATUS_HAVE_READ.equals(p.getReadStatus())){
            //设置已读中文
            vO.setHaveRead(NotifyConstant.MESSAGE_READ_STATUS_HAVE_READ_STRING);
        }else {
            //设置未读中文
            vO.setHaveRead(NotifyConstant.MESSAGE_READ_STATUS_UNREAD_STRING);
        }
        //设置阅读时间
        if(ObjectUtils.isNotEmpty(p.getReadTime())){
            //设置转化格式
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            //转化成string
            String localTime = df.format(p.getReadTime());
            //设置localTime
            vO.setReadTime(localTime);
        }

        return vO;
    }

}
