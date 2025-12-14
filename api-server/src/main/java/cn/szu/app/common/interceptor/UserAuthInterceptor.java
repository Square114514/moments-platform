package cn.szu.app.common.interceptor;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.TokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import cn.szu.app.common.auth.PublicApi;
import org.springframework.web.method.HandlerMethod;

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
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

    // 不是方法处理器直接放行（例如静态资源）
    if (!(handler instanceof HandlerMethod hm)) {
      return true;
    }

    // 命中 @PublicApi：直接放行，不走 tokenManager
    if (hm.hasMethodAnnotation(PublicApi.class)
        || hm.getBeanType().isAnnotationPresent(PublicApi.class)) {
      return true;
    }

    // Token 相关处理
    String authHeader = request.getHeader("Authorization");
    String token = TokenUtils.resolveBearerToken(authHeader);

    if (token == null) {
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

