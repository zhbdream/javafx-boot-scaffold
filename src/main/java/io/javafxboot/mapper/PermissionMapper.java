package io.javafxboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.javafxboot.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
}
