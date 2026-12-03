package com.ayoub.vidora.utils;


import com.ayoub.vidora.models.ProcessResult;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Runs external processes with {@link ProcessBuilder}.
 * <p>
 * Output streams are always consumed on separate threads so that a process
 * writing a large amount of data can never block.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class ProcessRunner {

    /**
     * Utility class, not meant to be instantiated.
     */
    private ProcessRunner() {
    }

    /**
     * Runs a command and waits for it to finish.
     *
     * @param command the command and its arguments
     * @param timeout maximum time to wait before the process is destroyed
     * @return the exit code and the captured output
     * @throws IOException          when the process cannot be started
     * @throws InterruptedException when the calling thread is interrupted
     */
    public static ProcessResult run(List<String> command, Duration timeout)
            throws IOException, InterruptedException {
        Process process = utf8ProcessBuilder(command).start();

        StringBuilder standardOutput = new StringBuilder();
        StringBuilder errorOutput = new StringBuilder();
        Thread outputReader = consume(process.getInputStream(), standardOutput);
        Thread errorReader = consume(process.getErrorStream(), errorOutput);

        boolean finished = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
        if (!finished) {
            terminate(process);
            throw new IOException("The command timed out: " + String.join(" ", command));
        }
        outputReader.join(TimeUnit.SECONDS.toMillis(2));
        errorReader.join(TimeUnit.SECONDS.toMillis(2));

        return new ProcessResult(process.exitValue(), standardOutput.toString(), errorOutput.toString());
    }

    /**
     * Starts a command and returns immediately, merging stderr into stdout so a
     * single reader sees progress lines and errors in order.
     *
     * @param command the command and its arguments
     * @return the running process
     * @throws IOException when the process cannot be started
     */
    public static Process start(List<String> command) throws IOException {
        return utf8ProcessBuilder(command)
                .redirectErrorStream(true)
                .start();
    }

    /**
     * Opens a reader over the standard output of a running process.
     *
     * @param process the running process
     * @return a UTF-8 reader the caller is responsible for closing
     */
    public static BufferedReader outputReader(Process process) {
        return new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
    }

    /**
     * Stops a process and every process it started, first politely and then
     * forcibly when it does not exit quickly.
     *
     * @param process the process to stop, may be null
     */
    public static void terminate(Process process) {
        if (process == null || !process.isAlive()) {
            return;
        }
        process.descendants().forEach(ProcessHandle::destroy);
        process.destroy();
        try {
            if (!process.waitFor(3, TimeUnit.SECONDS)) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
        }
    }

    /**
     * Starts a daemon thread that drains a process stream into a buffer, so a
     * process writing a lot of output can never block.
     *
     * @param stream the stream to read
     * @param target the buffer the lines are appended to
     * @return the started reader thread
     */
    private static Thread consume(InputStream stream, StringBuilder target) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader =
                         new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    target.append(line).append(System.lineSeparator());
                }
            } catch (IOException ignored) {
                // The process ended, nothing more to read.
            }
        }, "process-output-reader");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    /**
     * Builds a process that writes UTF-8 whatever the system locale is.
     * <p>
     * Python falls back to the locale encoding when its output goes to a pipe
     * rather than a console, which mangles the non ASCII characters in the file
     * paths Vidora parses back out of the yt-dlp output.
     *
     * @param command the command and its arguments
     * @return the configured builder
     */
    private static ProcessBuilder utf8ProcessBuilder(List<String> command) {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.environment().put("PYTHONIOENCODING", "utf-8");
        return builder;
    }
}
