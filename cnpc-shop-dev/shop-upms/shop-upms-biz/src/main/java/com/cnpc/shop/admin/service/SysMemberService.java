package com.cnpc.shop.admin.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.GroupDeptDTO;
import com.cnpc.shop.admin.api.dto.SaveSysMemberDTO;
import com.cnpc.shop.admin.api.dto.SysMemberDTO;
import com.cnpc.shop.admin.api.entity.SysMember;
import com.cnpc.shop.admin.api.vo.GroupDeptOrUserVO;
import com.cnpc.shop.admin.api.vo.SysMemberVO;

import java.util.List;

/**
 * 用户组成员表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
public interface SysMemberService extends IService<SysMember> {


    /**
     * 根据用户组id查询用户组内成员和部门
     * @param page              分页参数
     * @param sysMemberDTO      用户组DTO
     * @return                  分页后的数据
     */
    IPage<SysMember> getGroup(Page<SysMember> page, SysMemberDTO sysMemberDTO);

    /**
     * 移除用户组内成员
     * @param id    id集合
     * @return      Boolean
     */
    Boolean deleteUserOrUpdate(List<String> id);

    /**
     * 通过id获得用户组部门集合
     * @param id    用户组id
     * @return      用户组部门集合
     */
    List<GroupDeptDTO> getGroupDeptList(String id);

    /**
     * 通过id查询用户组内成员信息
     * @param id  用户组id
     * @return R
     */
    SysMemberVO getSysMemberById(String id);

    /**
     * 新增用户组成员
     * @param saveSysMemberDTO 用户组成员DTO
     * @return                  Boolean
     */
    Boolean saveGroupUserOrDept(SaveSysMemberDTO saveSysMemberDTO);

    /**
     * 统计用户组内部门人数和部门数
     * @param id    用户组id
     * @return      组内部门人数和部门数
     */
    GroupDeptOrUserVO statisticsDeptOrUser(String id);
}
