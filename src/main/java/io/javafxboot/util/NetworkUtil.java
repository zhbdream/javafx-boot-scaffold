package io.javafxboot.util;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 网络工具类
 *
 * @author ceadeal
 * @date 2024
 */
public class NetworkUtil {
    
    /**
     * 获取本机IP地址
     *
     * @return IP地址
     */
    public static String getLocalIp() {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            return localHost.getHostAddress();
        } catch (UnknownHostException e) {
            return "127.0.0.1";
        }
    }
}

