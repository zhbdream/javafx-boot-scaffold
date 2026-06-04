package io.javafxboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.entity.OperateLog;
import io.javafxboot.mapper.OperateLogMapper;
import io.javafxboot.service.OperateLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OperateLogServiceImpl extends ServiceImpl<OperateLogMapper, OperateLog> implements OperateLogService {

    private static final int DEFAULT_EXPORT_LIMIT = 5000;

    @Override
    public void saveLog(OperateLog operateLog) {
        try {
            if (operateLog.getOperateTime() == null) {
                operateLog.setOperateTime(LocalDateTime.now());
            }
            this.save(operateLog);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }

    @Override
    @Async("taskExecutor")
    public void saveLogAsync(OperateLog operateLog) {
        saveLog(operateLog);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "操作日志", operateType = "SELECT", saveRequestParam = false)
    public IPage<OperateLog> pageQuery(String username, String module, Integer status,
                                       LocalDateTime startTime, LocalDateTime endTime,
                                       int pageNum, int pageSize) {
        LambdaQueryWrapper<OperateLog> wrapper = buildQueryWrapper(username, module, status, startTime, endTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @io.javafxboot.annotation.Log(module = "操作日志", operateType = "EXPORT", saveRequestParam = false)
    public List<OperateLog> listForExport(String username, String module, Integer status,
                                          LocalDateTime startTime, LocalDateTime endTime, int limit) {
        int maxRows = limit <= 0 ? DEFAULT_EXPORT_LIMIT : Math.min(limit, DEFAULT_EXPORT_LIMIT);
        LambdaQueryWrapper<OperateLog> wrapper = buildQueryWrapper(username, module, status, startTime, endTime);
        wrapper.last("LIMIT " + maxRows);
        return list(wrapper);
    }

    private LambdaQueryWrapper<OperateLog> buildQueryWrapper(String username, String module, Integer status,
                                                             LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<OperateLog> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(username)) {
            wrapper.like(OperateLog::getUsername, username.trim());
        }
        if (StrUtil.isNotBlank(module)) {
            wrapper.like(OperateLog::getModule, module.trim());
        }
        if (status != null) {
            wrapper.eq(OperateLog::getStatus, status);
        }
        if (startTime != null) {
            wrapper.ge(OperateLog::getOperateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(OperateLog::getOperateTime, endTime);
        }
        wrapper.orderByDesc(OperateLog::getOperateTime, OperateLog::getId);
        return wrapper;
    }
}
