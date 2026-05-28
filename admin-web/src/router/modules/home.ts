import type { RouteRecordRaw } from 'vue-router';
import Analysis from '@/views/home/Analysis/index.vue';
import Workplace from '@/views/home/Workplace.vue';

const homeRoutes: RouteRecordRaw[] = [
  {
    path: '/home',
    children: [
      {
        path: 'analysis',
        name: 'analysis',
        component: Analysis,
        meta: { title: '分析页' },
      },
      {
        path: 'workplace',
        name: 'workplace',
        component: Workplace,
        meta: { title: '工作台' },
      },
    ],
  },
];

export default homeRoutes;
