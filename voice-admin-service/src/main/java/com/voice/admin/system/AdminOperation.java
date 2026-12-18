package com.voice.admin.system;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 记一条操作日志。成功在方法返回后写入，失败写入失败原因。
 *
 * @author scx
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdminOperation {
    String module();

    AdminOperationType type();

    String description();
}
