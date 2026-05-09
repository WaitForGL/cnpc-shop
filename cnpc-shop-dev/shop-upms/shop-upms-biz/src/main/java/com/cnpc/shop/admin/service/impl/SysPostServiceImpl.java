package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.EnumUtils;
import com.cnpc.shop.admin.api.dto.SysPostExportDTO;

import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.common.ExcelUtil;
import com.cnpc.shop.admin.mapper.SysPostMapper;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.service.SysPostService;
import com.cnpc.shop.common.data.datascope.DataScope;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 岗位表
 *
 * @author yangmingquan
 * @date 2021-09-26 16:26:26
 */
@Service
@AllArgsConstructor
@Slf4j
public class SysPostServiceImpl extends ServiceImpl<SysPostMapper, SysPost> implements SysPostService {

	private final SysPostMapper sysPostMapper;

	private final Sequence sequence;
	private final SysUserMapper userMapper;
	@Override
	public IPage getSysPostPage(Page page, SysPost sysPost) {
		Integer tenantId = SecurityUtils.getUser().getTenantId();
		IPage<SysPost> sysPostPage = sysPostMapper.getSysPostPage(page, sysPost, tenantId.toString(), new DataScope());
		List<SysPost> records = sysPostPage.getRecords();
		for(SysPost list:records){
			if (StrUtil.isNotBlank(list.getCreatedBy())) {
				SysUser user = userMapper.selectOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, list.getCreatedBy()));
				list.setCreatedBy(ObjectUtil.isNotEmpty(user) ? user.getFullname() : "");
			}
		}
		return sysPostPage;
	}

	@Override
	public List<SysPost> getSysPostList(String postIdentification) {
		List<SysPost> sysPosts = sysPostMapper.selectList(Wrappers.<SysPost>lambdaQuery().eq(SysPost::getPostIdentification,postIdentification));
		return sysPosts;
	}

	@Override
	public SysPost getDetail(Long id) {
		SysPost sysPost = this.sysPostMapper.selectById(id);
		if (StrUtil.isNotBlank(sysPost.getCreatedBy())) {
			SysUser user = userMapper.selectOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, sysPost.getCreatedBy()));
			sysPost.setCreatedBy(ObjectUtil.isNotEmpty(user) ? user.getFullname() : "");
		}
		return sysPost;
	}

	@Override
	public List<SysPost> getList(SysPost sysPost,Integer tenantId) {
		List<SysPost> list = this.sysPostMapper.getList(sysPost, tenantId.toString());
		for(SysPost li:list){
			if (StrUtil.isNotBlank(li.getCreatedBy())) {
				SysUser user = userMapper.selectOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, li.getCreatedBy()));
				li.setCreatedBy(ObjectUtil.isNotEmpty(user) ? user.getFullname() : "");
			}

		}
		return list;
	}

	@Override
	public String insertSysPost(SysPost sysPost) {
		Integer tenantId = SecurityUtils.getUser().getTenantId();
		SysPost sysPost2 = new SysPost();
		sysPost2.setPostName(sysPost.getPostName());
		List<SysPost> list = this.sysPostMapper.getListByPostName(sysPost2, tenantId.toString());
		if(list.size()<=0){
			SysPost sysPost1 = new SysPost();
			BeanUtil.copyProperties(sysPost,sysPost1);
			sysPost1.setPostCode(EnumUtils.TITLE_GW.getCode()+sequence.nextNo());
			sysPost1.setCreatedTime(LocalDateTime.now());
			String username = SecurityUtils.getUser().getUsername();
			sysPost1.setCreatedBy(username);

			if(null != sysPost1){

				this.sysPostMapper.insert(sysPost1);
				return "新增成功";
			}else{
				log.info("新增信息 : {}", JSON.toJSONString(sysPost1));
				return "新增失败";
			}
		}else{
			return "该岗位名称已存在，请重新输入";
		}


	}

	@Override
	public void sysPostExcelExport(HttpServletResponse response, SysPostExportDTO sysPostExportDTO) {
		Integer tenantId = SecurityUtils.getUser().getTenantId();
		sysPostExportDTO.setTenantId(tenantId);
		List<SysPostExportDTO> list = this.sysPostMapper.qrySysPostExcelLists(sysPostExportDTO);
		list.forEach(info -> {
			if (StrUtil.isNotBlank(info.getCreatedBy())) {
				SysUser user = userMapper.selectOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, info.getCreatedBy()));
				info.setCreatedBy(ObjectUtil.isNotEmpty(user) ? user.getFullname() : "");
			}
		});
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		String time = sdf.format(new Date());

		time = time.replaceAll("-", "".replaceAll(":", "").replaceAll(" ", ""));

		String fileName = "供应商" + time + ".xls";
		String sheetName = "供应商信息";

		try {
			ExcelUtil.writeExcel(response, list, fileName, sheetName, new SysPostExportDTO());
		} catch (Exception e) {
			log.error("导出异常" + e.getMessage());
		}
	}

	@Override
	public String updateSysPost(Long id) {

		try {
			SysPost sysPost = this.sysPostMapper.selectById(id);

			if(null !=sysPost){
				SysUser sysUser = new SysUser();
				sysUser.setPostCode(sysPost.getPostCode());
				List<SysUser> sysUsers = userMapper.queryUserInfoByPostCode(sysUser);
				if(null !=sysUsers && sysUsers.size()>0){
					return "当前岗位下关联了用户，此岗位不能删除";
				}else{
					int i = sysPostMapper.updateSysPost(id);
					if(i>0){
						return "删除成功";
					}else{
						return "删除失败";
					}
				}

			}

		}catch (Exception e){
			log.error("" + e.getMessage());
		}
		return null;
	}

	@Override
	public List<SysPost> getSysPostByUserName(String userName) {
		return this.sysPostMapper.getSysPostByUserName(userName);
	}
}
