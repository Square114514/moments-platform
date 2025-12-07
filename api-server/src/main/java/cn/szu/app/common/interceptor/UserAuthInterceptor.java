package cn.szu.app.common.interceptor;


import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.TokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * User Token拦截器
 *
 * <p>此拦截器会拦截 /api (配置见config/WebMvcConfig)的请求, 如果校验成功,
 * 则将userId 挂在 request 的 currUserId上</p>
 */

@Component
public class UserAuthInterceptor implements HandlerInterceptor {
  private final TokenManager tokenManager;

  public UserAuthInterceptor(TokenManager tokenManager) {
    this.tokenManager = tokenManager;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    String authHeader = request.getHeader("Authorization");

    String token = TokenUtils.resolveBearerToken(authHeader);
    if(token == null) {
      throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
    SessionInfo session = tokenManager.getSession(token);
    if (session == null || session.getType() != SessionType.USER) {
      throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
    request.setAttribute("currUserId", session.getSubjectId());
    return true;
  }
}
