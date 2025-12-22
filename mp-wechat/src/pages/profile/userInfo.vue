<template>
  <view class="page">
    <NavBar title="我的动态" />

    <view class="cover">
      <image
        class="cover-img"
        src="https://picsum.photos/800/260?blur=2"
        mode="aspectFill"
      />
    </view>

    <view class="profile-card">
      <view class="profile-header">
        <image
          class="avatar"
          :src="avatarUrl"
          mode="aspectFill"
        />
        <view class="profile-info">
          <view class="name-row">
            <view class="name-section">
              <text class="name">
                {{ displayName }}
              </text>
              <text 
                v-if="userBio"
                class="bio"
              >
                {{ userBio }}
              </text>
            </view>
            
            <view class="btn-group">
              <view 
                class="edit-btn"
                @click="goToEditProfile"
              >
                <text class="edit-text">
                  编辑资料
                </text>
              </view>
              <view 
                class="logout-btn"
                @click="confirmLogout"
              >
                <text class="logout-text">
                  退出登录
                </text>
              </view>
            </view>
          </view>
        </view>
      </view>
      <view class="tabs">
        <text 
          class="tab"
          :class="{ active: activeTab === 'moments' }"
          @click="activeTab = 'moments'"
        >
          动态
        </text>
        <text 
          class="tab"
          :class="{ active: activeTab === 'media' }"
          @click="activeTab = 'media'"
        >
          媒体
        </text>
      </view>
    </view>

    <view 
      v-if="activeTab === 'moments'"
      class="list"
    >
      <view
        v-for="item in blogs"
        :key="item.blogId"
        class="card"
        @click="goToDetail(item.blogId)"
      >
        <view class="card-header">
          <view class="card-author">
            <image
              class="mini-avatar"
              :src="avatarUrl"
              mode="aspectFill"
            />
            <view class="meta-content">
              <view class="meta">
                <text class="nickname">
                  {{ displayName }}
                </text>
                <text class="time">
                  {{ formatDate(item.publishTime) }}
                </text>
              </view>
              <view class="content">
                {{ item.content }}
              </view>
              <view class="footer-inline">
                <text class="views">
                  浏览 {{ item.viewCount || 0 }} 次
                </text>
              </view>
            </view>
          </view>
          <view
            class="more-btn"
            @click.stop="toggleActions(item.blogId)"
          >
            <uni-icons
              type="more-filled"
              size="20"
              color="#6b7280"
            />
            <view
              v-if="actionId === item.blogId"
              class="dropdown"
            >
              <view
                class="dropdown-item"
                @click.stop="goToEdit(item.blogId)"
              >
                编辑
              </view>
              <view
                class="dropdown-item danger"
                @click.stop="confirmDelete(item.blogId)"
              >
                删除
              </view>
            </view>
          </view>
        </view>

        <image
          v-if="item.images && item.images.length > 0"
          class="main-img"
          :src="item.images[0]"
          mode="widthFix"
        />
      </view>

      <view
        v-if="!loading && blogs.length === 0"
        class="empty"
      >
        暂无动态，去发布一条吧～
      </view>
    </view>

    <view 
      v-if="activeTab === 'media'"
      class="media-list"
    >
      <view
        v-if="mediaImages.length === 0 && !loading"
        class="empty"
      >
        暂无媒体
      </view>
      <view class="media-grid">
        <view
          v-for="(img, idx) in mediaImages"
          :key="idx"
          class="media-item"
          @click="previewImage(img, idx)"
        >
          <image
            class="media-img"
            :src="img"
            mode="aspectFill"
          />
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
// 修改点：引入 post 方法
import { get, del, post } from '@/utils/api-utils/request';
import { useUserStore } from '@/store/user';
import { useNavStore } from '@/store/nav';
import NavBar from '@/components/NavBar.vue';

