package io.javafxboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.javafxboot.entity.OperateLog;

/**
 * 操作日志服务接口
 *
 * @author ceadeal
 * @date 2024
 */
public interface OperateLogService extends IService<OperateLog> {
    
    /**
     * 保存操作日志
     *
     * @param operateLog 操作日志
     */
    void saveLog(OperateLog operateLog);
    
    /**
     * 异步保存操作日志
     *
     * @param operateLog 操作日志
     */
    void saveLogAsync(OperateLog operateLog);
}

