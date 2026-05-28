import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';
import homeRoutes from '@/router/modules/home';
import authorizationRoutes from '@/router/modules/authorization';
import { useBreadCrumbStore } from '@/store/modules/breadcrumb';
import { useUserStore } from '@/store/modules/user';
import '@/types/router';

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/home/analysis',
    children: [
      ...homeRoutes,
      ...authorizationRoutes,
    ],
  },
  {
    path: '/test',
    name: 'Test',
    component: () => import('@/utils/api-utils/test.vue'),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

const whiteList = ['/login', '/test'];

router.beforeEach((to, _from, next) => {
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
  } else if (whiteList.includes(to.path)) {
    next();
  } else {
    next('/login');
  }
});

export default router;
