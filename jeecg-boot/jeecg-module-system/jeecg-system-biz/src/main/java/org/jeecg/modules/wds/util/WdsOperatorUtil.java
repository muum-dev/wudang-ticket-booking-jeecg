package org.jeecg.modules.wds.util;

import java.lang.reflect.Method;

/**
 * 获取当前操作人，用于 create_by / update_by / verify_by 审计字段。
 * <p>
 * JeecgBoot 不同分支的鉴权框架不同（Spring Authorization Server / Shiro / Sa-Token），
 * 这里通过反射兼容 Boot3 SAS 与 Shiro 分支，取不到时统一回退为 "system"，避免与具体安全框架强耦合。
 */
public final class WdsOperatorUtil {

    public static final String DEFAULT_OPERATOR = "system";

    private WdsOperatorUtil() {
    }

    public static String currentUsername() {
        // Spring Boot 3 + Spring Authorization Server 分支
        String name = readUsername(invokeStatic("org.jeecg.config.security.utils.SecureUtil", "currentUser"));
        if (name != null) {
            return name;
        }
        // 传统 Shiro 分支
        try {
            Class<?> subjectClass = Class.forName("org.apache.shiro.subject.Subject");
            Class<?> securityUtils = Class.forName("org.apache.shiro.SecurityUtils");
            Object subject = securityUtils.getMethod("getSubject").invoke(null);
            if (subject != null) {
                Object principal = subjectClass.getMethod("getPrincipal").invoke(subject);
                name = readUsername(principal);
                if (name != null) {
                    return name;
                }
            }
        } catch (Throwable ignored) {
            // 当前分支未使用 Shiro，忽略
        }
        return DEFAULT_OPERATOR;
    }

    private static Object invokeStatic(String className, String methodName) {
        try {
            Class<?> clazz = Class.forName(className);
            Method method = clazz.getMethod(methodName);
            return method.invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readUsername(Object principal) {
        if (principal == null) {
            return null;
        }
        try {
            if (principal instanceof CharSequence) {
                String text = principal.toString();
                return text.isBlank() || "anonymousUser".equals(text) ? null : text;
            }
            Method getUsername = principal.getClass().getMethod("getUsername");
            Object username = getUsername.invoke(principal);
            if (username != null && !username.toString().isBlank()) {
                return username.toString();
            }
        } catch (Throwable ignored) {
            // 继续尝试其他方式
        }
        try {
            Method getPrincipal = principal.getClass().getMethod("getPrincipal");
            Object inner = getPrincipal.invoke(principal);
            if (inner != null && !"anonymousUser".equals(inner.toString()) && !inner.toString().isBlank()) {
                return inner.toString();
            }
        } catch (Throwable ignored) {
            // 当前主体不提供用户名
        }
        return null;
    }
}
