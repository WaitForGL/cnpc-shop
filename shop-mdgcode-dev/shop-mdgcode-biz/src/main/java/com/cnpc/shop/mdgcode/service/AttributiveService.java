package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.importparam.RpaAttributiveImport;
import com.cnpc.shop.mdgcode.entity.Attributive;

import java.io.InputStream;
import java.util.List;

/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
public interface AttributiveService extends IService<Attributive> {

    /**
     * 导入rpa维护的特征数据
     * @param fileUrl 流
     */
    void importAttributiveRpa(String fileUrl);

    /**
     * 清除mdg详情缓存
     */
    void clearAllMdgCodeDetailsCache();

    /**
     * 更新特征与特性值信息
     * @param importList 特性值列表
     */
    void saveAttributiveRpa(List<RpaAttributiveImport> importList);
}
