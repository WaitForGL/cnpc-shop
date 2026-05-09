package com.cnpc.shop.standardcommodity.util;

import cn.hutool.core.util.ObjectUtil;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import lombok.extern.slf4j.Slf4j;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * @author Created by liu2Yuan
 * @description  计算工具
 * @date Created in 2024/12/5 9:46
 * @modified by ***
 */
@Slf4j
public class CalculateUtil {
    private CalculateUtil() {}
    private static final String ENGINE_JS = "js";

    /**
     * 解析表达式获得计算结果
     * @param expressionStr 表达式
     * @param paramMap  参数
     * @return 计算结果
     */
    public static BigDecimal expressionEvaluate(String expressionStr, Map<String, String> paramMap) {
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName(ENGINE_JS);
        //参数组装
        if(ObjectUtil.isNotEmpty(paramMap)){
            for (Map.Entry<String, String> entry : paramMap.entrySet()) {
                engine.put(entry.getKey(), entry.getValue());
            }
        }
        //执行
        Object result = null;
        try {
            result = engine.eval(expressionStr);
        }catch (Exception e){
            log.info(e.getMessage());
        }
        if(ObjectUtil.isNull(result)){
            throw new ValidateCodeException("运算公式格式有误");
        }
        return new BigDecimal(result.toString()).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 取整计算
     * @param p 参数
     * @return BigDecimal 取整结果
     */
    public static BigDecimal roundingCalculate(BigDecimal p){
        //参考条件
        BigDecimal param10000 = new BigDecimal(10000);
        BigDecimal param1000 = new BigDecimal(1000);
        BigDecimal param100 = new BigDecimal(100);
        BigDecimal param10 = new BigDecimal(10);
        //返回取整结果
        if(p.compareTo(param10000)>=0){
            return p.divide(param100,0,RoundingMode.CEILING).multiply(param100);
        }
        if(p.compareTo(param1000)>=0&&p.compareTo(param10000)<0){
            return p.divide(param10,0,RoundingMode.CEILING).multiply(param10);
        }
        if(p.compareTo(param100)>=0&&p.compareTo(param1000)<0){
            return p.setScale(0,RoundingMode.CEILING);
        }
        if(p.compareTo(param10)>=0&&p.compareTo(param100)<0){
            return p.multiply(param10).setScale(0, RoundingMode.CEILING).divide(param10, 6, RoundingMode.HALF_UP);
        }
        return p;
    }
}
