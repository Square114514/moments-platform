package cn.szu.app.common.utils;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Token生成器
 *
 * <p>当前实现使用UUID生成器</p>
 */

@Component
public class TokenGenerator {

  /**
   * @return token(唯一标识uuid)
   */
  public String generateToken() {
    return UUID.randomUUID().toString().replace("-", "");
  }
}
