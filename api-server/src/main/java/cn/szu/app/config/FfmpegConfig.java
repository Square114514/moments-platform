package cn.szu.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FfmpegConfig {
    
    @Value("${ffmpeg.task-path}")
    private String ffmpegPath;

    @Value("${ffmpeg.probe-path}")
    private String ffprobePath;

    public String getFfmpegPath() { return ffmpegPath; }
    public String getFfprobePath() { return ffprobePath; }
}