import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL || 'localhost:8080';
const defaultTimeout = Number(import.meta.env.VITE_API_TIMEOUT) || 10000;// ms

const axiosInstance = axios.create({
  baseURL:baseURL,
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

    // 如果调用方传了完整的 /api 前缀，去掉它
    if (url.startsWith('/api')) {
      url = url.replace(/^\/api/, '');
    }

    // 确保以 / 开头
    if (!url.startsWith('/')) {
      url = '/' + url;
    }

    config.url = url;

    console.debug('[HTTP Request]', config.method?.toUpperCase(), config.baseURL + config.url, config);
    return config;
  },
  (error) => {
    console.error('[HTTP Request Error]', error);
    return Promise.reject(error);
  },
);

// 响应拦截器：统一处理响应 / 错误
axiosInstance.interceptors.response.use(
  (response) => {
    console.debug('[HTTP Response]', response.status, response.config.url, response.data);
    return response;
  },
  (error) => {
    console.error('[HTTP Response Error]', error.message, error.response);
    return Promise.reject(error);
  },
);

export default axiosInstance;
