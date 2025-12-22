<template>
  <view class="page">
    <NavBar
      :title="editMode ? '编辑动态' : '发布动态'"
      :show-back="true"
      @back="handleBack"
    />

    <view class="editor">
      <textarea
        v-model="content"
        class="content-input"
        :maxlength="MAX_LEN"
        placeholder="说点什么..."
        placeholder-class="placeholder"
        @input="onContentInput"
      />
      <view class="counter">
        已输入 {{ textCount }} / {{ MAX_LEN }}字
      </view>
    </view>

    <view class="album">
      <view class="media-row">
        <!-- 已选择的图片 -->
        <view
          v-for="(img, idx) in images"
          :key="img.localPath || idx"
          class="media-item image-item"
          @click.stop="previewImage(img.localPath, idx)"
        >
          <image
            class="media-thumb"
            :src="img.localPath"
            mode="aspectFill"
          />
          <view
            class="thumb-close"
            @click.stop="removeImage(idx)"
          >
            <uni-icons
              type="closeempty"
              size="14"
              color="#fff"
            />
          </view>
        </view>
        <!-- 已选择的视频 -->
        <view
          v-for="(video, idx) in videos"
          :key="video.localPath || idx"
          class="media-item video-item"
          @click.stop="previewVideo(video.localPath)"
        >
          <video
            class="media-thumb"
            :src="video.localPath"
            :poster="video.poster"
            object-fit="cover"
          />
          <view class="video-play-icon">
            <uni-icons
              type="videocam-filled"
              size="24"
              color="#fff"
            />
          </view>
          <view
            class="thumb-close"
            @click.stop="removeVideo()"
          >
            <uni-icons
              type="closeempty"
              size="14"
              color="#fff"
            />
          </view>
        </view>
        <!-- 添加媒体按钮（图片或视频） -->
        <view
          v-if="images.length < 9 && videos.length === 0"
          class="media-item add-media"
          @click="chooseMedia"
        >
          <uni-icons
            type="plusempty"
            size="32"
            color="#999"
          />
        </view>
      </view>
    </view>

    <view class="bottom-bar">
      <view
        class="action-btn clear-btn"
        @click="handleClear"
      >
        <uni-icons
          type="flash"
          size="16"
          color="#666"
        />
        <text class="btn-text">
          清空
        </text>
      </view>
      <view class="right-buttons">
        <view
          class="action-btn draft-btn"
          @click="handleSaveDraft"
        >
          <text class="btn-text">
            存草稿
          </text>
        </view>
        <view
          class="action-btn publish-btn"
          :class="{ disabled: !canSubmit }"
          @click="handlePublish"
        >
          <text class="btn-text">
            发表
          </text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue';
import { onShow, onLoad } from '@dcloudio/uni-app';
import { post, get, put } from '@/utils/api-utils/request';
import { getToken } from '@/utils/storage';
import { useNavStore } from '@/store/nav.js';
import { useUserStore } from '@/store/user';
import NavBar from '@/components/NavBar.vue';

