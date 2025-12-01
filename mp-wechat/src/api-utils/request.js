import axiosInstance from './axiosInstance';

async function handleRequest(promise) {
  try {
    const res = await promise;
    return res.data;
  } catch (err) {
    console.error('Request error:', err);
    throw err;
  }
}

export function get(path, config) {
  return handleRequest(axiosInstance.get(path, config));
}

export function post(path, data, config) {
  return handleRequest(axiosInstance.post(path, data, config));
}

export function put(path, data, config) {
  return handleRequest(axiosInstance.put(path, data, config));
}

export function del(path, config) {
  return handleRequest(axiosInstance.delete(path, config));
}

export default {
  get,
  post,
  put,
  delete: del,
};
