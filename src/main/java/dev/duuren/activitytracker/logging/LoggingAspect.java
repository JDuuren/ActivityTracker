package dev.duuren.activitytracker.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Central place for method-boundary logging, so individual classes stay free of
 * "entering X" / "X succeeded" log statements. Apply {@link Loggable} to a class
 * (every method) or a method (that method only); a method-level annotation wins
 * over a class-level one.
 */
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("@within(dev.duuren.activitytracker.logging.Loggable) || @annotation(dev.duuren.activitytracker.logging.Loggable)")
    void loggable() {
    }

    @Around("loggable()")
    public Object logInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String methodName = method.getName();

        log.debug("Entering {}({})", methodName, describeArgs(joinPoint.getArgs()));
        try {
            Object result = joinPoint.proceed();
            logCompletion(log, resolveLevel(joinPoint, method), methodName, method, result);
            return result;
        } catch (Exception ex) {
            log.warn("{} threw {}: {}", methodName, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    private void logCompletion(Logger log, LogLevel level, String methodName, Method method, Object result) {
        boolean isVoid = method.getReturnType().equals(void.class);
        switch (level) {
            case INFO -> {
                if (isVoid) {
                    log.info("{} completed", methodName);
                } else {
                    log.info("{} returned {}", methodName, result);
                }
            }
            case DEBUG -> {
                if (isVoid) {
                    log.debug("{} completed", methodName);
                } else {
                    log.debug("{} returned {}", methodName, result);
                }
            }
        }
    }

    private LogLevel resolveLevel(ProceedingJoinPoint joinPoint, Method method) {
        Loggable methodAnnotation = AnnotatedElementUtils.findMergedAnnotation(method, Loggable.class);
        if (methodAnnotation != null) {
            return methodAnnotation.value();
        }
        Loggable typeAnnotation = AnnotatedElementUtils.findMergedAnnotation(joinPoint.getTarget().getClass(), Loggable.class);
        return typeAnnotation != null ? typeAnnotation.value() : LogLevel.DEBUG;
    }

    private String describeArgs(Object[] args) {
        return Arrays.stream(args).map(String::valueOf).reduce((a, b) -> a + ", " + b).orElse("");
    }
}
