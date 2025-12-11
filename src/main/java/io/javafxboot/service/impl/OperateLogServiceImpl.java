package io.javafxboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.entity.OperateLog;
import io.javafxboot.mapper.OperateLogMapper;
import io.javafxboot.service.OperateLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Service
public class OperateLogServiceImpl extends ServiceImpl<OperateLogMapper, OperateLog> implements OperateLogService {
    
    @Override
    public void saveLog(OperateLog operateLog) {
        try {
            if (operateLog.getOperateTime() == null) {
                operateLog.setOperateTime(java.time.LocalDateTime.now());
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
}

