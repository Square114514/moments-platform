package cn.szu.app.service.impl;

import cn.szu.app.model.dto.*;
import cn.szu.app.service.BlogService;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class BlogServiceImpl implements BlogService {

  @Override
  public BlogBoardPageDTO getBlogBoard(int page, int size, String sort) {
    // TODO: 这里以后接数据库查询，现在先返回一个空分页让测试跑得起来

    BlogBoardPageDTO dto = new BlogBoardPageDTO();
    dto.setBlogList(Collections.<BlogBoardItemDTO>emptyList());
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(0L);
    return dto;
  }

  @Override
  public MyBlogPageDTO getMyBlogs(Long userId, int page, int size, String sort) {
    // TODO: 以后这里根据 userId + 分页去查数据库，现在先返回空页让接口结构正确

    MyBlogPageDTO dto = new MyBlogPageDTO();
    dto.setBlogList(Collections.emptyList());
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(0L);
    return dto;
  }

  @Override
  public BlogDetailDTO getBlogDetail(Long blogId) {
    // TODO: 这里以后接数据库，根据 blogId 查询动态；现在先返回一个 mock 数据

    BlogDetailDTO dto = new BlogDetailDTO();
    dto.setBlogId(blogId);
    dto.setContent("Mock content");
    dto.setImages(Collections.emptyList());

    AuthorDTO author = new AuthorDTO();
    author.setUserId(1L);
    author.setNickname("MockAuthor");
    author.setAvatar("https://example.com/avatar.png");
    dto.setAuthor(author);

    dto.setCommentCount(0);
    dto.setPublishTime("2025-01-01 00:00:00");
    return dto;
  }

}
