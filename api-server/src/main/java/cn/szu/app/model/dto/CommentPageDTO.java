package cn.szu.app.model.dto;

import lombok.Data;

import java.util.List;

/**
 * 某条动态下的评论分页结果
 */
@Data
public class CommentPageDTO {
  /** 评论列表 */
  private List<CommentDTO> commentList;
  /** 当前页码 */
  private Integer page;
  /** 每页条数 */
  private Integer size;
  /** 满足条件的评论总数 */
  private Long total;
}
