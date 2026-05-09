package com.cnpc.shop.standardcommodity.util;


/**
 * @author zhangshuai
 * @ClassName ProducerNumUtil.java
 * @date 2023/2/28
 * @Description 生成编码 前缀+0001
 */
public class ProducerNumUtil {

    private static final Integer ONE = 1;
    private static final Integer TWO = 2;
    private static final Integer THREE = 3;


    /**
     * @param prefix prefix为自定义前缀，想要几位数可以自行修改0的数量
     * @param id     id获取方式为从数据库表中查询现在最大id+1
     * @return
     */
    public static String getCode(String prefix, Integer id) {
        //判断位数
        String s = id + "";
        int count = s.length();
        String producerNum = prefix;
        if (ONE == count) {
            producerNum += "000" + id;
        } else if (TWO == count) {
            producerNum += "00" + id;
        } else if (THREE == count) {
            producerNum += "0" + id;
        } else {
            producerNum += id;
        }
        return producerNum;
    }

    /**
     * @param targetLength 目标位数
     * @param id           当前数字
     * @return
     */
    public static String getIntCode(int targetLength, Integer id) {
        String s = id + "";
        if (targetLength <= s.length()) {
            return s;
        }
        // 保留code的位数
        return String.format("%0" + targetLength + "d", id);
    }
}
