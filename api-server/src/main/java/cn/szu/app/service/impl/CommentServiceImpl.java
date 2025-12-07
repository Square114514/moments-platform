package cn.szu.app.service.impl;

import cn.szu.app.model.dto.CommentDTO;
import cn.szu.app.model.dto.CommentPageDTO;
import cn.szu.app.model.dto.CommentUserDTO;
import cn.szu.app.service.CommentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

@Service
public class CommentServiceImpl implements CommentService {

  @Override
  public CommentDTO addComment(Long blogId, Long userId, String content, Long parentId) {
    // TODO: 这里以后接数据库，插入评论记录并返回
    // 现在先构造一个假的 CommentDTO 让测试结构能通过

    CommentUserDTO user = new CommentUserDTO();
    user.setUserId(userId);
    user.setNickname("MockUser");
    user.setAvatar("https://example.com/avatar.png");

    CommentDTO dto = new CommentDTO();
    dto.setCommentId(1L); // 真实实现时用插入后的自增ID
    dto.setBlogId(blogId);
    dto.setUser(user);
    dto.setContent(content);
    dto.setParentId(parentId);
    dto.setCommentTime(
      LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    );
    return dto;
  }

  @Override
  public CommentPageDTO getCommentsByBlogId(Long blogId, int page, int size) {
    // TODO: 这里以后改成真正的分页查询
    CommentPageDTO dto = new CommentPageDTO();
    dto.setCommentList(Collections.emptyList());
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(0L);
    return dto;
  }

  @Override
  public boolean deleteComment(Long commentId, Long userId) {
    // TODO: 这里以后接数据库逻辑：
    // 1. 根据 commentId 查询评论
    // 2. 判断评论是否属于 userId
    // 3. 执行逻辑删除或物理删除
    // 现在先返回 true 让接口流程跑通
    return true;
  }
}
