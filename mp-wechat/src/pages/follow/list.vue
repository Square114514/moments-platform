<template>
  <view class="follow-page">
    <NavBar
      :title="pageTitle"
      :show-back="true"
      custom-class="follow-nav"
      @back="handleBack"
    />

    <scroll-view
      class="content"
      scroll-y="true"
      @scrolltolower="handleReachBottom"
    >
      <view class="section-title">
        {{ pageTitle }}（共 {{ total || 0 }} 人）
      </view>

      <view
        v-if="!loading && userList.length === 0"
        class="hint-text"
      >
        暂无{{ pageTitle }}用户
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
            <text class="user-status">
              {{ getStatusText() }}
            </text>
          </view>
        </view>

        <view
          v-if="loading"
          class="loading"
        >
          加载中...
        </view>
        <view
          v-else-if="!hasMore && userList.length > 0"
          class="loading"
        >
          没有更多了
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import NavBar from '@/components/NavBar.vue';
import { get } from '@/utils/api-utils/request.js';
import { useUserStore } from '@/store/user.js';
import { goToUserProfile } from '@/utils/navigation.js';

const userStore = useUserStore();

const type = ref('following'); // 'following' 或 'fans'
const pageTitle = computed(() => (type.value === 'fans' ? '粉丝' : '关注'));

const userId = ref(null);
const userList = ref([]);
const page = ref(1);
const size = 20;
const total = ref(0);
const loading = ref(false);
const hasMore = ref(true);

const handleBack = () => {
  uni.navigateBack({
    delta: 1,
    fail: () => {
      uni.switchTab({ url: '/pages/profile/profile' });
    },
  });
};

const getStatusText = () => {
  // 后端暂未提供当前登录用户与列表用户的双向关系，仅根据列表类型展示状态文案
  return type.value === 'fans' ? '粉丝' : '已关注';
};

const fetchList = async () => {
  if (loading.value || !hasMore.value || !userId.value) return;

  loading.value = true;
  try {
    const path =
      type.value === 'fans'
        ? '/api/user/follow/fans'
        : '/api/user/follow/following';

    const res = await get(path, {
      params: {
        page: page.value,
        size,
        userId: userId.value,
      },
    });

    if (res && res.code === 0 && res.data) {
      const {
        userList: list = [],
        total: t = 0,
        page: respPage = page.value,
        size: respSize = size,
      } = res.data;

      total.value = t || 0;

      if (respPage === 1) {
        userList.value = Array.isArray(list) ? list : [];
      } else {
        userList.value = userList.value.concat(Array.isArray(list) ? list : []);
      }

      const loaded = (respPage || page.value) * (respSize || size);
      if (loaded >= (t || 0)) {
        hasMore.value = false;
      } else {
        hasMore.value = true;
        page.value = (respPage || page.value) + 1;
      }
    } else {
      uni.showToast({
        title: res?.msg || '加载失败',
        icon: 'none',
      });
      hasMore.value = false;
    }
  } catch (err) {
    console.error('获取关注/粉丝列表失败:', err && err.message ? err.message : err);
    uni.showToast({
      title: '加载失败，请稍后重试',
      icon: 'none',
    });
  } finally {
    loading.value = false;
  }
};

const handleReachBottom = () => {
  if (hasMore.value) {
    fetchList();
  }
};

const handleUserClick = (user) => {
  if (!user) return;
  goToUserProfile(user);
};

onLoad((options) => {
  const typeParam = options?.type === 'fans' ? 'fans' : 'following';
  type.value = typeParam;

  const uidFromParam = options?.userId ? Number(options.userId) : null;
  const uidFromStore = userStore.userInfo?.userId || null;

  const finalUid = uidFromParam || uidFromStore;
  if (!finalUid) {
    uni.showToast({
      title: '用户信息异常，请重新登录',
      icon: 'none',
    });
    return;
  }

  userId.value = finalUid;
  page.value = 1;
  total.value = 0;
  userList.value = [];
  hasMore.value = true;

  fetchList();
});
</script>

<style scoped>
.follow-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f9fafb;
}

.follow-nav {
  margin-bottom: 0;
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

.user-status {
  font-size: 12px;
  color: #9ca3af;
}

.hint-text {
  margin: 16px 0;
  text-align: center;
  font-size: 14px;
  color: #9ca3af;
}

.loading {
  padding: 10px 0;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
}
</style>

