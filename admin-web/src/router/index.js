/**
 * @fileoverview Vue Router配置文件，初始化理由，配置路由守卫
 * @author 陈思宇
 * @date 2025-10-27 11:30:00
 * @lastModifiedBy 廖晓阳
 * @lastModifiedDate 2025-11-25 12:18:00
 */
import { createRouter, createWebHistory } from 'vue-router';
import homeRoutes from './modules/home';
import authRoutes from './modules/authorization';
import { useBreadCrumbStore } from '../store/modules/breadcrumb';
import { useUserStore } from '../store/modules/user';

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/login/Login.vue'),
  },
  {
    path:'/',
    component: () => import('../components/layout/MainLayout.vue'),
    redirect:'/home/analysis',
    children: [
      ...homeRoutes,
      ...authRoutes,
    ],
  },
  
  //仅用于测试，后续可删除
  {
    path: '/test',
    name: 'Test',
    // 用途: api-utils 测试页面（开发调试专用），生产可删除 
    component: () => import('../utils/api-utils/test.vue'),
  },
  //end
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

const whiteList = ['/login', '/test'];

router.beforeEach((to, from, next) => {
  const breadcrumb = useBreadCrumbStore();
  if (to.path !== '/') {
    breadcrumb.changePath(to.path);
  }
  const userStore = useUserStore();
  const token = userStore.token;
  
  if (token) {
    if (to.path === '/login') {
      next('/'); 
    } else {
      next();
    }
  } else {
    if (whiteList.includes(to.path)) {
      next(); 
    } else {
      next('/login'); 
    }
  }
});

export default router;
