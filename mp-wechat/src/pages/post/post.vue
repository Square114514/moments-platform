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
            @click.stop="removeVideo(idx)"
          >
            <uni-icons
              type="closeempty"
              size="14"
              color="#fff"
            />
          </view>
        </view>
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
import { computed, ref } from 'vue';
import { onShow, onLoad, onUnload, onHide } from '@dcloudio/uni-app';
import { post, get, patch } from '@/utils/api-utils/request';
import { getToken } from '@/utils/storage';
import { useNavStore } from '@/store/nav.js';
import { useUserStore } from '@/store/user';
import NavBar from '@/components/NavBar.vue';

const navStore = useNavStore();
const userStore = useUserStore();
const MAX_LEN = 233;
const MAX_VIDEO_DURATION = 60; // 秒
const API_BASE = (import.meta.env.VITE_MP_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const DRAFT_KEY = 'post_draft';

// 状态定义
const content = ref('');
const images = ref([]);
const videos = ref([]);
const submitting = ref(false);
const editMode = ref(false);
const editBlogId = ref(null);

// 快照机制：用于记录上次保存时的状态，判断返回时是否需要弹窗
const lastSavedSnapshot = ref('');

// 计算属性
const textCount = computed(() => Math.min(content.value.length, MAX_LEN));
const canSubmit = computed(() => {
  return !submitting.value && content.value.trim().length > 0;
});

// --- 辅助函数：获取当前状态快照 ---
const getCurrentSnapshot = () => {
  return JSON.stringify({
    content: content.value,
    images: images.value,
    videos: videos.value
  });
};

const onContentInput = () => {
  if (content.value.length > MAX_LEN) {
    content.value = content.value.slice(0, MAX_LEN);
  }
};

// --- 草稿管理 ---

const loadDraft = () => {
  const draft = uni.getStorageSync(DRAFT_KEY);
  if (draft && draft.timestamp) {
    content.value = draft.content || '';
    images.value = draft.images || [];
    videos.value = draft.videos || [];
  } else {
    content.value = '';
    images.value = [];
    videos.value = [];
  }
  // 加载完成后，记录当前快照
  lastSavedSnapshot.value = getCurrentSnapshot();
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
    // 保存成功后，更新快照
    lastSavedSnapshot.value = getCurrentSnapshot();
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

// 自动保存逻辑
const autoSaveDraft = () => {
  // 如果正在提交、或是编辑模式、或是空内容，不自动存
  if (submitting.value || editMode.value || !hasContent()) return;
  
  // 仅当内容与上次保存不同时才存
  if (getCurrentSnapshot() !== lastSavedSnapshot.value) {
    saveDraft();
    console.log('触发自动保存草稿');
  }
};

// --- 导航与生命周期 ---

// 页面卸载或切后台时自动保存
onUnload(() => autoSaveDraft());
onHide(() => autoSaveDraft());

onLoad((options) => {
  if (!userStore.token) {
    uni.navigateTo({ url: '/pages/profile/login' });
    return;
  }
  // 兼容 URL 参数跳转编辑
  if (options.blogId && options.mode === 'edit') {
    // 这里只标记，实际加载交给 onShow 处理逻辑会更统一
    navStore.setCurrentBlogId(parseInt(options.blogId));
    navStore.setEditMode(true);
  }
});

onShow(() => {
  // 1. 检查是否携带编辑指令 (解决 TabBar 缓存问题的核心)
  if (navStore.editMode && navStore.currentBlogId) {
    console.log('Post: 进入编辑模式 ID:', navStore.currentBlogId);
    editMode.value = true;
    editBlogId.value = navStore.currentBlogId;
    
    // 消费指令，防止重复
    navStore.setEditMode(false);
    navStore.setCurrentBlogId(null);
    
    // 加载编辑数据
    loadBlogForEdit(editBlogId.value);
  } else {
    // 2. 如果没有编辑指令，强制重置为普通发布模式
    // 这一步修复了“离开编辑模式后再回来还是编辑模式”的 Bug
    if (editMode.value) {
      console.log('Post: 重置为发布模式');
      editMode.value = false;
      editBlogId.value = null;
      content.value = '';
      images.value = [];
      videos.value = [];
    }
    
    // 加载草稿
    // 只有当这是第一次进入或者被重置后才加载
    if (!hasContent()) {
       loadDraft();
    }
  }
});

// 处理返回按钮
const handleBack = () => {
  // 编辑模式直接返回
  if (editMode.value) {
    doBack();
    return;
  }

  // 获取当前快照
  const currentSnap = getCurrentSnapshot();

  // 1. 无内容 -> 直接走
  if (!hasContent()) {
    clearDraft();
    doBack();
    return;
  }

  // 2. 有内容，但与上次保存的一致 (用户刚存过，或者没改动) -> 直接走，不弹窗
  if (currentSnap === lastSavedSnapshot.value) {
    doBack();
    return;
  }

  // 3. 内容有变动 -> 弹窗询问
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
        // 选择不保存，清空编辑器并清除草稿（视需求，这里选择清空草稿箱）
        content.value = '';
        images.value = [];
        videos.value = [];
        clearDraft();
      }
      setTimeout(() => doBack(), 500);
    },
  });
};

