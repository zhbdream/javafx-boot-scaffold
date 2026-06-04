package io.javafxboot.ssh.service;

import io.javafxboot.entity.SshServer;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.ssh.model.PortScanResult;
import io.javafxboot.ssh.model.SshExecResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
@Service
public class PortScanService {

    private static final int SOCKET_TIMEOUT_MS = 3000;
    private static final int MAX_PORTS = 500;
    private static final int MAX_PARALLEL = 12;

    @Autowired
    private SshConnectionService sshConnectionService;

    public List<PortScanResult> scanPorts(List<SshServer> servers, List<Integer> ports, boolean viaSsh) {
        if (servers == null || servers.isEmpty()) {
            return Collections.emptyList();
        }
        if (ports == null || ports.isEmpty()) {
            ports = Collections.singletonList(3001);
        }

        List<Callable<PortScanResult>> tasks = new ArrayList<>();
        for (SshServer server : servers) {
            for (int port : ports) {
                final SshServer target = server;
                final int targetPort = port;
                tasks.add(() -> viaSsh ? scanViaSsh(target, targetPort) : scanViaSocket(target, targetPort));
            }
        }

        int poolSize = Math.min(MAX_PARALLEL, Math.max(1, tasks.size()));
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<PortScanResult> results = new ArrayList<>(tasks.size());
        try {
            List<Future<PortScanResult>> futures = pool.invokeAll(tasks);
            for (Future<PortScanResult> future : futures) {
                try {
                    results.add(future.get());
                } catch (Exception e) {
                    log.warn("端口检测任务失败", e);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("端口检测被中断");
        } finally {
            pool.shutdown();
        }
        return results;
    }

    /**
     * 解析端口列表，支持：3001 / 80,443,3001 / 3000-3010 / 80,443,3000-3005
     */
    public List<Integer> parsePorts(String portsText) {
        Set<Integer> portSet = new LinkedHashSet<>();
        if (!StringUtils.hasText(portsText)) {
            portSet.add(3001);
            return new ArrayList<>(portSet);
        }

        for (String part : portsText.split("[,;\\s]+")) {
            if (!StringUtils.hasText(part)) {
                continue;
            }
            String token = part.trim();
            if (token.contains("-")) {
                addPortRange(portSet, token);
            } else {
                addSinglePort(portSet, token);
            }
            if (portSet.size() > MAX_PORTS) {
                throw new BusinessException("端口数量超过上限 " + MAX_PORTS + "，请缩小范围");
            }
        }

        if (portSet.isEmpty()) {
            portSet.add(3001);
        }
        return new ArrayList<>(portSet);
    }

    private void addPortRange(Set<Integer> portSet, String rangeText) {
        String[] parts = rangeText.split("-", 2);
        if (parts.length != 2) {
            throw new BusinessException("端口范围格式错误: " + rangeText);
        }
        int start = parsePortNumber(parts[0].trim(), rangeText);
        int end = parsePortNumber(parts[1].trim(), rangeText);
        if (start > end) {
            int tmp = start;
            start = end;
            end = tmp;
        }
        if (end - start + 1 > MAX_PORTS) {
            throw new BusinessException("单次范围最多 " + MAX_PORTS + " 个端口");
        }
        for (int port = start; port <= end; port++) {
            portSet.add(port);
            if (portSet.size() > MAX_PORTS) {
                throw new BusinessException("端口数量超过上限 " + MAX_PORTS);
            }
        }
    }

    private void addSinglePort(Set<Integer> portSet, String token) {
        portSet.add(parsePortNumber(token, token));
    }

    private int parsePortNumber(String text, String original) {
        try {
            int port = Integer.parseInt(text);
            if (port <= 0 || port > 65535) {
                throw new BusinessException("端口无效: " + original);
            }
            return port;
        } catch (NumberFormatException e) {
            throw new BusinessException("端口格式错误: " + original);
        }
    }

    private PortScanResult scanViaSsh(SshServer server, int port) {
        PortScanResult result = baseResult(server, port);
        String cmd = "ss -tln 2>/dev/null | grep -E ':"
                + port + "([^0-9]|$)' || netstat -tln 2>/dev/null | grep -E ':"
                + port + "([^0-9]|$)' || (command -v nc >/dev/null && nc -z -w2 127.0.0.1 "
                + port + " && echo OPEN || echo CLOSED)";
        SshExecResult exec = sshConnectionService.execCommand(server, cmd);
        result.setSuccess(exec.isSuccess() || StringUtils.hasText(exec.getOutput()));
        if (!result.isSuccess() && StringUtils.hasText(exec.getErrorMessage())) {
            result.setErrorMessage(exec.getErrorMessage());
            result.setOpen(false);
            result.setDetail("检测失败");
            return result;
        }
        String output = exec.getOutput() == null ? "" : exec.getOutput();
        boolean open = output.toUpperCase().contains("OPEN")
                || output.contains(":" + port + " ")
                || output.contains(":" + port + "\t")
                || output.matches("(?s).*" + port + ".*LISTEN.*");
        result.setOpen(open);
        result.setDetail(open ? "端口监听中" : "未检测到监听");
        return result;
    }

    private PortScanResult scanViaSocket(SshServer server, int port) {
        PortScanResult result = baseResult(server, port);
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(server.getHost(), port), SOCKET_TIMEOUT_MS);
            result.setSuccess(true);
            result.setOpen(true);
            result.setDetail("TCP 连通");
        } catch (Exception e) {
            result.setSuccess(true);
            result.setOpen(false);
            result.setDetail("TCP 不可达");
        }
        return result;
    }

    private PortScanResult baseResult(SshServer server, int port) {
        PortScanResult result = new PortScanResult();
        result.setServerId(server.getId());
        result.setServerName(server.getName());
        result.setHost(server.getHost());
        result.setPort(port);
        return result;
    }
}
