package cn.szu.app.common.auth;


import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的 Token 存储与校验组件
 *
 * <p>当前实现基于内存 Map, 仅适用于课程作业：</p>
 * <ul>
 *   <li>服务器重启后所有 Token 失效</li>
 *   <li>不支持多示例共享 Token </li>
 * </ul>
 * 后续可用Redis实现
 */
@Component
public class TokenManager {

  /**
   * token -> userId 的映射
   * 使用ConcurrentMap 以保证并发安全
   */
  private final Map<String, SessionInfo> tokenMap = new ConcurrentHashMap<>();

  /**
   * 存储用户 token
   *
   * @param token 生成的用户 token
   * @param userId 用户 ID
   */
  public void storeUserToken(String token, Long userId) {
    storeTokenInternal(token, new SessionInfo(userId, SessionType.USER));
  }

  /**
   * 存储管理员 token
   *
   * @param token 生成的管理员 token
   * @param userId 管理员 ID
   */
  public void storeAdminToken(String token, Long userId) {
    storeTokenInternal(token, new SessionInfo(userId, SessionType.ADMIN));
  }

  /**
   * token 查询函数
   *
   * @param token 需要查询的 Token
   * @return 此Token的查询结果, true为存在, false为不存在
   */
  public boolean checkToken(String token) {
    return tokenMap.containsKey(token);
  }

  /**
   * 根据 token 查询对应的账号信息。
   *
   * <p>如果 token 不存在，则返回 null。调用方需要根据业务语义判断
   * token 是否必需，例如在拦截器中抛出未登录异常。</p>
   *
   * @param token 用户的Token
   * @return 账号对应的SessionInfo
   */
  public SessionInfo getSession(String token) {
    return tokenMap.get(token);
  }

  /**
   * 存储 Token - 账号 映射信息
   *
   * @param token 登录成功后生成的 token
   *
   */
  private void storeTokenInternal(String token, SessionInfo info) {
    if(tokenMap.containsKey(token)) {
      // 重复情况几乎不可能，如果出现则是发生了系统级错误
      throw new IllegalStateException("Duplicated token detected: " + token);
    }
    tokenMap.put(token, info);
  }

  /**
   * 删除用户 token
   *
   * @param token 需要删除的 token
   */
  public void removeUserToken(String token) {
    tokenMap.remove(token);
  }

}
