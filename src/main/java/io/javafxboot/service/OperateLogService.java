package io.javafxboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import io.javafxboot.entity.OperateLog;

import java.time.LocalDateTime;
import java.util.List;

public interface OperateLogService extends IService<OperateLog> {

    void saveLog(OperateLog operateLog);

    void saveLogAsync(OperateLog operateLog);

    IPage<OperateLog> pageQuery(String username, String module, Integer status,
                                LocalDateTime startTime, LocalDateTime endTime,
                                int pageNum, int pageSize);

    List<OperateLog> listForExport(String username, String module, Integer status,
                                   LocalDateTime startTime, LocalDateTime endTime, int limit);
}
