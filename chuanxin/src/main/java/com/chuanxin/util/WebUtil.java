package com.chuanxin.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Web 相关工具
 */
public final class WebUtil {

    private WebUtil() {
    }

    /**
     * 获取客户端 IP。
     * <p>默认直接取 TCP 连接的 remoteAddr，不信任可被伪造的 X-Forwarded-For；
     * 仅在部署于 Nginx 等反向代理之后、并显式设置 {@code app.trust-proxy=true} 时才取代理头。</p>
     */
    public static String getClientIp(HttpServletRequest request, boolean trustForwarded) {
        if (trustForwarded) {
            String ip = request.getHeader("X-Forwarded-For");
            if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                int index = ip.indexOf(',');
                return index > 0 ? ip.substring(0, index).trim() : ip.trim();
            }
            ip = request.getHeader("X-Real-IP");
            if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.trim();
            }
        }
        return request.getRemoteAddr();
    }
}