const doBack = () => {
  if (navStore.currentPage) {
    uni.switchTab({
      url: navStore.currentPage,
      fail: () => {
        uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/index/index' }) });
      },
    });
    navStore.setCurrentPage(null);
  } else {
    uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/index/index' }) });
  }
};

// --- 媒体操作 ---

const chooseMedia = () => {
  if (images.value.length > 0 || videos.value.length > 0) {
    if (videos.value.length > 0) {
      uni.showToast({ title: '已选择视频，不能再添加图片', icon: 'none' });
      return;
    }
    chooseImages();
  } else {
    uni.showActionSheet({
      itemList: ['选择图片', '选择视频'],
      success: (res) => {
        if (res.tapIndex === 0) chooseImages();
        else if (res.tapIndex === 1) chooseVideo();
      },
    });
  }
};

const chooseImages = () => {
  const remain = 9 - images.value.length;
  if (remain <= 0) return;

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
      list.forEach(item => uploadSingleImage(item));
    },
  });
};

const removeImage = (idx) => {
  images.value.splice(idx, 1);
};

const removeVideo = (idx) => {
  videos.value = [];
};

const previewImage = (current, index) => {
  const urls = images.value.map(img => img.localPath);
  uni.previewImage({ urls: urls, current: current });
};

const chooseVideo = () => {
  if (videos.value.length > 0) {
    uni.showToast({ title: '只能选择一个视频', icon: 'none' });
    return;
  }

  uni.chooseMedia({
    count: 1,
    mediaType: ['video'],
    sourceType: ['album', 'camera'],
    maxDuration: MAX_VIDEO_DURATION,
    camera: 'back',
    success: (res) => {
      const file = res.tempFiles[0];
      const filePath = file.tempFilePath;
      
      const videoItem = {
        localPath: filePath,
        id: null,
        type: 'video',
        duration: file.duration,
        size: file.size,
        poster: file.thumbTempFilePath || '' 
      };
      videos.value = [videoItem];
      uploadSingleVideo(videoItem);
    },
    fail: (err) => {
      if (!err.errMsg.includes('cancel')) {
        uni.showToast({ title: '选择视频失败', icon: 'none' });
      }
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
        // 清空也是一种状态变更，更新快照
        lastSavedSnapshot.value = getCurrentSnapshot();
      }
    },
  });
};

const handleSaveDraft = () => {
  if (!hasContent()) {
    uni.showToast({ title: '没有内容可保存', icon: 'none' });
    return;
  }
  saveDraft();
  uni.showToast({ title: '已保存为草稿', icon: 'success' });
};

// --- 上传逻辑 ---

const uploadSingleImage = (item) => {
  const token = getToken();
  uni.uploadFile({
    url: `${API_BASE}/api/upload/image`,
    filePath: item.localPath,
    name: 'file',
    header: token ? { Authorization: `Bearer ${token}` } : {},
    success: (res) => {
      const data = JSON.parse(res.data || '{}');
      if (data.code === 0 && data.data) {
        item.id = data.data.imageId;
        if (data.data.imageURL) item.uploadedUrl = data.data.imageURL;
      }
    }
  });
};

