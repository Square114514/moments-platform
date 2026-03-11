<!-- 
  * @FileDescription: 小程序首页逻辑
  * @Author: 陈思宇
  * @Date: 2025-11-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2026-02-01 20:24:00
-->
<template>
  <view class="home">
    <NavBar
      title="朋友圈"
      :right-actions="navRightActions"
      @action-click="handleNavActionClick"
    />
    <view
      class="user-card"
      @click="toProfile"
    >
      <view class="background">
        <view class="ring" />
      </view>
      <view class="user-info">
        <view
          v-if="isLoggin"
          class="logged-in"
        >
          <text class="user-name">
            {{ userStore.userInfo?.nickname }}
          </text>
          <text class="user-id">
            账号：{{ userStore.userInfo?.account }}
          </text>
        </view>
        <view
          v-if="!isLoggin"
          class="guest"
        >
          登录享有更多功能!
        </view>
      </view>
    </view>

    <view 
      class="waterfall"
    >
      <view class="column">
        <postCard 
          v-for="(item) in leftColumn" 
          :key="item.blogId" 
          :data="item" 
        />
      </view>
      <view class="column">
        <postCard 
          v-for="(item) in rightColumn" 
          :key="item.blogId" 
          :data="item" 
        />
      </view>
    </view>

    <view style="position:absolute;left:-9999px;top:-9999px;opacity:0;pointer-events:none;">
      <postCard 
        v-for="item in measureList" 
        :id="'post-' + item.blogId" 
        :key="item.blogId" 
        :data="item" 
      />
    </view>

    <view class="bottom">
      没有了555555
    </view>
    <uni-icons
      type="plusempty"
      size="30"
      color="#fff"
    />
  </view>
  <TabBar @tab-change="onTabChange" />
</template>

<script setup>
import { nextTick, ref, computed } from 'vue';
import { onReachBottom, onShow } from '@dcloudio/uni-app';
import TabBar from '../../components/TabBar.vue';
import NavBar from '../../components/NavBar.vue';
import postCard from './postCard.vue';
import { get } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';
import { useNavStore } from '../../store/nav.js';

const navStore = useNavStore();
const userStore = useUserStore();

let isLoggin = computed(() => {
  return !!userStore.token;
}); 

const navRightActions = [
  {
    key: 'search',
    icon: 'search',
    color: '#111827',
    size: 22,
  },
];

const handleNavActionClick = (action) => {
  if (action && action.key === 'search') {
    uni.navigateTo({
      url: '/pages/search/search',
    });
  }
};

//瀑布流
let leftColumn = ref([]);
let rightColumn = ref([]);
let leftHeight = 0;
let rightHeight = 0;
const measureList = ref([]);
const isLoading = ref(false);

// 分页控制
let page = 1;
const size = 10;
let hasMore = ref(true);

/**
 * @typedef {Object} BlogItem
 * @property {string} postId 博客ID
 * @property {string} authorName 作者昵称
 * @property {string} avatarUrl 作者头像URL
 * @property {string} text 博客文本内容
 * @property {Array<string>} images 图片URL数组
 * @property {Object|null} video 视频对象
 * @property {number} commentCount 评论数量
 */

/**
 * 获取博客列表数据
 * @returns {Promise<BlogItem[]>} 博客列表数据
 */
const fetchData = async () => {
  if (!hasMore.value) return [];
  try {
    const responseBody = await get('/api/v2/blogs', {
      params: {
        page,
        size,
        sort: 'time',
      },
    });
    if (responseBody && responseBody.code === 0 && responseBody.data) {
      const { blogList: rawList = [], page: respPage = page, size: respSize = size, total = 0 } = responseBody.data;

      if (!Array.isArray(rawList) || rawList.length === 0) {
        if ((respPage || page) * (respSize || size) >= (total || 0)) {
          hasMore.value = false;
        }
        page = (respPage || page) + 1;
        return [];
      }

      const newItems = rawList.map(item => {
        const medias = item.mediaList || [];
        
        //图片类型(一组)
        let imagesFromMedia = medias
          .filter(m => (m.mediaType || '').toUpperCase() === 'IMAGE')
          .map(m => m.url || m.previewUrl || '');
        let videoObj = null;

        //视频类型(一个)
        const videoFromMedia = medias.find(m => (m.mediaType || '').toUpperCase() === 'VIDEO');
        if (videoFromMedia) {
          videoObj = {
            url: videoFromMedia.url || '',
            cover: videoFromMedia.previewUrl || videoFromMedia.url || '',
            duration: videoFromMedia.duration || 0,
            width: videoFromMedia.width || 0,
            height: videoFromMedia.height || 0,
          };
        }

        return {
          postId: item.blogId,
          // 作者相关信息：用于后续跳转到对应个人主页
          authorId: item.author?.userId,
          authorName: item.author?.nickname || '未知用户',
          avatarUrl: item.author?.avatar || '../../static/default-avatar.png',
          text: item.content,
          images: imagesFromMedia,
          video: videoObj,
          commentCount: item.commentCount,
          publishTime: item.publishTime,
          likeCount: item.likeCount || 0,
          isLiked: item.isLiked || false,
        };
      });
      if ((respPage || page) * (respSize || size) >= (total || 0)) {
        hasMore.value = false;
      } else {
        hasMore.value = true;
      }
      page = (respPage || page) + 1;
      return newItems;
    }
  } catch (error) {
    console.error('获取博客列表请求失败，返回空列表:', error && error.message ? error.message : error);
    return [];
  }
  return [];
};

