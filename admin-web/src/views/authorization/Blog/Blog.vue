<template>
  <div>
    <el-card
      class="box-card"
      shadow="never"
      :body-style="{ padding: '10px' }"
    >
      <div class="header-section">
        <h2 class="page-title">
          动态管理
        </h2>
        <div class="search-area">
          <el-input
            v-model="queryParams.publisher"
            placeholder="搜索发布者昵称或账号"
            class="search-input"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
          <el-button
            type="primary"
            :icon="Search"
            :loading="loading"
            @click="handleSearch"
          >
            查询
          </el-button>
          <el-button
            class="refresh"
            :icon="Refresh"
            @click="handleReset"
          >
            重置
          </el-button>
        </div>
      </div>

      <div class="divider" />

      <div class="filter-section">
        <div class="filter-item">
          <span class="label">状态：</span>
          <el-radio-group
            v-model="queryParams.status"
            @change="handleSearch"
          >
            <el-radio label="">
              全部
            </el-radio>
            <el-radio label="PUBLISHED">
              已发布
            </el-radio>
            <el-radio label="DISABLED">
              禁用
            </el-radio>
          </el-radio-group>
        </div>

        <div class="filter-item">
          <span class="label">时间范围：</span>
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
            value-format="YYYY-MM-DD"
            @change="handleSearch"
          />
        </div>
      </div>

      <div class="divider" />

      <div class="action-bar">
        <div>
          <el-button
            type="warning"
            plain
            :disabled="!multipleSelection.length"
            @click="handleBatchDisable"
          >
            批量禁用
          </el-button>
          <el-button
            type="danger"
            plain
            :disabled="!multipleSelection.length"
            @click="handleBatchDelete"
          >
            批量删除
          </el-button>
        </div>
        <div class="right-info">
          共 {{ total }} 条
        </div>
      </div>

      <div class="divider" />

      <el-table
        ref="multipleTableRef"
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        border
        :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column
          type="selection"
          width="55"
          align="center"
        />
        <el-table-column
          type="index"
          label="序号"
          width="60"
          align="center"
        >
          <template #default="scope">
            {{ (currentPage - 1) * pageSize + scope.$index + 1 }}
          </template>
        </el-table-column>
        
        <el-table-column
          label="发布者"
          width="150"
        >
          <template #default="scope">
            <div>{{ scope.row.publisher?.nickname }}</div>
          </template>
        </el-table-column>

        <el-table-column
          prop="contentPreview"
          label="动态内容"
          min-width="200"
          show-overflow-tooltip
        />

        <el-table-column
          prop="publishTime"
          label="发布时间"
          width="180"
          sortable="custom" 
        />

        <el-table-column
          prop="status"
          label="状态"
          width="100"
        >
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          prop="likeCount"
          label="点赞数"
          width="80"
          align="center"
        />
        
        <el-table-column
          prop="commentCount"
          label="评论数"
          width="80"
          align="center"
        />

        <el-table-column
          label="操作"
          width="220"
          fixed="right"
        >
          <template #default="scope">
            <el-button
              type="primary"
              plain
              size="small"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              type="success"
              plain
              size="small"
              @click="handleDetail(scope.row)"
            >
              详情
            </el-button>
            <el-button
              type="danger"
              plain
              size="small"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="divider" />

      <div class="pagination-section">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next, jumper"
          background
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    <BlogDetail 
      v-model:visible="detailVisible" 
      :blog-id="currentBlogId" 
    />

    <!-- 编辑弹窗 -->
    <el-dialog
      v-model="editVisible"
      title="编辑动态"
      width="500px"
      @close="handleCloseEditDialog"
    >
      <el-form label-width="80px">
        <el-form-item label="内容">
          <el-input
            v-model="editForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入动态内容"
          />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="请选择状态">
            <el-option label="已发布" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handleCloseEditDialog">取消</el-button>
          <el-button 
            type="primary" 
            :loading="editLoading"
            @click="handleSaveEdit"
          >
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { Search, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import 'element-plus/es/components/message-box/style/css';
import BlogDetail from './BlogDetail.vue';
import { useUserStore } from '@/store/modules/user';
import { useRouter } from 'vue-router';
import {
  batchDeleteAdminBlogs,
  deleteAdminBlog,
  editAdminBlog,
  fetchAdminBlogList,
} from '@/api/admin/blog';
import { API_CODE, isApiSuccess } from '@/types/api/common';
import type { AdminBlogListItem } from '@/types/api/admin-blog';

const userStore = useUserStore();
const router = useRouter();
const detailVisible = ref<boolean>(false);
const currentBlogId = ref<number | null>(null);

const editVisible = ref(false);
const editLoading = ref(false);
const editForm = reactive({
  blogId: null as number | null,
  content: '',
  status: 1,
});

const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(15);
const total = ref(0);
const multipleSelection = ref<AdminBlogListItem[]>([]);
const tableData = ref<AdminBlogListItem[]>([]);

const queryParams = reactive({
  publisher: '',
  status: '',
  dateRange: [] as string[],
});

const fetchTableData = async () => {
  loading.value = true;
  try {
    const res = await fetchAdminBlogList({
      page: currentPage.value,
      size: pageSize.value,
      publisherKeyword: queryParams.publisher || undefined,
      status: queryParams.status || undefined,
      startTime: queryParams.dateRange?.[0] || undefined,
      endTime: queryParams.dateRange?.[1] || undefined,
      sort: 'time',
    });

    if (isApiSuccess(res)) {
      tableData.value = res.data.blogList || [];
      total.value = Number(res.data.total ?? 0);
    } else if (res.code === API_CODE.UNAUTHORIZED) {
      userStore.handleUnauthorized();
      router.push('/login');
    } else {
      ElMessage.error(res.msg || '获取数据失败');
    }
  } catch (error) {
    console.error('Fetch Error:', error);
    ElMessage.error('网络异常，请稍后重试');
    userStore.handleUnauthorized();
    router.push('/login');
  } finally {
    loading.value = false;
  }
};

const STATUS_LABEL_MAP: Record<string, string> = {
  PUBLISHED: '已发布',
  DISABLED: '禁用',
  DELETED: '已删除',
};

const STRING_TO_INT_STATUS: Record<string, number> = {
  PUBLISHED: 1,
  DISABLED: 0,
};

const getStatusLabel = (status: string) => STATUS_LABEL_MAP[status] || status;

const getStatusType = (status: string): 'success' | 'warning' | 'info' | 'danger' => {
  const map: Record<string, 'success' | 'warning' | 'info' | 'danger'> = {
    PUBLISHED: 'success',
    DISABLED: 'warning',
    DELETED: 'danger',
  };
  return map[status] || 'info';
};

const handleBatchDisable = () => {
  ElMessage.info('批量禁用功能暂未开放');
};

const handleSearch = () => {
  currentPage.value = 1;
  fetchTableData();
};

const handleReset = () => {
  queryParams.publisher = '';
  queryParams.status = '';
  queryParams.dateRange = [];
  handleSearch();
};

const handleSelectionChange = (val: AdminBlogListItem[]) => {
  multipleSelection.value = val;
};

const handleCurrentChange = () => {
  fetchTableData();
};

const handleBatchDelete = () => {
  const selection = multipleSelection.value;
  const count = selection.length;
  if (count === 0) return;

  ElMessageBox.confirm(
    `确认要彻底删除选中的 ${count} 条动态吗？此操作不可恢复。`,
    '删除警告',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'error' },
  ).then(async () => {
    try {
      loading.value = true;
      const ids = selection.map((item) => item.blogId);

      const res = await batchDeleteAdminBlogs({ blogIds: ids });

      if (isApiSuccess(res)) {
        ElMessage.success(`删除成功，共删除 ${res.data.deletedCount || 0} 条`);
        if (tableData.value.length === count && currentPage.value > 1) {
          currentPage.value--;
        }
        fetchTableData();
      } else {
        ElMessage.error(res.msg || '删除失败');
      }
    } catch (error) {
      console.error(error);
    } finally {
      loading.value = false;
    }
  });
};

