import axios from 'axios';
// 1. 引入你的 Store (注意路径要对)
import { useUserStore } from '../../store/modules/user'; 

// ... 基础配置保持不变 ...
const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';
const service = axios.create({
  baseURL,
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
});

// 2. 修改请求拦截器
service.interceptors.request.use(
  (config) => {
    // URL 处理逻辑 (保留你之前的)
    let url = config.url || '';
    if (!url.startsWith('/')) url = '/' + url;
    if (url.startsWith('/api')) url = url.replace(/^\/api/, '');
    config.url = url;

    // ============================================
    // 👇 重点在这里：直接从 Pinia 拿 Token
    // ============================================
    const userStore = useUserStore(); 
    
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`;
    }
    // ============================================

    return config;
  },
  (error) => Promise.reject(error),
);

// ... 响应拦截器保持不变 ...
service.interceptors.response.use(
  (response) => {
    console.debug('[HTTP Response]', response.status, response.config.url, response.data);
    return response;
  },
  (error) => {
    console.error('[HTTP Response Error]', error.message, error.response);
    return Promise.reject(error);
  },
);
export default service;
