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
          @click.stop="handleAvatarClick"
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

            <view
              v-if="!isVisitorMode"
              class="btn-group"
            >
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

          <view class="stats-row">
            <view
              class="stat-item"
              @click="handleStatClick('blogs')"
            >
              <text class="stat-number">
                {{ stats.blogCount || 0 }}
              </text>
              <text class="stat-label">
                动态
              </text>
            </view>
            <view
              class="stat-item"
              @click="handleStatClick('following')"
            >
              <text class="stat-number">
                {{ stats.followCount || 0 }}
              </text>
              <text class="stat-label">
                关注
              </text>
            </view>
            <view
              class="stat-item"
              @click="handleStatClick('fans')"
            >
              <text class="stat-number">
                {{ stats.fansCount || 0 }}
              </text>
              <text class="stat-label">
                粉丝
              </text>
            </view>
          </view>

          <view class="stats-row">
            <view
              class="stat-item"
              @click="handleStatClick('blogs')"
            >
              <text class="stat-number">
                {{ stats.blogCount || 0 }}
              </text>
              <text class="stat-label">
                动态
              </text>
            </view>
            <view
              class="stat-item"
              @click="handleStatClick('following')"
            >
              <text class="stat-number">
                {{ stats.followCount || 0 }}
              </text>
              <text class="stat-label">
                关注
              </text>
            </view>
            <view
              class="stat-item"
              @click="handleStatClick('fans')"
            >
              <text class="stat-number">
                {{ stats.fansCount || 0 }}
              </text>
              <text class="stat-label">
                粉丝
              </text>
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
                  {{ formatPublishTime(item.publishTime) }}
                </text>
              </view>
              
              <view class="content">
                {{ item.content }}
              </view>

              <view
                v-if="item.mediaList && item.mediaList.length > 0"
                class="media-container"
              >
                <view
                  v-if="hasVideo(item.mediaList)"
                  class="video-cover-wrapper"
                  @click.stop="goToDetail(item.blogId)"
                >
                  <image
                    class="main-img"
                    :src="getVideoCover(item.mediaList)"
                    mode="aspectFill"
                  />
                  <view class="video-play-badge">
                    <view class="play-triangle" />
                  </view>
                </view>

                <image
                  v-else
                  class="main-img"
                  :src="item.mediaList[0].url"
                  mode="widthFix"
                  @click.stop="previewBlogImage(item.mediaList, 0)"
                />
              </view>

              <view class="footer-inline">
                <text class="views">
                  {{ item.commentCount || 0 }} 评论
                </text>
                <text class="likes">
                  {{ item.likeCount || 0 }} 赞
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
        v-if="allMediaItems.length === 0 && !loading"
        class="empty"
      >
        暂无媒体
      </view>
      <view class="media-grid">
        <view
          v-for="(media, idx) in allMediaItems"
          :key="idx"
          class="media-item"
          @click="handleMediaClick(media)"
        >
          <image
            class="media-img"
            :src="media.mediaType === 'video' ? (media.previewUrl || media.url) : media.url"
            mode="aspectFill"
          />
          <view
            v-if="media.mediaType === 'video'"
            class="grid-video-mark"
          >
            <uni-icons
              type="videocam-filled"
              size="20"
              color="#fff"
            />
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { get, del, post } from '@/utils/api-utils/request';
import { useUserStore } from '@/store/user';
import { useNavStore } from '@/store/nav';
import { formatPublishTime } from '@/utils/formatTime.js';
import NavBar from '@/components/NavBar.vue';
import { goToUserProfile } from '@/utils/navigation.js';

const userStore = useUserStore();
const navStore = useNavStore();

// 访客模式：当从他人头像进入时，展示“他人主页”
const isVisitorMode = ref(false);
const visitorProfile = ref(null);

// 数据状态
const blogs = ref([]);
const loading = ref(false);
const actionId = ref(null);
const activeTab = ref('moments');
const allMediaItems = ref([]);

