package com.cnpc.shop.purchaseorder.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
@Getter
public enum UnitPlateEnum {

    PLATE_GROUP_COMPANY("1集团公司", "中国石油天然气集团公司"),
    PLATE_SPECIALIZED_COMPANY("2专业公司","油气和新能源分公司|炼化新材料|中国石油销售分公司|天然气销售（昆仑能源）|中油国际|国际事业（中联油）|中油技服|中油工程|中油资本|昆仑资本|昆仑制造"),
    PLATE_OIL_AND_GAS_NEW_ENERGY("3油气新能源板块","大庆油田|辽河油田|长庆油田|塔里木油田|新疆油田|西南油气田|吉林油田|大港油田|青海油田|华北油田|吐哈油田|冀东油田|玉门油田|浙江油田|煤层气|南方油田|储气库|中油国际管道|勘探院|深圳院"),
    PLATE_NEW_MATERIALS_FOR_REFINING("4炼化新材料板块","大庆石化|吉林石化|抚顺石化|辽阳石化|兰州石化|独山子石化|乌鲁木齐石化|宁夏石化|大连石化|大连西太|锦州石化|锦西石化|大庆炼化|哈尔滨石化|广西石化|四川石化|广东石化|云南石化|蓝海新材料|大港石化|华北石化|呼和浩特石化|辽河石化|长庆石化|克拉玛依石化|庆阳石化|燃料油|润滑油|化工销售运营中心|东北化工销售|西北化工销售|华东化工销售|华南化工销售|西南化工销售|华北化工销售|东北销售|西北销售|昆仑好客|北京销售|上海销售|湖北销售|广东销售|云南销售|辽宁销售|吉林销售|黑龙江销售|天津销售|河北销售|山西销售|内蒙古销售|陕西销售|甘肃销售|青海销售|宁夏销售|新疆销售|重庆销售|四川销售|贵州销售|西藏销售|江苏销售|浙江销售|安徽销售|福建销售|江西销售|山东销售|河南销售|湖南销售|广西销售|海南销售|石化院|上海新材料院"),
    PLATE_SUPPORT_SERVICES("5支持服务板块","西部钻探|长城钻探|渤海钻探|川庆钻探|东方物探|中油测井|海洋工程|管道局|工程建设|寰球工程|昆仑工程|北京项目管理|中油技开|宝石机械|宝石管业|济柴动力|渤海装备|规划总院（数智研究院）|经研院|工程院|安环院|工程材料研究院|昆仑数智|离退休职工管理中心|咨询中心|管干院（卓越院）|出版社|石油报社|审计中心|物资采购中心|共享运营|昆仑物流|华油集团|石油学会|石油企协|新能源汽车充电业务"),
    PLATE_CAPITAL_FINANCE("6资本金融板块","财务公司|昆仑银行|昆仑信托|昆仑金融租赁|专属保险公司|中意财产|中意人寿|养老资产管理|昆仑保险经纪");

    private String plate;

    private String deptName;

    UnitPlateEnum(String plate, String deptName) {
        this.plate = plate;
        this.deptName = deptName;
    }

    /**
     * 根据deptName 得到对应的Plate描述
     *
     * @param deptName 单位名称
     * @return 板块名称
     */
    public static String getPlateByDeptName(String deptName) {
        String result = null;
        for (UnitPlateEnum unit : UnitPlateEnum.values()) {
            if (unit.getDeptName().contains(deptName)) {
                result = unit.getPlate();
                break;
            }
        }
        return result;
    }
}
