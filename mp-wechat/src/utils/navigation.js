// 全局导航工具函数
// 目前仅支持跳转到「我的」个人主页。

/**
 * 跳转到个人主页
 * @param {string|number} [userId] 预留参数，暂未使用
 */
export function goToUserProfile(userId) {
  // TODO: 根据 userId 跳转到指定用户主页
  // 目前项目里只有自己的个人主页，统一跳到「我的」页
  uni.switchTab({
    url: '/pages/profile/profile',
  });
}

