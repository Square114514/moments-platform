/** 
 * @fileoverview 权限管理相关理由配置
 * @author 陈思宇
 * @date 2025-10-27
 * @lastModifiedBy 陈思宇
 * @lastModifiedDate 2025-12-20 21:15:00
 */
import User from '../../views/authorization/User/User.vue';
import Blog from '../../views/authorization/Blog/Blog.vue';

export default [
  {
    path: '/authorization',
    children: [
      {
        path: 'user',
        name: 'user',
        component: User,
      },
      {
        path: 'blog',
        name: 'blog',
        component: Blog,
      },
    ],
  },
];
