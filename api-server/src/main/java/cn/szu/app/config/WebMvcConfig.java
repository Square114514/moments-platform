package cn.szu.app.config;

import cn.szu.app.common.interceptor.AdminAuthInterceptor;
import cn.szu.app.common.interceptor.UserAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

  private final UserAuthInterceptor userAuthInterceptor;
  private final AdminAuthInterceptor adminAuthInterceptor;

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(userAuthInterceptor)
      .addPathPatterns("/api/**")
      .excludePathPatterns(
        "/api/auth/login",
        "/api/auth/logout",
        "/api/auth/register",
        "/api/admin/**")
      .order(1);

    registry.addInterceptor(adminAuthInterceptor)
      .addPathPatterns("/api/admin/**")
      .order(2);
  }


}
