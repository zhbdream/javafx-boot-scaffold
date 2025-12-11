package io.javafxboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限实体类
 *
 * @author ceadeal
 * @date 2024
 */
@Data
@TableName("sys_permission")
public class Permission {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String permissionCode;
    
    private String permissionName;
    
    /**
     * 权限类型：MENU-菜单，BUTTON-按钮，API-接口
     */
    private String permissionType;
    
    private Long parentId;
    
    private String path;
    
    private String icon;
    
    private Integer sortOrder;
    
    private String description;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}

