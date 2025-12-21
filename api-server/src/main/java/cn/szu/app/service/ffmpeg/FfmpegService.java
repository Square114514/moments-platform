package cn.szu.app.service.ffmpeg;

import cn.szu.app.config.FfmpegConfig;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.TimeUnit;

@Service
public class FfmpegService {
  private static final long DEFAULT_TIMEOUT_SECONDS = 30;

  private final FfmpegConfig ffmpegConfig;

  public FfmpegService(FfmpegConfig ffmpegConfig) {
    this.ffmpegConfig = ffmpegConfig;
  }

  public record VideoMeta(int width, int height, long durationSeconds) {}

  public VideoMeta probeVideoMeta(Path videoPath) throws IOException, InterruptedException {
    List<String> cmd = List.of(
        ffmpegConfig.getFfprobePath(),
        "-v", "error",
        "-select_streams", "v:0", // 显式指定只查第一个视频流，防止获取到封面图或音频流的大小
        "-show_entries", "stream=width,height:format=duration", // 请求宽高和时长
        "-of", "default=noprint_wrappers=1", 
        videoPath.toString()
    );

    ProcessResult result = run(cmd, DEFAULT_TIMEOUT_SECONDS);
    String output = result.output().trim();

    if (output.isEmpty()) {
        throw new IOException("ffprobe output is empty. Check if file is a valid video.");
    }

    // 初始化默认值
    int width = 0;
    int height = 0;
    double durationSec = 0.0;

    // 解析类似 INI 格式的输出：
    // width=1920
    // height=1080
    // duration=60.023
    String[] lines = output.split("\\R"); // 兼容各种换行符
    for (String line : lines) {
        String[] parts = line.split("=", 2);
        if (parts.length < 2) continue;

        String key = parts[0].trim();
        String value = parts[1].trim();

        try {
            switch (key) {
                case "width":
                    width = Integer.parseInt(value);
                    break;
                case "height":
                    height = Integer.parseInt(value);
                    break;
                case "duration":
                    durationSec = Double.parseDouble(value);
                    break;
            }
        } catch (NumberFormatException e) {
            // 忽略解析错误的行，或者打印日志
        }
    }

    // 简单的校验
    if (durationSec < 0) {
        throw new IOException("ffprobe returned negative duration: " + durationSec);
    }
    // 如果宽高都为0，可能没找到视频流
    if (width == 0 && height == 0) {
         // 视业务情况决定是否抛异常，或者只是警告
         // throw new IOException("Could not parse video dimensions");
    }

    return new VideoMeta(width, height, Math.max(0, Math.round(durationSec)));
}

  public long probeDurationSeconds(Path videoPath) throws IOException, InterruptedException {
    return probeVideoMeta(videoPath).durationSeconds();
  }


  public void extractFirstFrame(Path videoPath, Path coverPath) throws IOException, InterruptedException {
    List<String> cmd = new ArrayList<>();
    cmd.add(ffmpegConfig.getFfmpegPath());
    cmd.add("-y");
    cmd.add("-i");
    cmd.add(videoPath.toString());
    cmd.add("-an");
    cmd.add("-frames:v");
    cmd.add("1");
    cmd.add("-vf");
    cmd.add("scale=720:-2");
    cmd.add(coverPath.toString());

    run(cmd, DEFAULT_TIMEOUT_SECONDS);
  }

  private static ProcessResult run(List<String> cmd, long timeoutSeconds) throws IOException, InterruptedException {
    ProcessBuilder processBuilder = new ProcessBuilder(cmd);
    processBuilder.redirectErrorStream(true);
    Process process = processBuilder.start();

    StringBuilder output = new StringBuilder();
    AtomicReference<IOException> readError = new AtomicReference<>();
    Thread readerThread = new Thread(() -> {
      try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)
      )) {
        String line;
        while ((line = reader.readLine()) != null) {
          output.append(line).append('\n');
        }
      } catch (IOException e) {
        readError.set(e);
      }
    }, "ffmpeg-output-reader");
    readerThread.setDaemon(true);
    readerThread.start();

    boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
    if (!finished) {
      process.destroyForcibly();
      readerThread.join(TimeUnit.SECONDS.toMillis(1));
      throw new IOException("Process timed out: " + String.join(" ", cmd));
    }

    readerThread.join(TimeUnit.SECONDS.toMillis(1));
    if (readError.get() != null) {
      throw readError.get();
    }

    int exit = process.exitValue();
    if (exit != 0) {
      throw new IOException("Process failed (" + exit + "): " + String.join(" ", cmd) + "\n" + output);
    }

    return new ProcessResult(exit, output.toString());
  }

  private record ProcessResult(int exitCode, String output) {}
}
