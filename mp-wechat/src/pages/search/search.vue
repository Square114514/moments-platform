<template>
  <view class="search-page">
    <NavBar
      title="搜索"
      :show-back="true"
      custom-class="search-nav"
      @back="handleBack"
    />

    <view class="search-bar">
      <view class="search-input-wrapper">
        <uni-icons
          type="search"
          size="20"
          color="#9ca3af"
        />
        <input
          v-model="keyword"
          class="search-input"
          type="text"
          placeholder="搜索用户昵称或账号"
          confirm-type="search"
          @confirm="handleSearch"
        />
      </view>
      <view
        class="search-button"
        @click="handleSearch"
      >
        <text class="search-button-text">
          搜索
        </text>
      </view>
    </view>

    <scroll-view
      class="content"
      scroll-y="true"
    >
      <view class="section-title">
        用户
      </view>

      <view
        v-if="isSearching"
        class="hint-text"
      >
      <view
        v-if="isSearching"
        class="hint-text"
      >
        正在搜索中...
      </view>

      <view
        v-else-if="hasSearched && userList.length === 0"
        class="hint-text"
      >
        暂未找到匹配的用户
      </view>

      <view
        v-else
        class="user-list"
      >
        <view
          v-for="user in userList"
          :key="user.userId"
          class="user-item"
          @click="handleUserClick(user)"
        >
          <image
            class="user-avatar"
            :src="user.avatar || '/static/default-avatar.png'"
            mode="aspectFill"
          />
          <view class="user-info">
            <text class="user-name">
              {{ user.nickname || '未命名用户' }}
            </text>
            <text class="user-stats">
              {{ (user.blogCount || 0) + ' 动态 · ' + (user.fansCount || 0) + ' 粉丝' }}
            </text>
          </view>
          <view
            class="follow-btn"
            :class="{
              followed: !!user._followed,
              pending: !!user._pending,
              disabled: isSelf(user) || !!user._pending,
            }"
            @click.stop="toggleFollow(user)"
          >
            <text class="follow-btn-text">
              {{ getFollowBtnText(user) }}
            </text>
          </view>
          <view
            class="follow-btn"
            :class="{
              followed: !!user._followed,
              pending: !!user._pending,
              disabled: isSelf(user) || !!user._pending,
            }"
            @click.stop="toggleFollow(user)"
          >
            <text class="follow-btn-text">
              {{ getFollowBtnText(user) }}
            </text>
          </view>
        </view>
      </view>

      <view class="divider" />

      <view class="section-title">
        动态（预留）
      </view>
      <view class="placeholder">
        预留「动态搜索结果」
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import NavBar from '@/components/NavBar.vue';
import { get, post } from '@/utils/api-utils/request.js';
import { useUserStore } from '@/store/user.js';
import { goToUserProfile } from '@/utils/navigation.js';

const keyword = ref('');
const isSearching = ref(false);
const hasSearched = ref(false);
const userList = ref([]);
const userStore = useUserStore();
const userStore = useUserStore();

const page = ref(1);
const size = 20;

const handleBack = () => {
  uni.navigateBack({
    delta: 1,
    fail: () => {
      uni.switchTab({ url: '/pages/index/index' });
    },
  });
};

const handleSearch = async () => {
  const kw = keyword.value.trim();
  if (!kw) {
    uni.showToast({
      title: '请输入搜索关键词',
      icon: 'none',
    });
    return;
  }

  isSearching.value = true;
  hasSearched.value = true;
  page.value = 1;

  try {
    const res = await get('/api/user/user-search', {
      params: {
        page: page.value,
        size,
        keyword: kw,
        sort: 'default',
      },
    });

    if (res && res.code === 0 && res.data) {
      const { userList: list = [] } = res.data;
      // 搜索接口未返回“是否已关注”关系，这里只维护本地状态：默认未关注
      userList.value = (Array.isArray(list) ? list : []).map((u) => ({
        ...u,
        _followed: false,
        _pending: false,
      }));
      // 搜索接口未返回“是否已关注”关系，这里只维护本地状态：默认未关注
      userList.value = (Array.isArray(list) ? list : []).map((u) => ({
        ...u,
        _followed: false,
        _pending: false,
      }));
    } else {
      userList.value = [];
      uni.showToast({
        title: res?.msg || '搜索失败',
        icon: 'none',
      });
    }
  } catch (error) {
    console.error('搜索用户失败:', error && error.message ? error.message : error);
    userList.value = [];
    uni.showToast({
      title: '搜索失败，请稍后重试',
      icon: 'none',
    });
  } finally {
    isSearching.value = false;
  }
};

const isSelf = (user) => {
  const currId = userStore.userInfo?.userId;
  return !!currId && Number(user?.userId) === Number(currId);
};

const getFollowBtnText = (user) => {
  if (isSelf(user)) return '自己';
  if (user?._pending) return '处理中';
  return user?._followed ? '已关注' : '关注';
};

