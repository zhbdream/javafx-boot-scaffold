package io.javafxboot.aspect;

import com.alibaba.fastjson.JSON;
import io.javafxboot.annotation.Log;
import io.javafxboot.config.UserContext;
import io.javafxboot.entity.OperateLog;
import io.javafxboot.entity.User;
import io.javafxboot.service.OperateLogService;
import io.javafxboot.util.NetworkUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Aspect
@Component
public class LogAspect {
    
    @Autowired
    private OperateLogService operateLogService;
    
    @Autowired
    private UserContext userContext;
    
    /**
     * 定义切点：所有标注了 @Log 注解的方法
     */
    @Pointcut("@annotation(io.javafxboot.annotation.Log)")
    public void logPointcut() {
    }
    
    /**
     * 环绕通知：记录操作日志
     */
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);
        
        // 获取方法名和类名
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = method.getName();
        String fullMethodName = className + "." + methodName;
        
        // 获取当前用户
        User currentUser = userContext.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        String username = currentUser != null ? currentUser.getUsername() : "未知";
        
        // 获取请求参数
        String requestParam = "";
        if (logAnnotation.saveRequestParam()) {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                try {
                    requestParam = JSON.toJSONString(args);
                    // 限制参数长度，避免过长
                    if (requestParam.length() > 2000) {
                        requestParam = requestParam.substring(0, 2000) + "...";
                    }
                } catch (Exception e) {
                    requestParam = "参数序列化失败";
                }
            }
        }
        
        // 获取操作信息
        String module = logAnnotation.module();
        if (module == null || module.isEmpty()) {
            module = className.substring(className.lastIndexOf(".") + 1);
        }
        String operateType = logAnnotation.operateType();
        if (operateType == null || operateType.isEmpty()) {
            operateType = "OTHER";
        }
        
        // 获取IP地址
        String ip = NetworkUtil.getLocalIp();
        
        // 创建操作日志对象
        OperateLog operateLog = new OperateLog();
        operateLog.setUserId(userId);
        operateLog.setUsername(username);
        operateLog.setModule(module);
        operateLog.setOperateType(operateType);
        operateLog.setMethod(fullMethodName);
        operateLog.setRequestParam(requestParam);
        operateLog.setIp(ip);
        operateLog.setOperateTime(LocalDateTime.now());
        
        Object result = null;
        String errorMsg = null;
        Integer status = 1; // 默认成功
        
        try {
            // 执行方法
            result = joinPoint.proceed();
            
            // 保存返回结果
            if (logAnnotation.saveResponseResult() && result != null) {
                try {
                    String responseResult = JSON.toJSONString(result);
                    // 限制结果长度
                    if (responseResult.length() > 2000) {
                        responseResult = responseResult.substring(0, 2000) + "...";
                    }
                    operateLog.setResponseResult(responseResult);
                } catch (Exception e) {
                    operateLog.setResponseResult("结果序列化失败");
                }
            }
            
        } catch (Throwable e) {
            // 记录异常信息
            status = 0;
            errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500) + "...";
            }
            operateLog.setStatus(status);
            operateLog.setErrorMsg(errorMsg);
            operateLog.setCostTime(System.currentTimeMillis() - startTime);
            
            // 异步保存日志
            operateLogService.saveLogAsync(operateLog);
            
            // 重新抛出异常
            throw e;
        }
        
        // 计算耗时
        long costTime = System.currentTimeMillis() - startTime;
        operateLog.setStatus(status);
        operateLog.setCostTime(costTime);
        
        // 异步保存日志
        operateLogService.saveLogAsync(operateLog);
        
        return result;
    }
}

