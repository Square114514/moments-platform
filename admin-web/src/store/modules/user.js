/**
 * @fileoverview Vuex user模块，用于管理用户信息
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-20 15:06:00
 * @module user
 */
import { defineStore } from 'pinia';
export const useUserStore = defineStore('user', {
  state: () => ({
    userName: '用户114514',
    avatarUrl: 'https://i.pravatar.cc/150?img=1',
  }),

  actions: {
    /**
     * @description 更新用户信息
     * @param {Object} user 新的用户数据
     * @param {string} user.userName 用户名
     * @param {string} user.avatarUrl 用户头像URL 
     */
    updateUser(user) {
      this.userName = user.userName;
      this.avatarUrl = user.avatarUrl;
    },
  },
});