const uploadSingleVideo = (item) => {
  const token = getToken();
  uni.uploadFile({
    url: `${API_BASE}/api/upload/video`,
    filePath: item.localPath,
    name: 'file',
    header: token ? { Authorization: `Bearer ${token}` } : {},
    success: (res) => {
      const data = JSON.parse(res.data || '{}');
      if (data.code === 0 && data.data) {
        const d = data.data;
        if (d.videoId !== undefined) item.id = d.videoId;
        if (d.previewUrl) item.poster = d.previewUrl;
      }
    }
  });
};

const previewVideo = (videoPath) => {
  uni.previewMedia({
    sources: [{ url: videoPath, type: 'video' }],
    current: 0,
  });
};

// --- 加载编辑数据 ---

const loadBlogForEdit = async (blogId) => {
  try {
    uni.showLoading({ title: '加载中...' });
    
    // 尝试 V2 接口
    let res = await get(`/api/v2/blogs/${blogId}`).catch(() => null);
    // 回退 V1
    if (!res || res.code !== 0) {
        res = await get(`/api/blogs/${blogId}`).catch(() => null);
    }

    if (!(res && res.code === 0 && res.data)) {
      uni.showToast({ title: '加载动态失败', icon: 'none' });
      return;
    }

    const data = res.data;
    
    // 恢复数据
    content.value = data.content || '';
    images.value = [];
    videos.value = [];

    // 处理媒体
    if (Array.isArray(data.mediaList) && data.mediaList.length > 0) {
      // V2 结构
      const imgList = data.mediaList.filter(m => m.mediaType === 'image');
      images.value = imgList.map(m => ({
         localPath: m.url || m.previewUrl, 
         id: m.mediaId, // 编辑时已有 ID
         type: 'image' 
      }));
      
      const vid = data.mediaList.find(m => m.mediaType === 'video');
      if (vid) {
        videos.value = [{
          localPath: vid.url,
          poster: vid.previewUrl,
          id: vid.mediaId,
          type: 'video',
          duration: vid.duration
        }];
      }
    } else if (Array.isArray(data.images) && data.images.length > 0) {
       // 兼容旧数据 (略)
       images.value = data.images.map(u => ({ localPath: u, id: null, type: 'image' }));
    }

    // 重点：加载完编辑数据后，立刻更新快照
    // 这样如果用户没修改直接点返回，就不会弹窗
    lastSavedSnapshot.value = getCurrentSnapshot();

  } catch (err) {
    console.error(err);
    uni.showToast({ title: '加载失败', icon: 'none' });
  } finally {
    uni.hideLoading();
  }
};

// --- 发布/更新逻辑 ---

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
      // 编辑模式 (V2 Patch)
      resp = await patch(`/api/v2/blog/${editBlogId.value}`, {
        content: content.value.trim(),
      });
    } else {
      // 发布模式 (V2 Post)
      let mediaList = [];
      if (videos.value.length > 0) {
        const v = videos.value[0];
        if (v.id) {
          mediaList.push({
            mediaType: 'video',
            mediaId: v.id,
            duration: Math.floor(v.duration || 0),
          });
        }
      } else if (images.value.length > 0) {
        mediaList = images.value
          .filter(img => img.id)
          .map(img => ({
            mediaType: 'image',
            mediaId: img.id,
          }));
      }

      resp = await post('/api/v2/blogs', {
        content: content.value.trim(),
        mediaList: mediaList,
      });
    }

    if (resp.code === 0) {
      uni.showToast({ title: editMode.value ? '更新成功' : '发布成功', icon: 'success' });
      
      // 清理数据
      content.value = '';
      images.value = [];
      videos.value = [];
      clearDraft();
      
      // 核心：发布成功后，立即把编辑模式重置，防止下次进来还是编辑
      editMode.value = false;
      editBlogId.value = null;
      
      setTimeout(() => {
        doBack();
      }, 800);
    } else {
      throw new Error(resp.msg);
    }
  } catch (err) {
    uni.showToast({ title: err?.message || '操作失败', icon: 'none' });
  } finally {
    uni.hideLoading();
    submitting.value = false;
  }
};
</script>

<style scoped>
.page {
  min-height: 100vh;
  position: relative;
  background: #fff;
}

.editor {
  background: #fff;
  padding: 16px;
  margin: 0 20px;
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
  margin: 0 20px;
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
  z-index: 999;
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
  align-items: center;
  background: #66CCFF;
  padding: 8px 25px;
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