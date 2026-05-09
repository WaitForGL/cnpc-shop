package com.cnpc.shop.notify.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.dto.UserInfo;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserDeviceService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.notify.constant.NotifyConstant;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.dto.MarkMessageReadDTO;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.mapper.PrivateMessageMapper;
import com.cnpc.shop.notify.service.PrivateMessageService;
import com.cnpc.shop.notify.vo.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wuzhenyong
 * ClassName:PrivateMessageServiceImpl.java
 * date:2021-08-16 15:41
 * Description:
 */
@Service
@AllArgsConstructor
@Slf4j
public class PrivateMessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage> implements PrivateMessageService {


    private final RemoteUserDeviceService remoteUserDeviceService;

    private final RemoteUserService remoteUserService;

    private final Sequence sequence;


    @Override
    public IPage<PrivateMessage> getMyMessage(Page page, PrivateMessage privateMessage) {
        //当前登陆人用户名
        String username = SecurityUtils.getUser().getUsername();
        //分页查询
        Page<PrivateMessage> resultPage = baseMapper.selectPage(page, Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getAcceptUserName,username)
                .eq(PrivateMessage::getSendSys, SendStatus.SEND_SYS_ONE.getValue())
                .eq(PrivateMessage::getMessageType,SendStatus.MSG_TYPE_ONE.getValue())
                .eq(ObjectUtil.isNotEmpty(privateMessage.getReadStatus()),PrivateMessage::getReadStatus,privateMessage.getReadStatus())
                .eq(ObjectUtil.isNotEmpty(privateMessage.getCategoryId()),PrivateMessage::getCategoryId,privateMessage.getCategoryId())
                .like(ObjectUtil.isNotEmpty(privateMessage.getTitle()),PrivateMessage::getTitle,privateMessage.getTitle())
                .orderByDesc(PrivateMessage::getCreatedTime));
        //鉴空
        if(ObjectUtils.isEmpty(resultPage)){
            return resultPage;
        }
        //批量查询用户信息
        String userNames = resultPage.getRecords().stream().map(PrivateMessage::getAcceptUserName).collect(Collectors.joining(StrUtil.COMMA));
        String tenantId = SecurityUtils.getUser().getTenantId().toString();
        Map<String, SysUser> createByUsers = remoteUserService.getUserByUsernames(
                userNames,
                tenantId,
                SecurityConstants.FROM_IN).getData();

