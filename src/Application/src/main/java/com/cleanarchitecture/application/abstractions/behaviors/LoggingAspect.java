package com.cleanarchitecture.application.abstractions.behaviors;

import com.cleanarchitecture.sharedkernel.Result;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Logs every command/query execution. Outermost decorator (runs before validation).
 */
@Aspect
@Order(1)
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.cleanarchitecture.application.abstractions.messaging.CommandHandler+.handle(..))")
    public Object logCommand(ProceedingJoinPoint joinPoint) throws Throwable {
        return logExecution(joinPoint, "command");
    }

    @Around("execution(* com.cleanarchitecture.application.abstractions.messaging.QueryHandler+.handle(..))")
    public Object logQuery(ProceedingJoinPoint joinPoint) throws Throwable {
        return logExecution(joinPoint, "query");
    }

    private Object logExecution(ProceedingJoinPoint joinPoint, String kind) throws Throwable {
        String requestName = joinPoint.getArgs()[0].getClass().getSimpleName();

        log.info("Processing {} {}", kind, requestName);

        Object outcome = joinPoint.proceed();

        if (outcome instanceof Result<?> result && result.isFailure()) {
            log.atError()
                .addKeyValue("Error", result.getError())
                .log("Completed {} {} with error", kind, requestName);
        } else {
            log.info("Completed {} {}", kind, requestName);
        }

        return outcome;
    }
}
