<template>
  <div class="menu-page">
    <el-card>
      <div class="search-bar">
        <el-button type="primary" @click="openDialog()" v-if="authStore.hasPermission('sys:menu:add')">
          <el-icon><Plus /></el-icon>新增菜单
        </el-button>
        <el-button @click="expandAll">展开全部</el-button>
        <el-button @click="collapseAll">收起全部</el-button>
      </div>

      <el-table
        :data="menuTreeData"
        v-loading="loading"
        row-key="id"
        stripe
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="200" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="path" label="路由路径" width="180" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" width="180" show-overflow-tooltip />
        <el-table-column prop="permissionCode" label="权限标识" width="180" show-overflow-tooltip />
        <el-table-column prop="menuType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.menuType === 0 ? '' : row.menuType === 1 ? 'success' : 'warning'" size="small">
              {{ row.menuType === 0 ? '目录' : row.menuType === 1 ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="60" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDialog(row)" v-if="authStore.hasPermission('sys:menu:edit')">编辑</el-button>
            <el-popconfirm title="确定删除该菜单？子菜单也会被删除" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger" link v-if="authStore.hasPermission('sys:menu:delete')">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="560px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="menuTreeSelectData"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            placeholder="选择上级菜单（留空为顶级）"
            clearable
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="图标" v-if="form.menuType !== 2">
          <el-input v-model="form.icon" placeholder="请输入 Element Plus 图标名（如 User）" />
        </el-form-item>
        <el-form-item label="路由路径" v-if="form.menuType !== 2">
          <el-input v-model="form.path" placeholder="如 /sys/user" />
        </el-form-item>
        <el-form-item label="组件路径" v-if="form.menuType === 1">
          <el-input v-model="form.component" placeholder="如 user/index" />
        </el-form-item>
        <el-form-item label="权限标识" prop="permissionCode">
          <el-input v-model="form.permissionCode" placeholder="如 sys:user:add（前端鉴权用）" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="是否隐藏" v-if="form.menuType !== 2">
          <el-switch v-model="form.hidden" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/menu'

const authStore = useAuthStore()
const loading = ref(false)
const menuTreeData = ref([])
const menuTreeSelectData = ref([])

// Form dialog
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null, parentId: 0, menuName: '', path: '', component: '',
  icon: '', sortOrder: 0, menuType: 1, permissionCode: '', hidden: 0,
})

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuTreeData.value = res.data || []
    // Clone for tree-select (add a root option)
    menuTreeSelectData.value = [
      { id: 0, menuName: '顶级菜单', children: res.data || [] },
    ]
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

function expandAll() {
  // Element Plus table doesn't support programmatic expand all easily
  // Force re-render by toggling data
  fetchData()
}

function collapseAll() {
  // Re-render with collapsed
  const data = [...menuTreeData.value]
  menuTreeData.value = []
  setTimeout(() => { menuTreeData.value = data }, 0)
}

function openDialog(row) {
  isEdit.value = !!row
  if (row) {
    Object.assign(form, { ...row, parentId: row.parentId || 0 })
  } else {
    Object.assign(form, {
      id: null, parentId: 0, menuName: '', path: '', component: '',
      icon: '', sortOrder: 0, menuType: 1, permissionCode: '', hidden: 0,
    })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const data = { ...form }
      if (data.parentId === 0) data.parentId = 0
      if (isEdit.value) {
        await updateMenu(form.id, data)
        ElMessage.success('更新成功')
      } else {
        await createMenu(data)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (e) {
      // handled
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleDelete(id) {
  try {
    await deleteMenu(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    // handled
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>