const navStore = useNavStore();
const userStore = useUserStore();
const MAX_LEN = 233;
const API_BASE = (import.meta.env.VITE_MP_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const DRAFT_KEY = 'post_draft';

const content = ref('');
const images = ref([]);
const videos = ref([]);
const submitting = ref(false);
const editMode = ref(false);
const editBlogId = ref(null);

const textCount = computed(() => Math.min(content.value.length, MAX_LEN));
const canSubmit = computed(() => {
  return !submitting.value && (content.value.trim().length > 0 || images.value.length > 0 || videos.value.length > 0);
});

const onContentInput = () => {
  if (content.value.length > MAX_LEN) {
    content.value = content.value.slice(0, MAX_LEN);
  }
};

const loadDraft = () => {
  const draft = uni.getStorageSync(DRAFT_KEY);
  if (draft && draft.timestamp) {
    // 只有明确保存的草稿才加载
    content.value = draft.content || '';
    images.value = draft.images || [];
    videos.value = draft.videos || [];
  } else {
    // 没有草稿时清空内容
    content.value = '';
    images.value = [];
    videos.value = [];
  }
};

const saveDraft = () => {
  try {
    const draft = {
      content: content.value,
      images: images.value,
      videos: videos.value,
      timestamp: Date.now(),
    };
    uni.setStorageSync(DRAFT_KEY, draft);
  } catch (err) {
    console.error('保存草稿失败', err);
  }
};

const clearDraft = () => {
  try {
    uni.removeStorageSync(DRAFT_KEY);
  } catch (err) {
    console.error('清除草稿失败', err);
  }
};

const hasContent = () => {
  return content.value.trim().length > 0 || images.value.length > 0 || videos.value.length > 0;
};

const handleBack = () => {
  if (hasContent()) {
    uni.showModal({
      title: '提示',
      content: '有未保存的内容，是否保存为草稿？',
      confirmText: '保存',
      cancelText: '不保存',
      success: (res) => {
        if (res.confirm) {
          saveDraft();
          uni.showToast({ title: '已保存为草稿', icon: 'success' });
        } else {
          content.value = '';
          images.value = [];
          videos.value = [];
          clearDraft();
        }
        setTimeout(() => doBack(), 500);
      },
    });
  } else {
    clearDraft();
    doBack();
  }
};

const doBack = () => {
  if (navStore.fromPage) {
    uni.switchTab({
      url: navStore.fromPage,
      fail: () => {
        uni.navigateBack({
          fail: () => uni.switchTab({ url: '/pages/index/index' }),
        });
      },
    });
  } else {
    uni.navigateBack({
      fail: () => uni.switchTab({ url: '/pages/index/index' }),
    });
  }
};

const chooseMedia = () => {
  // 如果已经有图片或视频，直接选择图片；否则弹出选择菜单
  if (images.value.length > 0 || videos.value.length > 0) {
    // 如果已有视频，不能再添加
    if (videos.value.length > 0) {
      uni.showToast({ title: '已选择视频，不能再添加图片', icon: 'none' });
      return;
    }
    chooseImages();
  } else {
    uni.showActionSheet({
      itemList: ['选择图片', '选择视频'],
      success: (res) => {
        if (res.tapIndex === 0) {
          chooseImages();
        } else if (res.tapIndex === 1) {
          chooseVideo();
        }
      },
    });
  }
};

const chooseImages = () => {
  const remain = 9 - images.value.length;
  if (remain <= 0) {
    uni.showToast({ title: '最多选择9张图片', icon: 'none' });
    return;
  }

  uni.chooseImage({
    count: remain,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const list = (res.tempFilePaths || []).map((path) => ({
        localPath: path,
        id: null,
        type: 'image',
      }));
      images.value = images.value.concat(list);
      list.forEach(item => {
        uploadSingleImage(item);
      });
    },
  });
};


const removeImage = (idx) => {
  images.value.splice(idx, 1);
};

const removeVideo = () => {
  videos.value = [];
};

const previewImage = (current, index) => {
  const urls = images.value.map(img => img.localPath);
  uni.previewImage({
    urls: urls,
    current: current,
  });
};

const chooseVideo = () => {
  if (videos.value.length > 0) {
    uni.showToast({ title: '只能选择一个视频', icon: 'none' });
    return;
  }

  uni.chooseVideo({
    sourceType: ['album', 'camera'],
    maxDuration: 120, // 最长2分钟
    camera: 'back',
    success: (res) => {
      const filePath = res.tempFilePath;
      const duration = res.duration || 0;
      const size = res.size || 0;

      // 检查时长：最短3秒，最长2分钟
      if (duration < 3) {
        uni.showToast({ title: '视频时长不能少于3秒', icon: 'none' });
        return;
      }
      if (duration > 120) {
        uni.showToast({ title: '视频时长不能超过2分钟', icon: 'none' });
        return;
      }

      // 检查大小：最大25MB
      const maxSize = 25 * 1024 * 1024; // 25MB
      if (size > maxSize) {
        uni.showToast({ title: '视频大小不能超过25MB', icon: 'none' });
        return;
      }

      // 检查格式：MP4、MOV
      const ext = filePath.toLowerCase().split('.').pop();
      if (ext && ext !== 'mp4' && ext !== 'mov') {
        uni.showToast({ title: '仅支持MP4和MOV格式', icon: 'none' });
        return;
      }

      const videoItem = {
        localPath: filePath,
        id: null,
        type: 'video',
        duration: duration,
        size: size,
      };
      videos.value = [videoItem];
      uploadSingleVideo(videoItem);
    },
    fail: (err) => {
      console.error('选择视频失败', err);
      const errMsg = err.errMsg || '选择视频失败';
      if (errMsg.includes('cancel')) {
        // 用户取消，不提示
        return;
      }
      uni.showToast({ title: '选择视频失败，请重试', icon: 'none' });
    },
  });
};

