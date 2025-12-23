<template>
  <el-dialog
    v-model="dialogVisible"
    title="动态详情"
    width="600px"
    :before-close="handleClose"
    destroy-on-close
    append-to-body
  >
    <div
      v-loading="loading"
      class="detail-wrapper"
    >
      <div
        v-if="detailData && !loading"
        class="detail-container"
      >
        <div class="user-info">
          <el-avatar 
            :size="50" 
            :src="detailData.publisher?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
          />
          <div class="user-meta">
            <div class="nickname">
              {{ detailData.publisher?.nickName || detailData.publisher?.nickname || '未知用户' }}
            </div>
            <div class="account">
              账号: {{ detailData.publisher?.account }}
            </div>
            <div class="time">
              {{ detailData.publishTime }}
            </div>
          </div>
          <el-tag
            :type="getStatusType(detailData.status)"
            size="small"
            class="status-tag"
          >
            {{ getStatusLabel(detailData.status) }}
          </el-tag>
        </div>

        <div class="content-section">
          {{ detailData.content }}
        </div>

        <div
          v-if="detailData.mediaList && detailData.mediaList.length"
          class="media-section"
        >
          <div class="media-grid">
            <div 
              v-for="(media, index) in detailData.mediaList" 
              :key="index" 
              :class="media.mediaType === 'video' ? 'media-item-large' : 'media-item'"
            >
              <el-image 
                v-if="media.mediaType === 'image'"
                :src="media.url" 
                :preview-src-list="getAllImages(detailData.mediaList)"
                :initial-index="getImgIndex(detailData.mediaList, media.url)"
                fit="cover"
                class="img-preview"
                hide-on-click-modal
              />

              <video 
                v-else-if="media.mediaType === 'video'" 
                :src="media.url" 
                :poster="media.previewUrl"
                controls 
                class="video-preview"
              />
            </div>
          </div>
        </div>
        
        <div class="footer-stats">
          <span><el-icon><Pointer /></el-icon> 点赞: {{ detailData.likeCount || 0 }}</span>
          <span><el-icon><ChatDotRound /></el-icon> 评论: {{ detailData.commentCount || 0 }}</span>
          
          <span
            v-if="detailData.isDeleted"
            class="deleted-mark"
          >
            (已逻辑删除)
          </span>
        </div>
      </div>

      <div
        v-else-if="!loading && !detailData"
        class="empty-tip"
      >
        暂无数据或获取失败
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { Pointer, ChatDotRound } from '@element-plus/icons-vue';
import { get } from '../../../utils/api-utils/request'; // 你的 request 工具路径
import { ElMessage } from 'element-plus';

// --- Props 定义 ---
const props = defineProps({
  visible: {
    type: Boolean,
    default: false,
  },
  blogId: {
    type: [Number, String],
    default: null,
  },
});

// --- Emits 定义 ---
const emit = defineEmits(['update:visible']);

// --- 内部状态 ---
const loading = ref(false);
const detailData = ref(null);

// --- Computed: 双向绑定 visible ---
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val),
});

// --- Watch: 监听弹窗打开 ---
watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      if (props.blogId) {
        // 只有打开且有 ID 时才请求
        fetchDetail(props.blogId);
      } else {
        console.warn('BlogDetail: 打开了弹窗但没有收到 blogId');
      }
    } else {
      // 关闭时清空数据，防止下次打开闪烁旧数据
      setTimeout(() => {
        detailData.value = null;
      }, 300);
    }
  },
);

// --- API 请求 ---
const fetchDetail = async (id) => {
  loading.value = true;
  try {
    const res = await get(`/api/admin/blogs/${id}`);
    
    // 兼容性解包逻辑：无论拦截器是否返回 data，都能取到正确那一层
    // res?.code 存在说明拦截器解包了；否则取 res?.data?.code
    const resData = res?.code !== undefined ? res : (res?.data || {});

    if (resData.code === 0) {
      detailData.value = resData.data;
    } else {
      ElMessage.error(resData.msg || '获取详情失败');
    }
  } catch (err) {
    console.error('详情获取异常:', err);
    // 网络错误通常由 request.js 统一处理，这里可不再弹窗
  } finally {
    loading.value = false;
  }
};

const handleClose = () => {
  dialogVisible.value = false;
};

// --- 工具函数 ---

// 提取所有图片链接用于大图预览
const getAllImages = (list) => {
  if (!list) return [];
  return list
    .filter(m => m.mediaType === 'image')
    .map(m => m.url);
};

// 获取当前图片索引
const getImgIndex = (list, currentUrl) => {
  const imgs = getAllImages(list);
  return imgs.findIndex(url => url === currentUrl);
};

const getStatusLabel = (status) => {
  const map = { PUBLISHED: '已发布', DISABLED: '禁用', DELETED: '已删除' };
  return map[status] || status;
};

const getStatusType = (status) => {
  const map = { PUBLISHED: 'success', DISABLED: 'warning', DELETED: 'danger' };
  return map[status] || 'info';
};
</script>

<style scoped>
.detail-wrapper {
  min-height: 200px; /* 保证加载时也有高度 */
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  position: relative;
}
.user-meta {
  margin-left: 12px;
}
.nickname {
  font-weight: bold;
  font-size: 16px;
  color: #333;
}
.account, .time {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}
.status-tag {
  position: absolute;
  right: 0;
  top: 0;
}

/* 文本内容 */
.content-section {
  font-size: 15px;
  line-height: 1.6;
  color: #333;
  margin-bottom: 20px;
  white-space: pre-wrap; /* 保留换行 */
}

/* 媒体展示区 */
.media-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

/* 样式1：图片小方块 (九宫格) */
.media-item {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f5f5;
  border: 1px solid #eee;
}

/* 样式2：视频大方块 (宽屏) */
.media-item-large {
  width: 100%;        /* 占满一行 */
  height: 300px;      /* 足够的高度 */
  border-radius: 8px;
  overflow: hidden;
  background: #000;
  margin-bottom: 10px;
}

.img-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: zoom-in;
}

.video-preview {
  width: 100%;
  height: 100%;
  object-fit: contain; /* 保持视频比例 */
}

/* 底部数据 */
.footer-stats {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 30px;
  color: #666;
  font-size: 14px;
  align-items: center;
}
.footer-stats span {
  display: flex;
  align-items: center;
  gap: 5px;
}
.deleted-mark {
  color: #f56c6c;
  margin-left: auto;
  font-size: 12px;
}

.empty-tip {
  text-align: center;
  color: #999;
  padding-top: 80px;
}
</style>
