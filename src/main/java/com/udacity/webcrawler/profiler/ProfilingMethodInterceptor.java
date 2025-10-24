package com.udacity.webcrawler.profiler;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Handles method invocations on a proxy and measures the execution
 * time of any method annotated with {@link Profiled}.
 */
final class ProfilingMethodInterceptor implements InvocationHandler {

    private final Clock clock;
    private final Object target;
    private final ProfilingState state;

    /**
     * Creates a new interceptor for the given delegate.
     *
     * @param clock  time source used for measuring durations
     * @param target the actual object whose methods are invoked
     * @param state  shared profiling state to record timing data
     */
    ProfilingMethodInterceptor(Clock clock, Object target, ProfilingState state) {
        this.clock = Objects.requireNonNull(clock);
        this.target = Objects.requireNonNull(target);
        this.state = Objects.requireNonNull(state);
    }

    /**
     * Intercepts a method call. If the method has the {@link Profiled}
     * annotation, records the duration of its execution.
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        boolean shouldProfile = method.isAnnotationPresent(Profiled.class);
        Instant start = null;

        if (shouldProfile) {
            start = clock.instant();
        }

        try {
            // Invoke the method on the actual delegate
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            // Always unwrap InvocationTargetException to preserve original cause
            throw e.getTargetException();
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to access method: " + method.getName(), e);
        } finally {
            if (shouldProfile && start != null) {
                Duration duration = Duration.between(start, clock.instant());
                state.record(target.getClass(), method, duration);
            }
        }
    }
}
