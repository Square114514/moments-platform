<template>
  <view class="detail">
    <view class="nav">
      <view
        class="nav-icon"
        @click="handleBack"
      >
        <uni-icons
          type="back"
          size="22"
          color="#111"
        />
      </view>
      <text class="nav-title">
        动态详情
      </text>
      <view class="nav-actions">
        <uni-icons
          type="more"
          size="20"
          color="#111"
        />
        <view class="scope-dot" />
      </view>
    </view>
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
            <text class="post-text">
              {{ postData.content }}
            </text>
					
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
      postData.images = postData.images.map(img => {
        img = img.replace(/^"|"$/g, '');
        img = img.replace(/^\//, '');  
        return 'http://localhost:8080/' + img;
      });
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
.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}
.nav-icon {
  width: 40px;
  height: 40px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fb;
}
.nav-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #0f172a;
}
.nav-actions {
  display: flex;
  align-items: center;
  gap: 8px;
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
  display: block;
  margin-top: 20rpx;
  padding: 0;
  font-size: 32rpx;        
  color: #333333;        
  line-height: 1.6;     
  letter-spacing: 0.5rpx;
  word-break: break-all;
  white-space: pre-wrap;  
  text-align: justify;   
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
