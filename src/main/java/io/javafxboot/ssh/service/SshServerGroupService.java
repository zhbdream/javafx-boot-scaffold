package io.javafxboot.ssh.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.annotation.Log;
import io.javafxboot.entity.SshServerGroup;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.mapper.SshServerGroupMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SshServerGroupService extends ServiceImpl<SshServerGroupMapper, SshServerGroup> {

    public List<SshServerGroup> listEnabledGroups() {
        LambdaQueryWrapper<SshServerGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SshServerGroup::getStatus, 1)
                .orderByAsc(SshServerGroup::getSortOrder)
                .orderByAsc(SshServerGroup::getId);
        return list(wrapper);
    }

    public List<SshServerGroup> listAllGroups() {
        LambdaQueryWrapper<SshServerGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SshServerGroup::getSortOrder).orderByAsc(SshServerGroup::getId);
        return list(wrapper);
    }

    @Log(module = "SSH分组", operateType = "INSERT", saveRequestParam = false)
    public void createGroup(SshServerGroup group) {
        validateGroup(group, true);
        group.setStatus(group.getStatus() == null ? 1 : group.getStatus());
        group.setSortOrder(group.getSortOrder() == null ? 0 : group.getSortOrder());
        group.setCreateTime(LocalDateTime.now());
        group.setUpdateTime(LocalDateTime.now());
        save(group);
    }

    @Log(module = "SSH分组", operateType = "UPDATE", saveRequestParam = false)
    public void updateGroup(SshServerGroup group) {
        if (group.getId() == null) {
            throw new BusinessException("分组 ID 不能为空");
        }
        validateGroup(group, false);
        group.setUpdateTime(LocalDateTime.now());
        updateById(group);
    }

    @Log(module = "SSH分组", operateType = "DELETE")
    public void deleteGroup(Long id) {
        if (id == null) {
            throw new BusinessException("分组 ID 不能为空");
        }
        removeById(id);
    }

    private void validateGroup(SshServerGroup group, boolean creating) {
        if (group == null || !StringUtils.hasText(group.getGroupName())) {
            throw new BusinessException("分组名称不能为空");
        }
        LambdaQueryWrapper<SshServerGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SshServerGroup::getGroupName, group.getGroupName().trim());
        if (!creating && group.getId() != null) {
            wrapper.ne(SshServerGroup::getId, group.getId());
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("分组名称已存在");
        }
        group.setGroupName(group.getGroupName().trim());
    }
}
