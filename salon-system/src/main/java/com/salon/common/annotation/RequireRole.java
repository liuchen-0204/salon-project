package com.salon.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解，放在 Controller 类或方法上
 * roles: 允许访问的角色集合
 *   0 = 顾客 (ROLE_CUSTOMER)
 *   1 = 发型师 (ROLE_STYLIST)
 *   2 = 管理员 (ROLE_ADMIN)
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    int[] roles();
}
