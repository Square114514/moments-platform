package cn.szu.app.model.dto.blog;

import lombok.Data;

@Data
public class BlogUpdateResponeseDTO {
    Long blogId;
    String updatedTime;
    String content;
    Boolean isEdited;
}
