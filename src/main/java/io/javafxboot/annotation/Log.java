package io.javafxboot.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 *
 * @author ceadeal
 * @date 2024
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
    
    /**
     * 操作模块
     */
    String module() default "";
    
    /**
     * 操作类型（INSERT, UPDATE, DELETE, SELECT, EXPORT, IMPORT等）
     */
    String operateType() default "";
    
    /**
     * 是否保存请求参数
     */
    boolean saveRequestParam() default true;
    
    /**
     * 是否保存返回结果
     */
    boolean saveResponseResult() default false;
}

