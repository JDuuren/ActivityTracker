package dev.duuren.activitytracker.logging;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class or method for automatic method-boundary logging via {@link LoggingAspect}.
 * Placing it on a class applies it to every method; a method-level annotation overrides
 * the class-level (or default) log level for that method only.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Loggable {

    /**
     * Level used to log the method's successful completion. Entry is always logged at DEBUG.
     */
    LogLevel value() default LogLevel.DEBUG;
}
