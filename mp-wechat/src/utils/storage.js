// 存储工具函数
const TokenKey = 'token';
const UserInfoKey = 'userInfo';

export function getToken() {
  return uni.getStorageSync(TokenKey) || '';
}

export function setToken(token) {
  uni.setStorageSync(TokenKey, token);
}

export function removeToken() {
  uni.removeStorageSync(TokenKey);
}

export function getUserInfo() {
  const userInfo = uni.getStorageSync(UserInfoKey);
  return userInfo ? JSON.parse(userInfo) : null;
}

export function setUserInfo(userInfo) {
  uni.setStorageSync(UserInfoKey, JSON.stringify(userInfo));
}

export function removeUserInfo() {
  uni.removeStorageSync(UserInfoKey);
}