/**
 * 平衡瀑布流两列高度，追加新数据
 * @param {Array} list 
 */
const appendToWaterfall = async (list) => {
  if (!list || list.length === 0) return;
  measureList.value = list;
  await nextTick();

  const query = uni.createSelectorQuery();
  list.forEach(item => {
    query.select('#post-' + item.blogId).boundingClientRect();
  });
  query.exec((rects) => {
    const newLeft = [];
    const newRight = [];

    for (let i = 0; i < rects.length; i++) {
      const rect = rects[i];
      const item = list[i];
      const height = rect ? rect.height : 0;
      if (height === 0) continue;
      if (leftHeight <= rightHeight) {
        newLeft.push(item);
        leftHeight += height;
      } else {
        newRight.push(item);
        rightHeight += height;
      }
    }
    leftColumn.value.push(...newLeft);
    rightColumn.value.push(...newRight);
    measureList.value = [];
  });
};

const loadData = async () => {
  if(isLoading.value) return;
  isLoading.value = true;
  const newList = await fetchData();
  if ( newList && newList.length > 0) {
    await appendToWaterfall(newList);
  }
  isLoading.value = false;
};  

onShow(() => {
  if(leftColumn.value.length === 0 && rightColumn.value.length === 0){
    loadData();
  }
  navStore.setCurrentPage('/pages/index/index');
});

onReachBottom(() => {
  if (hasMore.value) {
    loadData();
  }
});

function toProfile(){
  uni.switchTab({
    url:'/pages/profile/profile',
  });
}

const onTabChange = async (e) => {
  if(e.type === 'refresh' && e.item.pagePath === '/pages/index/index'){
    if(isLoading.value) return;
    // 重置分页
    page = 1;
    hasMore.value = true;
    leftColumn.value = [];
    rightColumn.value = [];
    leftHeight = 0;
    rightHeight = 0;
    uni.pageScrollTo({
      scrollTop: 0,
      duration: 300,
    });
    uni.showLoading({
      title: '正在刷新...',
    });
    await loadData();
    uni.hideLoading();
    uni.showToast({
      title: '刷新完成',
      duration: 1000,
    });
  }
};
</script>

<style scoped>
	.home {
		padding: 0 4px;
		padding-bottom: 75px;
		background-color: #fcfcfc;
	}

	.user-card {
    margin:5px 0;
		height: 222px;
		border-radius: 0px 0px 7px 7px;
		background-color: #fff;
    box-shadow: 0 2px 6px rgba(0,0,0,0.04);
	}
  .guest{
		font-size: 20px;
		font-weight: bold;
	}

	.background {
		height: 132px;
    border-radius: 7px 7px 0 0;
		background: #66ccff;
		position: relative;
	}

	.ring {
		position: absolute;
		width: 84px;
		height: 84px;
		border: 5px solid #fff;
		border-radius: 50%;
		bottom: 0;
		transform: translateY(30%);
		left: 18px;
	}

	.user-info {
		margin: 31px 0 0 18px;
	}

	.user-name,
	.user-id {
		display: block;
	}

	.user-name {
		color: #000;
		font-weight: bold;
		margin-bottom: 4px;
	}

	.waterfall {
		display: flex;
		gap: 4px;
		background-color: #fcfcfc;
		margin-top: 4px;
	}

	.column {
		flex: 1;
		min-width: 0;
	}

	.bottom {
		text-align: center;
		padding: 10px 0;
		color: #999;
		font-size: 12px;
	}
</style>