const stats = ref({
  blogCount: 0,
  likeCount: 0,
  followCount: 0,
  fansCount: 0,
});

// 用户信息计算属性（兼容自己 & 他人主页）
const avatarUrl = computed(() => {
  if (isVisitorMode.value && visitorProfile.value?.avatar) {
    return visitorProfile.value.avatar;
  }
  return userStore.userInfo?.avatar || '/static/default-avatar.png';
});

const displayName = computed(() => {
  if (isVisitorMode.value && visitorProfile.value?.nickname) {
    return visitorProfile.value.nickname;
  }
  return userStore.userInfo?.nickname || userStore.userInfo?.account || '未登录用户';
});

const userBio = computed(() => {
  if (isVisitorMode.value && visitorProfile.value?.bio) {
    return visitorProfile.value.bio;
  }
  return userStore.userInfo?.bio || '';
});

const handleAvatarClick = () => {
  // 再次点击头像时，回到「我的主页」模式
  goToUserProfile();
};

const fetchUserStats = async (targetUserId) => {
  const userId = targetUserId || userStore.userInfo?.userId;
  if (!userId) return;
  try {
    const res = await get('/api/user/statistics', {
      params: {
        userId,
      },
    });
    if (res && res.code === 0 && res.data) {
      stats.value = {
        blogCount: res.data.blogCount || 0,
        likeCount: res.data.likeCount || 0,
        followCount: res.data.followCount || 0,
        fansCount: res.data.fansCount || 0,
      };
    }
  } catch (err) {
    console.error('获取用户统计数据失败', err && err.message ? err.message : err);
  }
};

// --- 退出登录 ---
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

const handleLogout = async () => {
  uni.showLoading({ title: '正在退出...' });
  try {
    await post('/api/auth/logout');
    uni.removeStorageSync('token');
    if (userStore.setUserInfo) userStore.setUserInfo(null);
    if (userStore.setToken) userStore.setToken('');
    // 退出登录时同步清理访客主页缓存
    uni.removeStorageSync('visitedUserProfile');
    uni.showToast({ title: '已退出登录', icon: 'success' });
  } catch (err) {
    console.error('Logout error', err);
    uni.removeStorageSync('token');
    uni.switchTab({ url: '/pages/profile/profile' });
  } finally {
    uni.hideLoading();
  }
};

