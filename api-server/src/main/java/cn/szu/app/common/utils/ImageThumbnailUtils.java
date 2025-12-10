package cn.szu.app.common.utils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ImageThumbnailUtils {

  /**
   * 生成缩略图，保持比例，按宽度缩放，高度等比
   *
   * @param source 原图路径
   * @param target 缩略图保存路径
   * @param width  目标宽度（比如 200 像素）
   */
  public static void generateThumbnail(Path source, Path target, int width) throws IOException {
    BufferedImage src = ImageIO.read(source.toFile());
    if (src == null) {
      throw new IOException("无法读取原始图片");
    }

    int srcWidth = src.getWidth();
    int srcHeight = src.getHeight();

    if (srcWidth <= width) {
      // 原图已经很小了，直接拷贝过去就行
      Files.copy(source, target);
      return;
    }

    // 等比例计算高度
    int targetHeight = (int) ((double) width / srcWidth * srcHeight);

    BufferedImage dest = new BufferedImage(width, targetHeight, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = dest.createGraphics();
    try {
      // 开启平滑缩放，质量好一点
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      g.drawImage(src, 0, 0, width, targetHeight, null);
    } finally {
      g.dispose();
    }

    // 根据原图后缀决定输出格式（简单处理）
    String format = getFormatName(source);
    ImageIO.write(dest, format, target.toFile());
  }

  private static String getFormatName(Path path) {
    String name = path.getFileName().toString().toLowerCase();
    if (name.endsWith(".png")) return "png";
    if (name.endsWith(".jpeg")) return "jpeg";
    // 默认 jpg
    return "jpg";
  }
}
