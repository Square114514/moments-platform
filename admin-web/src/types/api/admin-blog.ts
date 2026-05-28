export interface AdminBlogPublisher {
  userId: number;
  nickname: string;
  account: string;
}

export interface AdminBlogListItem {
  blogId: number;
  publisher: AdminBlogPublisher;
  contentPreview: string;
  publishTime: string;
  status: string;
  likeCount: number;
  commentCount: number;
}

export interface AdminBlogListParams {
  page: number;
  size: number;
  status?: string;
  startTime?: string;
  endTime?: string;
  sort?: 'time';
  publisherKeyword?: string;
}

export interface AdminBlogListResponse {
  blogList: AdminBlogListItem[];
  page: number;
  size: number;
  total: number;
}

export interface AdminBlogMedia {
  mediaType: string;
  mediaId: number;
  url: string;
  previewUrl: string;
  width: string;
  height: string;
  duration: number;
}

export interface AdminBlogDetail {
  blogId: number;
  publisher: AdminBlogPublisher;
  content: string;
  mediaList: AdminBlogMedia[];
  status: string;
  likeCount: number;
  commentCount: number;
  publishTime: string;
  updatedTime: string;
  isDeleted: boolean;
}

export interface AdminBlogEditRequest {
  content: string;
  status: number;
}

export interface AdminBlogBatchDeleteRequest {
  blogIds: number[];
}

export interface AdminBlogBatchDeleteResponse {
  deletedCount: number;
}

export interface BlogDeleteResponse {
  blogId?: number;
  status?: string;
  deleted: boolean;
}