const userStore = useUserStore();
const navStore = useNavStore();
const blogs = ref([]);
const loading = ref(false);
const actionId = ref(null);
const activeTab = ref('moments');
const mediaImages = ref([]);

const avatarUrl = computed(() => {
  return userStore.userInfo?.avatar || '/static/default-avatar.png';
});

const displayName = computed(() => {
  return userStore.userInfo?.nickname || userStore.userInfo?.account || '未登录用户';
});

const userBio = computed(() => {
  return userStore.userInfo?.bio || '';
});

// 新增：退出登录确认逻辑
const confirmLogout = () => {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出当前账号吗？',
    success: (res) => {
      if (res.confirm) {
        handleLogout();
      }
    },
  });
};

// 新增：调用登出 API
const handleLogout = async () => {
  uni.showLoading({ title: '正在退出...' });
  try {
    // 调用后端登出接口（无论成功失败，前端都应该清除状态）
    await post('/api/auth/logout');
    
    // 清除本地存储的 Token
    uni.removeStorageSync('token'); // 假设你的 token key 是 'token'
    
    // 清空 Store 中的用户信息 (假设 store 有 clear 方法，或者手动重置)
    // 如果 store 没有 clearUserInfo 方法，可以传入 null 或空对象
    if (userStore.setUserInfo) {
      userStore.setUserInfo(null); 
    }
    if (userStore.setToken) {
      userStore.setToken('');
    }

    uni.showToast({ title: '已退出登录', icon: 'success' });
    
    // 延迟跳转到登录页
    setTimeout(() => {
      uni.switchTab({
        url: '/pages/profile/profile', // 请确保路径正确
      });
    }, 800);
    
  } catch (err) {
    console.error('Logout error', err);
    // 即使接口报错，为了安全，通常前端也要强制登出
    uni.removeStorageSync('token');
    uni.switchTab({ url: '/pages/profile/profile' });
  } finally {
    uni.hideLoading();
  }
};

