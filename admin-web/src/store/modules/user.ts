import { defineStore } from 'pinia';
import type { AdminInfo, LoginForm, LoginResult } from '@/types/api/admin-auth';
import { adminLogin } from '@/api/admin/auth';
import { isApiSuccess } from '@/types/api/common';

interface UserState {
  token: string;
  userInfo: AdminInfo;
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: '',
    userInfo: {
      userId: null,
      username: '',
    },
  }),

  actions: {
    async login(loginForm: LoginForm): Promise<LoginResult> {
      try {
        const res = await adminLogin({
          loginIdentifier: loginForm.account,
          password: loginForm.password,
        });

        if (isApiSuccess(res)) {
          this.token = res.data.token;
          this.userInfo = res.data.adminInfo;
          return { success: true };
        }

        return { success: false, msg: res.msg || '登录失败' };
      } catch (error) {
        console.error('登录请求异常:', error);
        return { success: false, msg: '网络异常，请稍后重试' };
      }
    },

    logout() {
      this.token = '';
      this.userInfo = {
        userId: null,
        username: '',
      };
      localStorage.removeItem('admin-user-store');
    },

    handleUnauthorized() {
      if (this.token) {
        this.logout();
      }
    },
  },

  persist: {
    key: 'admin-user-store',
    storage: localStorage,
    pick: ['token', 'userInfo'],
  },
});
