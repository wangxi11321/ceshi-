package com.medical.record.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * IP地址工具类
 * <p>
 * 提供获取客户端真实IP地址等网络相关工具方法
 * 支持反向代理、负载均衡等场景下的IP获取
 * <p>
 * 支持的请求头：
 * - X-Forwarded-For: 标准的代理转发头
 * - Proxy-Client-IP: Apache代理头
 * - WL-Proxy-Client-IP: WebLogic代理头
 * <p>
 * 文档版本：v1.0
 * 最后更新：2026-04-20
 *
 * @author System
 * @version 1.0.0
 */
public class IpUtils {

    /**
     * 获取客户端真实IP地址
     * <p>
     * 支持多级代理场景，按以下优先级获取：
     * 1. X-Forwarded-For（标准代理头）
     * 2. Proxy-Client-IP（Apache代理）
     * 3. WL-Proxy-Client-IP（WebLogic代理）
     * 4. request.getRemoteAddr()（直接连接）
     * <p>
     * 如果有多级代理，取第一个IP地址（最原始的客户端IP）
     *
     * @param request HTTP请求对象
     * @return 客户端IP地址，如果无法获取则返回 "unknown"
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 如果有多级代理，取第一个IP（最原始的客户端IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip != null ? ip : "unknown";
    }

    /**
     * 获取客户端IP地址（带详细日志信息）
     * <p>
     * 返回包含所有代理头信息的详细IP信息，用于调试排查
     *
     * @param request HTTP请求对象
     * @return 详细的IP信息字符串
     */
    public static String getClientIpDetail(HttpServletRequest request) {
        if (request == null) {
            return "request is null";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("X-Forwarded-For: ").append(request.getHeader("X-Forwarded-For")).append("; ");
        sb.append("Proxy-Client-IP: ").append(request.getHeader("Proxy-Client-IP")).append("; ");
        sb.append("WL-Proxy-Client-IP: ").append(request.getHeader("WL-Proxy-Client-IP")).append("; ");
        sb.append("RemoteAddr: ").append(request.getRemoteAddr()).append("; ");
        sb.append("FinalIP: ").append(getClientIp(request));

        return sb.toString();
    }

    /**
     * 判断IP是否为内网IP
     *
     * @param ip IP地址
     * @return true-内网IP，false-公网IP或未知
     */
    public static boolean isInternalIp(String ip) {
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            return false;
        }

        // 本地地址
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
            return true;
        }

        // 私有地址段
        if (ip.startsWith("10.") || ip.startsWith("192.168.")) {
            return true;
        }

        // 172.16.0.0 - 172.31.255.255
        if (ip.startsWith("172.")) {
            String[] parts = ip.split("\\.");
            if (parts.length > 1) {
                try {
                    int secondOctet = Integer.parseInt(parts[1]);
                    if (secondOctet >= 16 && secondOctet <= 31) {
                        return true;
                    }
                } catch (NumberFormatException e) {
                    return false;
                }
            }
        }

        return false;
    }
}
