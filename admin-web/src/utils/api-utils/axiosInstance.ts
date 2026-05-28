import axios from 'axios';
import { useUserStore } from '@/store/modules/user';

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';

const service = axios.create({
  baseURL,
  timeout: Number(import.meta.env.VITE_API_TIMEOUT) || 10000,
  headers: { 'Content-Type': 'application/json' },
});

service.interceptors.request.use(
  (config) => {
    let url = config.url || '';
    if (!url.startsWith('/')) url = `/${url}`;
    if (url.startsWith('/api')) url = url.replace(/^\/api/, '');
    config.url = url;

    const userStore = useUserStore();
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`;
    }

    return config;
  },
  (error) => Promise.reject(error),
);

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
