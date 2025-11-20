/**
 * @fileoverview Vue Router配置文件，初始化理由，配置路由守卫
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-01 11:09:00
 */
import { createRouter, createWebHistory } from 'vue-router';
import homeRoutes from './modules/home';
import authRoutes from './modules/authorization';
import { useBreadCrumbStore } from '../store/modules/breadcrumb';

const routes = [
  {
    path:'/',
    redirect:'/home/analysis',
  },
  ...homeRoutes,
  ...authRoutes,
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const breadcrumb = useBreadCrumbStore();
  if (to.path !== '/') {
    breadcrumb.changePath(to.path);
  }
  next();
});

export default router;
