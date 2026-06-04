package io.javafxboot.ssh.model;

import lombok.Data;

@Data
public class SshExecResult {

    private Long serverId;
    private String serverName;
    private String host;
    private boolean success;
    private String output;
    private String errorMessage;
    private long costMs;
}
