import axios from 'axios';
import { createUniAppAxiosAdapter } from '@uni-helper/axios-adapter';
import { useUserStore } from '../../store/user';
// 环境区分
let baseURL = import.meta.env.VITE_API_BASE_URL;

// #ifdef MP-WEIXIN
baseURL = import.meta.env.VITE_MP_API_BASE_URL;
// #endif

const defaultTimeout = Number(import.meta.env.VITE_API_TIMEOUT) || 10000; // ms

// token 工具函数
const TokenKey = 'token';
function getToken() {
  return uni.getStorageSync(TokenKey) || '';
}
function setToken(token) {
  uni.setStorageSync(TokenKey, token);
}
function removeToken() {
  uni.removeStorageSync(TokenKey);
}

// 根据平台选择 adapter
let adapter;

// #ifdef MP-WEIXIN
adapter = createUniAppAxiosAdapter(); 
// #endif

// #ifndef MP-WEIXIN
adapter = undefined; 
// #endif

// 创建 axios 实例
const axiosInstance = axios.create({
  baseURL,
  timeout: defaultTimeout,
  headers: { 'Content-Type': 'application/json' },
  adapter,
});

// 请求拦截器
axiosInstance.interceptors.request.use(
  (config) => {
    // 确保有 url 字段
    let url = config.url || '';

    // 确保以 / 开头
    if (!url.startsWith('/')) {
      url = '/' + url;
    }

    // // 如果调用方传了完整的 /api 前缀，去掉它
    // if (url.startsWith('/api')) {
    //   url = url.replace(/^\/api/, '');
    // }

    config.url = url;

    // 自动带 token
    const token = getToken();
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }

    // 打印日志
    const fullUrl = (config.baseURL ? config.baseURL.replace(/\/$/, '') : '') + config.url;
    console.debug('[HTTP Request]', config.method?.toUpperCase(), fullUrl, config);

    return config;
  },
  (error) => {
    console.error('[HTTP Request Error]', error);
    return Promise.reject(error);
  },
);

// 响应拦截器
let isRedirecting = false;

axiosInstance.interceptors.response.use(
  (response) => {
    // console.debug('[HTTP Response]', response.status, response.config.url, response.data);

    const res = response.data;
    
    // 统一处理 token 过期 (Code 1002)
    if (res && res.code === 1002) {
      // 1. 如果正在跳转中，不再处理后续的并发 1002 错误
      if (isRedirecting) {
        return Promise.reject(new Error('Token 已过期 (处理中)'));
      }
      const userStore = useUserStore();
      userStore.setToken(null);
      userStore.setUserInfo(null);
      // 2. 获取当前页面栈，判断当前是否已经在登录页/首页
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      const currentRoute = currentPage ? currentPage.route : '';
      
      const isAtLoginPage = currentRoute.includes('pages/index/index');

      // 移除 Token
      removeToken();

      // 如果当前已经是目标页面，只提示，不跳转，避免死循环
      if (isAtLoginPage) {
        console.warn('当前已在登录页，Token 过期但不跳转');
        uni.showToast({ title: '登录状态失效', icon: 'none' });
        return Promise.reject(new Error('Token 已过期'));
      }

      // 3. 标记正在跳转
      isRedirecting = true;
      
      uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' });

      // 4. 使用 reLaunch 清空页面栈，防止 webview limit exceed
      setTimeout(() => {
        uni.switchTab({
          url: '/pages/index/index',
          success: () => {
            // 跳转成功后重置标志位
            isRedirecting = false;
          },
          fail: () => {
            isRedirecting = false;
          },
        });
      }, 1500); // 延迟一点让 Toast 显示完

      return Promise.reject(new Error('Token 已过期'));
    }

    return res; 
  },
  (error) => {
    console.error('[HTTP Response Error]', error);
    return Promise.reject(error);
  },
);

export default axiosInstance;
export { getToken, setToken, removeToken };
