package io.javafxboot.ssh.model;

import lombok.Data;

@Data
public class ServerMetrics {

    private Long serverId;
    private String serverName;
    private String host;
    private boolean success;
    private String errorMessage;
    private double cpuUsagePercent;
    private long memTotalMb;
    private long memUsedMb;
    private double memUsagePercent;
    private double diskUsagePercent;
    private String diskDetail;
    private String loadAverage;
    private long uptimeSeconds;
}
