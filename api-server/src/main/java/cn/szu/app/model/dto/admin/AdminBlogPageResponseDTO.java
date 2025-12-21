package cn.szu.app.model.dto.admin;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class AdminBlogPageResponseDTO {

    private List<BlogItem> blogList;
    private int page;
    private int size;
    private int total;

    @Getter
    @Setter
    public static class BlogItem {
        private Long blogId;
        private PublisherInfoDTO publisher;
        private String contentPreview;
        private String publishTime;
        private String status;
        private int likeCount;
        private int commentCount;
    }

    @Getter
    @Setter
    public static class PublisherInfoDTO {
        private Long userId;
        private String nickname;
        private String account;
    }

}
