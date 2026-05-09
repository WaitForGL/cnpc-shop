package com.cnpc.shop.standardcommodity.util;

import com.cnpc.shop.standardcommodity.anno.FillEmptyField;
import org.springframework.util.ReflectionUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

public class FillRequestDTOUtil {
    private FillRequestDTOUtil() {}

    public static void convertNullToEmptyString(Object obj) {
        if (obj == null) {
            return;
        }
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            Annotation[] annotations = field.getAnnotations();
            for (Annotation annotation : annotations) {
                if (annotation.annotationType().equals(FillEmptyField.class)) {
                    if (field.getType() == String.class) {
                        ReflectionUtils.makeAccessible(field);
                        try {
                            if (field.get(obj) == null) {
                                field.set(obj, "");
                            }
                        } catch (IllegalAccessException e) {
                            e.printStackTrace();
                        }
                    }
                    break;
                }
            }
        }
    }
}
