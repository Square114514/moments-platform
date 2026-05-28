import type { RouteRecordRaw } from 'vue-router';
import User from '@/views/authorization/User/User.vue';
import Blog from '@/views/authorization/Blog/Blog.vue';

const authorizationRoutes: RouteRecordRaw[] = [
  {
    path: '/authorization',
    children: [
      {
        path: 'user',
        name: 'user',
        component: User,
        meta: { title: '用户管理' },
      },
      {
        path: 'blog',
        name: 'blog',
        component: Blog,
        meta: { title: '动态管理' },
      },
    ],
  },
];

export default authorizationRoutes;
