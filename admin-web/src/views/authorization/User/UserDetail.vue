<template>
  <el-dialog
    v-model="visible"
    title="用户详细信息"
    width="600px"
    destroy-on-close
    @open="fetchDetail"
  >
    <div v-loading="loading">
      <el-descriptions
        :column="2"
        border
      >
        <el-descriptions-item label="用户ID">
          {{ userInfo.userId }}
        </el-descriptions-item>
        
        <el-descriptions-item label="用户账号">
          {{ userInfo.account }}
        </el-descriptions-item>

        <el-descriptions-item label="用户昵称">
          {{ userInfo.nickname }}
        </el-descriptions-item>

        <el-descriptions-item label="手机号">
          {{ userInfo.phoneMasked || '无' }}
        </el-descriptions-item>

        <el-descriptions-item
          label="注册时间"
          :span="2"
        >
          {{ userInfo.registerTime }}
        </el-descriptions-item>

        <el-descriptions-item label="当前状态">
          <el-tag :type="userInfo.isDisabled ? 'danger' : 'success'">
            {{ userInfo.isDisabled ? '已封禁' : '正常' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">关闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
// 注意：请根据你的实际目录结构调整这个引用路径
import { get } from '../../../utils/api-utils/request'; 

// --- Props & Emits ---
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  userId: {
    type: [Number, String],
    default: null,
  },
});

const emit = defineEmits(['update:modelValue']);

// --- 状态管理 ---
const loading = ref(false);
const userInfo = ref({});

// 双向绑定 visible (v-model)
const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
});

// --- API 请求 ---
const fetchDetail = async () => {
  if (!props.userId) return;
  
  loading.value = true;
  userInfo.value = {}; // 清空旧数据

  try {
    // 根据 OpenAPI: GET /api/admin/users/{userId}
    const res = await get(`/api/admin/users/${props.userId}`);
    if (res.data && res.data.code === 0) {
      userInfo.value = res.data.data;
    } else {
      ElMessage.error(res.data?.msg || '获取详情失败');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('网络请求异常');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
:deep(.el-descriptions__label) {
  width: 120px;
  justify-content: flex-end;
}
</style>
