package com.ayoub.vidora.services;


import com.ayoub.vidora.models.ProcessResult;
import com.ayoub.vidora.models.VideoFormat;
import com.ayoub.vidora.models.VideoInfo;
import com.ayoub.vidora.utils.BinaryLocator;
import com.ayoub.vidora.utils.ProcessRunner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads video metadata by running {@code yt-dlp -J} and parsing its JSON
 * output.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class VideoInfoService {

    private static final Duration TIMEOUT = Duration.ofSeconds(90);

    private final BinaryLocator binaryLocator;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * @param binaryLocator used to find the yt-dlp executable
     */
    public VideoInfoService(BinaryLocator binaryLocator) {
        this.binaryLocator = binaryLocator;
    }

    /**
     * Fetches the metadata and the available formats of a video.
     *
     * @param url the video URL
     * @return the parsed video information
     * @throws IOException when yt-dlp fails or its output cannot be parsed
     * @throws InterruptedException when the calling thread is interrupted
     */
    public VideoInfo fetch(String url) throws IOException, InterruptedException {
        List<String> command = List.of(
                binaryLocator.ytDlp(),
                "-J",
                "--no-playlist",
                "--no-warnings",
                "--no-color",
                url);

        ProcessResult result = ProcessRunner.run(command, TIMEOUT);
        if (!result.isSuccess()) {
            throw new IOException(describeFailure(result));
        }
        return parse(result.standardOutput());
    }

    private VideoInfo parse(String json) throws IOException {
        JsonNode root = mapper.readTree(json);
        if (root == null || root.isMissingNode()) {
            throw new IOException("yt-dlp returned no video information.");
        }

        String title = text(root, "title", "Untitled video");
        String channel = text(root, "channel", text(root, "uploader", "Unknown channel"));
        long duration = root.path("duration").asLong(0);
        String thumbnail = root.hasNonNull("thumbnail") ? root.get("thumbnail").asText() : null;
        String webpageUrl = text(root, "webpage_url", "");
        String id = text(root, "id", "");

        return new VideoInfo(id, title, channel, duration, thumbnail, webpageUrl, parseFormats(root));
    }

    private List<VideoFormat> parseFormats(JsonNode root) {
        List<VideoFormat> formats = new ArrayList<>();
        JsonNode formatsNode = root.path("formats");
        if (!formatsNode.isArray()) {
            return formats;
        }
        for (JsonNode node : formatsNode) {
            long size = node.path("filesize").asLong(-1);
            if (size <= 0) {
                size = node.path("filesize_approx").asLong(-1);
            }
            formats.add(new VideoFormat(
                    text(node, "format_id", ""),
                    text(node, "ext", ""),
                    node.path("height").asInt(0),
                    (int) Math.round(node.path("fps").asDouble(0)),
                    text(node, "vcodec", "none"),
                    text(node, "acodec", "none"),
                    size));
        }
        return formats;
    }

    private String describeFailure(ProcessResult result) {
        String error = result.errorOutput();
        if (error == null || error.isBlank()) {
            return "yt-dlp exited with code " + result.exitCode() + ".";
        }
        String[] lines = error.strip().split("\\R");
        for (int i = lines.length - 1; i >= 0; i--) {
            if (lines[i].contains("ERROR")) {
                return lines[i].replace("ERROR:", "").strip();
            }
        }
        return lines[lines.length - 1].strip();
    }

    private String text(JsonNode node, String field, String fallback) {
        return node.hasNonNull(field) ? node.get(field).asText() : fallback;
    }
}
