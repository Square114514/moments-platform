<!--
  * @FileDescription: 用户管理页
  * @Author: 陈睿
  * @Date: 2025-11-07 11:30:00
  * @LastEditors: 陈睿
  * @LastEditTime: 2025-11-08 19:47:00 
  * @TODO: 细分为小组件，并分离ts逻辑
-->
<template>
  <div>
    <el-card class="user-page">
      <!-- TODO：要细分的组件
      <SearchBar />
      <ActionButton />
      <UserTable />
      <UserDialogs />
      -->

      <!-- 搜索栏 -->
      <el-form :inline="true">
        <el-form-item label="用户名">
          <el-input 
            v-model="keyword" 
            placeholder="请输入" 
            style="width: 240px" 
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            :icon="Search"
            @click="onSubmit"
          >
            查询
          </el-button>
          <el-button
            :icon="RefreshRight"
            @click="resetQuery"
          >
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 操作按钮 -->
      <div class="mb-2">
        <el-button 
          type="primary"
          :icon="Plus"
          @click="openAddDialog()"
        >
          新增
        </el-button>
        <el-button
          type="danger"
          :icon="Delete"
          @click="deleteSelected"
        >
          删除
        </el-button>
      </div>

      <!-- 用户表格 -->
      <el-table 
        v-loading="loading"
        :data="tableData" 
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column 
          type="selection" 
          width="55" 
        />
        <el-table-column 
          prop="id"
          label="ID" 
          width="80"
        />
        <el-table-column
          prop="nickname" 
          label="用户名" 
        />
        <el-table-column
          prop="avatarUrl"
          label="头像"
          width="120"
          show-overflow-tooltip
        />
        <el-table-column
          prop="createdAt"
          label="创建时间"
          width="240"
        />
        <el-table-column
          prop="updatedAt"
          label="修改时间"
          width="240"
        />
        <el-table-column
          label="操作"
          width="300"
        >
          <template #default="{ row }">
            <el-button 
              type="primary"
              @click="openEditDialog(row)"
            >
              编辑
            </el-button>
            <el-button 
              type="success"
              @click="showDetail(row)"
            >
              详情
            </el-button>
            <el-button 
              type="danger"
              @click="deleteRow(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          layout="sizes, prev, pager, next, jumper, ->, total"
          :total="total"
          @size-change="handlePageChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 编辑、新增弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode==='add'?'新增用户信息':'编辑用户信息'"
      width="600px"
    >
      <el-form v-model="form">
        <el-form-item label="头像">
          <el-input 
            v-model="form.avatarUrl" 
            placeholder="请输入头像URL" 
            style="width: 240px" 
          />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input 
            v-model="form.nickname" 
            placeholder="请输入用户名" 
            style="width: 240px" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button 
          type="primary" 
          @click="saveUser"
        >
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog 
      v-model="detailVisible" 
      title="用户信息详情" 
      width="600px"
    >
      <el-descriptions>
        <el-descriptions-item label="头像">
          <img 
            :src="detail.avatarUrl"
            alt="avatar" 
            style="width:80px;height:80px;border-radius:8px" 
          >
        </el-descriptions-item>
        <el-descriptions-item label="用户ID">
          {{ detail.id }}
        </el-descriptions-item>
        <el-descriptions-item label="用户名">
          {{ detail.nickname }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ detail.createdAt }}
        </el-descriptions-item>
        <el-descriptions-item label="修改时间">
          {{ detail.updatedAt }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { get, post, put, del } from '../../api/fakeApi.js';
import { Search, RefreshRight, Plus, Delete } from '@element-plus/icons-vue';

const loading = ref(false);
const keyword = ref('');
const selectedRows = ref([]);
const page = ref(1);
const pageSize = ref(10);

// 真实分页的总数
const total = ref(0); 

// 全部数据（一次请求全部）
const tableData = ref([]); 

// 弹窗状态
const dialogVisible = ref(false);
const dialogMode = ref('');
const form = ref({ id: null, nickname: '', avatarUrl: '' });
const detailVisible = ref(false);
const detail = ref({});

// 抓取用户数据
const fetchUsers = async () => {
  loading.value = true;
  try {
    const res = await get(
      `/api/admin/users?page=${page.value}&pageSize=${pageSize.value}&keyword=${keyword.value || ''}`,
    );
    if (res.code === 0) {
      tableData.value = res.data.records; 
      total.value = res.data.total; 
    }
  } finally {
    loading.value = false;
  }
};

// 翻页触发
const handlePageChange = () => {
  fetchUsers();
};

// 提交新增用户数据
const onSubmit = () => {
  page.value = 1;
  fetchUsers();
};

// 重置搜索栏
const resetQuery = () => {
  keyword.value = '';
  page.value = 1;
  fetchUsers();
};

// 打开新增弹窗
const openAddDialog = () => {
  dialogMode.value = 'add';
  form.value = { id: null, nickname: '', avatarUrl: '' };
  dialogVisible.value = true;
};

// 打开编辑弹窗
const openEditDialog = (row) => {
  dialogMode.value = 'edit';
  form.value = { ...row };
  dialogVisible.value = true;
};

// 打开详情弹窗
const showDetail = (row) => {
  detail.value = { ...row };
  detailVisible.value = true;
};

// 删除当前行
const deleteRow = async (row) => {
  if (!confirm(`确定要删除用户 ${row.nickname} 吗？`)) return;
  const res = await del(`/api/admin/users/${row.id}`);
  if (res.code === 0) {
    await fetchUsers();
  }
};

// 获取选中行数据
const handleSelectionChange = (val) => {
  selectedRows.value = val;
};

// 删除选中行
const deleteSelected = async () => {
  if (selectedRows.value.length === 0) return alert('先选择要删除的用户');
  if (!confirm('确定要删除选中的用户吗？')) return;
  for (const row of selectedRows.value) {
    await del(`/api/admin/users/${row.id}`);
    await fetchUsers();
  }
};

// 提交用户数据
const saveUser = async () => {
  if (dialogMode.value === 'add') {
    await post('/api/admin/users', {
      nickname: form.value.nickname,
      avatarUrl: form.value.avatarUrl,
    });
  } else {
    await put(`/api/admin/users/${form.value.id}`, {
      id: form.value.id,
      nickname: form.value.nickname,
      avatarUrl: form.value.avatarUrl,
    });
  }
  dialogVisible.value = false;
  await fetchUsers();
};

// 页面加载时初始化
onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>
.mb-2{
  margin-bottom: 10px;
}
.user-page{
  margin:20px;
 }
.pagination {
  margin-top: 12px;
}
</style>
