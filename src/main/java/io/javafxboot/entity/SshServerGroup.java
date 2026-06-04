package io.javafxboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ssh_server_group")
public class SshServerGroup {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String groupName;

    private String description;

    private Integer sortOrder;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
