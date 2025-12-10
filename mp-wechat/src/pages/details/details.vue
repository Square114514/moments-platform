<template>
  <CommentActionSheet 
    :visible="showActionSheet" 
    @close="showActionSheet = false" 
    @delete="deleteComment" 
  />
  <view class="detail">
    <scroll-view
      class="scroll-area"
      scroll-y="true"
    >
      <view class="post-detail">
        <view class="post">
          <view class="author-info">
            <image
              class="author-avatar"
              :src="postData.author.avatar"
            />
            <text class="author-name">
              {{ postData.author.nickname }}
            </text>
          </view>
          <view class="post-content">
            <text class="post-text">
              {{ postData.content }}
            </text>
					
            <view class="post-images-swiper" v-if="postData.images.length>0">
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
    <comment @comment="addComment" class="" v-if="!!userStore.token" :blogId="detailId"/>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import commentItem from './commentItem.vue';
import comment from './comment.vue';
import CommentActionSheet from './commentActionSheet.vue';
import { get } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';

const userStore = useUserStore();
let page = ref(1);
let size = ref(10);
let detailId = ref(0);
let postData = reactive({});
let hasMore = ref(true);
const isLoading = ref(false);
const commentList = ref([]);
const fetchDetail = async () => {
  try {
    const path = `api/blogs/${detailId.value}`; 
        
    const responseBody = await get(path);

    if (responseBody && responseBody.code === 0) {
      Object.assign(postData, responseBody.data);
    }
  } catch (error) {
    console.error('获取帖子详情请求失败:', error.message);
  }
};
const fetchComment = async () => {
  if (!hasMore.value) return [];
    
  try {
    const path = `/blogs/${detailId.value}/comments`; 
        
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
        userId: item.user.userId,
        nickName: item.user.nickname, 
        commentTime: item.commentTime,
        userAvatar: item.user.avatar,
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

onLoad((options) => {
  detailId.value = options.id;
  const decodedData = JSON.parse(decodeURIComponent(options.initialData));
  Object.assign(postData, decodedData);
  page.value=1;
  size.value=10;
  isLoading.value = true;
  commentList.value = [];
  fetchDetail();
  fetchComment();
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
</script>

<style scoped>
.author-avatar{
	border-radius: 50%;
	width: 45px;
	height: 46px;
}
.post{
	width: 100%;
}
.author-info{
	display: flex;
	gap: 9px;
	align-items: center;
}
.author-name{
	font-weight: 600;
	color: #1a1a1a;
	font-size: 18px;
	line-height: 1.5;
}
.post-date{
	font-size: 14px;
	color: #999999;
	font-weight: 400;
}
.post-content{
	margin-top: 9px;
	width: 100%;
}
.post-image-swiper{
	border-radius: 6px;
	width: 100%;
	height: 100%;
}
.post-images-swiper{
	margin-top: 14px;
	width: 100%;
	height: calc(100vw - 28px);
}
.date{
	margin-top: 10px;
}
.scroll-area {
  flex: 1;             
  overflow: auto;
  padding: 14px;
  box-sizing: border-box;
	padding-bottom: 77px;
}
.my-swiper{
	width: 100%;
	height: 100%;
}
.comment-list{
	margin-top: 10px;
}
.detail {
  height: 100vh;
  display: flex;
  flex-direction: column;
}
</style>
