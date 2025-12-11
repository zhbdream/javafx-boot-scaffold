package io.javafxboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志实体
 *
 * @author ceadeal
 * @date 2024
 */
@Data
@TableName("sys_operate_log")
public class OperateLog implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 操作模块
     */
    private String module;
    
    /**
     * 操作类型（INSERT, UPDATE, DELETE, SELECT, EXPORT, IMPORT等）
     */
    private String operateType;
    
    /**
     * 操作方法
     */
    private String method;
    
    /**
     * 请求参数
     */
    private String requestParam;
    
    /**
     * 返回结果
     */
    private String responseResult;
    
    /**
     * 操作IP
     */
    private String ip;
    
    /**
     * 操作地点
     */
    private String location;
    
    /**
     * 操作状态（0-失败，1-成功）
     */
    private Integer status;
    
    /**
     * 错误信息
     */
    private String errorMsg;
    
    /**
     * 操作时间
     */
    private LocalDateTime operateTime;
    
    /**
     * 耗时（毫秒）
     */
    private Long costTime;
}

