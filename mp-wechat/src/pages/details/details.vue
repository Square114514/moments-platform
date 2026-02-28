<!-- 
  * @FileDescription: 小程序详情页逻辑
  * @Author: 陈思宇
  * @Date: 2025-11-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2026-02-03 16:35:00
-->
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
          <view 
            class="author-info"
            @click.stop="handleAuthorClick"
          >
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
              />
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
                {{ displayPublishTime }}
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
            @reply="handleReplyComment"
            @load-more-replies="handleLoadMoreReplies"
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
      :parent-id="replyConfig.parentId"
      :placeholder="replyConfig.placeholder"
      @comment="addComment"
    />
    
    <view class="like-button-container">
      <view
        class="like-button"
        :class="{ liked: isLiked }"
        @click="handleLike"
      >
        <uni-icons
          type="heart-filled"
          size="28"
          :color="isLiked ? '#EF4444' : '#999999'"
        />
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onShow, onHide } from '@dcloudio/uni-app'; 
import commentItem from './commentItem.vue';
import comment from './comment.vue';
import NavBar from '@/components/NavBar.vue';
import { del, get } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';
import { useNavStore } from '@/store/nav.js';
import { formatPublishTime } from '@/utils/formatTime.js';
import { goToUserProfile } from '@/utils/navigation.js';

const navStore = useNavStore();
const userStore = useUserStore();

const page = ref(1);
const size = ref(10);
const currentBlogId = ref(0);

//传递给子组件数据
const postData = ref({ images: [], video: null });
const commentList = ref([]);

// 回复配置（楼中楼）
const replyConfig = ref({
  parentId: 0,
  placeholder: '说点好听的吧...',
});

const hasMore = ref(true);
const isLoading = ref(false);
const isLiked = ref(false);
const likeCount = ref(0);
const isLiking = ref(false);

/**
 * 格式化后的发布时间
 */
const displayPublishTime = computed(() => {
  return formatPublishTime(postData.value.publishTime);
});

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
  isLiked.value = false;
  likeCount.value = 0;
});

/**
 * 获取帖子详情
 * @return {Promise<void>}
 */
const fetchDetail = async () => {
  try {
    const path = `/api/blogs/${currentBlogId.value}`;
    const responseBody = await get(path);
    if (responseBody && responseBody.code === 0 && responseBody.data) {
      const data = responseBody.data;
      let images = [];
      let video = null;
      if (Array.isArray(data.images) && data.images.length > 0) {
        const legacyImages = data.images.slice();
        const videoExtRe = /\.(mp4|mov|m4v|webm)(\?|#|$)/i;
        //一个视频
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
          legacyImages.splice(vidIdx, 1);
        }
        images = legacyImages;
      }
      postData.value = Object.assign({}, data, { images, video });
      // 获取点赞状态
      isLiked.value = data.liked || false;
      likeCount.value = data.likeCount || 0;
    }
  } catch (error) {
    console.error('获取帖子详情请求失败:', error.message);
  }
};

