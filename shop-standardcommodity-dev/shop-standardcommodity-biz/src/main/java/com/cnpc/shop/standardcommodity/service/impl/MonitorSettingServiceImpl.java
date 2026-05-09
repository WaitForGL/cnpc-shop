package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.MonitorSetting;
import com.cnpc.shop.standardcommodity.mapper.MonitorSettingMapper;
import com.cnpc.shop.standardcommodity.service.MonitorSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 调价监测设置
 *
 * @author yangmingquan
 * @date 2024-12-13 15:44:02
 */
@Service
@RequiredArgsConstructor
public class MonitorSettingServiceImpl extends ServiceImpl<MonitorSettingMapper, MonitorSetting> implements MonitorSettingService {

}
