/**
 * @fileoverview Vuex breadcrumb模块，用于存储和更新访问路径
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-01 11:03:00
 * @module breadcrumb
 */
import { routeMap } from '../map.js';

export default {
  namespaced: true, 

  state: () => ({
    pathArr: [],
  }),

  mutations: {
    /**
     * @description 更新访问路径
     * @param {Object} Vuex状态 
     * @param {path} 更新的路由路径 
     */
    changePath(state, path) {
      const arr = path.split('/').slice(1);

      state.pathArr = arr.map(str => routeMap.get(str));

    },
  },
};