const fetchMyBlogs = async () => {
  loading.value = true;
  try {
    const [blogsRes, userRes] = await Promise.all([
      get('/api/my/blogs', { params: { page: 1, size: 10 } }),
      get('/api/user/me').catch(() => ({ code: -1 })),
    ]);
    
    if (userRes.code === 0 && userRes.data) {
      userStore.setUserInfo({
        ...userStore.userInfo,
        ...userRes.data,
      });
    }
    
    if (blogsRes.code === 0) {
      blogs.value = (blogsRes.data?.blogList || []).map((b) => ({
        blogId: b.blogId,
        content: b.content,
        images: b.images || [],
        publishTime: b.publishTime,
        commentCount: b.commentCount || 0,
        viewCount: b.viewCount || 0,
      }));
      mediaImages.value = [];
      blogs.value.forEach(blog => {
        if (blog.images && blog.images.length > 0) {
          mediaImages.value.push(...blog.images);
        }
      });
    } else {
      uni.showToast({ title: blogsRes.msg || '加载失败', icon: 'none' });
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

const formatDate = (dateStr) => {
  if (!dateStr) return '--';
  const date = new Date(dateStr);
  const year = date.getFullYear();
  const month = date.getMonth() + 1;
  const day = date.getDate();
  return `${year}年${month}月${day}日`;
};

const goToEditProfile = () => {
  uni.navigateTo({
    url: '/pages/profile/editProfile',
  });
};

const previewImage = (current, index) => {
  uni.previewImage({
    urls: mediaImages.value,
    current: current,
  });
};

const goToDetail = (blogId) => {
  navStore.setFromPage('/pages/profile/profile');
  navStore.setCurrentBlogId(blogId);
  uni.switchTab({
    url: '/pages/details/details',
  });
};

const goToEdit = (blogId) => {
  actionId.value = null;
  setTimeout(() => {
    navStore.setCurrentBlogId(blogId);
    navStore.setEditMode(true);
    navStore.setFromPage('/pages/profile/profile');
    uni.switchTab({
      url: '/pages/post/post',
      fail: (err) => {
        console.error('跳转编辑页面失败', err);
        uni.showToast({ title: '跳转失败，请重试', icon: 'none' });
      },
    });
  }, 100);
};

const refresh = () => {
  fetchMyBlogs();
};

onShow(() => {
  fetchMyBlogs();
});

defineExpose({ refresh });
</script>

<style scoped>
.page {
  background: #fff;
  min-height: 100vh;
  padding-bottom: 120rpx;
}

.cover {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
}

.profile-card {
  margin: -50px 0 0 0;
  background: #fff;
  border-radius: 0;
  padding: 0;
  box-shadow: none;
  position: relative;
}

.profile-header {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  gap: 12px;
}

.avatar {
  width: 80px;
  height: 80px;
  margin-top:-56px;
  border-radius: 50%;
  border: 2px solid #fff;
  background: #e5e7eb;
  object-fit: cover;
  flex-shrink: 0;
}

.profile-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.name-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.name {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

.bio {
  font-size: 14px;
  color: #9ca3af;
  line-height: 1.4;
}

/* 新增：按钮组样式 */
.btn-group {
  display: flex;
  gap: 8px; /* 两个按钮之间的间距 */
}

/* 编辑按钮 (保持原有样式基础) */
.edit-btn {
  display: flex;
  background: #66CCFF;
  border-radius: 20px;
  padding: 8px 16px; /* 稍微调整padding以适应两个按钮 */
  align-items: center;
  justify-content: center;
}

.edit-text {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

/* 新增：退出按钮样式 (尺寸同 edit-btn) */
.logout-btn {
  display: flex;
  background: #f3f4f6; /* 灰色背景用于区分 */
  border-radius: 20px;
  padding: 8px 16px;
  align-items: center;
  justify-content: center;
}

.logout-text {
  font-size: 14px;
  color: #ef4444; /* 红色文字表示危险操作 */
  font-weight: 500;
}

.tabs {
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
}

.tab {
  color: #6b7280;
  font-size: 16px;
  position: relative;
  margin-top:16px;
  padding:4px 21%;
}

.tab.active {
  color: #66CCFF;
  font-weight: 600;
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 2px;
  background: #66CCFF;
  border-radius: 1px;
}

.list {
  margin-top: 0;
  padding: 0 0 80px;
  background: #fff;
}

.card {
  background: #fff;
  border-radius: 0;
  padding:7px 16px;
  margin-bottom: 0;
  border-bottom: 1px solid #f0f0f0;
  position: relative;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  position: relative;
}

.card-author {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  flex: 1;
}

.mini-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e5e7eb;
  flex-shrink: 0;
}

.meta-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
  padding-right: 8px;
}

.meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nickname {
  font-size: 16px;
  color: #111827;
  font-weight: 600;
}

.time {
  font-size: 12px;
  color: #6b7280;
}

.more-btn {
  position: relative;
  flex-shrink: 0;
  z-index: 2;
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
  font-size: 16px;
  color: #111827;
  line-height: 1.6;
  margin-top: 4px;
  word-wrap: break-word;
  word-break: break-all;
  white-space: pre-wrap;
}

.main-img {
  width: 100%;
  border-radius: 8px;
  margin-top: 12px;
  background: #e5e7eb;
  object-fit: cover;
}

.footer {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  color: #6b7280;
  font-size: 14px;
}

.footer-inline {
  margin-top: 4px;
  font-size: 12px;
  color: #9ca3af;
}

.views {
  display: flex;
  align-items: center;
}

.empty {
  text-align: center;
  color: #9ca3af;
  padding: 40%;
}

.media-list {
  padding: 0 0 80px;
  background: #fff;
}

.media-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2px;
  padding: 0;
}

.media-item {
  aspect-ratio: 1;
  overflow: hidden;
  background: #f0f0f0;
}

.media-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
