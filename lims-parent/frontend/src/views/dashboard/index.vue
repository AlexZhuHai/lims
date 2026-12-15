<template>
  <div class="dashboard">
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background:#e6f4ff;color:#1677ff;">📋</div>
            <div class="stat-info">
              <div class="stat-label">系统用户</div>
              <div class="stat-value">{{ stats.userCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background:#f6ffed;color:#52c41a;">🔑</div>
            <div class="stat-info">
              <div class="stat-label">角色数量</div>
              <div class="stat-value">{{ stats.roleCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background:#fffbe6;color:#d48806;">📋</div>
            <div class="stat-info">
              <div class="stat-label">菜单项数</div>
              <div class="stat-value">{{ stats.menuCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background:#f9f0ff;color:#722ed1;">📝</div>
            <div class="stat-info">
              <div class="stat-label">今日操作</div>
              <div class="stat-value">{{ stats.todayLogCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card">
      <template #header>
        <span>欢迎使用 LIMS 实验室信息管理系统</span>
      </template>
      <div class="welcome-body">
        <p>欢迎回来，{{ authStore.user?.realName || authStore.user?.username }}！</p>
        <p class="hint">当前系统为 V1.0.0 版本，包含用户管理、角色管理、菜单权限等基础功能。</p>
        <p class="hint">后续版本将陆续上线报检单管理、样品管理、计划排配、数据采集、报告管理等业务模块。</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()
const stats = ref({
  userCount: 0,
  roleCount: 0,
  menuCount: 0,
  todayLogCount: 0,
})

onMounted(() => {
  // Stats will be populated later
})
</script>

<style scoped>
.stats-row {
  margin-bottom: 16px;
}
.stat-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}
.stat-icon {
  width: 44px; height: 44px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; flex-shrink: 0;
}
.stat-info { flex: 1; }
.stat-label { font-size: 13px; color: #8c8c8c; margin-bottom: 4px; }
.stat-value { font-size: 24px; font-weight: 600; color: #262626; }
.welcome-card { margin-top: 16px; }
.welcome-body p { margin-bottom: 8px; line-height: 1.8; }
.welcome-body .hint { color: #8c8c8c; font-size: 13px; }
</style>