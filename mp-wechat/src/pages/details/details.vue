<template>
  <view class="detail">
    <NavBar
      title="动态详情"
      :show-back="true"
      custom-class="detail-nav"
      @back="handleBack"
    />
    
    <scroll-view
      class="scroll-area"
      scroll-y="true"
      @scrolltolower="loadMoreComments"
    >
      <view class="post-detail">
        <view
          v-if="!postData.content && isLoading"
          class="loading-placeholder"
        >
          加载中...
        </view>

        <view
          v-else-if="postData.content"
          class="post"
        >
          <view class="author-info">
            <image
              class="author-avatar"
              :src="postData.author?.avatar ? postData.author.avatar : '/static/default-avatar.png'"
            />
            <text class="author-name">
              {{ postData.author?.nickname? postData.author.nickname : '未知用户' }}
            </text>
          </view>
          
          <view class="post-content">
            <view class="post-text">
              {{ postData.content }}
            </view>
            
            <view 
              v-if="postData.video && postData.video.url" 
              class="post-video-wrapper"
            >
              <video
                id="myVideo"
                class="post-video"
                :src="postData.video.url"
                :poster="postData.video.cover"
                controls
                object-fit="contain"
              ></video>
            </view>

            <view
              v-else-if="postData.images && postData.images.length > 0"
              class="post-images-swiper"
            >
              <swiper
                class="my-swiper"
                :indicator-dots="postData.images && postData.images.length > 1" 
                indicator-color="#999"
                indicator-active-color="#fff" 
                :autoplay="false"
                :circular="true"
              >
                <swiper-item
                  v-for="(item, index) in postData.images"
                  :key="index"
                >
                  <image
                    class="post-image-swiper"
                    :src="item"
                    mode="aspectFit"
                    @click="previewImage(index)"
                  />
                </swiper-item>
              </swiper>
            </view>
            
            <view class="date">
              <text class="post-date">
                {{ postData.publishTime }}
              </text>
            </view>
          </view>
        </view>
        
        <view class="comment-list">
          <commentItem
            v-for="(item) in commentList"
            :key="item.commentId"
            :data="item"
            @delete="handleDeleteComment"
          />
        </view>
        
        <view
          v-if="isLoading"
          class="loading-text"
        >
          加载中...
        </view>
        <view
          v-if="!hasMore && commentList.length > 0"
          class="loading-text"
        >
          没有更多评论了
        </view>
      </view>
    </scroll-view>
    
    <comment
      v-if="!!userStore.token"
      class=""
      :blog-id="currentBlogId"
      @comment="addComment"
    />
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onShow, onHide } from '@dcloudio/uni-app'; 
import commentItem from './commentItem.vue';
import comment from './comment.vue';
import NavBar from '@/components/NavBar.vue';
import { del, get } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';
import { useNavStore } from '@/store/nav.js';

const navStore = useNavStore();
const userStore = useUserStore();

const page = ref(1);
const size = ref(10);
const currentBlogId = ref(0);
const postData = ref({ images: [], video: null });
const hasMore = ref(true);
const isLoading = ref(false);
const commentList = ref([]);

onShow(() => {
  const newId = navStore.currentBlogId;
  if (newId) {
    currentBlogId.value = newId;
    postData.value = { images: [], video: null }; 
    commentList.value = [];

    page.value = 1;
    hasMore.value = true;
    isLoading.value = true;

    fetchDetail();
    fetchComment();
  }
});

onHide(() => {
  postData.value = { images: [], video: null };
  commentList.value = [];
});