const handleClear = () => {
  uni.showModal({
    title: '确认清空',
    content: '确定要清空所有内容吗？',
    success: (res) => {
      if (res.confirm) {
        content.value = '';
        images.value = [];
        videos.value = [];
        clearDraft();
      }
    },
  });
};

onLoad((options) => {
  // 检查登录状态（编辑模式也需要登录）
  if (!userStore.token) {
    uni.navigateTo({
      url: '/pages/profile/login',
    });
    return;
  }
  
  // 检查是否是编辑模式（优先从store获取，因为tabBar页面无法通过URL传参）
  if (navStore.editMode && navStore.currentBlogId) {
    editMode.value = true;
    editBlogId.value = navStore.currentBlogId;
    // 清除编辑模式标记，避免下次进入时误判
    navStore.setEditMode(false);
    loadBlogForEdit(editBlogId.value);
  } else if (options.blogId && options.mode === 'edit') {
    // 兼容URL参数方式（如果post页面不在tabBar中）
    editMode.value = true;
    editBlogId.value = parseInt(options.blogId);
    loadBlogForEdit(editBlogId.value);
  } else {
    // 普通发布模式，加载草稿
    loadDraft();
  }
});

onMounted(() => {
  // 如果不是编辑模式，加载草稿
  if (!editMode.value) {
    loadDraft();
  }
});

onShow(() => {
  // 如果不是编辑模式，检查是否有草稿
  if (!editMode.value) {
    loadDraft();
  }
});

const handleSaveDraft = () => {
  if (!hasContent()) {
    uni.showToast({ title: '没有内容可保存', icon: 'none' });
    return;
  }
  saveDraft();
  uni.showToast({ title: '已保存为草稿', icon: 'success' });
};

const uploadSingleImage = (item) => {
  const token = getToken();
  const headers = token ? { Authorization: `Bearer ${token}` } : {};

  uni.uploadFile({
    url: `${API_BASE}/upload/image`,
    filePath: item.localPath,
    name: 'file',
    header: headers,
    success: (res) => {
      try {
        const data = JSON.parse(res.data || '{}');
        if (data.code === 0 && data.data) {
          item.id = data.data.imageId;
          // 保存完整URL，编辑模式下需要使用
          if (data.data.imageURL) {
            item.uploadedUrl = data.data.imageURL;
          }
        } else {
          console.error('上传失败:', data.msg);
        }
      } catch (err) {
        console.error('响应解析失败', err);
      }
    },
    fail: (err) => {
      console.error('网络请求失败', err);
    },
  });
};

const uploadSingleVideo = (item) => {
  const token = getToken();
  const headers = token ? { Authorization: `Bearer ${token}` } : {};

  uni.uploadFile({
    url: `${API_BASE}/upload/video`,
    filePath: item.localPath,
    name: 'file',
    header: headers,
    success: (res) => {
      try {
        const data = JSON.parse(res.data || '{}');
        if (data.code === 0 && data.data?.videoId) {
          item.id = data.data.videoId;
        } else {
          console.error('上传失败:', data.msg);
        }
      } catch (err) {
        console.error('响应解析失败', err);
      }
    },
    fail: (err) => {
      console.error('网络请求失败', err);
    },
  });
};

const previewVideo = (videoPath) => {
  // 预览视频
  uni.previewMedia({
    sources: [{
      url: videoPath,
      type: 'video',
    }],
    current: 0,
  });
};

