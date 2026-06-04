package io.javafxboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.javafxboot.entity.SshServer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SshServerMapper extends BaseMapper<SshServer> {
}
