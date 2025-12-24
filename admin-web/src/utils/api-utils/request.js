import axiosInstance from './axiosInstance';

async function handleRequest(method, path, promise) {
  try {
    const res = await promise;
    return res;
  } catch (err) {
    // 增强日志：包含方法、路径、HTTP 状态、响应体与原始配置，便于定位问题
    const status = err?.response?.status;
    const respData = err?.response?.data;
     
    console.error(`[Request error] [${method.toUpperCase()} ${path}]`, {
      message: err?.message,
      status,
      respData,
      config: err?.config,
    });
    throw err;
  }
}

export function get(path, config) {
  return handleRequest('get', path, axiosInstance.get(path, config));
}

export function post(path, data, config) {
  return handleRequest('post', path, axiosInstance.post(path, data, config));
}

export function put(path, data, config) {
  return handleRequest('put', path, axiosInstance.put(path, data, config));
}

export function del(path, config) {
  return handleRequest('delete', path, axiosInstance.delete(path, config));
}

export function patch(path, data, config) {
  return handleRequest('patch', path, axiosInstance.patch(path, data, config));
}

export default {
  get,
  post,
  put,
  delete: del,
  patch,
};

