package io.javafxboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.javafxboot.entity.Role;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}