const loadBlogForEdit = async (blogId) => {
  try {
    uni.showLoading({ title: '加载中...' });
    const res = await get(`/api/blogs/${blogId}`);
    if (res.code === 0 && res.data) {
      content.value = res.data.content || '';
      // 加载图片 - API返回的images是URL数组
      images.value = [];
      if (res.data.images && res.data.images.length > 0) {
        images.value = res.data.images.map((imgUrl) => ({
          localPath: imgUrl, // 直接使用API返回的完整URL
          id: null, // 编辑模式下，图片ID不可用，使用URL标识
          type: 'image',
        }));
      }
    } else {
      uni.showToast({ title: '加载动态失败', icon: 'none' });
    }
  } catch (err) {
    console.error('加载动态失败', err);
    uni.showToast({ title: '加载动态失败', icon: 'none' });
  } finally {
    uni.hideLoading();
  }
};

const handlePublish = async () => {
  if (!canSubmit.value) {
    uni.showToast({ title: '写点内容或选择图片', icon: 'none' });
    return;
  }

  submitting.value = true;
  uni.showLoading({ title: editMode.value ? '更新中...' : '发布中...' });
  
  try {
    let resp;
    if (editMode.value) {
      // 编辑模式，调用更新API - 使用imageUrls（URL数组）
      const imageUrls = images.value
        .map(img => {
          // 如果已有完整URL（编辑时加载的），直接使用
          if (img.localPath && (img.localPath.startsWith('http://') || img.localPath.startsWith('https://'))) {
            return img.localPath;
          }
          // 新上传的图片，使用上传后获取的URL
          if (img.uploadedUrl) {
            return img.uploadedUrl;
          }
          return null;
        })
        .filter(url => url !== null);
      
      resp = await put(`/api/blogs/${editBlogId.value}`, {
        content: content.value.trim(),
        imageUrls: imageUrls.length > 0 ? imageUrls : [],
      });
    } else {
      // 发布模式，调用创建API - 使用imageIdList
      const imageIdList = images.value.filter(img => img.id !== null).map(img => img.id);
      // 构建请求体，如果imageIdList为空，不传该字段或传空数组
      const requestBody = {
        content: content.value.trim(),
      };
      if (imageIdList.length > 0) {
        requestBody.imageIdList = imageIdList;
      }
      resp = await post('/api/blogs', requestBody);
    }
    
    if (resp.code === 0) {
      uni.showToast({ title: editMode.value ? '更新成功' : '发布成功', icon: 'success' });
      content.value = '';
      images.value = [];
      videos.value = [];
      clearDraft();
      setTimeout(() => {
        doBack();
      }, 800);
    } else {
      throw new Error(resp.msg || (editMode.value ? '更新失败' : '发布失败'));
    }
  } catch (err) {
    uni.showToast({ title: err?.message || (editMode.value ? '更新失败' : '发布失败'), icon: 'none' });
  } finally {
    uni.hideLoading();
    submitting.value = false;
  }
};
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #fff;
  padding-bottom: 80px;
}


.editor {
  background: #fff;
  padding: 16px;
  margin:0 20px;
}

.content-input {
  width: 100%;
  min-height: 240px;
  font-size: 16px;
  line-height: 1.6;
  color: #111;
}

.placeholder {
  color: #999;
}

.counter {
  text-align: left;
  color: #999;
  font-size: 14px;
  margin-top: 8px;
}

.album {
  padding: 16px;
  margin:0 20px;
  background: #fff;
}

.media-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.media-item {
  width: 110px;
  height: 110px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  background: #f5f5f5;
}

.image-item {
  background: #000;
}

.media-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.add-media {
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #e0e0e0;
  background: #fafafa;
}

.video-item {
  background: #000;
}

.video-play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.thumb-close {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 12px 16px calc(env(safe-area-inset-bottom) + 12px);
  background: #fff;
  border-top: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.right-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
}

.clear-btn {
  color: #666;
}

.draft-btn {
  color: #6cf;
}

.publish-btn {
  align-items: right;
  background: #66CCFF;
  padding:8px 25px;
  color: #fff;
}

.publish-btn.disabled {
  opacity: 0.5;
  background: #ccc;
}

.btn-text {
  font-size: 14px;
}
</style>
