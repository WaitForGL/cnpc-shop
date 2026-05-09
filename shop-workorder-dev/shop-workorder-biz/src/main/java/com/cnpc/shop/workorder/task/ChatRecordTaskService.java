//package com.cnpc.shop.workorder.task;
//
//import com.alibaba.fastjson.JSON;
//import com.cnpc.shop.workorder.constant.RedisConstant;
//import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;
//import com.cnpc.shop.workorder.service.WorkOrderChatRecordService;
//import com.cnpc.shop.workorder.util.RedisUtil;
//import com.xxl.job.core.context.XxlJobHelper;
//import com.xxl.job.core.handler.annotation.XxlJob;
//import lombok.AllArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.stream.Collectors;
//
///**
// * @author LXT
// */
//@Service
//@Slf4j
//@AllArgsConstructor
//public class ChatRecordTaskService {
//
//    private final RedisUtil redisUtil;
//
//    private final WorkOrderChatRecordService workOrderChatRecordService;
//
//    /**
//     * 定时任务获取redis中缓存的消息记录
//     */
//    @XxlJob("chatRecordSaveHandler")
//    public void chatRecordSaveHandler() {
//        XxlJobHelper.log("start--处理：【获取redis中缓存的消息记录任务】开始执行！");
//        List<String> messages = redisUtil.getList(RedisConstant.CHAT_MESSAGE);
//        if (messages != null && !messages.isEmpty()) {
//            List<WorkOrderChatRecord> allRecord = new ArrayList<>();
//            List<WorkOrderChatRecord> insertList = new ArrayList<>();
//            for (String message : messages) {
//                allRecord.add(JSON.parseObject(message, WorkOrderChatRecord.class));
//            }
//            //查询数据库中已经存在的数据
//            List<WorkOrderChatRecord> currentList = workOrderChatRecordService.listByIds(allRecord.stream().map(WorkOrderChatRecord::getId).collect(Collectors.toList()));
//            Set<Long> currentIdList = currentList.stream().map(WorkOrderChatRecord::getId).collect(Collectors.toSet());
//            // 过滤已经插入的元素，默认认为id不会重复
//            insertList = allRecord.stream()
//                    .filter(person ->!currentIdList.contains(person.getId()))
//                    .collect(Collectors.toList());
//            boolean result = workOrderChatRecordService.saveBatch(insertList);
//            if (result) {
//                //删除已经入库的记录
//                redisUtil.trimList(RedisConstant.CHAT_MESSAGE, allRecord.size(), -1);
//                Map<Long, List<WorkOrderChatRecord>> map = allRecord.stream().collect(Collectors.groupingBy(WorkOrderChatRecord::getWorkOrderId));
//                //循环删除hash中的元素
//                map.forEach((key, list) -> {
//                    redisUtil.delHash(RedisConstant.WORK_ORDER_PRE + key, list.stream().map(WorkOrderChatRecord::getId).map(String::valueOf).collect(Collectors.toList()));
//                });
//            }
//        }
//        XxlJobHelper.log("end--处理：【获取redis中缓存的消息记录任务】执行结束！");
//    }
//}
