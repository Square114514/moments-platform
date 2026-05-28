import { del, get, patch, post } from '@/utils/api-utils/request';
import type {
  AdminBlogBatchDeleteRequest,
  AdminBlogBatchDeleteResponse,
  AdminBlogDetail,
  AdminBlogEditRequest,
  AdminBlogListParams,
  AdminBlogListResponse,
  BlogDeleteResponse,
} from '@/types/api/admin-blog';

export function fetchAdminBlogList(params: AdminBlogListParams) {
  return get<AdminBlogListResponse>('/api/admin/blogs', { params });
}

export function fetchAdminBlogDetail(blogId: number | string) {
  return get<AdminBlogDetail>(`/api/admin/blogs/${blogId}`);
}

export function deleteAdminBlog(blogId: number) {
  return del<BlogDeleteResponse>(`/api/admin/blogs/${blogId}`);
}

export function batchDeleteAdminBlogs(data: AdminBlogBatchDeleteRequest) {
  return post<AdminBlogBatchDeleteResponse>('/api/admin/blogs/batch-delete', data);
}

export function editAdminBlog(blogId: number, data: AdminBlogEditRequest) {
  return patch<unknown>(`/api/admin/blogs/${blogId}`, data);
}
