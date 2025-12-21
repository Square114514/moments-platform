package cn.szu.app.service.blog.impl;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.MyBlogResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetApiMyBlogsTest {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;

  @InjectMocks
  BlogServiceImpl blogService;

  @Test
  void getMyBlogs_shouldReturnMyPage() {
    LocalDateTime t = LocalDateTime.of(2025, 12, 1, 10, 0);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(201L);
    blog.setUserId(1L);
    blog.setContent("mine");
    blog.setPublishTime(t);
    blog.setIsDeleted(0);

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    // images none
    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    // comment count
    when(commentMapper.selectMaps(any())).thenReturn(List.of(Map.of("blogId", 201L, "cnt", 5)));

    MyBlogResponseDTO dto = blogService.getMyBlogs(1L, 1, 10, "time");

    assertEquals(1L, dto.getTotal());
    assertEquals(1, dto.getBlogList().size());

    MyBlogResponseDTO.BlogItem item = dto.getBlogList().get(0);
    assertEquals(201L, item.getBlogId());
    assertEquals("mine", item.getContent());
    assertEquals(5, item.getCommentCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(t), item.getPublishTime());
    // 更严格：images 应该存在且为空列表
    assertNotNull(item.getImages());
    assertTrue(item.getImages().isEmpty());
  }
}
