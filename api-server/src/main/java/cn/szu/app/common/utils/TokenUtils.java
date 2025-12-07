package cn.szu.app.common.utils;

/**
 * Token 字段处理工具
 */
public class TokenUtils {

  /**
   * 解析标准 Bearer Token 字符串
   *
   * @param authHeader Bearer Token字段, 例如 Bearer xxx
   * @return 从字段解析出来的 Token, null 代表无法解析
   */
  public static String resolveBearerToken(String authHeader) {
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      return null;
    }
    return authHeader.substring(7);
  }
}
