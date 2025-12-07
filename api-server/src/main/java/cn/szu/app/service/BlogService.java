package cn.szu.app.service;

import cn.szu.app.model.dto.BlogBoardPageDTO;
import cn.szu.app.model.dto.BlogDetailDTO;
import cn.szu.app.model.dto.MyBlogPageDTO;

public interface BlogService {

  /*获取动态看板分页数*/
  BlogBoardPageDTO getBlogBoard(int page, int size, String sort);

  /*获取当前用户自己的动态列表*/
  MyBlogPageDTO getMyBlogs(Long userId, int page, int size, String sort);

  /*根据 blogId 获取动态详情*/
  BlogDetailDTO getBlogDetail(Long blogId);
}
