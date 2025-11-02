/**
 * @fileoverview Vuex store初始化
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-01 10:55:00
 */
import { createStore } from 'vuex';
import user from './modules/user';
import breadcrumb from './modules/breadcrumb';

export default createStore({
  modules: {
    user, 
    breadcrumb, 
  },
});
