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
            @click.stop="removeVideo(idx)"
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
import { patch } from '../../utils/api-utils/request';

const navStore = useNavStore();
const userStore = useUserStore();
const MAX_LEN = 233;
const MAX_VIDEO_DURATION = 60; // 秒，统一视频时长限制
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
  // 发布必须含有文字内容，图片/视频不能替代文字
  return !submitting.value && content.value.trim().length > 0;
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
  // 编辑模式直接返回，不弹保存草稿提示（发布页面仍保留提示）
  if (editMode.value) {
    doBack();
    return;
  }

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

const removeVideo = (idx) => {
  if (typeof idx === 'number') {
    videos.value.splice(idx, 1);
  } else {
    videos.value = [];
  }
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

  uni.chooseMedia({
    count: 1, // 限制只能选 1 个
    mediaType: ['video'], // 明确指定只选视频
    sourceType: ['album', 'camera'],
    maxDuration: MAX_VIDEO_DURATION,
    camera: 'back',
    success: (res) => {
      const file = (res.tempFiles && res.tempFiles[0]) || null;
      const filePath = file?.tempFilePath || file?.tempFilePath || '';
      const duration = file?.duration || 0;
      const size = file?.size || 0;

      if (!filePath) {
        uni.showToast({ title: '获取视频路径失败', icon: 'none' });
        return;
      }

      if (duration > MAX_VIDEO_DURATION) {
        uni.showToast({ title: `视频时长不能超过${MAX_VIDEO_DURATION}秒`, icon: 'none' });
        return;
      }

      const maxSize = 25 * 1024 * 1024;
      if (size > maxSize) {
        uni.showToast({ title: '视频大小不能超过25MB', icon: 'none' });
        return;
      }

      const ext = filePath.toLowerCase().split('.').pop();
      if (ext && ext !== 'mp4' && ext !== 'mov') {
        console.warn('当前视频格式:', ext);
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
      if (errMsg.includes('cancel')) return;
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
  // 处理 switchTab 情况：如果通过 store 设置了 editMode（来自其他页面的 switchTab 跳转），优先加载该动态用于编辑
  if (navStore.editMode && navStore.currentBlogId) {
    editMode.value = true;
    editBlogId.value = navStore.currentBlogId;
    // 清除 store 中的标记，避免重复触发
    navStore.setEditMode(false);
    // 加载要编辑的内容（恢复为待发布状态）
    loadBlogForEdit(editBlogId.value);
    return;
  }

  // 普通显示逻辑：如果不是编辑模式，加载草稿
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
    url: `${API_BASE}/api/upload/image`,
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
    url: `${API_BASE}/api/upload/video`,
    filePath: item.localPath,
    name: 'file',
    header: headers,
    success: (res) => {
      try {
        const data = JSON.parse(res.data || '{}');
        if (data.code === 0 && data.data) {
          const d = data.data;
          // 后端可能使用 videoId / videoUrl / previewUrl 等字段
          if (d.videoId !== undefined) item.id = d.videoId;
          if (d.videoUrl) item.uploadedUrl = d.videoUrl;
          if (d.videoUrl === undefined && d.url) item.uploadedUrl = d.url;
          if (d.previewUrl) item.poster = d.previewUrl;
          if (d.videoCover) item.poster = d.videoCover;
          if (d.videoDuration !== undefined) item.duration = d.videoDuration;
          if (d.size !== undefined) item.size = d.size;
          if (d.width !== undefined) item.width = d.width;
          if (d.height !== undefined) item.height = d.height;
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

    // 优先从后端获取指定动态的详情（先尝试 legacy，再回退到 v2），然后把数据恢复为待发布状态保存为本地草稿
    let res = null;
    try {
      res = await get(`/api/blogs/${blogId}`);
    } catch (e) {
      // legacy 不存在或返回错误时回退到 v2
    }
    if (!(res && res.code === 0 && res.data)) {
      try {
        res = await get(`/api/v2/blogs/${blogId}`);
      } catch (e) {
        // v2 也可能不存在
      }
    }

    if (!(res && res.code === 0 && res.data)) {
      uni.showToast({ title: '加载动态失败', icon: 'none' });
      return;
    }

    const data = res.data;
    // 构建待发布的本地草稿对象
    const draft = {
      content: data.content || '',
      images: [],
      videos: [],
      timestamp: Date.now(),
    };

    // mediaList 优先
    if (Array.isArray(data.mediaList) && data.mediaList.length > 0) {
      draft.images = data.mediaList
        .filter(m => (m.mediaType || '').toUpperCase() === 'IMAGE')
        .map(m => m.url || m.previewUrl || '');
      const videoRaw = data.mediaList.find(m => (m.mediaType || '').toUpperCase() === 'VIDEO');
      if (videoRaw) {
        draft.videos = [{ localPath: videoRaw.url || '', poster: videoRaw.previewUrl || '', id: null, type: 'video' }];
      }
    } else if (Array.isArray(data.images) && data.images.length > 0) {
      // 旧版 images 可能包含图片或视频
      const legacy = data.images.slice();
      const videoExtRe = /\.(mp4|mov|m4v|webm)(\?|#|$)/i;
      const vidIdx = legacy.findIndex(u => typeof u === 'string' && videoExtRe.test(u));
      if (vidIdx !== -1) {
        draft.videos = [{ localPath: legacy[vidIdx], poster: '', id: null, type: 'video' }];
        legacy.splice(vidIdx, 1);
      }
      draft.images = legacy;
    }

    // 写入本地草稿（以 blogId 为键，便于恢复为待发布状态）
    try {
      uni.setStorageSync(`${DRAFT_KEY}_${blogId}`, draft);
    } catch (e) {
      console.warn('保存本地草稿失败', e && e.message ? e.message : e);
    }

    // 将草稿加载到编辑器
    content.value = draft.content || '';
    images.value = (draft.images || []).map(u => ({ localPath: u, id: null, type: 'image' }));
    videos.value = draft.videos || [];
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
    
    // --- 编辑模式逻辑保持不变 (如果编辑接口也变了需要另外处理) ---
    if (editMode.value) {
      // 编辑模式，调用 v2 更新接口（仅支持修改文字）
      resp = await patch(`/api/v2/blog/${editBlogId.value}`, {
        content: content.value.trim(),
      });
    } 
    // --- 发布模式逻辑 (修改部分) ---
    else {
      // 1. 构造 mediaList
      let mediaList = [];

      // 优先处理视频（因为业务逻辑是视频/图片互斥，有视频就不看图片）
      if (videos.value.length > 0) {
        const v = videos.value[0];
        // 必须是有 ID 的视频（已上传成功）
        if (v.id) {
          mediaList.push({
            mediaType: 'video', // 接口要求: "video"
            mediaId: v.id,
            duration: Math.floor(v.duration || 0), // 接口要求: 整数秒
          });
        }
      } 
      // 处理图片
      else if (images.value.length > 0) {
        mediaList = images.value
          .filter(img => img.id) // 过滤掉未上传成功的
          .map(img => ({
            mediaType: 'image', // 接口要求: "image"
            mediaId: img.id,
          }));
      }

      // 2. 构造请求体
      const requestBody = {
        content: content.value.trim(),
        mediaList: mediaList, // 即使是纯文字，也需要传空数组
      };

      // 3. 调用 V2 接口
      resp = await post('/api/v2/blogs', requestBody);
    }

    // --- 响应处理 ---
    if (resp.code === 0) {
      uni.showToast({ title: editMode.value ? '更新成功' : '发布成功', icon: 'success' });
      // 清空数据
      content.value = '';
      images.value = [];
      videos.value = [];
      clearDraft();
      
      // 延迟返回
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
  position: relative;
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
  position: absolute;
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
