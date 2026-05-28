import { post } from '@/utils/api-utils/request';
import type { AdminLoginRequest, AdminLoginResponse } from '@/types/api/admin-auth';

export function adminLogin(data: AdminLoginRequest) {
  return post<AdminLoginResponse>('/api/admin/login', data);
}
