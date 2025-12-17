package cn.szu.app.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.upload")
public class UploadProperties {
  private String root;
  private String publicPrefix;
  private Integer thumbWidth;
  private String baseUrl;
}
