<!-- 
  * @FileDescription: 小程序首页逻辑
  * @Author: 陈思宇
  * @Date: 2025-11-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2026-02-01 20:57:00
-->
<template>
  <view class="post-card">
    <view 
      class="post-author"
      @click.stop="handleAvatarClick"
    >
      <view>
        <img 
          class="post-author-avatar" 
          :src="props.data.avatarUrl"
        >
      </view>
      <view class="post-info">
        <text 
          class="post-author-name"
        >
          {{ props.data.authorName }}
        </text>
        <text class="post-date">
          {{ displayTime }}
        </text>
      </view>
    </view>
    <view
      class="post-content"
      @click="goToDetail(props.data.postId)"
    >
      <view class="post-text">
        {{ props.data.text }}
      </view>

      <view
        v-if="props.data.video && props.data.video.url"
        class="post-video-card"
      >
        <image
          class="post-video-cover"
          :src="videoCoverSrc"
          mode="aspectFill"
        />
        <view class="video-play-badge">
          <view class="play-triangle" />
        </view>
      </view>

      <view
        v-else
        class="post-images"
        :class="gridClass"
      >
        <image
          v-for="(item, index) in (props.data.images || []).slice(0,3)"
          :key="index"
          class="post-image"
          :src="item"
          mode="aspectFill"
        />
        <view
          v-if="(props.data.images || []).length > 3"
          class="image-overlay"
        >
          +{{ props.data.images.length-3 }}
        </view>
      </view>
    </view>
    <view
      class="post-actions"
      @click="goToDetail(props.data.postId)"
    >
      <view class="post-like">
        <uni-icons
          type="heart-filled"
          size="20"
          :color="props.data.isLiked ? '#EF4444' : '#999999'"
        />
        <text class="like-number">
          {{ props.data.likeCount||0 }}
        </text>
      </view>
      <view class="post-comment">
        <uni-icons
          type="chat"
          size="20"
          color="#6b7280"
        />
        <text class="comment-number">
          {{ props.data.commentCount }}
        </text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { defineProps, computed } from 'vue';
import { useNavStore } from '@/store/nav.js';
import { goToUserProfile } from '@/utils/navigation.js';
import { formatPublishTime } from '@/utils/formatTime.js';
const navStore = useNavStore();
/**
 * @typedef {Object} PostData
 * @property {string} postId 博客ID
 * @property {string|number} authorId 作者用户ID
 * @property {string} authorName 作者昵称
 * @property {string} avatarUrl 作者头像URL
 * @property {string} text 博客文本内容
 * @property {Array<string>} images 图片URL数组
 * @property {Object|null} video 视频对象
 * @property {number} commentCount 评论数量
 */
/**
 * @type { {data: PostData} }
 */
const props=defineProps({
  data:{
    type:Object,
    default: () => ({}),
  },
});

const gridClass = computed(() => {
  const len = props.data?.images.length || 0;
	
  if (len === 1) return 'grid-1';
  else if (len === 2) return 'grid-2';
  else return 'grid-3';
});

const displayTime = computed(() => {
  return formatPublishTime(props.data.publishTime);
});

const handleAvatarClick = () => {
  // 透传作者的用户信息，用于跳转到对应个人主页
  goToUserProfile({
    userId: props.data.authorId,
    authorId: props.data.authorId,
    nickname: props.data.authorName,
    authorName: props.data.authorName,
    avatar: props.data.avatarUrl,
    avatarUrl: props.data.avatarUrl,
  });
};

/**
 * 前往博客详情页
 * @param id 博客ID
 */
const goToDetail = (id) => {
  navStore.setFromPage('/pages/index/index');
  navStore.setCurrentBlogId(id);
  try {
    uni.setStorageSync('currentBlogId', id);
  } catch (e) {
    console.warn('setStorageSync failed', e);
  }
  uni.switchTab({
    url: '/pages/details/details',
  });
}; 

//视频封面
const videoCoverSrc = computed(() => {
  const v = props.data && props.data.video;
  if (!v) return '';
  const cover = v.cover || '';
  const imgExtRe = /\.(png|jpe?g|webp|gif)(\?|#|$)/i;
  if (cover && imgExtRe.test(cover)) return cover;
  if (cover && /^https?:\/\//.test(cover)) return cover; 
  return '/static/default-avatar.png';
});
</script>

<style scoped>
.post-author{
	padding-top:11px;
	margin-left:11px;
	display: flex;
	gap: 9px;
}
.post-card{
	background-color: #fff;
	width: 100%;
	margin-bottom: 4px;
	border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.04);
}
.post-author-avatar{
	width: 44px;
	height: 44px;
	border-radius: 50%;
}
.post-info{
	display: flex;
	flex-direction: column;
	gap: 2px;
}
.post-author-name {
  font-size: 28rpx; 
  color: #1a1a1a;
  font-weight: 600;
  line-height: 1.2;
}
.post-date {
  font-size: 22rpx; 
  color: #94a3b8; 
  margin-top: 4rpx;
}
.post-text{
	margin-top: 14px;
	padding: 0 11px 0 11px;
	font-size: 16px;
	word-wrap: break-word;
	word-break: break-all;
	white-space: pre-wrap;
	line-height: 1.5;
}
.grid-1 .post-image{
	width: 100%;
}
.grid-2 .post-image{
	width: calc((100% - 4px)/2);
}
.grid-3 .post-image{
	width: calc((100% - 8px)/3);
}
.post-images{
	margin-top: 11px;
	display: flex;
	gap: 4px;
	padding-left: 11px;
	flex-wrap: wrap;
	padding: 0 11px 0 11px;
	position: relative;
}
.post-image{
	border-radius: 6px;
	aspect-ratio: 1 / 1;
	height: auto;
}

.post-video-card{
  margin-top: 11px;
  position: relative;
  width: calc(100% - 22px);
  height: 200px;
  border-radius: 6px;
  overflow: hidden;
  margin-left: 11px;
  background: #000;
}
.post-video-cover{
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.video-play-badge{
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 56px;
  height: 56px;
  border-radius: 28px;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}
.play-triangle{
  width: 0;
  height: 0;
  border-left: 14px solid #fff;
  border-top: 9px solid transparent;
  border-bottom: 9px solid transparent;
  transform: translateX(2px);
}
.post-actions {
  padding: 0 22rpx;
  margin-top: 20rpx;
  display: flex;
  align-items: center;
  border-top: 1rpx solid #f1f5f9;
  height: 70rpx;
}
.post-like {
  flex:1;
  display: flex;
  align-items: center;
  gap: 4px;
}
.post-comment{
  flex:1;
	display: flex;
	align-items: center;
	gap:4px;
}
.image-overlay{
	display: flex;
	justify-content: center;
	align-items: center;
	width: 10%;
	height: 30%;
	font-size: 12px;
	color:#fff;
	border-radius: 4px;
	background-color: rgba(0,0,0,0.5);
	position: absolute;
	top: 70%;
	transform: translateX(-50%) translateY(-50%);
	right: 10px;
}
.comment-number {
  font-size: 24rpx;
  color: #64748b;
  font-weight: 500;
}
</style>
