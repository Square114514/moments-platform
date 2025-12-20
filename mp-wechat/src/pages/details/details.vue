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
    >
      <view class="post-detail">
        <view class="post">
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
              v-if="postData.images&&postData.images.length>0"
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
          />
        </view>
      </view>
    </scroll-view>
    <comment
      v-if="!!userStore.token"
      class=""
      :blog-id="detailId"
      @comment="addComment"
    />
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { onReachBottom, onShow } from '@dcloudio/uni-app';
import commentItem from './commentItem.vue';
import comment from './comment.vue';
import NavBar from '@/components/NavBar.vue';
import { get } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';
import { useNavStore } from '@/store/nav.js';

const navStore = useNavStore();
const userStore = useUserStore();
let page = ref(1);
let size = ref(10);
let detailId = 0;
let postData = reactive({});
let hasMore = ref(true);
const isLoading = ref(false);
const commentList = ref([]);
const fetchDetail = async () => {
  try {
    const path = `/api/blogs/${detailId}`; 
    const responseBody = await get(path);
    if (responseBody && responseBody.code === 0) {
      Object.assign(postData, responseBody.data);
      // API返回的images已经是完整URL数组，直接使用
      postData.images = postData.images || [];
    }
  } catch (error) {
    console.error('获取帖子详情请求失败:', error.message);
  }
};
const fetchComment = async () => {
  if (!hasMore.value) return [];
    
  try {
    const path = `/api/blogs/${detailId}/comments`; 
    const responseBody = await get(path, {
		  params: {
			  page: page.value,
        size: size.value,
      },
    });

    if (responseBody && responseBody.code === 0) {
      let newItems = responseBody.data.commentList;

      //无数据判断
      if (newItems.length === 0) {
        hasMore.value = false;
        return [];
      }
            
      // 字段转换和添加新评论
      const formattedItems = newItems.map(item => ({
        commentId: item.commentId,
        authorId: item.author.userId,
        authorName: item.author.nickname, 
        commentTime: item.commentTime,
        authorAvatar: item.author.avatar? item.author.avatar : '../../static/default-avatar.png',
        content: item.content,
      }));
            
      commentList.value.push(...formattedItems);
      page.value++;

      return formattedItems; // 返回新数据
            
    }
  } catch (error) {
    console.error('获取评论列表请求失败:', error.message);
    return [];
  }
};

onShow(() => {
  detailId = navStore.currentBlogId;
  page.value=1;
  size.value=10;
  isLoading.value = true;
  commentList.value = [];
  hasMore.value = true;
  fetchDetail();
  fetchComment();
});

onReachBottom(() => {
  if( hasMore.value ){
    fetchComment();
  }
});
function previewImage(index) {
  uni.previewImage({
    current: index, 
    urls: postData.images, 
  });
}
function addComment(newComment){
  commentList.value.unshift(newComment);
}

function handleBack() {
  navStore.myHandleBack();
}
</script>

<style scoped>
.author-avatar{
	border-radius: 50%;
	width: 45px;
	height: 46px;
}
.detail-nav {
  margin-bottom: 20px;
}

.nav-bar.detail-nav .nav-icon {
  border-radius: 20px;
  background: #f5f7fb;
}
.scope-dot {
  width: 32px;
  height: 32px;
  border-radius: 16px;
  border: 1px solid #e5e7eb;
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
.scroll-area {
  flex: 1;             
  overflow: auto;
  box-sizing: border-box;
	padding-bottom: 77px;
}
.my-swiper{
	width: calc(100vw -32 px);
  height: calc(100vw - 32px);
}
.detail {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #ffffff;
  padding: 0 0 90px 0;
  box-sizing: border-box;
}
</style>