const handleEdit = (row: AdminBlogListItem) => {
  editForm.blogId = row.blogId;
  editForm.content = row.contentPreview || '';
  editForm.status = STRING_TO_INT_STATUS[row.status] ?? 0;
  editVisible.value = true;
};

const handleDetail = (row: AdminBlogListItem) => {
  currentBlogId.value = row.blogId;
  detailVisible.value = true;
};

const handleDelete = (row: AdminBlogListItem) => {
  ElMessageBox.confirm(
    `确认删除发布者 "${row.publisher?.nickname || '未知'}" 的这条动态吗?`,
    '警告',
    {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
    },
  ).then(async () => {
    try {
      const res = await deleteAdminBlog(row.blogId);
      if (isApiSuccess(res)) {
        ElMessage.success('删除成功');
        if (tableData.value.length === 1 && currentPage.value > 1) {
          currentPage.value--;
        }
        fetchTableData();
      } else {
        ElMessage.error(res.msg || '删除失败');
      }
    } catch (error) {
      console.error('Delete Error:', error);
    }
  }).catch(() => {});
};

const handleSaveEdit = async () => {
  if (!editForm.content.trim() || editForm.blogId == null) {
    ElMessage.warning('内容不能为空');
    return;
  }

  try {
    editLoading.value = true;
    const res = await editAdminBlog(editForm.blogId, {
      content: editForm.content,
      status: editForm.status,
    });

    if (isApiSuccess(res)) {
      ElMessage.success('编辑成功');
      editVisible.value = false;
      fetchTableData();
    } else {
      ElMessage.error(res.msg || '编辑失败');
    }
  } catch (error) {
    console.error('Edit Error:', error);
    ElMessage.error('编辑失败，请稍后重试');
  } finally {
    editLoading.value = false;
  }
};

const handleCloseEditDialog = () => {
  editVisible.value = false;
  editForm.blogId = null;
  editForm.content = '';
  editForm.status = 1;
};

onMounted(() => {
  fetchTableData();
});
</script>

<style scoped>
.box-card {
  margin: 10px;
}

/* header */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
}

.search-area {
  display: flex;
  gap: 10px;
}

.search-input {
  width: 240px;
}

/* filter */
.filter-section {
  display: flex;
  flex-wrap: wrap;
  gap: 40px;
  margin-bottom: 10px;
}

.filter-item {
  display: flex;
  align-items: center;
}

.label {
  font-size: 14px;
  color: #606266;
  margin-right: 10px;
}

/* action bar */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.right-info {
  font-size: 14px;
  color: #606266;
}

/* divider */
.divider {
  border-bottom: 1px dashed #e4e7ed;
  margin: 10px -10px;
}

/* pagination */
.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.refresh{
  margin: 0;
}

/* dialog footer */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
