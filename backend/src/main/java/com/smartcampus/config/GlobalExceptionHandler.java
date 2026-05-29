package com.smartcampus.config;

import cn.dev33.satoken.exception.NotLoginException;
import com.smartcampus.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.sql.SQLSyntaxErrorException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotLoginException.class)
    public Result<?> handleNotLogin(NotLoginException e) {
        return Result.error(401, "未登录或登录已过期");
    }

    @ExceptionHandler(DataAccessException.class)
    public Result<?> handleDataAccess(DataAccessException e) {
        log.error("数据库异常", e);
        Throwable cause = e.getCause();
        if (cause instanceof SQLSyntaxErrorException) {
            return Result.error("数据库表不存在或SQL语法错误: " + cause.getMessage());
        }
        if (cause instanceof SQLException) {
            return Result.error("数据库操作异常: " + cause.getMessage());
        }
        return Result.error("数据库异常: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntime(RuntimeException e) {
        log.error("运行时异常", e);
        return Result.error(e.getMessage() != null ? e.getMessage() : "服务器内部错误");
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统异常: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
    }
}
