<template>
  <view class="home">
    <NavBar title="朋友圈" />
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
          :key="item.uniqueId" 
          :data="item" 
        />
      </view>
      <view class="column">
        <postCard 
          v-for="(item) in rightColumn" 
          :key="item.uniqueId" 
          :data="item" 
        />
      </view>
    </view>

    <view style="position:absolute;left:-9999px;top:-9999px;opacity:0;pointer-events:none;">
      <postCard 
        v-for="item in measureList" 
        :id="'post-' + item.uniqueId" 
        :key="item.uniqueId" 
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
let leftColumn = ref([]);
let rightColumn = ref([]);
let leftHeight = 0;
let rightHeight = 0;
const measureList = ref([]);
const isLoading = ref(false);
// 分页控制
let page = 1;
const pageSize = 10;
let hasMore = ref(true);

// 工具函数 
const generateUniqueId = () => {
  return Date.now() + Math.random().toString(36).substr(2, 9);
};

// 测量元素高度
const getRect = (selector) => {
  return new Promise((resolve) => {
    uni.createSelectorQuery().select(selector).boundingClientRect((data) => {
      resolve(data ? data.height : 0);
    }).exec();
  });
};

const fetchData = async () => {
  if (!hasMore.value) return [];
  try {
    const responseBody = await get('/api/v2/blogs', {
      params: {
        page: page,
        size: pageSize,
        sort: 'time',
      },
    });
    if (responseBody && responseBody.code === 0 && responseBody.data) {
      const { blogList: rawList = [], page: respPage = page, size: respSize = pageSize, total = 0 } = responseBody.data;

      if (!Array.isArray(rawList) || rawList.length === 0) {
        if ((respPage || page) * (respSize || pageSize) >= (total || 0)) {
          hasMore.value = false;
        }
        page = (respPage || page) + 1;
        return [];
      }

      const newItems = rawList.map(item => {
        // mediaList -> images (only IMAGE types) and video (first VIDEO type)
        const medias = item.mediaList || [];
        let imagesFromMedia = medias
          .filter(m => (m.mediaType || '').toUpperCase() === 'IMAGE')
          .map(m => m.url || m.previewUrl || '');
        let videoObj = null;

        // v2 mediaList 优先解析 VIDEO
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

        // 兼容旧版：如果 mediaList 为空或未包含 VIDEO，尝试从 images 数组中抽取 mp4 等视频链接
        if (!videoObj) {
          // 后端旧接口可能返回 item.images 为字符串数组，其中可能包含视频URL
          const legacyImages = Array.isArray(item.images) ? item.images.slice() : [];
          const videoExtRe = /\.(mp4|mov|m4v|webm)(\?|#|$)/i;
          const vidIdx = legacyImages.findIndex(u => typeof u === 'string' && videoExtRe.test(u));
          if (vidIdx !== -1) {
            const videoUrl = legacyImages[vidIdx];
            videoObj = { url: videoUrl, cover: '', duration: 0, width: 0, height: 0 };
            legacyImages.splice(vidIdx, 1);
            imagesFromMedia = legacyImages;
          } else if (item.video || item.videoUrl) {
            // 有些接口直接返回 video 或 videoUrl 字段
            const v = item.video || item.videoUrl;
            const url = typeof v === 'string' ? v : (v.url || v.videoUrl || '');
            if (url) {
              videoObj = { url, cover: (v.cover || v.previewUrl) || '', duration: v.duration || 0, width: v.width || 0, height: v.height || 0 };
            }
          }
        }

        return {
          uniqueId: generateUniqueId(),
          postId: item.blogId,
          authorName: item.author?.nickname || '未知用户',
          avatarUrl: item.author?.avatar || '../../static/default-avatar.png',
          text: item.content,
          images: imagesFromMedia,
          video: videoObj,
          commentCount: item.commentCount,
          publishTime: item.publishTime,
        };
      });
      if ((respPage || page) * (respSize || pageSize) >= (total || 0)) {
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
// 将数据分配到左右两列
const appendToWaterfall = async (list) => {
  if (!list || list.length === 0) return;
  measureList.value = list;
  await nextTick();

  for (let i = 0; i < list.length; i++) {
    const item = list[i];
    const height = await getRect('#post-' + item.uniqueId);
    if (height === 0) continue;
    if (leftHeight <= rightHeight) {
      leftColumn.value.push(item);
      leftHeight += height;
    } else {
      rightColumn.value.push(item);
      rightHeight += height;
    }
  }
  measureList.value = [];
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
  navStore.setCurrentPage("/pages/index/index");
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
