package com.ayoub.vidora.models;


/**
 * Outcome of an external process that ran to completion.
 *
 * @param exitCode process exit code
 * @param standardOutput everything written to stdout
 * @param errorOutput everything written to stderr
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public record ProcessResult(
        int exitCode,
        String standardOutput,
        String errorOutput
) {

    /**
     * @return true when the process exited with code zero
     */
    public boolean isSuccess() {
        return exitCode == 0;
    }
}
