package cn.szu.app.service.comment.impl;

import cn.szu.app.common.enums.CommentStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.dto.comment.CommentReplyPageResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock BlogMapper blogMapper;

  @InjectMocks CommentServiceImpl commentService;

  private final AtomicLong idSeq = new AtomicLong(100);

  @BeforeEach
  void setupInsertMock() {
    // 模拟 insert 时给实体设置自增ID
    Mockito.lenient().doAnswer(invocation -> {
      CommentEntity entity = invocation.getArgument(0);
      entity.setCommentId(idSeq.incrementAndGet());
      return 1;
    }).when(commentMapper).insert(any(CommentEntity.class));
  }

  @Test
  void addComment_shouldSupportMultiLevel() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(9L);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    when(blogMapper.selectById(9L)).thenReturn(blog);

    // mock parent comment (already existing child)
    CommentEntity parent = new CommentEntity();
    parent.setCommentId(200L);
    parent.setBlogId(9L);
    parent.setRootCommentId(150L);
    parent.setStatus(CommentStatus.ENABLED.getCode());
    parent.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    parent.setUserId(2L);
    when(commentMapper.selectById(200L)).thenReturn(parent);

    // root comment by user1
    CommentCreateResponseDTO rootResp = commentService.addComment(9L, 1L, "root", 0L, null);
    assertEquals(rootResp.getCommentId(), rootResp.getRootId());
    assertEquals(0L, rootResp.getParentId());
    assertNull(rootResp.getReplyToUserId());

    // mock selectById for root (used as parent in next call)
    CommentEntity rootEntity = new CommentEntity();
    rootEntity.setCommentId(rootResp.getCommentId());
    rootEntity.setBlogId(9L);
    rootEntity.setStatus(CommentStatus.ENABLED.getCode());
    rootEntity.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    rootEntity.setUserId(1L);
    when(commentMapper.selectById(rootResp.getCommentId())).thenReturn(rootEntity);

    // child reply by user2
    CommentCreateResponseDTO childResp = commentService.addComment(9L, 2L, "child", rootResp.getCommentId(), null);
    assertEquals(rootResp.getCommentId(), childResp.getRootId());
    assertEquals(rootResp.getCommentId(), childResp.getParentId());
    assertEquals(1L, childResp.getReplyToUserId());

    // grand child reply by user3 replying to user2
    CommentCreateResponseDTO grandResp = commentService.addComment(9L, 3L, "grand", 200L, 2L);
    assertEquals(150L, grandResp.getRootId()); // inherited from parent rootCommentId
    assertEquals(200L, grandResp.getParentId());
    assertEquals(2L, grandResp.getReplyToUserId());
  }

  @Test
  void addComment_shouldRejectInvalidParent() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(9L);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    when(blogMapper.selectById(9L)).thenReturn(blog);

    CommentEntity otherBlogParent = new CommentEntity();
    otherBlogParent.setCommentId(300L);
    otherBlogParent.setBlogId(10L); // different blog
    otherBlogParent.setStatus(CommentStatus.ENABLED.getCode());
    otherBlogParent.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    when(commentMapper.selectById(300L)).thenReturn(otherBlogParent);

    assertThrows(BusinessException.class,
      () -> commentService.addComment(9L, 1L, "child", 300L, null));
  }

  @Test
  void getCommentsByBlogId_shouldReturnRootWithPreviewReplies() {
    // roots
    CommentEntity root = new CommentEntity();
    root.setCommentId(1L);
    root.setBlogId(9L);
    root.setUserId(11L);
    root.setContent("root");
    root.setCommentTime(LocalDateTime.of(2025, 1, 1, 10, 0));
    root.setStatus(CommentStatus.ENABLED.getCode());
    root.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    Page<CommentEntity> rootPage = new Page<>(1, 10);
    rootPage.setRecords(List.of(root));
    rootPage.setTotal(1);
    when(commentMapper.selectPage(any(Page.class), any())).thenReturn(rootPage);

    // reply count per root
    Map<String, Object> countRow = new HashMap<>();
    countRow.put("rootId", 1L);
    countRow.put("cnt", 3);
    when(commentMapper.selectMaps(any())).thenReturn(List.of(countRow));

    // preview replies (more than childPreviewSize)
    CommentEntity r1 = buildReply(101L, 1L, 11L, 12L, LocalDateTime.of(2025, 1, 1, 11, 0));
    CommentEntity r2 = buildReply(102L, 1L, 12L, 13L, LocalDateTime.of(2025, 1, 1, 12, 0));
    CommentEntity r3 = buildReply(103L, 1L, 13L, 14L, LocalDateTime.of(2025, 1, 1, 13, 0));
    when(commentMapper.selectList(any())).thenReturn(List.of(r1, r2, r3));

    // users
    UserEntity u11 = buildUser(11L, "u11");
    UserEntity u12 = buildUser(12L, "u12");
    UserEntity u13 = buildUser(13L, "u13");
    UserEntity u14 = buildUser(14L, "u14");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(u11, u12, u13, u14));

    CommentPageResponseDTO dto = commentService.getCommentsByBlogId(9L, 1, 10, 2);
    assertEquals(1, dto.getCommentList().size());
    CommentPageResponseDTO.CommentItem item = dto.getCommentList().get(0);
    assertEquals(3, item.getReplyCount());
    assertEquals(2, item.getReplies().size()); // only preview size
    assertEquals(101L, item.getReplies().get(0).getCommentId());
    assertEquals(102L, item.getReplies().get(1).getCommentId());
  }

  @Test
  void getRepliesByRootCommentId_shouldPageReplies() {
    // root exists
    CommentEntity root = new CommentEntity();
    root.setCommentId(1L);
    root.setBlogId(9L);
    root.setStatus(CommentStatus.ENABLED.getCode());
    root.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    when(commentMapper.selectById(1L)).thenReturn(root);

    CommentEntity r1 = buildReply(201L, 1L, 11L, 12L, LocalDateTime.of(2025, 1, 1, 9, 0));
    CommentEntity r2 = buildReply(202L, 1L, 12L, 11L, LocalDateTime.of(2025, 1, 1, 10, 0));
    Page<CommentEntity> page = new Page<>(1, 2);
    page.setRecords(List.of(r1, r2));
    page.setTotal(4);
    when(commentMapper.selectPage(any(Page.class), any())).thenReturn(page);

    UserEntity u11 = buildUser(11L, "u11");
    UserEntity u12 = buildUser(12L, "u12");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(u11, u12));

    CommentReplyPageResponseDTO dto = commentService.getRepliesByRootCommentId(1L, 1, 2);
    assertEquals(4L, dto.getTotal());
    assertEquals(2, dto.getReplies().size());
    assertEquals(201L, dto.getReplies().get(0).getCommentId());
    assertEquals(202L, dto.getReplies().get(1).getCommentId());
    assertEquals("u12", dto.getReplies().get(0).getReplyToAuthor().getNickname());
  }

  private CommentEntity buildReply(Long id, Long rootId, Long userId, Long replyToUserId, LocalDateTime time) {
    CommentEntity e = new CommentEntity();
    e.setCommentId(id);
    e.setBlogId(9L);
    e.setRootCommentId(rootId);
    e.setParentCommentId(rootId);
    e.setUserId(userId);
    e.setReplyToUserId(replyToUserId);
    e.setCommentTime(time);
    e.setContent("c" + id);
    e.setStatus(CommentStatus.ENABLED.getCode());
    e.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    return e;
  }

  private UserEntity buildUser(Long id, String name) {
    UserEntity u = new UserEntity();
    u.setUserId(id);
    u.setNickname(name);
    u.setAvatar("av" + id);
    return u;
  }
}
