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
              :src="postData.authorAvatar"
            />
            <text class="author-name">
              {{ postData.authorName }}
            </text>
          </view>
          <view class="post-content">
            <text class="post-text">
              {{ postData.text }}
            </text>
					
            <view class="post-images-swiper">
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
                {{ postData.postDate }}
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
    <comment />
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import commentItem from './commentItem.vue';
import comment from './comment.vue';
import CommentActionSheet from './commentActionSheet.vue';
import { get } from '@/utils/request.js';
let page = ref(1);
let size = ref(10);
let detailId = ref(0);
let postData = reactive({});
let hasMore = ref(true);
const isLoading = ref(false);
const commentList = ref([]);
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
      let newItems = [];
      if (responseBody?.data?.commentList && Array.isArray(responseBody.data.commentList)) {
        newItems = responseBody.data.commentList;
      } else if (Array.isArray(responseBody)) {
        newItems = responseBody;
      } else if (Array.isArray(responseBody.data)) {
        newItems = responseBody.data;
      }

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
      }));
            
      commentList.value.push(...formattedItems);
      page.value++;

      return formattedItems; // 返回新数据
            
    } else if (responseBody && responseBody.code === 1001) {
      console.error('获取评论列表失败: 参数不合法');
      return [];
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
  fetchComment();
});
function previewImage(index) {
  uni.previewImage({
    current: index, 
    urls: postData.images, 
  });
}
// // 控制 Action Sheet 的显示/隐藏
// const showActionSheet = ref(false); 
// // 存储当前点击的评论数据，用于判断是否是自己的评论
// const currentComment = ref(null); 

// const handleCommentClick = (commentData) => {
//     // 假设你有方法判断这条评论是否是当前用户发布的
//     if (commentData.userId === currentUser.userId) {
//         currentComment.value = commentData;
//         showActionSheet.value = true; // 开启遮罩
//     }
// };

// const deleteComment = () => {
//     // 执行删除操作...
//     showActionSheet.value = false; // 关闭遮罩
// };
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
