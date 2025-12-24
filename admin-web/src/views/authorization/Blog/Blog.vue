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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { Search, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { get, del, post } from '../../../utils/api-utils/request'; // 假设你的 get 工具路径
import 'element-plus/es/components/message-box/style/css';
import BlogDetail from './BlogDetail.vue'; 
import { useUserStore } from '../../../store/modules/user';
import { useRouter } from 'vue-router';

const userStore = useUserStore();
const router = useRouter();
const detailVisible = ref(false); // 控制弹窗显示
const currentBlogId = ref(null);    // 存放当前选中的行数据



// --- 状态定义 ---
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(15);
const total = ref(0);
const multipleSelection = ref([]);
const tableData = ref([]);

// 查询参数
const queryParams = reactive({
  publisher: '', // 对应 API publisherKeyword
  status: '',    // 对应 API status
  dateRange: [], // 临时存放日期范围
});

// --- API 交互逻辑 ---

// 获取表格数据
const fetchTableData = async () => {
  loading.value = true;
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      publisherKeyword: queryParams.publisher || undefined,
      status: queryParams.status || undefined,
      startTime: queryParams.dateRange?.[0] || undefined,
      endTime: queryParams.dateRange?.[1] || undefined,
      sort: 'time',
    };
    const res = await get('/api/admin/blogs', { params });
    if (res && res.data && res.data.code === 0) {
      const resultData = res.data.data;
      if (resultData) {
        tableData.value = resultData.blogList || [];
        
        if (resultData.total !== undefined) total.value = Number(resultData.total);
      }
    }else if(res.data.code === 1002){
      userStore.logout();
      router.push('/login');
    } else {
      ElMessage.error(res?.data?.msg || '获取数据失败');
    }
  } catch (error) {
    console.error('Fetch Error:', error);
    ElMessage.error('网络异常，请稍后重试');
    userStore.logout();
    router.push('/login');
  } finally {
    loading.value = false;
  }
};
// --- 工具函数 ---

const getStatusLabel = (status) => {
  const map = {
    PUBLISHED: '已发布',
    DISABLED: '禁用',
    DELETED: '已删除',
  };
  return map[status] || status;
};

const getStatusType = (status) => {
  const map = {
    PUBLISHED: 'success',
    DISABLED: 'warning',
    DELETED: 'danger',
  };
  return map[status] || 'info';
};

// --- 事件处理 ---

const handleSearch = () => {
  currentPage.value = 1; // 搜索时重置回第一页
  fetchTableData();
};

const handleReset = () => {
  queryParams.publisher = '';
  queryParams.status = '';
  queryParams.dateRange = [];
  handleSearch();
};

const handleSelectionChange = (val) => {
  multipleSelection.value = val;
};

// 分页页码改变
const handleCurrentChange = (val) => {
  // 注意：v-model:current-page 此时已经自动更新了 currentPage.value
  // 所以这里不需要再手动赋值，直接查数据即可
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
      const ids = selection.map(item => item.blogId);
      
      const res = await post('/api/admin/blogs/batch-delete', { blogIds: ids });

      if (res?.data?.code === 0) {
        ElMessage.success(`删除成功，共删除 ${res.data.data?.deletedCount || 0} 条`);
        // 如果删光了当前页，跳回上一页
        if (tableData.value.length === count && currentPage.value > 1) {
          currentPage.value--;
        }
        fetchTableData();
      } else {
        ElMessage.error(res?.data?.msg || '删除失败');
      }
    } catch (error) {
      console.error(error);
    } finally {
      loading.value = false;
    }
  });
};

// 批量禁用动态
// const handleBatchDisable = () => {
//   const count = multipleSelection.value.length;
//   if (count === 0) return;

//   ElMessageBox.confirm(
//     `确认要禁用选中的 ${count} 条动态吗？这将导致这些动态在前台不可见。`,
//     '系统提示',
//     {
//       confirmButtonText: '确定禁用',
//       cancelButtonText: '取消',
//       type: 'warning',
//     },
//   ).then(async () => {
//     try {
//       loading.value = true;
      
//       // 1. 提取所有选中的 ID
//       const ids = multipleSelection.value.map(item => item.blogId);

//       // --- 核心逻辑分支 ---
      
//       // 方案 A：如果后端有批量接口 (推荐)
//       // const res = await post('/api/admin/blogs/batch-disable', { ids });

//       // 方案 B：如果没有批量接口，只能循环调用单条更新接口 (临时方案)
//       // 这里假设你有一个更新状态的接口，或者复用编辑接口
//       // 下面是一个模拟请求，你需要换成真实的 API 调用
//       /* const promises = ids.map(id => 
//         // 假设有一个 put 接口更新状态
//         put(`/api/admin/blogs/${id}`, { status: 'DISABLED' }) 
//       );
//       await Promise.all(promises);
//       */

//       // 模拟成功 (你对接接口后删掉这行)
//       console.log('模拟禁用 ID:', ids); 
//       await new Promise(r => setTimeout(r, 500)); 

//       // 2. 提示成功
//       ElMessage.success(`已成功禁用 ${count} 条动态`);

//       // 3. 刷新表格
//       fetchTableData();
      
//       // 4. 清空选中状态 (可选)
//       // multipleTableRef.value?.clearSelection();

//     } catch (error) {
//       console.error(error);
//       ElMessage.error('批量操作失败');
//     } finally {
//       loading.value = false;
//     }
//   }).catch(() => {
//     // 用户点击取消
//     console.log('取消批量禁用');
//   });
// };

const handleEdit = (row) => {
  ElMessage.info(`编辑动态 ID: ${row.blogId}`);
};

const handleDetail = (row) => {
  currentBlogId.value = row.blogId; // 只传 ID
  detailVisible.value = true;       // 打开弹窗
};

// 删除单条动态
const handleDelete = (row) => {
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
      // 1. 调用删除接口
      // 注意：根据你的 OpenAPI，路径是 /api/admin/blogs/{blogId}
      const res = await del(`/api/admin/blogs/${row.blogId}`);
      // 2. 判断结果
      // 根据你之前的代码习惯，res.data 才是后端返回的真实 JSON
      if (res && res.data && res.data.code === 0) {
        ElMessage.success('删除成功');
        
        // 3. 刷新表格
        // 如果当前页只有这一条数据，且不是第一页，删除后应该自动跳回前一页
        if (tableData.value.length === 1 && currentPage.value > 1) {
          currentPage.value--;
        }
        fetchTableData();
      } else {
        ElMessage.error(res?.data?.msg || '删除失败');
      }
    } catch (error) {
      console.error('Delete Error:', error);
      // request.js 通常会处理网络错误弹窗，这里也可以补一个
    }
  }).catch(() => {
  });
};

// --- 生命周期 ---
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
</style>
