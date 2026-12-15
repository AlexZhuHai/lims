package com.lims.infra.aspect;

import com.lims.common.annotation.AuditLog;
import com.lims.domain.entity.AuditLogEntity;
import com.lims.domain.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        Object result = joinPoint.proceed();

        try {
            AuditLogEntity entity = new AuditLogEntity();
            entity.setAction(auditLog.action());
            entity.setEntityType(auditLog.entityType());
            entity.setCreatedAt(LocalDateTime.now());

            // Get operator from security context
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                Object principal = auth.getPrincipal();
                String operatorName;
                if (principal instanceof com.lims.domain.entity.User) {
                    operatorName = ((com.lims.domain.entity.User) principal).getUsername();
                } else {
                    operatorName = auth.getName();
                }
                entity.setOperatorName(operatorName);
            }

            // Get request info
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                entity.setIpAddress(getClientIp(request));
                entity.setRequestUrl(request.getRequestURI());
                entity.setRequestMethod(request.getMethod());
            }

            auditLogMapper.insert(entity);
        } catch (Exception e) {
            log.error("审计日志记录失败", e);
        }

        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip != null && ip.contains(",") ? ip.split(",")[0].trim() : ip;
    }
}