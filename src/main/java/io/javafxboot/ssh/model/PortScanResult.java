package io.javafxboot.ssh.model;

import lombok.Data;

@Data
public class PortScanResult {

    private Long serverId;
    private String serverName;
    private String host;
    private int port;
    private boolean open;
    private String detail;
    private boolean success;
    private String errorMessage;
}