        resultPage.getRecords().forEach(e ->{
            //查询当前登陆人名称
            if(ObjectUtils.isNotEmpty(e.getAcceptUserName()) && ObjectUtils.isNotEmpty(createByUsers) && ObjectUtils.isNotEmpty(createByUsers.get(e.getAcceptUserName()))){
                e.setAcceptUserName(createByUsers.get(e.getAcceptUserName()).getFullname());
            }
        });
        //返回页面数据
        return resultPage;
    }


    @Override
    public IPage<PrivateMessage> allPage(Page page, PrivateMessage privateMessage) {
        //分页查询
        Page<PrivateMessage> resultPage = baseMapper.selectPage(page, Wrappers.<PrivateMessage>lambdaQuery()
                .orderByDesc(PrivateMessage::getCreatedTime));
        //鉴空
        if(ObjectUtils.isEmpty(resultPage)){
            return resultPage;
        }
        //批量查询用户信息
        String userNames = resultPage.getRecords().stream().map(PrivateMessage::getAcceptUserName).collect(Collectors.joining(StrUtil.COMMA));
        String tenantId = SecurityUtils.getUser().getTenantId().toString();
        Map<String, SysUser> createByUsers = remoteUserService.getUserByUsernames(
                userNames,
                tenantId,
                SecurityConstants.FROM_IN).getData();

        resultPage.getRecords().forEach(e ->{
            //查询当前登陆人名称
            if(ObjectUtils.isNotEmpty(e.getAcceptUserName()) && ObjectUtils.isNotEmpty(createByUsers) && ObjectUtils.isNotEmpty(createByUsers.get(e.getAcceptUserName()))){
                e.setAcceptUserName(createByUsers.get(e.getAcceptUserName()).getFullname());
            }
        });
        //返回页面数据
        return resultPage;
    }

    @Override
    public IPage<PrivateMessage> getMyMessageWorkOrder(Page page, PrivateMessage privateMessage) {
        List<String> stringList = null;
        if(ObjectUtils.isNotEmpty(privateMessage.getMessageType())){

            stringList = Arrays.stream(privateMessage.getMessageType().split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
        }
        //当前登陆人用户名
        String username = SecurityUtils.getUser().getUsername();
        //分页查询
        Page<PrivateMessage> resultPage = baseMapper.selectPage(page, Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getAcceptUserName,username)
                .eq(PrivateMessage::getSendSys, SendStatus.SEND_SYS_ONE.getValue())
                .in(ObjectUtils.isNotEmpty(stringList),PrivateMessage::getMessageType,stringList)
                .eq(ObjectUtil.isNotEmpty(privateMessage.getReadStatus()),PrivateMessage::getReadStatus,privateMessage.getReadStatus())
                .eq(ObjectUtil.isNotEmpty(privateMessage.getCategoryId()),PrivateMessage::getCategoryId,privateMessage.getCategoryId())
                .like(ObjectUtil.isNotEmpty(privateMessage.getTitle()),PrivateMessage::getTitle,privateMessage.getTitle())
                .orderByDesc(PrivateMessage::getCreatedTime));
        //鉴空
        if(ObjectUtils.isEmpty(resultPage)){
            return resultPage;
        }
        //批量查询用户信息
        String userNames = resultPage.getRecords().stream().map(PrivateMessage::getAcceptUserName).collect(Collectors.joining(StrUtil.COMMA));
        String tenantId = SecurityUtils.getUser().getTenantId().toString();
        Map<String, SysUser> createByUsers = remoteUserService.getUserByUsernames(
                userNames,
                tenantId,
                SecurityConstants.FROM_IN).getData();

        resultPage.getRecords().forEach(e ->{
            if(ObjectUtils.isNotEmpty(e.getMessageType()) && "2".equals(e.getMessageType())){
                if(ObjectUtils.isNotEmpty(e.getWorkOrderTypeName())){
                    e.setWorkOrderTypeName("工单/"+e.getWorkOrderTypeName());
                }else{
                    e.setWorkOrderTypeName("工单");
                }
            }
            if(ObjectUtils.isNotEmpty(e.getMessageType()) && "3".equals(e.getMessageType())){
                e.setWorkOrderTypeName("投诉");
            }
            //查询当前登陆人名称
            if(ObjectUtils.isNotEmpty(e.getAcceptUserName()) && ObjectUtils.isNotEmpty(createByUsers) && ObjectUtils.isNotEmpty(createByUsers.get(e.getAcceptUserName()))){
                e.setAcceptUserName(createByUsers.get(e.getAcceptUserName()).getFullname());
            }
        });
        //返回页面数据
        return resultPage;
    }




    @Override
    public PrivateMessage getEntity() {
        //返回对象
        PrivateMessage privateMessage = new PrivateMessage();
        //工单问题
        List<String> massageType = new ArrayList<>();
        massageType.add("2");
        massageType.add("3");
        String username = SecurityUtils.getUser().getUsername();
        //全部
        List<PrivateMessage> list = baseMapper.selectList(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getAcceptUserName, username)
                .eq(PrivateMessage::getSendSys,NotifyConstant.SEND_SYS_SHOP)
                .in(PrivateMessage::getMessageType, massageType)
                .eq(PrivateMessage::getReadStatus,SendStatus.READ_STATUS_TWO.getValue())
                .orderByDesc(PrivateMessage::getCreatedTime)
        );
        if(ObjectUtils.isNotEmpty(list)){

            //设置总数
            privateMessage.setNoReadSum(String.valueOf(list.size()));
            //设置工单数
            List<PrivateMessage> workOrderList = list.stream()
                    .filter(msg -> ObjectUtils.isNotEmpty(msg.getMessageType()) && "2".equals(msg.getMessageType()))
                    .collect(Collectors.toList());
            if(ObjectUtils.isEmpty(workOrderList)){
                privateMessage.setNoWordOrderReadSum("0");
            }else{
                privateMessage.setNoWordOrderReadSum(String.valueOf(workOrderList.size()));
            }
            //投诉建议
            List<PrivateMessage> complaintList = list.stream()
                    .filter(msg -> ObjectUtils.isNotEmpty(msg.getMessageType()) && "3".equals(msg.getMessageType()))
                    .collect(Collectors.toList());
            if(ObjectUtils.isEmpty(complaintList)){
                privateMessage.setNoComplaintReadSum("0");
            }else{
                privateMessage.setNoComplaintReadSum(String.valueOf(complaintList.size()));
            }

        }else{
            privateMessage.setNoReadSum("0");
            privateMessage.setNoWordOrderReadSum("0");
            privateMessage.setNoComplaintReadSum("0");
        }




        return privateMessage;
    }




    @Override
    public PrivateMessage getMessageById(Long id) {
        PrivateMessage entity = baseMapper.selectById(id);
        UserInfo userInfo = remoteUserService.info(entity.getSendUserName(), SecurityConstants.FROM_IN).getData();
        String name = ObjectUtil.isNotEmpty(userInfo)?ObjectUtil.isNotEmpty(userInfo.getSysUser())?userInfo.getSysUser().getFullname():entity.getSendUserName():entity.getSendUserName();
        entity.setSendUserName(name);
        entity.setReadStatus(SendStatus.READ_STATUS_ONE.getValue());
        baseMapper.updateById(entity);
        return entity;
    }

    @Override
    public List<NotificationVO> getGroupApproveCount(String mobilePhone,String sendSys) {
        UserInfo userInfo = remoteUserService.social("SMS@" + mobilePhone, SecurityConstants.FROM_IN).getData();
        if (ObjectUtils.isNull(userInfo) || ObjectUtils.isEmpty(userInfo.getSysUser().getPhone())) {
            throw new ValidateCodeException("帐号不存在");
        }
        String messageType = null;
        //创建视图
        AppApproveCountVO vo = new AppApproveCountVO();
        //获取用户账号
        SysUser user = userInfo.getSysUser();
        //查询待办记录数
        PrivateMessage privateMessage = queryGroupTodoListCount(user, vo, sendSys, messageType);
        //定义回传集合
        List<NotificationVO> notificationVOList = null;
        //判断如果小于0，则返回为空
        if (vo.getTodoCount() <= 0) {
            return Collections.emptyList();
        }
        if(StringUtils.isNotBlank(privateMessage.getSendSys()) && privateMessage.getSendSys().equals("2")){
            //将信息封装
            notificationVOList = ListUtil.of(build(String.valueOf(vo.getTodoCount()), sequence.nextNo(), "人事测评待办通知，", "您有" + vo.getTodoCount() + "条待办待处理", vo.getApplyDate().substring(0, 10), "", ""));
            return notificationVOList;
        }else if(StringUtils.isNotBlank(privateMessage.getSendSys()) && privateMessage.getSendSys().equals("3")){
            //将信息封装
            notificationVOList = ListUtil.of(build(String.valueOf(vo.getTodoCount()), sequence.nextNo(), "满意度调查待办通知，", "您有" + vo.getTodoCount() + "条待办待处理", vo.getApplyDate().substring(0, 10), "", ""));
            return notificationVOList;
        }else if(StringUtils.isNotBlank(privateMessage.getSendSys()) && privateMessage.getSendSys().equals("4")){
            //将信息封装
            notificationVOList = ListUtil.of(build(String.valueOf(vo.getTodoCount()), sequence.nextNo(), "智慧监督待办通知，", "您有" + vo.getTodoCount() + "条待办待处理", vo.getApplyDate().substring(0, 10), "", ""));
            return notificationVOList;
        }else if(StringUtils.isNotBlank(privateMessage.getSendSys()) && privateMessage.getSendSys().equals("1")){
            //将信息封装
            notificationVOList = ListUtil.of(build(String.valueOf(vo.getTodoCount()), sequence.nextNo(), "移动办公待办通知，", "您有" + vo.getTodoCount() + "条待办待处理", vo.getApplyDate().substring(0, 10), "", ""));
            return notificationVOList;
        }
        if(StringUtils.isNotBlank(privateMessage.getMessageType()) && privateMessage.getMessageType().equals("12")){
            //将信息封装
            notificationVOList = ListUtil.of(build(String.valueOf(vo.getTodoCount()), sequence.nextNo(), "督察督办待办通知，", "您有" + vo.getTodoCount() + "条待办待处理", vo.getApplyDate().substring(0, 10), "", ""));
            return notificationVOList;
        }
       return notificationVOList;
    }


    @Override
    public IPage<PrivateMessage> selectAmbPage(Page page, PrivateMessage privateMessage) {
        String username = SecurityUtils.getUser().getUsername();
        return baseMapper.selectPage(page, Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getAcceptUserName,username)
                .eq(PrivateMessage::getSendSys, SendStatus.SEND_SYS_ONE.getValue())
                .in(PrivateMessage::getMessageType, "50", "51", "52", "53")
                .eq(ObjectUtil.isNotEmpty(privateMessage.getReadStatus()),PrivateMessage::getReadStatus,privateMessage.getReadStatus())
                .eq(ObjectUtil.isNotEmpty(privateMessage.getCategoryId()),PrivateMessage::getCategoryId,privateMessage.getCategoryId())
                .like(ObjectUtil.isNotEmpty(privateMessage.getTitle()),PrivateMessage::getTitle,privateMessage.getTitle())
                .like(ObjectUtil.isNotEmpty(privateMessage.getSendUserName()), PrivateMessage::getSendUserName, privateMessage.getSendUserName())
                .orderByDesc(PrivateMessage::getCreatedTime));
    }



    /**
     * 标记消息已读
     * @param dto dto
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markMessageRead(MarkMessageReadDTO dto) {
        if(ObjectUtils.isEmpty(dto.getOrderCode())){
            return Boolean.FALSE;
        }
        //获取未读所有信息
        List<PrivateMessage> privateMessages = baseMapper.selectList(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(PrivateMessage::getAcceptUserName, SecurityUtils.getUser().getUsername())
                .eq(PrivateMessage::getSendSys,dto.getSendSys())
                .eq(ObjectUtil.isNotEmpty(dto.getOrderCode()),PrivateMessage::getOrderCode,dto.getOrderCode())
                .eq(PrivateMessage::getReadStatus,SendStatus.READ_STATUS_TWO.getValue()));
        //非空校验
        if (ObjectUtil.isEmpty(privateMessages)){
            return Boolean.FALSE;
        }
        //遍历更新
        privateMessages.forEach(msg -> {
            //设置已读
            msg.setReadStatus(SendStatus.READ_STATUS_ONE.getValue());
            //更新
            baseMapper.updateById(msg);
        });
        return Boolean.TRUE;
    }



    /**
     * 构建通知VO
     *
     * @param notificationCount    通知数量
     * @param notificationId       通知Id
     * @param notificationTitle    标题
     * @param notificationSubTitle 副标题
     * @param notificationTime     系统通知时间
     * @param openUrl              通知Url
     * @param requestParams        请求参数
     */
    private NotificationVO build(String notificationCount, String notificationId, String notificationTitle, String notificationSubTitle, String notificationTime, String openUrl, String requestParams) {
        NotificationVO notificationVO = new NotificationVO();
        //通知数量
        notificationVO.setNotificationCount(notificationCount);
        //通知ID
        notificationVO.setNotificationId(notificationId);
        //标题
        notificationVO.setNotificationTitle(notificationTitle);
        //副标题
        notificationVO.setNotificationSubTitle(notificationSubTitle);
        //系统通知时间
        notificationVO.setNotificationTime(notificationTime);
        //通知Url
        notificationVO.setOpenUrl(openUrl);
        //请求参数
        notificationVO.setRequestParams(requestParams);
        return notificationVO;
    }

    private PrivateMessage queryGroupTodoListCount(SysUser user, AppApproveCountVO vo,String sendSys,String messageType) {
        PrivateMessage privateMessage = new PrivateMessage();
        //判断如果等于12，则给messageType 为12
        if(sendSys.equals("12")){
            sendSys=null;
            messageType = "12";
        }
        if(StringUtils.isNotBlank(messageType)){
            privateMessage.setMessageType(messageType);
        }
        if(StringUtils.isNotBlank(sendSys)){
            privateMessage.setSendSys(sendSys);
        }
        //查询未办的数量
        Integer unreadQuantity = baseMapper.selectCount(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(StringUtils.isNotBlank(messageType),PrivateMessage::getMessageType,messageType)
                .eq(StringUtils.isNotBlank(sendSys),PrivateMessage::getSendSys, sendSys)
                .eq(PrivateMessage::getReadStatus, NotifyConstant.MESSAGE_READ_STATUS_UNREAD)
                .eq(PrivateMessage::getAcceptUserName, user.getUsername())
        );
        List<PrivateMessage> privateMessages = baseMapper.selectList(Wrappers.<PrivateMessage>lambdaQuery()
                .eq(StringUtils.isNotBlank(messageType),PrivateMessage::getMessageType,messageType)
                .eq(StringUtils.isNotBlank(sendSys),PrivateMessage::getSendSys, sendSys)
                .eq(PrivateMessage::getReadStatus, NotifyConstant.MESSAGE_READ_STATUS_UNREAD)
                .eq(PrivateMessage::getAcceptUserName, user.getUsername())
                .orderByDesc(PrivateMessage::getCreatedTime)
        );
        //取第一条创建时间
        if(CollectionUtils.isNotEmpty(privateMessages)){
            vo.setApplyDate(privateMessages.get(0).getCreatedTime().toString());
        }else{
            vo.setApplyDate(LocalDateTime.now().toString());
        }
        //非空校验
        if (unreadQuantity<=0) {
            //设置默认值
            vo.setTodoCount(0);
            return privateMessage;
        }
        //设置待办数
        vo.setTodoCount(unreadQuantity);
        return privateMessage;
    }

}
