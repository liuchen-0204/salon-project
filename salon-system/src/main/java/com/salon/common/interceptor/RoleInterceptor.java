package com.salon.common.interceptor;

import com.salon.common.annotation.RequireRole;
import com.salon.common.exception.BusinessException;
import com.salon.common.result.ResultCode;
import com.salon.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;

/**
 * 角色权限拦截器：读取 Controller/Method 上的 @RequireRole，校验当前用户角色
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RoleInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 只拦截 Controller 方法
        if (!(handler instanceof HandlerMethod hm)) {
            return true;
        }
        Method method = hm.getMethod();
        Class<?> targetClass = hm.getBeanType();

        // 方法级优先，其次类级
        RequireRole anno = method.getAnnotation(RequireRole.class);
        if (anno == null) {
            anno = targetClass.getAnnotation(RequireRole.class);
        }
        if (anno == null) {
            return true; // 没标注解 = 不限制角色（但仍需 JwtInterceptor 先过）
        }

        Integer role = UserContext.getRole();
        if (role == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        for (int allowed : anno.roles()) {
            if (role == allowed) {
                return true;
            }
        }
        log.warn("权限不足: userId={}, role={}, path={}",
                UserContext.getUserId(), role, request.getRequestURI());
        throw new BusinessException(ResultCode.FORBIDDEN);
    }
}
