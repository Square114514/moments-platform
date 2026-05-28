import { get, patch, post } from '@/utils/api-utils/request';
import type {
  AdminUserBatchStatusRequest,
  AdminUserDetail,
  AdminUserListParams,
  AdminUserListResponse,
  AdminUserStatusUpdateRequest,
} from '@/types/api/admin-user';

export function fetchAdminUserList(params: AdminUserListParams) {
  return get<AdminUserListResponse>('/api/admin/users', { params });
}

export function fetchAdminUserDetail(userId: number | string) {
  return get<AdminUserDetail>(`/api/admin/users/${userId}`);
}

export function updateAdminUserStatus(
  userId: number,
  data: AdminUserStatusUpdateRequest,
) {
  return patch<unknown>(`/api/admin/users/${userId}/status`, data);
}

export function batchUpdateAdminUserStatus(data: AdminUserBatchStatusRequest) {
  return post<unknown>('/api/admin/users/batch-status', data);
}
