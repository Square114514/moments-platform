import { createSSRApp } from 'vue';
import App from './App.vue';
import { createPinia } from 'pinia';

// 按 UniApp 规范导出工厂函数
export function createApp() {
  const app = createSSRApp(App);
  const pinia = createPinia();
  app.use(pinia);
  return { app };
}
