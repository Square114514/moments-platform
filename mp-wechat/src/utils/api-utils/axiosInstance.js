import axios from 'axios';
// import { showToast } from '@dcloudio/uni-ui'; // 移除对 uni-ui 的依赖

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';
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

// 创建 axios 实例
const axiosInstance = axios.create({
  //1
  baseURL,
  timeout: defaultTimeout,
  headers: {
    'Content-Type': 'application/json',
  },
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

    // 如果调用方传了完整的 /api 前缀，去掉它
    if (url.startsWith('/api')) {
      url = url.replace(/^\/api/, '');
    }

    config.url = url;


    // 自动带 token
    const token = getToken();
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }

    // 打印日志方便调试：baseURL + / + url
    // 注意：axios 内部拼接时会自动处理斜杠，这里只是为了 console.log 好看
    const fullUrl = (config.baseURL ? config.baseURL.replace(/\/$/, '') : '') + '/' + config.url;
    console.debug('[HTTP Request]', config.method?.toUpperCase(), fullUrl, config);
    
    return config;
  },
  (error) => {
    console.error('[HTTP Request Error]', error);
    return Promise.reject(error);
  },
);
// 响应拦截器
axiosInstance.interceptors.response.use(
  (response) => {
    console.debug('[HTTP Response]', response.status, response.config.url, response.data);

    const res = response.data;
    // 统一处理 token 过期
    if (res && res.code === 1002) {
      // 使用 uni 自带 API 替代 uni-ui 的 showToast
      if (typeof uni !== 'undefined' && uni.showToast) {
        uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
      } else {
        console.warn('Token expired - showToast unavailable');
      }
      removeToken(); // 清空 token

      // 跳转到指定页面
      try {
        uni.navigateTo({ url: '/pages/index/index' });
      } catch (e) {
        console.warn('navigateTo failed', e);
      }

      return Promise.reject(new Error('Token 已过期'));
    }

    return res; // 直接返回 data，方便调用方使用
  },
  (error) => {
    console.error('[HTTP Response Error]', error.message, error.response);
    return Promise.reject(error);
  },
);

export default axiosInstance;
export { getToken, setToken, removeToken };
