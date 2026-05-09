package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2026/1/15 14:47
 * @description: 商品交易额统计汇总vo
 */
@Getter
@Setter
@ToString
public class GrossMerchandiseVolumeSumVO {

    @ApiModelProperty(value = "分页结果")
    private Page<GrossMerchandiseVolumeVO> resultPage;

    @ApiModelProperty(value = "商品交易额-合计")
    private BigDecimal merchandiseVolumeSum;

    @ApiModelProperty(value = "商品交易额当前月-合计")
    private BigDecimal merchandiseVolumeCurrentSum;
}
