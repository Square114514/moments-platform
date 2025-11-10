import { createSSRApp } from 'vue';
import App from './App.vue';

// 按 UniApp 规范导出工厂函数
export function createApp() {
  const app = createSSRApp(App);
  return { app };
}
