package io.javafxboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ssh_server")
public class SshServer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;

    private String name;

    private String host;

    private Integer port;

    private String username;

    /** PASSWORD / KEY */
    private String authType;

    /** AES 加密后的密码 */
    private String passwordEnc;

    /** AES 加密后的私钥内容 */
    private String privateKeyEnc;

    /** AES 加密后的私钥口令 */
    private String passphraseEnc;

    private String remark;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String groupName;
}