// --- 获取当前登录用户的动态列表 (OpenAPI V2) ---
const fetchMyBlogs = async () => {
  if (!userStore.token || isVisitorMode.value) return;
  loading.value = true;
  try {
    const [blogsRes, userRes] = await Promise.all([
      // 使用 V2 接口
      get('/api/v2/my/blogs', { params: { page: 1, size: 10, sort: 'time' } }),
      get('/api/user/me').catch(() => ({ code: -1 })),
    ]);

    // 更新用户信息
    if (userRes.code === 0 && userRes.data) {
      userStore.setUserInfo({
        ...userStore.userInfo,
        ...userRes.data,
      });
    }

    // 统计数据依赖 userId，优先在更新用户信息后拉取
    fetchUserStats();

    // 统计数据依赖 userId，优先在更新用户信息后拉取
    fetchUserStats();

    // 处理动态列表
    if (blogsRes.code === 0) {
      const list = blogsRes.data?.blogList || [];
      
      // 数据映射
      blogs.value = list.map((b) => ({
        blogId: b.blogId,
        content: b.content,
        // API 返回的就是 mediaList 对象数组
        mediaList: b.mediaList || [],
        publishTime: b.publishTime,
        commentCount: b.commentCount || 0,
        likeCount: b.likeCount || 0,
      }));

      // 聚合所有媒体数据，用于媒体墙
      allMediaItems.value = [];
      blogs.value.forEach(blog => {
        if (blog.mediaList && blog.mediaList.length > 0) {
          const itemsWithId = blog.mediaList.map(m => ({ ...m, blogId: blog.blogId }));
          allMediaItems.value.push(...itemsWithId);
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

/**
 * 访客模式：从公共看板 /api/v2/blogs 中筛选某个作者的动态
 * 仅前端过滤，可能无法覆盖非常久远的历史动态
 */
const fetchVisitorBlogs = async () => {
  const targetId = visitorProfile.value?.userId;
  if (!targetId) return;

  loading.value = true;
  blogs.value = [];
  allMediaItems.value = [];

  const pageSize = 10;
  const maxPage = 5;
  let page = 1;
  let hasMore = true;
  const collected = [];

  try {
    while (hasMore && page <= maxPage) {
      const res = await get('/api/v2/blogs', {
        params: {
          page,
          size: pageSize,
          sort: 'time',
        },
      });

      if (!res || res.code !== 0 || !res.data) {
        hasMore = false;
        break;
      }

      const {
        blogList: rawList = [],
        page: respPage = page,
        size: respSize = pageSize,
        total = 0,
      } = res.data;

      if (!Array.isArray(rawList) || rawList.length === 0) {
        hasMore = false;
        break;
      }

      const matched = rawList.filter(
        (item) =>
          item &&
          item.author &&
          item.author.userId !== undefined &&
          Number(item.author.userId) === Number(targetId),
      );

      matched.forEach((b) => {
        const blog = {
          blogId: b.blogId,
          content: b.content,
          mediaList: b.mediaList || [],
          publishTime: b.publishTime,
          commentCount: b.commentCount || 0,
          likeCount: b.likeCount || 0,
        };
        collected.push(blog);
      });

      const loaded = (respPage || page) * (respSize || pageSize);
      hasMore = loaded < (total || 0);
      page = (respPage || page) + 1;
    }

    blogs.value = collected;

    allMediaItems.value = [];
    blogs.value.forEach((blog) => {
      if (blog.mediaList && blog.mediaList.length > 0) {
        const itemsWithId = blog.mediaList.map((m) => ({ ...m, blogId: blog.blogId }));
        allMediaItems.value.push(...itemsWithId);
      }
    });
  } catch (err) {
    console.error('加载访客动态失败', err);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    loading.value = false;
  }
};

// --- 辅助函数 ---
const hasVideo = (mediaList) => {
  return mediaList && mediaList.some(m => m.mediaType === 'video');
};

const getVideoCover = (mediaList) => {
  const video = mediaList.find(m => m.mediaType === 'video');
  return video ? (video.previewUrl || video.url) : '';
};

// --- 交互逻辑 ---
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
      allMediaItems.value = allMediaItems.value.filter(m => m.blogId !== blogId);
      uni.showToast({ title: '已删除', icon: 'success' });
    } else {
      uni.showToast({ title: res.msg || '删除失败', icon: 'none' });
    }
  } catch (err) {
    console.error('删除失败', err);
    uni.showToast({ title: '删除失败', icon: 'none' });
  }
};

const goToEditProfile = () => {
  uni.navigateTo({ url: '/pages/profile/editProfile' });
};

const handleStatClick = (type) => {
  if (type === 'blogs') {
    activeTab.value = 'moments';
    uni.pageScrollTo({
      scrollTop: 0,
      duration: 300,
    });
    return;
  }

  const baseUserId = isVisitorMode.value
    ? visitorProfile.value?.userId
    : userStore.userInfo?.userId;
  const userId = baseUserId;
  if (!userId) {
    uni.showToast({
      title: '用户信息异常，请重新登录',
      icon: 'none',
    });
    return;
  }

  const pageType = type === 'fans' ? 'fans' : 'following';
  uni.navigateTo({
    url: `/pages/follow/list?type=${pageType}&userId=${userId}`,
  });
};

const previewBlogImage = (mediaList, index) => {
  const images = mediaList.filter(m => m.mediaType === 'image').map(m => m.url);
  uni.previewImage({
    urls: images,
    current: index,
  });
};

const handleMediaClick = (media) => {
  if (media.mediaType === 'video') {
    goToDetail(media.blogId);
  } else {
    uni.previewImage({
      urls: [media.url],
      current: 0,
    });
  }
};

const goToDetail = (blogId) => {
  navStore.setFromPage('/pages/profile/profile');
  navStore.setCurrentBlogId(blogId);
  uni.switchTab({ url: '/pages/details/details' });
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

const initProfileMode = () => {
  const stored = (() => {
    try {
      return uni.getStorageSync('visitedUserProfile');
    } catch {
      return null;
    }
  })();

  const currId = userStore.userInfo?.userId;
  if (stored && stored.userId && (!currId || Number(stored.userId) !== Number(currId))) {
    isVisitorMode.value = true;
    visitorProfile.value = stored;
  } else {
    isVisitorMode.value = false;
    visitorProfile.value = null;
  }
};

const refresh = () => {
  if (isVisitorMode.value) {
    fetchUserStats(visitorProfile.value?.userId);
    fetchVisitorBlogs();
  } else {
    fetchMyBlogs();
    fetchUserStats();
  }
};

onShow(() => {
  initProfileMode();
  if (isVisitorMode.value) {
    fetchUserStats(visitorProfile.value?.userId);
    fetchVisitorBlogs();
  } else {
    fetchMyBlogs();
    fetchUserStats();
  }
  navStore.setCurrentPage('/pages/profile/profile');
});

onMounted(() => {
  initProfileMode();
  if (isVisitorMode.value) {
    fetchUserStats(visitorProfile.value?.userId);
    fetchVisitorBlogs();
  } else {
    fetchMyBlogs();
    fetchUserStats();
  }
  navStore.setCurrentPage('/pages/profile/profile');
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
  margin-top: -56px;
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

.btn-group {
  display: flex;
  gap: 8px;
}

.edit-btn {
  display: flex;
  background: #66CCFF;
  border-radius: 20px;
  padding: 8px 16px;
  align-items: center;
  justify-content: center;
}

.edit-text {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

.logout-btn {
  display: flex;
  background: #f3f4f6;
  border-radius: 20px;
  padding: 8px 16px;
  align-items: center;
  justify-content: center;
}

.logout-text {
  font-size: 14px;
  color: #ef4444;
  font-weight: 500;
}

.stats-row {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
}

.stats-row {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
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
  padding: 4px 21%;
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

.card {
  background: #fff;
  border-radius: 0;
  padding: 7px 16px;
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

.content {
  font-size: 16px;
  color: #111827;
  line-height: 1.6;
  word-wrap: break-word;
  word-break: break-all;
  white-space: pre-wrap;
}

.media-container {
  margin-top: 4px;
}

.main-img {
  width: 100%;
  border-radius: 8px;
  background: #e5e7eb;
  object-fit: cover;
}

.video-cover-wrapper {
  position: relative; 
  width: 100%;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  background: #000;
}

.video-cover-wrapper .main-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-play-badge {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 56px;
  height: 56px;
  border-radius: 28px;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 5;
}

.play-triangle {
  width: 0;
  height: 0;
  border-left: 14px solid #fff;
  border-top: 9px solid transparent;
  border-bottom: 9px solid transparent;
  transform: translateX(2px);
}

.footer-inline {
  margin-top: 4px;
  font-size: 12px;
  color: #9ca3af;
  display: flex;
}

.views {
  display: flex;
  align-items: center;
}

.likes {
  margin-left: 12px;
  font-size: 12px;
  color: #9ca3af;
}

/* 更多操作按钮及下拉 */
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
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f0f0f0;
}

.media-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.grid-video-mark {
  position: absolute;
  right: 5px;
  top: 5px;
  background: rgba(0,0,0,0.4);
  border-radius: 50%;
  padding: 2px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
