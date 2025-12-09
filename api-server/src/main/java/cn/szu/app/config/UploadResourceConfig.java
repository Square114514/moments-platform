package cn.szu.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {
  private final UploadProperties uploadProperties;
  public UploadResourceConfig(UploadProperties uploadProperties) {
    this.uploadProperties = uploadProperties;
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String location = Paths.get(uploadProperties.getRoot())
                            .toAbsolutePath()
                            .toUri()
                            .toString();
    registry.addResourceHandler(uploadProperties.getPublicPrefix() + "/**")
            .addResourceLocations(location);

  }
}
