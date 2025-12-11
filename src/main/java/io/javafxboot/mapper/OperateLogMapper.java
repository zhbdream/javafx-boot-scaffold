package io.javafxboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.javafxboot.entity.OperateLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 Mapper
 *
 * @author ceadeal
 * @date 2024
 */
@Mapper
public interface OperateLogMapper extends BaseMapper<OperateLog> {
}

