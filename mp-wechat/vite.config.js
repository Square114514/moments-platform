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
  plugins: [
    uniFactory(),
    // 虚拟模块插件：为 @dcloudio/uni-ui 提供 showToast 导出，但不影响其他组件
    {
      name: 'virtual-uni-ui-showtoast',
      enforce: 'pre',
      resolveId(id, importer) {
        // 只处理从 axiosInstance.js 导入 @dcloudio/uni-ui 的情况
        if (id === '@dcloudio/uni-ui' && importer && importer.includes('axiosInstance.js')) {
          return '\0virtual:uni-ui-showtoast';
        }
        return null;
      },
      load(id) {
        if (id === '\0virtual:uni-ui-showtoast') {
          return 'export const showToast = (options) => uni.showToast(options);';
        }
        return null;
      },
    },
  ],
  server: {
    port: 5174, // 避免与 frontend(5173) 冲突
    host: 'localhost',
    proxy: {
      // 业务 API 代理（仅 H5 生效）
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        //rewrite: (path) => path.replace(/^\/api/, ''),
      },
      // springdoc 文档相关
      '/api-docs': { target: 'http://localhost:8080', changeOrigin: true },
      '/swagger-ui': { target: 'http://localhost:8080', changeOrigin: true },
      '/docs': { target: 'http://localhost:8080', changeOrigin: true },
      
    },
  },
});
