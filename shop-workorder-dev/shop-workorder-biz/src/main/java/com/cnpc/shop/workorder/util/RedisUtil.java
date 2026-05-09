package com.cnpc.shop.workorder.util;

import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author LXT
 */
@Component
@AllArgsConstructor
public class RedisUtil {
    private final StringRedisTemplate stringRedisTemplate;

    public List<String> getList(String key) {
        return stringRedisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * @param key     key
     * @param chatLog 聊天记录
     */
    public void saveListRight(String key, String chatLog) {
        stringRedisTemplate.opsForList().rightPush(key, chatLog);
    }


    /**
     * 删除list中指定位置的元素
     *
     * @param key   key
     * @param start 开始位置
     * @param end   结束位置
     */
    public void trimList(String key, int start, int end) {
        stringRedisTemplate.opsForList().trim(key, start, end);
    }

    /**
     * @param key       key
     * @param hashField hashKey
     * @param chatLog   聊天记录
     */
    public void saveHash(String key, String hashField, String chatLog) {
        stringRedisTemplate.opsForHash().put(key, hashField, chatLog);
    }

    /**
     * @param key       key
     * @param hashField hashKey
     */
    public String getHash(String key, String hashField) {
        Object object = stringRedisTemplate.opsForHash().get(key, hashField);
        return object == null ? null : object.toString();
    }

    /**
     * @param key key
     */
    public Map<String, String> getHashAll(String key) {
        Map<Object, Object> map = stringRedisTemplate.opsForHash().entries(key);
        Map<String, String> stringMap = new HashMap<>();
        //map为空返回空值
        if (map.isEmpty()) {
            return stringMap;
        }
        //遍历数据进行转换
        for (Map.Entry<Object, Object> entry : map.entrySet()) {
            if (entry.getKey() instanceof String && entry.getValue() instanceof String) {
                stringMap.put((String) entry.getKey(), (String) entry.getValue());
            }
        }
        return stringMap;
    }

    /**
     * @param key key
     */
    public List<String> getHashAllToList(String key) {
        Collection<Object> values = stringRedisTemplate.opsForHash().entries(key).values();
        List<String> result = new ArrayList<>();
        //map为空返回空值
        if (values.isEmpty()) {
            return result;
        }
        //遍历数据进行转换
        for (Object object : values) {
            result.add(object.toString());
        }
        return result;
    }

    /**
     * @param key        key
     * @param hashFields hashKey
     */
    public void delHash(String key, List<String> hashFields) {
        stringRedisTemplate.opsForHash().delete(key, hashFields.toArray());
    }
}
