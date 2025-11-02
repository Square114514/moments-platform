// src/main.js
import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';          // 暂时保留 Vuex
import ElementPlus from 'element-plus';
import zhCn from 'element-plus/es/locale/lang/zh-cn';

import './style.css';
import './assets/icon/iconfont.js';

const app = createApp(App);

app.use(router);
app.use(store);
app.use(ElementPlus, { locale: zhCn, size: 'default' });
app.mount('#app');
