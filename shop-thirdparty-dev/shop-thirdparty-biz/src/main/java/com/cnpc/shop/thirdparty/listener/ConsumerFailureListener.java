package com.cnpc.shop.thirdparty.listener;

import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.ListenerContainerConsumerFailedEvent;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Slf4j
@Component
public class ConsumerFailureListener {

    // 定义用于匹配 ACK 超时错误信息的正则表达式，可根据实际情况调整
    private static final Pattern ACK_TIMEOUT_PATTERN = Pattern.compile(".*acknowledgement.*timed out.*", Pattern.CASE_INSENSITIVE);
    private static final Integer ADD_GOODS_QUEUE_COUNT = 6;
    private static final Integer DEL_GOODS_QUEUE_COUNT = 4;
    private static final Integer PRICE_UPDATE_GOODS_QUEUE_COUNT = 4;
    private static final Integer SHELF_UPDATE_GOODS_QUEUE_COUNT = 4;
    private static final Integer INFO_UPDATE_GOODS_QUEUE_COUNT = 6;
    private static final Integer UPDATE_GOODS_QUEUE_COUNT = 4;


    @EventListener
    public void onConsumerFailure(ListenerContainerConsumerFailedEvent event) {
        // 获取异常信息
        Throwable exception = event.getThrowable();
        if (isAckTimeoutException(exception)) {
            if (event.getSource() instanceof SimpleMessageListenerContainer) {
                SimpleMessageListenerContainer container = (SimpleMessageListenerContainer) event.getSource();
                try {
                    restartSpecificConsumer(container);
                } catch (Exception e) {
                    log.error("重启特定消费者时出现异常", e);
                }
            } else if (event.getSource() instanceof AbstractMessageListenerContainer) {
                AbstractMessageListenerContainer container = (AbstractMessageListenerContainer) event.getSource();
                try {
                    restartContainer(container);
                } catch (Exception e) {
                    log.error("重启容器时出现异常", e);
                }
            }
        }
    }

    private void restartSpecificConsumer(SimpleMessageListenerContainer container) {
        int maxConsumers = 1;
        for (String queueName : container.getQueueNames()) {
            switch (queueName) {
                case MqConstant.DEL_GOODS_QUEUE:
                    maxConsumers = DEL_GOODS_QUEUE_COUNT;
                    break;
                case MqConstant.SHELF_UPDATE_GOODS_QUEUE:
                    maxConsumers = SHELF_UPDATE_GOODS_QUEUE_COUNT;
                    break;
                case MqConstant.PRICE_UPDATE_GOODS_QUEUE:
                    maxConsumers = PRICE_UPDATE_GOODS_QUEUE_COUNT;
                    break;
                case MqConstant.ADD_GOODS_QUEUE:
                    maxConsumers = ADD_GOODS_QUEUE_COUNT;
                    break;
                case MqConstant.INFO_UPDATE_GOODS_QUEUE:
                    maxConsumers = INFO_UPDATE_GOODS_QUEUE_COUNT;
                    break;
                case MqConstant.UPDATE_GOODS_QUEUE:
                    maxConsumers = UPDATE_GOODS_QUEUE_COUNT;
                    break;
            }
        }
        // 恢复消费者数量
        container.setConcurrentConsumers(maxConsumers);
        container.setMaxConcurrentConsumers(maxConsumers);
    }

    private boolean isAckTimeoutException(Throwable exception) {
        if (exception != null) {
            String message = exception.getMessage();
            if (message != null && ACK_TIMEOUT_PATTERN.matcher(message).find()) {
                return true;
            }
            // 递归检查异常的 cause，处理嵌套异常情况
            Throwable cause = exception.getCause();
            return isAckTimeoutException(cause);
        }
        return false;
    }

    private void restartContainer(AbstractMessageListenerContainer container) {
        try {
            // 停止容器
            if (container.isRunning()) {
                container.stop();
                System.out.println("容器已停止");
            }
            // 等待一段时间，确保容器完全停止，可根据实际情况调整等待时间
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // 启动容器
            container.start();
            System.out.println("容器已重启");
        } catch (Exception e) {
            System.err.println("重启容器时出现异常: " + e.getMessage());
            log.error(e.getMessage(), e);
        }
    }
}
