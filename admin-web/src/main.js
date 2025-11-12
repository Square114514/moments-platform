// src/main.js
import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';          // 暂时保留 Vuex
import ElementPlus from 'element-plus';
import zhCn from 'element-plus/es/locale/lang/zh-cn';

import './style.css';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';

const app = createApp(App);
Object.keys(ElementPlusIconsVue).forEach(key => {
  app.component(key, ElementPlusIconsVue[key]);
});
app.use(router);
app.use(store);
app.use(ElementPlus, { locale: zhCn, size: 'default' });
app.mount('#app');
