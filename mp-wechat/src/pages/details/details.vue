<template>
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

let page = ref(1);
let size = ref(10);
let detailId = ref(0);
let postData = reactive({});
let hasMore = ref(true);
const isLoading = ref(false);
const commentList = ref([]);
const fetchComment = async () => {
  if (!hasMore.value) return [];

  return new Promise((resolve) => {
    uni.request({
      url: 'https://m1.apifoxmock.com/m1/7464482-7220060-default/api/blogs/1/comments',
      method: 'GET',
      data: {
        page: page.value,
        size: size.value,
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const responseBody = res.data;

          let newItems = [];

          if (responseBody?.data?.commentList && Array.isArray(responseBody.data.commentList)) {
            newItems = responseBody.data.commentList;
          } else if (Array.isArray(responseBody)) {
            newItems = responseBody;
          } else if (Array.isArray(responseBody.data)) {
            newItems = responseBody.data;
          }

          if (newItems.length === 0) {
            hasMore.value = false;
            resolve([]);
            return;
          }

          const formattedItems = newItems.map(item => ({
                    	commentId: item.commentId,              
                    	userId: item.user.userId,
                    	nickName: item.user.nickname,    
                    	content: item.content,               
                    	commentTime: item.commentTime,
            userAvatar: item.user.avatar,
          }));
          commentList.value.push(...formattedItems);

          page.value++;

          resolve(formattedItems);
        } else {
          console.error('服务器返回错误:', res.statusCode);
          resolve([]);
        }
      },
      fail: (err) => {
        console.error('网络请求失败:', err);
        resolve([]);
      },
    });
  });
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
    current: index, // 当前显示图片的索引
    urls: postData.images, // 所有图片的 URL 列表
  });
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
  flex: 1;                  /* 可滚动区域占满剩余空间 */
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

