package com.ayoub.vidora;


/**
 * Launcher used when Vidora is started from an executable jar or a packaged
 * Windows binary. It avoids the JavaFX runtime check that applies when the main
 * class extends {@link javafx.application.Application}.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class Launcher {

    /**
     * Utility class, not meant to be instantiated.
     */
    private Launcher() {
    }

    /**
     * Delegates startup to {@link VidoraApplication}.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        VidoraApplication.main(args);
    }
}
