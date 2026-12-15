package com.lims.infra.aspect;

import com.lims.common.annotation.RequirePermission;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Aspect
@Component
public class RequirePermissionAspect {

    @Before("@annotation(requirePermission)")
    public void checkPermission(JoinPoint joinPoint, RequirePermission requirePermission) {
        String required = requirePermission.value();
        if (required == null || required.isEmpty()) {
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("未登录");
        }

        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        for (GrantedAuthority a : authorities) {
            if ("admin".equals(a.getAuthority()) || required.equals(a.getAuthority())) {
                return;
            }
        }
        throw new AccessDeniedException("权限不足: " + required);
    }
}