/**
* 获取评论列表（顶层 + 子回复预览）
* @return {Promise<Array>} 本次请求获取到的格式化后的评论数组
*/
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

    if (responseBody && responseBody.code === 0 && responseBody.data) {
      const newItems = responseBody.data.commentList || [];
      if (newItems.length === 0) {
        hasMore.value = false;
        return [];
      }
      if (newItems.length < size.value) {
        hasMore.value = false;
      }

      const formattedItems = newItems.map(item => {
        const author = item.author || {};
        const replies = Array.isArray(item.replies) ? item.replies : [];

        return {
          commentId: item.commentId,
          rootId: item.rootId,
          parentId: item.parentId,
          authorId: author.userId,
          authorName: author.nickname,
          commentTime: item.commentTime,
          authorAvatar: author.avatar ? author.avatar : '../../static/default-avatar.png',
          content: item.content,
          replyCount: item.replyCount || 0,
          // 子回复预览
          replies: replies.map(reply => {
            const replyAuthor = reply.author || {};
            const replyToAuthor = reply.replyToAuthor || null;
            return {
              commentId: reply.commentId,
              rootId: reply.rootId,
              parentId: reply.parentId,
              authorId: replyAuthor.userId,
              authorName: replyAuthor.nickname,
              authorAvatar: replyAuthor.avatar ? replyAuthor.avatar : '../../static/default-avatar.png',
              content: reply.content,
              commentTime: reply.commentTime,
              replyToUserId: reply.replyToUserId,
              replyToAuthorId: replyToAuthor ? replyToAuthor.userId : null,
              replyToAuthorName: replyToAuthor ? replyToAuthor.nickname : '',
            };
          }),
        };
      });
            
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

/**
 * 加载更多评论
 */
const loadMoreComments = () => {
  if(hasMore.value && !isLoading.value){
    fetchComment();
  }
};

/**
 * 点击放大图片
 * @param index 图片索引
 */
function previewImage(index) {
  uni.previewImage({
    current: index, 
    urls: postData.value.images, 
  });
}

/**
* 添加评论 / 回复（楼中楼）
* @param created 后端返回的 CommentCreateResponseDTO
*/
function addComment(created){
  if (!created) {
    return;
  }

  // 顶层评论：直接插入列表头部
  if (!created.parentId || created.parentId === 0) {
    const author = created.author || {};
    const topComment = {
      commentId: created.commentId,
      rootId: created.rootId,
      parentId: created.parentId,
      authorId: author.userId,
      authorName: author.nickname,
      authorAvatar: author.avatar ? author.avatar : '../../static/default-avatar.png',
      content: created.content,
      commentTime: created.commentTime,
      replyCount: 0,
      replies: [],
    };
    commentList.value.unshift(topComment);
  } else {
    // 子回复：挂载到对应根评论下
    const rootId = created.rootId || created.parentId;
    const rootIndex = commentList.value.findIndex(c => c.commentId === rootId);
    if (rootIndex !== -1) {
      const author = created.author || {};
      const rootComment = commentList.value[rootIndex];

      // 尝试推断被回复用户昵称（新创建的回复返回的只有 replyToUserId）
      let replyToAuthorName = '';
      if (created.replyToUserId) {
        if (rootComment.authorId === created.replyToUserId) {
          replyToAuthorName = rootComment.authorName;
        } else {
          const target = (rootComment.replies || []).find(r => r.authorId === created.replyToUserId);
          if (target) {
            replyToAuthorName = target.authorName;
          }
        }
      }

      const replyItem = {
        commentId: created.commentId,
        rootId: created.rootId,
        parentId: created.parentId,
        authorId: author.userId,
        authorName: author.nickname,
        authorAvatar: author.avatar ? author.avatar : '../../static/default-avatar.png',
        content: created.content,
        commentTime: created.commentTime,
        replyToUserId: created.replyToUserId,
        replyToAuthorId: created.replyToUserId || null,
        replyToAuthorName: replyToAuthorName,
      };

      if (!Array.isArray(rootComment.replies)) {
        rootComment.replies = [];
      }
      rootComment.replies.push(replyItem);
      rootComment.replyCount = (rootComment.replyCount || 0) + 1;

      // 触发响应式更新
      commentList.value.splice(rootIndex, 1, { ...rootComment });
    }
  }

  // 发送成功后重置为普通评论模式
  replyConfig.value = {
    parentId: 0,
    placeholder: '说点好听的吧...',
  };
}

/**
 * 处理返回导航
 */
function handleBack() {
  const target = navStore.fromPage;
  if (target) {
    navStore.setFromPage(null);
    uni.switchTab({
      url: target,
      fail: () => {
        uni.navigateTo({
          url: target,
          fail: () => {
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

/**
 * 点击作者头像/昵称，跳转到个人主页
 * 目前仅跳转到自己的主页，后续可根据 postData.author.userId 做区分
 */
const handleAuthorClick = () => {
  goToUserProfile();
};

/**
 * 处理点击回复评论（楼中楼）
 * @param comment 被回复的评论
 */
const handleReplyComment = (comment) => {
  replyConfig.value = {
    parentId: comment.commentId,
    placeholder: `回复 ${comment.authorName}...`,
  };
};

/**
 * 加载某条根评论下的全部子回复
 * @param rootComment 根评论对象
 */
const handleLoadMoreReplies = async (rootComment) => {
  if (!rootComment || !rootComment.commentId) return;

  try {
    const responseBody = await get(`/api/comments/${rootComment.commentId}/replies`, {
      params: {
        page: 1,
        size: Math.min(rootComment.replyCount || 20, 100),
      },
    });

    if (responseBody && responseBody.code === 0 && responseBody.data) {
      const replies = responseBody.data.replies || [];
      const mappedReplies = replies.map(reply => {
        const replyAuthor = reply.author || {};
        const replyToAuthor = reply.replyToAuthor || null;
        return {
          commentId: reply.commentId,
          rootId: reply.rootId,
          parentId: reply.parentId,
          authorId: replyAuthor.userId,
          authorName: replyAuthor.nickname,
          authorAvatar: replyAuthor.avatar ? replyAuthor.avatar : '../../static/default-avatar.png',
          content: reply.content,
          commentTime: reply.commentTime,
          replyToUserId: reply.replyToUserId,
          replyToAuthorId: replyToAuthor ? replyToAuthor.userId : null,
          replyToAuthorName: replyToAuthor ? replyToAuthor.nickname : '',
        };
      });

      const idx = commentList.value.findIndex(c => c.commentId === rootComment.commentId);
      if (idx !== -1) {
        const updated = {
          ...commentList.value[idx],
          replies: mappedReplies,
          replyCount: responseBody.data.total ?? mappedReplies.length,
        };
        commentList.value.splice(idx, 1, updated);
      }
    }
  } catch (error) {
    console.error('获取子回复列表失败:', error.message);
  }
};

/**
 * 删除评论
 * @param id 评论ID
 */
const handleDeleteComment = async (id) => {
  try{
    const response = await del(`/api/comments/${id}`);
    if(response.code === 0){
      uni.showToast({ title: '删除成功', icon: 'success' });
      commentList.value = commentList.value.filter(c => c.commentId !== id);
    }
  } catch {
    uni.showToast({ title: '删除失败', icon: 'none' });
  }
};

/**
 * 点赞/取消点赞
 */
const handleLike = async () => {
  if (isLiking.value) return;
  if (!userStore.token) {
    uni.switchTab({
      url: '/pages/profile/profile',
    });
    return;
  }
  
  isLiking.value = true;
  try {
    const response = await uni.request({
      url: 'https://m1.apifoxmock.com/m1/7464482-7199001-default/api/blog/like-operate',
      method: 'POST',
      data: {
        blogId: currentBlogId.value,
      },
    });
    if (response ) {
      isLiked.value = !isLiked.value;
      likeCount.value = response.data.currentLikeCount;
      const message = isLiked.value ? '点赞成功' : '取消点赞';
      uni.showToast({ title: message, icon: 'success', duration: 1000 });
    } else {
      uni.showToast({ title: '操作失败', icon: 'none' });
    }
  } catch (error) {
    console.error('点赞请求失败:', error.message);
    uni.showToast({ title: '操作失败', icon: 'none' });
  } finally {
    isLiking.value = false;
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

.like-button-container {
  position: fixed;
  bottom: 100px;
  right: 20px;
  z-index: 100;
}

.like-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  width: 60px;
  height: 60px;
  background-color: #ffffff;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
  cursor: pointer;
  user-select: none;
}

.like-button:active {
  transform: scale(0.95);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12);
}

.like-button.liked {
  background-color: #FFE5E5;
}

.like-count {
  font-size: 12px;
  color: #666;
  font-weight: 500;
  line-height: 1;
}

.like-button.liked .like-count {
  color: #EF4444;
}
</style>
