package io.javafxboot.ssh.service;

import io.javafxboot.entity.SshServer;
import io.javafxboot.ssh.model.ServerMetrics;
import io.javafxboot.ssh.model.SshExecResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SshMonitorService {

    private static final Pattern CPU_IDLE_PATTERN = Pattern.compile("([0-9.]+)\\s*id");
    private static final Pattern MEM_PATTERN = Pattern.compile("Mem:\\s+(\\d+)\\s+(\\d+)");
    private static final Pattern LOAD_PATTERN = Pattern.compile("load average:\\s*([0-9.,\\s]+)");
    private static final Pattern UPTIME_SEC_PATTERN = Pattern.compile("up\\s+.*?,(\\s*(\\d+)\\s+days,\\s*)?(\\d+):(\\d+)");
    private static final Pattern DISK_PATTERN = Pattern.compile("(\\d+)%\\s+/(?:\\s|$)");

    @Autowired
    private SshConnectionService sshConnectionService;

    public List<ServerMetrics> collectMetrics(List<SshServer> servers) {
        List<ServerMetrics> list = new ArrayList<>();
        for (SshServer server : servers) {
            list.add(collectOne(server));
        }
        return list;
    }

    public ServerMetrics collectOne(SshServer server) {
        ServerMetrics metrics = new ServerMetrics();
        metrics.setServerId(server.getId());
        metrics.setServerName(server.getName());
        metrics.setHost(server.getHost());

        String cmd = "echo '---CPU---'; top -bn1 | head -5; "
                + "echo '---MEM---'; free -m | head -2; "
                + "echo '---DISK---'; df -h / | tail -1; "
                + "echo '---UPTIME---'; uptime";
        SshExecResult exec = sshConnectionService.execCommand(server, cmd);
        if (!exec.isSuccess() && !StringUtils.hasText(exec.getOutput())) {
            metrics.setSuccess(false);
            metrics.setErrorMessage(StringUtils.hasText(exec.getErrorMessage())
                    ? exec.getErrorMessage() : "采集失败");
            return metrics;
        }

        String output = exec.getOutput() == null ? "" : exec.getOutput();
        metrics.setSuccess(true);
        parseCpu(output, metrics);
        parseMem(output, metrics);
        parseDisk(output, metrics);
        parseLoad(output, metrics);
        return metrics;
    }

    private void parseCpu(String output, ServerMetrics metrics) {
        Matcher matcher = CPU_IDLE_PATTERN.matcher(output);
        if (matcher.find()) {
            try {
                double idle = Double.parseDouble(matcher.group(1));
                metrics.setCpuUsagePercent(Math.max(0, Math.min(100, 100 - idle)));
            } catch (NumberFormatException ignored) {
                metrics.setCpuUsagePercent(0);
            }
        }
    }

    private void parseMem(String output, ServerMetrics metrics) {
        Matcher matcher = MEM_PATTERN.matcher(output);
        if (matcher.find()) {
            long total = Long.parseLong(matcher.group(1));
            long used = Long.parseLong(matcher.group(2));
            metrics.setMemTotalMb(total);
            metrics.setMemUsedMb(used);
            metrics.setMemUsagePercent(total > 0 ? used * 100.0 / total : 0);
        }
    }

    private void parseDisk(String output, ServerMetrics metrics) {
        int diskStart = output.indexOf("---DISK---");
        if (diskStart >= 0) {
            String diskPart = output.substring(diskStart);
            Matcher matcher = DISK_PATTERN.matcher(diskPart);
            if (matcher.find()) {
                metrics.setDiskUsagePercent(Double.parseDouble(matcher.group(1)));
            }
            int lineBreak = diskPart.indexOf('\n', 10);
            if (lineBreak > 0 && lineBreak + 1 < diskPart.length()) {
                metrics.setDiskDetail(diskPart.substring(diskPart.indexOf('\n') + 1).trim().split("\n")[0]);
            }
        }
    }

    private void parseLoad(String output, ServerMetrics metrics) {
        Matcher loadMatcher = LOAD_PATTERN.matcher(output);
        if (loadMatcher.find()) {
            metrics.setLoadAverage(loadMatcher.group(1).trim());
        }
    }
}
