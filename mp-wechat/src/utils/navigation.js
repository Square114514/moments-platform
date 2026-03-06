// 全局导航工具函数
// 目前仅支持跳转到「我的」个人主页。

/**
 * 跳转到个人主页（支持携带目标用户信息）
 *
 * - 如果不传参数：跳转到当前登录用户的「我的」主页
 * - 如果传入用户对象或 userId：会把目标用户信息写入本地缓存，
 *   由 `pages/profile/userInfo.vue` 在展示时决定是「自己」还是「他人」主页
 *
 * @param {Object|string|number} [user] 目标用户对象，或用户 ID
 */
export function goToUserProfile(user) {
  let targetProfile = null;

  if (user && typeof user === 'object') {
    targetProfile = {
      userId: user.userId || user.id || user.authorId || null,
      nickname: user.nickname || user.authorName || '',
      avatar: user.avatar || user.avatarUrl || '',
      blogCount: user.blogCount,
      fansCount: user.fansCount,
      followCount: user.followCount,
    };
  } else if (user !== undefined && user !== null) {
    targetProfile = {
      userId: user,
    };
  }

  if (targetProfile && targetProfile.userId) {
    try {
      uni.setStorageSync('visitedUserProfile', targetProfile);
    } catch (e) {
      // 存储失败不影响跳转
      console.warn('setStorageSync visitedUserProfile failed', e);
    }
  } else {
    // 如果没有明确的目标用户，清理访客缓存，回到「我的」主页模式
    try {
      uni.removeStorageSync('visitedUserProfile');
    } catch (e) {
      console.warn('removeStorageSync visitedUserProfile failed', e);
    }
  }

  uni.switchTab({
    url: '/pages/profile/profile',
  });
}

