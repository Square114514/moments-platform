/**
 * @fileoverview Vuex user模块，用于管理用户信息
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-01 10:58:00
 * @module user
 */
export default {
  namespaced: true,

  state: () => ({
    userName: '用户114514',
    avatarUrl: 'https://i.pravatar.cc/150?img=1',
  }),

  mutations: {
    /**
     * @description 更新用户信息
     * @param {Object} state Vuex状态 
     * @param {Object} user 新的用户数据
     * @param {string} user.userName 用户名
     * @param {string} user.avatarUrl 用户头像URL 
     */
    updateUser(state, user) {
      state.userName = user.userName;
      state.avatarUrl = user.avatarUrl;
    },
  },
};
