package cn.szu.app.model.dto.blog;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class BlogSearchResponseDTO {

  private List<BlogItem> blogList;
  private Integer page;
  private Integer size;
  private Long total;

  @Getter
  @Setter
  public static class BlogItem {
    private Long blogId;
    private PublisherInfoDTO author;
    private String content;
    private Integer commentCount;
    private Integer likeCount;
    private String publishTime;
    private List<MediaInfoDTO> mediaList;
  }

  @Getter
  @Setter
  public static class PublisherInfoDTO {
    private Long userId;
    private String nickname;
    private String account;
  }

  @Getter
  @Setter
  public static class MediaInfoDTO {
    private String mediaType;
    private String url;
    private String previewUrl;
    private int width;
    private int height;
    private int duration;
  }

}
