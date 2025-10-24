package com.udacity.webcrawler.profiler;

import javax.inject.Inject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Objects;

import static java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME;

/**
 * Records the execution time of methods annotated with {@link Profiled}.
 * Creates a dynamic proxy to wrap a target interface and intercept calls.
 */
final class ProfilerImpl implements Profiler {

    private final Clock clock;
    private final ProfilingState state = new ProfilingState();
    private final ZonedDateTime startTime;

    /**
     * Constructs a {@link ProfilerImpl} that uses the provided {@link Clock}
     * to timestamp profiling events.
     */
    @Inject
    ProfilerImpl(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
        this.startTime = ZonedDateTime.now(clock);
    }

    /**
     * Creates a proxy around the given delegate to measure the duration of
     * any method annotated with {@link Profiled}.
     *
     * @param klass    interface class to be wrapped
     * @param delegate concrete implementation of the interface
     * @param <T>      the interface type
     * @return proxy instance that records performance data
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T wrap(Class<T> klass, T delegate) {
        Objects.requireNonNull(klass, "Interface type cannot be null");
        Objects.requireNonNull(delegate, "Delegate cannot be null");

        boolean hasProfiledMethods = Arrays.stream(klass.getMethods())
                .anyMatch(m -> m.isAnnotationPresent(Profiled.class));

        if (!hasProfiledMethods) {
            throw new IllegalArgumentException(
                    "Interface must declare at least one @Profiled method");
        }

        var handler = new ProfilingMethodInterceptor(clock, delegate, state);
        Object proxy = Proxy.newProxyInstance(
                klass.getClassLoader(),
                new Class<?>[]{klass},
                handler
        );

        return (T) proxy;
    }

    /**
     * Writes profiling data to the provided file path.
     * If the file already exists, results are appended.
     */
    @Override
    public void writeData(Path path) {
        Objects.requireNonNull(path, "Path cannot be null");
        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writeData(writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write profiling data to " + path, e);
        }
    }

    /**
     * Writes profiling data in text form to the given {@link Writer}.
     * Includes the start timestamp followed by individual profiling results.
     */
    @Override
    public void writeData(Writer writer) throws IOException {
        Objects.requireNonNull(writer, "Writer cannot be null");
        writer.write("Run at " + RFC_1123_DATE_TIME.format(startTime));
        writer.write(System.lineSeparator());
        state.write(writer);
        writer.write(System.lineSeparator());
        writer.flush();
    }
}
