package cn.szu.app.model.dto.blog;


import cn.szu.app.common.enums.BlogStatus;
import lombok.Data;

@Data
public class BlogPostResponeseV2DTO {
    Long blogId;
    String blogType;
    BlogStatus status;
    String publishTime;
}
