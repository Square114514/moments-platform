package cn.szu.app.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 日期格式化工具类，统一管理日期格式
 */
public class DateFormatUtils {
    // 定义统一的日期时间格式（可根据需求调整）
    public static final String DEFAULT_DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";
    private static final DateTimeFormatter DEFAULT_DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_DATETIME_PATTERN);
    private static final DateTimeFormatter DEFAULT_DATE_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_DATE_PATTERN);

  /**
     * 将LocalDateTime格式化为字符串（使用默认格式）
     * @param dateTime 待格式化的时间
     * @return 格式化后的字符串，若入参为null则返回null
     */
    public static String formatLocalDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return DEFAULT_DATETIME_FORMATTER.format(dateTime);
    }

    /**
     * 将LocalDateTime格式化为纯日期字符串（使用默认格式：yyyy-MM-dd）
     * @param dateTime 待格式化的时间
     * @return 格式化后的日期字符串，若入参为null则返回null
     */
    public static String formatLocalDate(LocalDateTime dateTime) {
      if (dateTime == null) {
        return null;
      }
      return DEFAULT_DATE_FORMATTER.format(dateTime);
    }

}
