package io.javafxboot.ssh.service;

import com.jcraft.jsch.ChannelShell;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import io.javafxboot.entity.SshServer;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.ssh.model.SshExecResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Slf4j
@Service
public class SshConnectionService {

    @Value("${app.ssh.connect-timeout-ms:10000}")
    private int connectTimeoutMs;

    @Value("${app.ssh.command-timeout-ms:30000}")
    private int commandTimeoutMs;

    @Autowired
    private SshServerService sshServerService;

    public Session connect(SshServer server) throws JSchException {
        JSch jsch = new JSch();
        if (SshServerService.AUTH_KEY.equals(server.getAuthType())) {
            String privateKey = sshServerService.resolvePrivateKey(server);
            if (!StringUtils.hasText(privateKey)) {
                throw new BusinessException("服务器私钥未配置");
            }
            String passphrase = sshServerService.resolvePassphrase(server);
            if (StringUtils.hasText(passphrase)) {
                jsch.addIdentity("server-key-" + server.getId(), privateKey.getBytes(StandardCharsets.UTF_8),
                        null, passphrase.getBytes(StandardCharsets.UTF_8));
            } else {
                jsch.addIdentity("server-key-" + server.getId(), privateKey.getBytes(StandardCharsets.UTF_8),
                        null, null);
            }
        }

        Session session = jsch.getSession(server.getUsername(), server.getHost(),
                server.getPort() == null ? 22 : server.getPort());
        if (SshServerService.AUTH_PASSWORD.equals(server.getAuthType())) {
            String password = sshServerService.resolvePassword(server);
            if (!StringUtils.hasText(password)) {
                throw new BusinessException("服务器密码未配置");
            }
            session.setPassword(password);
        }

        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        session.setTimeout(connectTimeoutMs);
        session.connect(connectTimeoutMs);
        return session;
    }

    public String testConnection(SshServer server) {
        Session session = null;
        try {
            session = connect(server);
            return "连接成功";
        } catch (Exception e) {
            log.warn("SSH 连接测试失败: {}@{} - {}", server.getUsername(), server.getHost(), e.getMessage());
            throw new BusinessException("连接失败: " + e.getMessage());
        } finally {
            disconnectQuietly(session);
        }
    }

    public SshExecResult execCommand(SshServer server, String command) {
        long start = System.currentTimeMillis();
        SshExecResult result = new SshExecResult();
        result.setServerId(server.getId());
        result.setServerName(server.getName());
        result.setHost(server.getHost());

        Session session = null;
        try {
            session = connect(server);
            ByteArrayOutputStream stdout = new ByteArrayOutputStream();
            ByteArrayOutputStream stderr = new ByteArrayOutputStream();
            com.jcraft.jsch.ChannelExec channel = (com.jcraft.jsch.ChannelExec) session.openChannel("exec");
            channel.setCommand(command);
            channel.setInputStream(null);
            channel.setErrStream(stderr);
            InputStream in = channel.getInputStream();
            channel.connect(connectTimeoutMs);
            readAll(in, stdout, commandTimeoutMs);
            long deadline = System.currentTimeMillis() + commandTimeoutMs;
            while (!channel.isClosed() && System.currentTimeMillis() < deadline) {
                Thread.sleep(50);
            }
            int exitCode = channel.getExitStatus();
            channel.disconnect();

            String out = stdout.toString(StandardCharsets.UTF_8.name());
            String err = stderr.toString(StandardCharsets.UTF_8.name());
            result.setSuccess(exitCode == 0 || StringUtils.hasText(out));
            result.setOutput(StringUtils.hasText(out) ? out : err);
            if (exitCode != 0 && StringUtils.hasText(err)) {
                result.setErrorMessage("exit=" + exitCode + ": " + err.trim());
            }
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            log.warn("SSH 命令执行失败: {}@{} cmd={}", server.getUsername(), server.getHost(), command, e);
        } finally {
            result.setCostMs(System.currentTimeMillis() - start);
            disconnectQuietly(session);
        }
        return result;
    }

    public ChannelShell openShell(SshServer server) throws JSchException {
        Session session = connect(server);
        ChannelShell channel = (ChannelShell) session.openChannel("shell");
        channel.setPtyType("xterm");
        channel.setPty(true);
        channel.connect(connectTimeoutMs);
        return channel;
    }

    public void disconnectQuietly(Session session) {
        if (session != null && session.isConnected()) {
            try {
                session.disconnect();
            } catch (Exception ignored) {
                // ignore
            }
        }
    }

    public void disconnectQuietly(ChannelShell channel) {
        if (channel == null) {
            return;
        }
        try {
            Session session = channel.getSession();
            if (channel.isConnected()) {
                channel.disconnect();
            }
            disconnectQuietly(session);
        } catch (Exception ignored) {
            // ignore
        }
    }

    private void readAll(InputStream in, ByteArrayOutputStream out, long timeoutMs) throws IOException, InterruptedException {
        byte[] buffer = new byte[4096];
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            while (in.available() > 0) {
                int len = in.read(buffer);
                if (len <= 0) {
                    break;
                }
                out.write(buffer, 0, len);
            }
            if (in.available() == 0) {
                Thread.sleep(50);
            }
        }
    }

    public static class ShellSession {
        private final ChannelShell channel;
        private final InputStream inputStream;
        private final OutputStream outputStream;

        public ShellSession(ChannelShell channel) throws IOException {
            this.channel = channel;
            this.inputStream = channel.getInputStream();
            this.outputStream = channel.getOutputStream();
        }

        public ChannelShell getChannel() {
            return channel;
        }

        public InputStream getInputStream() {
            return inputStream;
        }

        public OutputStream getOutputStream() {
            return outputStream;
        }

        public boolean isConnected() {
            return channel != null && channel.isConnected();
        }
    }

    public ShellSession openInteractiveShell(SshServer server) throws JSchException, IOException {
        ChannelShell channel = openShell(server);
        return new ShellSession(channel);
    }
}
