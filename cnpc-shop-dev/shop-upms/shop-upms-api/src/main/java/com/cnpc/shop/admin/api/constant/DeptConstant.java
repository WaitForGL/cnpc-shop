package com.cnpc.shop.admin.api.constant;

/**
 * @author wuzhenyong
 * ClassName:DeptConstant.java
 * date:2021-09-26 14:45
 * Description:	部门相关常量
 */
public class DeptConstant {

	private DeptConstant(){
		throw new IllegalStateException("常量不允许被实例化");
	}

	/**
	 * 类型：1、总公司；2、总公司部门；3、分公司；4、分公司部门
	 */
	public static final String DEPT_TYPE_ONE = "1";
	public static final String DEPT_TYPE_TWO = "2";
	public static final String DEPT_TYPE_THREE = "3";
	public static final String DEPT_TYPE_FOUR = "4";

	/**
	 * 类型：1、总部；2、总部机关；3、机构分类；4、二级单位；5、地区公司；6、机关处室；7、部门小组
	 */
	public static final String DEPT_TYPE_HEADQUARTERS = "1";
	public static final String DEPT_TYPE_HEADQUARTERS_OFFICE = "2";
	public static final String DEPT_TYPE_INSTITUTIONAL_CLASSIFICATION = "3";
	public static final String DEPT_TYPE_SECONDARY_UNIT = "4";
	public static final String DEPT_TYPE_REGIONAL_COMPANIES = "5";
	public static final String DEPT_TYPE_OFFICE_DEPARTMENT = "6";
	public static final String DEPT_TYPE_DEPARTMENTAL_TEAM = "7";

}
