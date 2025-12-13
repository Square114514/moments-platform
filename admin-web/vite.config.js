import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import AutoImport from 'unplugin-auto-import/vite';
import Components from 'unplugin-vue-components/vite';
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers';

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      // 自动导入 Element Plus 的按需 API（ElMessage/ElMessageBox 等）
      resolvers: [ElementPlusResolver()],
      dts: false, // 不生成 auto-imports.d.ts
    }),
    Components({
      // 自动按需注册 <el-*> 组件 + 引入对应样式
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: false, // 不生成 components.d.ts
    }),
  ],
  server: {
    port: 5173,
    host: 'localhost',

    // 注意：
    // - /api 会匹配到含 /api 前缀的所有请求
    // - /api-docs会被 /api 匹配，因此需要将具体的放在前，模糊的放在后
    proxy: {
      // springdoc 文档相关
      '/api-docs': { // JSON
        target: 'http://localhost:8080', 
        changeOrigin: true, 
      },
      '/swagger-ui': {
        target: 'http://localhost:8080', 
        changeOrigin: true, 
      },
      '/docs': { // UI
        target: 'http://localhost:8080',
        changeOrigin: true, 
      },

      // 将 /api 代理到 http://localhost:8080
      '/api': {
        target: 'http://localhost:8080', // 后端地址
        changeOrigin: true, // 允许跨域
        //rewrite: (path) => path.replace(/^\/api/, ''), // 去掉 /api 前缀
      },      
    },
  },
});
