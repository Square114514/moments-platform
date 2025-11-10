import { defineConfig } from 'vite';
import Uni from '@dcloudio/vite-plugin-uni';

// 说明：
// - 使用官方 @dcloudio/vite-plugin-uni 以支持多端（H5/小程序等）构建
// - 兼容不同导出形态（函数或 default），避免 "uni is not a function" 报错
const uniFactory =
  typeof Uni === 'function'
    ? Uni
    : (Uni && typeof Uni.default === 'function' ? Uni.default : null);

if (!uniFactory) {
  throw new Error('Invalid @dcloudio/vite-plugin-uni export shape');
}

export default defineConfig({
  plugins: [uniFactory()],
  server: {
    port: 5174, // 避免与 frontend(5173) 冲突
    host: 'localhost',
    proxy: {
      // springdoc 文档相关
      '/api-docs': { target: 'http://localhost:8080', changeOrigin: true },
      '/swagger-ui': { target: 'http://localhost:8080', changeOrigin: true },
      '/docs': { target: 'http://localhost:8080', changeOrigin: true },
      // 业务 API 代理（仅 H5 生效）
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
});