const fetchDetail = async () => {
    try {
    const path = `/api/blogs/${currentBlogId.value}`;
    const responseBody = await get(path);
    console.log('fetchDetail response:', responseBody);
    if (responseBody && responseBody.code === 0 && responseBody.data) {
      const data = responseBody.data;
      // 兼容两种后端返回格式：
      // 1) v2: 使用 mediaList（包含 IMAGE/VIDEO 单元）
      // 2) 旧版: 直接返回 images 数组
      let images = [];
      let video = null;

      if (Array.isArray(data.mediaList) && data.mediaList.length > 0) {
        const medias = data.mediaList;
        images = medias
          .filter(m => (m.mediaType || '').toUpperCase() === 'IMAGE')
          .map(m => m.url || m.previewUrl || '');
        const videoRaw = medias.find(m => (m.mediaType || '').toUpperCase() === 'VIDEO');
        if (videoRaw) {
          video = {
            url: videoRaw.url || '',
            cover: videoRaw.previewUrl || videoRaw.url || '',
            duration: videoRaw.duration || 0,
            width: videoRaw.width || 0,
            height: videoRaw.height || 0,
          };
        }
      } else if (Array.isArray(data.images) && data.images.length > 0) {
        // 兼容旧版：有时后台会把视频放在 images 数组里（URL 为 mp4/mov）
        const legacyImages = data.images.slice();
        const videoExtRe = /\.(mp4|mov|m4v|webm)(\?|#|$)/i;
        const vidIdx = legacyImages.findIndex(u => typeof u === 'string' && videoExtRe.test(u));
        if (vidIdx !== -1) {
          const videoUrl = legacyImages[vidIdx];
          video = {
            url: videoUrl,
            cover: '',
            duration: 0,
            width: 0,
            height: 0,
          };
          // remove video url from images list
          legacyImages.splice(vidIdx, 1);
        }
        images = legacyImages;
      }

      postData.value = Object.assign({}, data, { images, video });
    }
  } catch (error) {
    console.error('获取帖子详情请求失败:', error.message);
  }
};

const fetchComment = async () => {
  if (!hasMore.value) return [];
  isLoading.value = true;
  
  try {
    const path = `/api/blogs/${currentBlogId.value}/comments`;
    const responseBody = await get(path, {
      params: {
        page: page.value,
        size: size.value,
      },
    });

    if (responseBody && responseBody.code === 0) {
      let newItems = responseBody.data.commentList;
      if (newItems.length === 0) {
        hasMore.value = false;
        return [];
      }
      if (newItems.length < size.value) {
        hasMore.value = false;
      }
            
      const formattedItems = newItems.map(item => ({
        commentId: item.commentId,
        authorId: item.author.userId,
        authorName: item.author.nickname, 
        commentTime: item.commentTime,
        authorAvatar: item.author.avatar ? item.author.avatar : '../../static/default-avatar.png',
        content: item.content,
      }));
            
      commentList.value.push(...formattedItems);
      page.value++;
      return formattedItems; 
    }
  } catch (error) {
    console.error('获取评论列表请求失败:', error.message);
  } finally {
    isLoading.value = false;
  }
};

const loadMoreComments = () => {
  if(hasMore.value && !isLoading.value){
    fetchComment();
  }
};

function previewImage(index) {
  uni.previewImage({
    current: index, 
    urls: postData.value.images, 
  });
}

function addComment(newComment){
  commentList.value.unshift(newComment);
}

function handleBack() {
  const target = navStore.fromPage;
  if (target) {
    // 清理记录，避免下次误用
    navStore.setFromPage(null);
    uni.switchTab({
      url: target,
      fail: () => {
        // 如果不是 tabBar 页面，再尝试普通跳转
        uni.navigateTo({
          url: target,
          fail: () => {
            // 最后兜底回首页
            uni.switchTab({ url: '/pages/index/index' });
          },
        });
      },
    });
    return;
  }

  uni.switchTab({
    url: '/pages/index/index',
  });
}

const handleDeleteComment = async (id) => {
  try{
    const response = await del(`/api/comments/${id}`);
    if(response.code === 0){
      uni.showToast({ title: '删除成功', icon: 'success' });
      commentList.value = commentList.value.filter(c => c.commentId !== id);
    }
  } catch (e){
    uni.showToast({ title: '删除失败', icon: 'none' });
  }
};
</script>

<style scoped>
.detail {
  display: flex;
  flex-direction: column;
  height: 100vh; 
  overflow: hidden;
  background: #ffffff;
  box-sizing: border-box;
}

.scroll-area {
  flex: 1;
  height: 0; 
  width: 100%;
  background-color: #fff;
}

.post-detail {
  padding-bottom: 90px;
}

.loading-placeholder {
  text-align: center;
  margin-top: 100px;
  color: #999;
}

.post-video-wrapper {
  margin-top: 14px;
  width: 100%;
  border-radius: 6px;
  overflow: hidden;
  background: #000;
  display: flex;
  justify-content: center;
}

.post-video {
  width: 100%;
  height: 225px; 
}

.author-avatar{ 
  border-radius: 50%; 
  width: 45px; 
  height: 46px; 
}
.detail-nav { 
  margin-bottom: 20px; 
}
.post{ 
  width: 100%; 
  padding: 0 16px 9px 16px; 
  border: solid #e5e7eb; 
  border-width: 0 0 1px 0; 
}
.author-info{ 
  display: flex; 
  gap: 9px; 
  align-items: center; 
}
.author-name { 
  font-weight: 600; 
  color: #1a1a1a; 
  font-size: 30rpx; 
  line-height: 1.4; 
}
.post-date { 
  font-size: 24rpx; 
  color: #94a3b8; 
  font-weight: 400; 
}
.post-content{ 
  margin-top: 9px; 
  width: calc(100vw - 32px); 
}
.post-text { 
  font-size: 16px; 
  color: #111827; 
  line-height: 1.6; 
  word-wrap: break-word; 
  word-break: break-all; 
  white-space: pre-wrap; 
}
.post-image-swiper{ 
  border-radius: 6px; 
  height: 100%; 
  width: calc(100vw - 32px); 
}
.post-images-swiper{ 
  margin-top: 14px; 
  width: 100%; 
  height: calc(100vw - 32px); 
  object-fit: contain; 
}
.date { 
  margin-top: 30rpx; 
  padding-bottom: 10rpx; 
}
.my-swiper{ 
  width: calc(100vw - 32px); 
  height: calc(100vw - 32px); 
}
.loading-text { 
  text-align: center; 
  color: #999; 
  font-size: 12px; 
  padding: 10px 0; 
}
</style>
