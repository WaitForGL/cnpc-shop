package com.cnpc.shop.thirdparty.aop;

import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import com.cnpc.shop.thirdparty.service.MqRecordService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.CodeSignature;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@Aspect
public class RabbitMqListenerAop {

//    @Autowired
//    private MqRecordService mqRecordService;

//    @Pointcut("execution(* com.cnpc.shop.thirdparty.listener.GoodsConsumer.addGoodsHandler(..))")
//    private void addGoodsHandlerPointcut() {
//    }


//    /**
//     * 操作前执行
//     * @param joinPoint
//     * @throws IOException
//     */
//    @Before("addGoodsHandlerPointcut()")
//    public void listenerBefore(JoinPoint joinPoint) throws IOException {
//        // 获取参数
////        Map<String, Object> paramMap = new HashMap<>(16);
////        Object[] values = joinPoint.getArgs();
////        String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
////        for (int i = 0; i < names.length; i++) {
////            paramMap.put(names[i], values[i]);
////        }
////        Object message = paramMap.get("message");
////        System.out.println("message = " + message);
////        return;
////        mqRecordService.saveRecord(MqConstant.JD_GOODS_SYNC_EXCHANGE, MqConstant.ADD_GOODS_QUEUE, MqConstant.ADD_ROUTING_KEY, message, md5);
//
////        System.out.println("names = " + names);
//    }
//
//    /**
//     * 完成执行
//     * @param joinPoint
//     * @throws IOException
//     */
//    @After("addGoodsHandlerPointcut()")
//    public void listenerAfter(JoinPoint joinPoint) {
//        // 获取参数
//        Map<String, Object> paramMap = new HashMap<>(16);
//        Object[] values = joinPoint.getArgs();
//        String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
//        for (int i = 0; i < names.length; i++) {
//            paramMap.put(names[i], values[i]);
//        }
//    }
//
//
//    /**
//     * 异常执行
//     * @param joinPoint
//     * @param ex
//     * @throws IOException
//     */
//    @AfterThrowing(value="addGoodsHandlerPointcut()",throwing="ex")
//    public void doAfterThrow(JoinPoint joinPoint,Throwable ex) {
//        // 获取参数
//        Map<String, Object> paramMap = new HashMap<>(16);
//        Object[] values = joinPoint.getArgs();
//        String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
//        for (int i = 0; i < names.length; i++) {
//            paramMap.put(names[i], values[i]);
//        }
//        // Message参数
//        Message message = (Message) paramMap.get("message");
//        System.out.println("message = " + message);
//    }

}
