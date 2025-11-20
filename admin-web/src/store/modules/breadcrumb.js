/**
 * @fileoverview Vuex breadcrumb模块，用于存储和更新访问路径
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-20 15:06:00
 * @module breadcrumb
 */
import { routeMap } from '../map.js';
import { defineStore } from 'pinia';
export const useBreadCrumbStore = defineStore('breadcrumb', {
  state: () => ({
    pathArr: [],
  }),

  actions: {
    /**
     * @description 更新访问路径
     * @param {path} 更新的路由路径 
     */
    changePath(path) {
      const arr = path.split('/').slice(1);
      this.pathArr = arr.map(str => routeMap.get(str));
    },
  },
});
