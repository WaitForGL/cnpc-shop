package com.cnpc.shop.standardcommodity.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.cnpc.shop.standardcommodity.util.ImportBaseEntity;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.validator.HibernateValidator;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * @author zjw
 */
public class ExcelBatchReadPlusListener<T extends ImportBaseEntity> implements ReadListener<T> {
    //批次读取数量
    public static final int BATCH_COUNT = 2000;

    //有效数据
    private List<T> cachedDataList;

    //错误数据列表
    @Getter
    private List<T> errorDataList = new ArrayList<>();

    private final Consumer<List<T>> consumer ;

    // 校验器
    private final Validator validator;

    public ExcelBatchReadPlusListener(Consumer<List<T>> consumer) {
        this.cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
        this.consumer = consumer;

        try (ValidatorFactory factory = Validation.byProvider(HibernateValidator.class)
                .configure()
                // 收集所有错误
                .failFast(false)
                .buildValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        validateData(data, context.readRowHolder().getRowIndex() + 1);
        if (this.cachedDataList.size() >= BATCH_COUNT) {
            this.consumer.accept(this.cachedDataList);
            this.cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
        }

    }

    private void validateData(T data, int rowNum) {
        Set<ConstraintViolation<T>> validates = validator.validate(data);
        data.setRowNum(rowNum);
        if (!validates.isEmpty()) {
            StringBuilder message = new StringBuilder();
            for (ConstraintViolation<T> validate : validates) {
                message.append(validate.getMessage()).append(";");
            }
            data.setErrorMsg(message.toString());
            errorDataList.add(data);
        } else {
            cachedDataList.add(data);
        }


    }


    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (CollectionUtils.isNotEmpty(this.cachedDataList)) {
            this.consumer.accept(this.cachedDataList);
        }

    }


}
