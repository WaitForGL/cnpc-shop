package com.cnpc.shop.workorder.util;

/**
 * @title: SendMqUtil
 * @Author: wangyangyang
 * @Data: 2024/7/2 16:41
 * @Version 1.0
 */
public class MyUtil {

    /**
     * 生成单号
     * @return 单号
     */
    public static String generateNo() {
        long timestamp = System.currentTimeMillis();
        // 哈希算法
        int hash = (int) ((timestamp ^ (timestamp >>> 32)) % 100_000_000);
        // 确保非负数
        hash = Math.abs(hash);
        return String.format("%08d", hash);
    }

}
