package com.cnpc.shop.notify.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.notify.dto.NoticeDTO;
import com.cnpc.shop.notify.query.NoticeQuery;
import com.cnpc.shop.notify.service.PrivateMessageService;
import com.cnpc.shop.notify.vo.AppNoticeInfo;
import com.cnpc.shop.notify.vo.AppNoticeListVO;
import com.cnpc.shop.notify.vo.NoticePushDataVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @Author Created By JingWen.Zhang
 * @Description
 * @Date Created in 2022/9/27 16:52
 * @Modified By
 */

@RestController
@AllArgsConstructor
@RequestMapping("/appNotice" )
@Api(value = "appNotice", tags = "app公告通知控制层")
public class AppNoticeController {

    private PrivateMessageService privateMessageService;



}
