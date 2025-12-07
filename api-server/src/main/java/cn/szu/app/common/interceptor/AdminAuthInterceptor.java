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
 * Admin Token拦截器
 *
 * <p>此拦截器只会拦截 /api/admin (配置见config/WebMvcConfig)的请求, 如果校验成功,
 * 则将adminId 挂在 request 的 currAdminId上</p>
 */

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {
  private final TokenManager tokenManager;
  public AdminAuthInterceptor(TokenManager tokenManager) {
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
    if (session == null || session.getType() != SessionType.ADMIN) {
      throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
    request.setAttribute("currAdminId", session.getSubjectId());

    return true;
  }
}