const toggleFollow = async (user) => {
  if (!user || !user.userId) return;
  if (!userStore.token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none',
    });
    uni.switchTab({ url: '/pages/profile/profile' });
    return;
  }
  if (isSelf(user)) return;
  if (user._pending) return;

  const willUnfollow = !!user._followed;
  if (willUnfollow) {
    const confirmed = await new Promise((resolve) => {
      uni.showModal({
        title: '取消关注',
        content: '确定要取消关注该用户吗？',
        success: (r) => resolve(!!r.confirm),
        fail: () => resolve(false),
      });
    });
    if (!confirmed) return;
  }

  user._pending = true;
  try {
    const action = willUnfollow ? 'unfollow' : 'follow';
    const res = await post('/api/user/follow/operate', {
      targetUserId: user.userId,
      action,
    });
    if (res && res.code === 0) {
      user._followed = !willUnfollow;
      uni.showToast({
        title: willUnfollow ? '已取消关注' : '已关注',
        icon: 'none',
      });
    } else {
      uni.showToast({
        title: res?.msg || '操作失败',
        icon: 'none',
      });
    }
  } catch (err) {
    console.error('关注操作失败:', err && err.message ? err.message : err);
    uni.showToast({
      title: '操作失败，请稍后重试',
      icon: 'none',
    });
  } finally {
    user._pending = false;
  }
};

const isSelf = (user) => {
  const currId = userStore.userInfo?.userId;
  return !!currId && Number(user?.userId) === Number(currId);
};

const getFollowBtnText = (user) => {
  if (isSelf(user)) return '自己';
  if (user?._pending) return '处理中';
  return user?._followed ? '已关注' : '关注';
};

const toggleFollow = async (user) => {
  if (!user || !user.userId) return;
  if (!userStore.token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none',
    });
    uni.switchTab({ url: '/pages/profile/profile' });
    return;
  }
  if (isSelf(user)) return;
  if (user._pending) return;

  const willUnfollow = !!user._followed;
  if (willUnfollow) {
    const confirmed = await new Promise((resolve) => {
      uni.showModal({
        title: '取消关注',
        content: '确定要取消关注该用户吗？',
        success: (r) => resolve(!!r.confirm),
        fail: () => resolve(false),
      });
    });
    if (!confirmed) return;
  }

  user._pending = true;
  try {
    const action = willUnfollow ? 'unfollow' : 'follow';
    const res = await post('/api/user/follow/operate', {
      targetUserId: user.userId,
      action,
    });
    if (res && res.code === 0) {
      user._followed = !willUnfollow;
      uni.showToast({
        title: willUnfollow ? '已取消关注' : '已关注',
        icon: 'none',
      });
    } else {
      uni.showToast({
        title: res?.msg || '操作失败',
        icon: 'none',
      });
    }
  } catch (err) {
    console.error('关注操作失败:', err && err.message ? err.message : err);
    uni.showToast({
      title: '操作失败，请稍后重试',
      icon: 'none',
    });
  } finally {
    user._pending = false;
  }
};

const handleUserClick = (user) => {
  if (!user) return;
  goToUserProfile(user);
};
</script>

<style scoped>
.search-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f9fafb;
}

.search-nav {
  margin-bottom: 0;
}

.search-bar {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background-color: #ffffff;
  box-shadow: 0 1px 0 rgba(15, 23, 42, 0.04);
  z-index: 10;
}

.search-input-wrapper {
  flex: 1;
  flex-direction: row;
  display: flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 999px;
  background-color: #f3f4f6;
  gap: 6px;
}

.search-input {
  flex: 1;
  font-size: 14px;
}

.search-button {
  margin-left: 8px;
  padding: 6px 12px;
  border-radius: 20px;
  border-radius: 20px;
  background-color: #66ccff;
}

.search-button-text {
  font-size: 14px;
  color: #ffffff;
}

.content {
  flex: 1;
  height: 0;
  padding: 10px 12px 16px;
}

.section-title {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 8px;
}

.user-list {
  background-color: #ffffff;
  border-radius: 12px;
  overflow: hidden;
}

.user-item {
  flex-direction: row;
  display: flex;
  align-items: center;
  padding: 10px 12px;
  gap: 10px;
}

.user-item + .user-item {
  border-top-width: 1px;
  border-top-style: solid;
  border-top-color: #f3f4f6;
}

.user-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background-color: #e5e7eb;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 16px;
  color: #111827;
  font-weight: 600;
}

.user-stats {
  font-size: 12px;
  color: #9ca3af;
}

.follow-btn {
  height: 28px;
  margin-right: 10px;
  min-width: 64px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #66ccff;
  flex-shrink: 0;
}

.follow-btn.followed {
  background-color: #f3f4f6;
}

.follow-btn.disabled {
  opacity: 0.6;
}

.follow-btn-text {
  font-size: 12px;
  color: #ffffff;
  font-weight: 600;
}

.follow-btn.followed .follow-btn-text {
  color: #6b7280;
}

.follow-btn {
  height: 28px;
  margin-right: 10px;
  min-width: 64px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #66ccff;
  flex-shrink: 0;
}

.follow-btn.followed {
  background-color: #f3f4f6;
}

.follow-btn.disabled {
  opacity: 0.6;
}

.follow-btn-text {
  font-size: 12px;
  color: #ffffff;
  font-weight: 600;
}

.follow-btn.followed .follow-btn-text {
  color: #6b7280;
}

.hint-text {
  margin: 16px 0;
  text-align: center;
  font-size: 14px;
  color: #9ca3af;
}

.divider {
  height: 12px;
}

.placeholder {
  background-color: #f3f4f6;
  border-radius: 10px;
  padding: 10px 12px;
  font-size: 13px;
  color: #6b7280;
}
</style>

