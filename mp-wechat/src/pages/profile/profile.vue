<template>
  <view class="page">
    <view class="top-bar">
      <view class="back-space" />
      <text class="title">
        我的动态
      </text>
      <view class="menu-space" />
    </view>

    <view class="cover">
      <image
        class="cover-img"
        src="https://picsum.photos/800/260?blur=2"
        mode="aspectFill"
      />
    </view>

    <view class="profile-card">
      <image
        class="avatar"
        :src="avatarUrl"
        mode="aspectFill"
      />
      <view class="name">
        {{ displayName }}
      </view>
      <view class="tabs">
        <text class="tab active">
          动态
        </text>
      </view>
    </view>

    <view class="list">
      <view
        v-for="item in blogs"
        :key="item.blogId"
        class="card"
      >
        <view class="card-header">
          <view class="card-author">
            <image
              class="mini-avatar"
              :src="avatarUrl"
              mode="aspectFill"
            />
            <view class="meta">
              <text class="nickname">
                {{ displayName }}
              </text>
              <text class="time">
                {{ item.publishTime || '--' }}
              </text>
            </view>
          </view>
          <view
            class="more-btn"
            @click="toggleActions(item.blogId)"
          >
            <uni-icons
              type="more-filled"
              size="22"
              color="#6b7280"
            />
            <view
              v-if="actionId === item.blogId"
              class="dropdown"
            >
              <view
                class="dropdown-item danger"
                @click.stop="confirmDelete(item.blogId)"
              >
                删除
              </view>
            </view>
          </view>
        </view>

        <view class="content">
          {{ item.content }}
        </view>

        <image
          v-if="item.images && item.images.length > 0"
          class="main-img"
          :src="item.images[0]"
          mode="aspectFill"
        />

        <view class="footer">
          <view class="views">
            浏览 {{ item.viewCount || 0 }} 次
          </view>
          <uni-icons
            type="chat"
            size="18"
            color="#9ca3af"
          />
        </view>
      </view>

      <view
        v-if="!loading && blogs.length === 0"
        class="empty"
      >
        暂无动态，去发布一条吧～
      </view>
    </view>

    <view
      class="fab"
      @click="goPost"
    >
      <uni-icons
        type="plusempty"
        size="28"
        color="#fff"
      />
    </view>

    <TabBar />
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { get, del } from '@/utils/api-utils/request';
import { getToken } from '@/utils/storage';
import { useUserStore } from '@/store/user';
import TabBar from '../../components/TabBar.vue';

const userStore = useUserStore();
const blogs = ref([]);
const loading = ref(false);
const actionId = ref(null);

const avatarUrl = computed(() => {
  return userStore.userInfo?.avatar || '/static/default-avatar.png';
});

const displayName = computed(() => {
  return userStore.userInfo?.nickname || userStore.userInfo?.account || '未登录用户';
});

const ensureLogin = () => {
  const token = getToken();
  if (!token) {
    uni.showToast({ title: '请先登录', icon: 'none' });
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/login/login' });
    }, 500);
    return false;
  }
  return true;
};

const fetchMyBlogs = async () => {
  if (!ensureLogin()) return;
  loading.value = true;
  try {
    const res = await get('/api/my/blogs', { params: { page: 1, size: 10 } });
    if (res.code === 0) {
      blogs.value = (res.data?.blogList || []).map((b) => ({
        blogId: b.blogId,
        content: b.content,
        images: b.images || [],
        publishTime: b.publishTime,
        commentCount: b.commentCount || 0,
        viewCount: b.viewCount || 0,
      }));
    } else {
      uni.showToast({ title: res.msg || '加载失败', icon: 'none' });
    }
  } catch (err) {
    console.error('加载我的动态失败', err);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

const toggleActions = (id) => {
  actionId.value = actionId.value === id ? null : id;
};

const confirmDelete = (blogId) => {
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，是否继续？',
    success: async (r) => {
      if (r.confirm) {
        await deleteBlog(blogId);
      }
      actionId.value = null;
    },
  });
};

const deleteBlog = async (blogId) => {
  try {
    const res = await del(`/api/blogs/${blogId}`);
    if (res.code === 0) {
      blogs.value = blogs.value.filter((b) => b.blogId !== blogId);
      uni.showToast({ title: '已删除', icon: 'success' });
    } else {
      uni.showToast({ title: res.msg || '删除失败', icon: 'none' });
    }
  } catch (err) {
    console.error('删除失败', err);
    uni.showToast({ title: '删除失败', icon: 'none' });
  }
};

const goPost = () => {
  if (!ensureLogin()) return;
  uni.navigateTo({ url: '/pages/post/post' });
};

onMounted(() => {
  fetchMyBlogs();
});

// 每次页面展示刷新
onShow(() => {
  fetchMyBlogs();
  if (!userStore.token) {
    uni.navigateTo({
      url: '/pages/login/login',
    });
  }
});
</script>

<style scoped>
.page {
  background: #f5f6fa;
  min-height: 100vh;
  padding-bottom: 120rpx;
}

.top-bar {
  height: 48px;
  padding: 0 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 32rpx;
  font-weight: 700;
}

.back-space,
.menu-space {
  width: 44px;
  height: 44px;
}

.cover {
  width: 100%;
  height: 220px;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
}

.profile-card {
  margin: -50px 16px 0;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}

.avatar {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  border: 2px solid #fff;
  background: #e5e7eb;
  object-fit: cover;
  margin-bottom: 4px;
}

.name {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
}

.tabs {
  margin-top: 4px;
  border-top: 1px solid #e5e7eb;
  width: 100%;
  display: flex;
  gap: 20px;
  padding-top: 10px;
}

.tab {
  color: #6b7280;
  font-size: 28rpx;
}

.tab.active {
  color: #111827;
  font-weight: 600;
}

.list {
  margin-top: 12px;
  padding: 0 12px 80px;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  position: relative;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.mini-avatar {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  background: #e5e7eb;
}

.meta {
  display: flex;
  flex-direction: column;
}

.nickname {
  font-size: 28rpx;
  color: #111827;
  font-weight: 600;
}

.time {
  font-size: 24rpx;
  color: #6b7280;
  margin-top: 2px;
}

.more-btn {
  position: relative;
}

.dropdown {
  position: absolute;
  top: 26px;
  right: 0;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  z-index: 10;
  min-width: 120px;
}

.dropdown-item {
  padding: 12px;
  font-size: 28rpx;
  color: #111827;
}

.dropdown-item + .dropdown-item {
  border-top: 1px solid #f3f4f6;
}

.dropdown-item.danger {
  color: #ef4444;
}

.content {
  margin-top: 12px;
  font-size: 30rpx;
  color: #111827;
  line-height: 1.6;
}

.main-img {
  width: 100%;
  height: 320px;
  border-radius: 12px;
  margin-top: 12px;
  background: #e5e7eb;
  object-fit: cover;
}

.footer {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #6b7280;
  font-size: 26rpx;
}

.views {
  display: flex;
  align-items: center;
}

.empty {
  text-align: center;
  color: #9ca3af;
  padding: 30px 0;
}

.fab {
  position: fixed;
  right: 22px;
  bottom: 100px;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(120deg, #73c1ff, #66ccff);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 24px rgba(102, 204, 255, 0);
}
</style>
