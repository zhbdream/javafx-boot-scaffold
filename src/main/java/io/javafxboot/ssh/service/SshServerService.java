package io.javafxboot.ssh.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.javafxboot.annotation.Log;
import io.javafxboot.entity.SshServer;
import io.javafxboot.entity.SshServerGroup;
import io.javafxboot.exception.BusinessException;
import io.javafxboot.mapper.SshServerMapper;
import io.javafxboot.ssh.util.CredentialEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SshServerService extends ServiceImpl<SshServerMapper, SshServer> {

    public static final String AUTH_PASSWORD = "PASSWORD";
    public static final String AUTH_KEY = "KEY";

    @Autowired
    private CredentialEncryptor credentialEncryptor;

    @Autowired
    private SshServerGroupService sshServerGroupService;

    public List<SshServer> listServers(Long groupId, String keyword) {
        LambdaQueryWrapper<SshServer> wrapper = new LambdaQueryWrapper<>();
        if (groupId != null && groupId > 0) {
            wrapper.eq(SshServer::getGroupId, groupId);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(SshServer::getName, kw)
                    .or().like(SshServer::getHost, kw)
                    .or().like(SshServer::getUsername, kw));
        }
        wrapper.orderByAsc(SshServer::getGroupId).orderByAsc(SshServer::getId);
        List<SshServer> servers = list(wrapper);
        attachGroupNames(servers);
        return servers;
    }

    public List<SshServer> listEnabledServers(Long groupId) {
        LambdaQueryWrapper<SshServer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SshServer::getStatus, 1);
        if (groupId != null && groupId > 0) {
            wrapper.eq(SshServer::getGroupId, groupId);
        }
        wrapper.orderByAsc(SshServer::getGroupId).orderByAsc(SshServer::getId);
        List<SshServer> servers = list(wrapper);
        attachGroupNames(servers);
        return servers;
    }

    public SshServer getServerForConnect(Long id) {
        SshServer server = getById(id);
        if (server == null) {
            throw new BusinessException("服务器不存在");
        }
        if (server.getStatus() != null && server.getStatus() == 0) {
            throw new BusinessException("服务器已禁用");
        }
        return server;
    }

    @Log(module = "SSH服务器", operateType = "INSERT", saveRequestParam = false)
    public void createServer(SshServer server, String plainPassword, String plainPrivateKey, String plainPassphrase) {
        validateServer(server, plainPassword, plainPrivateKey, true);
        applyCredentials(server, plainPassword, plainPrivateKey, plainPassphrase, true);
        server.setStatus(server.getStatus() == null ? 1 : server.getStatus());
        server.setPort(server.getPort() == null ? 22 : server.getPort());
        server.setCreateTime(LocalDateTime.now());
        server.setUpdateTime(LocalDateTime.now());
        save(server);
    }

    @Log(module = "SSH服务器", operateType = "UPDATE", saveRequestParam = false)
    public void updateServer(SshServer server, String plainPassword, String plainPrivateKey, String plainPassphrase) {
        if (server.getId() == null) {
            throw new BusinessException("服务器 ID 不能为空");
        }
        validateServer(server, plainPassword, plainPrivateKey, false);
        applyCredentials(server, plainPassword, plainPrivateKey, plainPassphrase, false);
        server.setPort(server.getPort() == null ? 22 : server.getPort());
        server.setUpdateTime(LocalDateTime.now());
        updateById(server);
    }

    @Log(module = "SSH服务器", operateType = "DELETE")
    public void deleteServer(Long id) {
        if (id == null) {
            throw new BusinessException("服务器 ID 不能为空");
        }
        removeById(id);
    }

    public String resolvePassword(SshServer server) {
        return credentialEncryptor.decrypt(server.getPasswordEnc());
    }

    public String resolvePrivateKey(SshServer server) {
        return credentialEncryptor.decrypt(server.getPrivateKeyEnc());
    }

    public String resolvePassphrase(SshServer server) {
        return credentialEncryptor.decrypt(server.getPassphraseEnc());
    }

    private void applyCredentials(SshServer server, String plainPassword, String plainPrivateKey,
                                  String plainPassphrase, boolean creating) {
        if (AUTH_PASSWORD.equals(server.getAuthType())) {
            if (StringUtils.hasText(plainPassword)) {
                server.setPasswordEnc(credentialEncryptor.encrypt(plainPassword));
            } else if (creating) {
                throw new BusinessException("密码不能为空");
            }
            server.setPrivateKeyEnc(null);
            server.setPassphraseEnc(null);
        } else if (AUTH_KEY.equals(server.getAuthType())) {
            if (StringUtils.hasText(plainPrivateKey)) {
                server.setPrivateKeyEnc(credentialEncryptor.encrypt(plainPrivateKey));
            } else if (creating) {
                throw new BusinessException("私钥内容不能为空");
            }
            if (StringUtils.hasText(plainPassphrase)) {
                server.setPassphraseEnc(credentialEncryptor.encrypt(plainPassphrase));
            } else {
                server.setPassphraseEnc(null);
            }
            server.setPasswordEnc(null);
        } else {
            throw new BusinessException("不支持的认证方式");
        }
    }

    private void validateServer(SshServer server, String plainPassword, String plainPrivateKey, boolean creating) {
        if (server == null || !StringUtils.hasText(server.getName())) {
            throw new BusinessException("服务器名称不能为空");
        }
        if (!StringUtils.hasText(server.getHost())) {
            throw new BusinessException("主机地址不能为空");
        }
        if (!StringUtils.hasText(server.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (server.getGroupId() == null) {
            throw new BusinessException("请选择所属分组");
        }
        if (!StringUtils.hasText(server.getAuthType())) {
            server.setAuthType(AUTH_PASSWORD);
        }
        server.setName(server.getName().trim());
        server.setHost(server.getHost().trim());
        server.setUsername(server.getUsername().trim());
    }

    private void attachGroupNames(List<SshServer> servers) {
        if (servers == null || servers.isEmpty()) {
            return;
        }
        Map<Long, String> groupMap = sshServerGroupService.listAllGroups().stream()
                .collect(Collectors.toMap(SshServerGroup::getId, SshServerGroup::getGroupName, (a, b) -> a));
        for (SshServer server : servers) {
            if (server.getGroupId() != null) {
                server.setGroupName(groupMap.getOrDefault(server.getGroupId(), "-"));
            } else {
                server.setGroupName("-");
            }
        }
    }
}
