export interface AdminUserListItem {
  userId: number;
  account: string;
  nickname: string;
  isDisabled: boolean;
  registerTime: string;
}

export interface AdminUserListParams {
  page: number;
  size: number;
  keyword?: string;
  sort?: 'time';
}

export interface AdminUserListResponse {
  userList: AdminUserListItem[];
  page: number;
  size: number;
  total: number;
}

export interface AdminUserDetail {
  userId: number;
  account: string;
  nickname: string;
  phoneMasked: string;
  registerTime: string;
  isDisabled: boolean;
}

export interface AdminUserStatusUpdateRequest {
  isDisabled: boolean;
}

export interface AdminUserBatchStatusRequest {
  userIds: number[];
  isDisabled: boolean;
}
