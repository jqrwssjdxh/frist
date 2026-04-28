<template>
  <div class="admin-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>管理员管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增管理员
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="queryForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="queryForm.permissions" placeholder="请选择角色" clearable>
            <el-option label="超级管理员" value="superAdmin" />
            <el-option label="普通管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="permissions" label="角色" width="150">
          <template #default="{ row }">
            <el-tag v-for="p in (row.permissions || '').split(',').filter(Boolean)" :key="p" :type="p === 'superAdmin' ? 'danger' : 'primary'" style="margin-right: 4px;">
              {{ p === 'superAdmin' ? '超级管理员' : '普通管理员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @change="(val) => handleStatusChange(row, val)"
              active-text="启用"
              inactive-text="禁用"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleResetPassword(row)">重置密码</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.pageNo"
        v-model:page-size="queryForm.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增管理员' : '编辑管理员'"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogType === 'add'">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="permissions">
          <el-select v-model="form.permissions" placeholder="请选择角色" multiple>
            <el-option label="超级管理员" value="superAdmin" />
            <el-option label="普通管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="resetPwdVisible"
      title="重置密码"
      width="400px"
      destroy-on-close
    >
      <el-form ref="resetPwdFormRef" :model="resetPwdForm" :rules="resetPwdRules" label-width="80px">
        <el-form-item label="用户名">
          <el-input :model-value="resetPwdForm.username" disabled />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="resetPwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetPwdVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPwdSubmit" :loading="resetPwdLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus } from "@element-plus/icons-vue";
import {
  getAdminList,
  addAdmin,
  updateAdmin,
  deleteAdmin,
  updateAdminStatus,
} from "@/api/user";

const loading = ref(false);
const submitLoading = ref(false);
const resetPwdLoading = ref(false);
const tableData = ref([]);
const total = ref(0);
const dialogVisible = ref(false);
const resetPwdVisible = ref(false);
const dialogType = ref("add");
const formRef = ref(null);
const resetPwdFormRef = ref(null);

const queryForm = reactive({
  username: "",
  permissions: "",
  status: null,
  pageNo: 1,
  pageSize: 10,
});

const form = reactive({
  id: null,
  username: "",
  password: "",
  avatar: "",
  permissions: [],
  status: 1,
});

const resetPwdForm = reactive({
  id: null,
  username: "",
  newPassword: "",
});

const formRules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  permissions: [{ required: true, message: "请选择角色", trigger: "change" }],
};

const resetPwdRules = {
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于6位", trigger: "blur" },
  ],
};

const fetchList = async () => {
  loading.value = true;
  try {
    const params = {
      username: queryForm.username || undefined,
      permissions: queryForm.permissions || undefined,
      status: queryForm.status !== null && queryForm.status !== undefined ? queryForm.status : undefined,
      pageNo: queryForm.pageNo,
      pageSize: queryForm.pageSize,
    };
    const { data } = await getAdminList(params);
    tableData.value = data.records;
    total.value = data.total;
  } catch (e) {
    ElMessage.error("获取管理员列表失败");
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  queryForm.pageNo = 1;
  fetchList();
};

const handleSizeChange = (size) => {
  queryForm.pageSize = size;
  queryForm.pageNo = 1;
  fetchList();
};

const handlePageChange = (page) => {
  queryForm.pageNo = page;
  fetchList();
};

const resetQuery = () => {
  queryForm.username = "";
  queryForm.permissions = "";
  queryForm.status = null;
  queryForm.pageNo = 1;
  fetchList();
};

const resetForm = () => {
  form.id = null;
  form.username = "";
  form.password = "";
  form.avatar = "";
  form.permissions = [];
  form.status = 1;
};

const handleAdd = () => {
  resetForm();
  dialogType.value = "add";
  dialogVisible.value = true;
};

const handleEdit = (row) => {
  resetForm();
  dialogType.value = "edit";
  form.id = row.id;
  form.username = row.username;
  form.avatar = row.avatar;
  form.permissions = row.permissions ? row.permissions.split(",") : [];
  form.status = row.status;
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  await formRef.value?.validate();
  submitLoading.value = true;
  try {
    const submitData = { ...form, permissions: form.permissions.join(",") };
    if (dialogType.value === "add") {
      await addAdmin(submitData);
      ElMessage.success("新增成功");
    } else {
      await updateAdmin(submitData);
      ElMessage.success("编辑成功");
    }
    dialogVisible.value = false;
    fetchList();
  } catch (e) {
    ElMessage.error(dialogType.value === "add" ? "新增失败" : "编辑失败");
  } finally {
    submitLoading.value = false;
  }
};

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除管理员 "${row.username}" 吗？`, "提示", {
    type: "warning",
  }).then(async () => {
    try {
      await deleteAdmin(row.id);
      ElMessage.success("删除成功");
      fetchList();
    } catch (e) {
      ElMessage.error("删除失败");
    }
  }).catch(() => {});
};

const handleStatusChange = async (row, val) => {
  try {
    await updateAdminStatus(row.id, val ? 1 : 0);
    ElMessage.success("状态修改成功");
    fetchList();
  } catch (e) {
    ElMessage.error("状态修改失败");
  }
};

const handleResetPassword = (row) => {
  resetPwdForm.id = row.id;
  resetPwdForm.username = row.username;
  resetPwdForm.newPassword = "";
  resetPwdVisible.value = true;
};

const handleResetPwdSubmit = async () => {
  await resetPwdFormRef.value?.validate();
  resetPwdLoading.value = true;
  try {
    await updateAdmin({
      id: resetPwdForm.id,
      password: resetPwdForm.newPassword,
    });
    ElMessage.success("密码重置成功");
    resetPwdVisible.value = false;
  } catch (e) {
    ElMessage.error("密码重置失败");
  } finally {
    resetPwdLoading.value = false;
  }
};

onMounted(() => {
  fetchList();
});
</script>

<style scoped>
.admin-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-form {
  margin-bottom: 16px;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
