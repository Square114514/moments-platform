/** 
 * @fileoverview 首页相关路由配置
 * @author 陈思宇
 * @date 2025-10-27
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-11-06 14:40:00
 */
import Analysis from '../../views/home/Analysis/index.vue';
import Workplace from '../../views/home/Workplace.vue';

export default [
  {
    path: '/home',
    children: [
      {
        path: 'analysis',
        name: 'analysis',
        component: Analysis,
      },
      {
        path: 'workplace',
        name: 'workplace',
        component: Workplace,
      },
    ],
  },
];
