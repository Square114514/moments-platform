import type { AxiosRequestConfig, AxiosResponse } from 'axios';
import type { ApiResponse } from '@/types/api/common';
import axiosInstance from './axiosInstance';

type HttpMethod = 'get' | 'post' | 'put' | 'delete' | 'patch';

async function handleRequest<T>(
  method: HttpMethod,
  path: string,
  promise: Promise<AxiosResponse<ApiResponse<T>>>,
): Promise<ApiResponse<T>> {
  try {
    const res = await promise;
    return res.data;
  } catch (err: unknown) {
    const error = err as {
      message?: string;
      response?: { status?: number; data?: unknown };
      config?: unknown;
    };

    console.error(`[Request error] [${method.toUpperCase()} ${path}]`, {
      message: error?.message,
      status: error?.response?.status,
      respData: error?.response?.data,
      config: error?.config,
    });
    throw err;
  }
}

export function get<T>(path: string, config?: AxiosRequestConfig) {
  return handleRequest<T>('get', path, axiosInstance.get<ApiResponse<T>>(path, config));
}

export function post<T>(path: string, data?: unknown, config?: AxiosRequestConfig) {
  return handleRequest<T>('post', path, axiosInstance.post<ApiResponse<T>>(path, data, config));
}

export function put<T>(path: string, data?: unknown, config?: AxiosRequestConfig) {
  return handleRequest<T>('put', path, axiosInstance.put<ApiResponse<T>>(path, data, config));
}

export function del<T>(path: string, config?: AxiosRequestConfig) {
  return handleRequest<T>('delete', path, axiosInstance.delete<ApiResponse<T>>(path, config));
}

export function patch<T>(path: string, data?: unknown, config?: AxiosRequestConfig) {
  return handleRequest<T>('patch', path, axiosInstance.patch<ApiResponse<T>>(path, data, config));
}

const request = {
  get,
  post,
  put,
  delete: del,
  patch,
};

export default request;
