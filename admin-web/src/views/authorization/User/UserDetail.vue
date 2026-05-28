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

<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchAdminUserDetail } from '@/api/admin/user';
import { isApiSuccess } from '@/types/api/common';
import type { AdminUserDetail } from '@/types/api/admin-user';

interface UserDetailProps {
  modelValue?: boolean;
  userId?: number | string | null;
}

const props = withDefaults(defineProps<UserDetailProps>(), {
  modelValue: false,
  userId: null,
});

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
}>();

const loading = ref(false);
const userInfo = ref<Partial<AdminUserDetail>>({});

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
});

const fetchDetail = async () => {
  if (!props.userId) return;

  loading.value = true;
  userInfo.value = {};

  try {
    const res = await fetchAdminUserDetail(props.userId);
    if (isApiSuccess(res)) {
      userInfo.value = res.data;
    } else {
      ElMessage.error(res.msg || '获取详情失败');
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
