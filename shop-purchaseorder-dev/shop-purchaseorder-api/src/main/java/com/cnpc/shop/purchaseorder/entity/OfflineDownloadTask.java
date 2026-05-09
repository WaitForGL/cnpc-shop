package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 离线下载任务主表
 *
 * @author yangmingquan
 * @date 2026-01-08 09:22:02
 */
@Data
@TableName("tb_offline_download_task")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "离线下载任务主表")
public class OfflineDownloadTask extends Model<OfflineDownloadTask> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="id")
    private Long id;

    /**
     * 任务编码
     */
    @ApiModelProperty(value="任务编码")
    private String taskCode;

    /**
     * 任务名称
     */
    @ApiModelProperty(value="任务名称")
    private String taskName;

    /**
     * 用户ID
     */
    @ApiModelProperty(value="用户ID")
    private String userId;

    /**
     * 用户名
     */
    @ApiModelProperty(value="用户名")
    private String userName;

    /**
     * 下载业务类型枚举(DownloadTypeEnum)
     */
    @ApiModelProperty(value="下载业务类型枚举(DownloadTypeEnum)")
    private String downloadType;

    /**
     * 请求参数JSON
     */
    @ApiModelProperty(value="请求参数JSON")
    private String requestParams;

    /**
     * 文件名
     */
    @ApiModelProperty(value="文件名")
    private String fileName;

    /**
     * 文件存储路径
     */
    @ApiModelProperty(value="文件存储路径")
    private String filePath;

    /**
     * 文件大小(字节)
     */
    @ApiModelProperty(value="文件大小(字节)")
    private Long fileSize;

    /**
     * 下载链接
     */
    @ApiModelProperty(value="下载链接")
    private String downloadUrl;

    /**
     * 任务状态：INIT-初始化、PROCESSING-处理中、SUCCESS-成功、FAIL-失败、EXPIRED-已过期
     */
    @ApiModelProperty(value="任务状态：INIT-初始化、PROCESSING-处理中、SUCCESS-成功、FAIL-失败、EXPIRED-已过期")
    private String status;

    /**
     * 重试次数
     */
    @ApiModelProperty(value="重试次数")
    private Integer retryCount;

    /**
     * 最大重试次数
     */
    @ApiModelProperty(value="最大重试次数")
    private Integer maxRetryCount;

    /**
     * 失败原因
     */
    @ApiModelProperty(value="失败原因")
    private String failReason;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updateTime;

    /**
     * 过期时间
     */
    @ApiModelProperty(value="过期时间")
    private LocalDateTime expireTime;

    /**
     * 下载次数
     */
    @ApiModelProperty(value="下载次数")
    private Integer downloadCount;

    /**
     * 最后下载时间
     */
    @ApiModelProperty(value="最后下载时间")
    private LocalDateTime lastDownloadTime;

}
