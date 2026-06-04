package io.javafxboot.ssh.util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import io.javafxboot.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

@Component
public class CredentialEncryptor {

    @Value("${app.ssh.secret-key:javafx-boot-scaffold-ssh-key}")
    private String secretKey;

    private AES aes;

    @PostConstruct
    public void init() {
        byte[] key = SecureUtil.sha256(secretKey).substring(0, 32).getBytes(StandardCharsets.UTF_8);
        aes = SecureUtil.aes(key);
    }

    public String encrypt(String plainText) {
        if (!StringUtils.hasText(plainText)) {
            return null;
        }
        return aes.encryptBase64(plainText);
    }

    public String decrypt(String cipherText) {
        if (!StringUtils.hasText(cipherText)) {
            return null;
        }
        try {
            return aes.decryptStr(cipherText);
        } catch (Exception e) {
            throw new BusinessException("凭据解密失败，请检查 app.ssh.secret-key 配置");
        }
    }
}
