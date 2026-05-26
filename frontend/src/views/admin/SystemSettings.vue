<template>
  <div class="system-settings">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 基础配置 -->
      <el-tab-pane label="基础配置" name="basic">
        <el-form :model="basicConfig" label-width="150px" style="max-width: 600px;">
          <el-form-item label="系统名称">
            <el-input v-model="basicConfig.systemName" />
          </el-form-item>
          <el-form-item label="系统Logo">
            <el-upload
              class="logo-uploader"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleLogoChange"
            >
              <img v-if="basicConfig.logo" :src="basicConfig.logo" class="logo-preview" />
              <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="系统公告">
            <el-input
              v-model="basicConfig.notice"
              type="textarea"
              :rows="4"
              placeholder="请输入系统公告内容"
            />
          </el-form-item>
          <el-form-item label="维护模式">
            <el-switch v-model="basicConfig.maintenanceMode" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveBasicConfig">保存配置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 存储配置 -->
      <el-tab-pane label="存储配置" name="storage">
        <el-form :model="storageConfig" label-width="150px" style="max-width: 600px;">
          <el-form-item label="存储类型">
            <el-radio-group v-model="storageConfig.type">
              <el-radio label="local">本地存储</el-radio>
              <el-radio label="oss">对象存储</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="最大文件大小">
            <el-input-number v-model="storageConfig.maxFileSize" :min="1" :max="100" />
            <span style="margin-left: 10px;">MB</span>
          </el-form-item>
          <el-form-item label="用户存储空间">
            <el-input-number v-model="storageConfig.userStorage" :min="1" :max="100" />
            <span style="margin-left: 10px;">GB</span>
          </el-form-item>
          <el-form-item label="允许的文件类型">
            <el-checkbox-group v-model="storageConfig.allowedTypes">
              <el-checkbox label="pdf">PDF</el-checkbox>
              <el-checkbox label="doc">Word</el-checkbox>
              <el-checkbox label="xls">Excel</el-checkbox>
              <el-checkbox label="ppt">PPT</el-checkbox>
              <el-checkbox label="image">图片</el-checkbox>
              <el-checkbox label="video">视频</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveStorageConfig">保存配置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 安全配置 -->
      <el-tab-pane label="安全配置" name="security">
        <el-form :model="securityConfig" label-width="150px" style="max-width: 600px;">
          <el-form-item label="登录验证码">
            <el-switch v-model="securityConfig.captchaEnabled" />
          </el-form-item>
          <el-form-item label="密码最小长度">
            <el-input-number v-model="securityConfig.minPasswordLength" :min="6" :max="20" />
          </el-form-item>
          <el-form-item label="登录失败锁定">
            <el-switch v-model="securityConfig.loginLockEnabled" />
          </el-form-item>
          <el-form-item label="最大失败次数" v-if="securityConfig.loginLockEnabled">
            <el-input-number v-model="securityConfig.maxLoginAttempts" :min="3" :max="10" />
          </el-form-item>
          <el-form-item label="锁定时长" v-if="securityConfig.loginLockEnabled">
            <el-input-number v-model="securityConfig.lockDuration" :min="5" :max="60" />
            <span style="margin-left: 10px;">分钟</span>
          </el-form-item>
          <el-form-item label="会话超时时间">
            <el-input-number v-model="securityConfig.sessionTimeout" :min="30" :max="480" />
            <span style="margin-left: 10px;">分钟</span>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveSecurityConfig">保存配置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 邮件配置 -->
      <el-tab-pane label="邮件配置" name="email">
        <el-form :model="emailConfig" label-width="150px" style="max-width: 600px;">
          <el-form-item label="SMTP服务器">
            <el-input v-model="emailConfig.smtpHost" placeholder="例如: smtp.example.com" />
          </el-form-item>
          <el-form-item label="SMTP端口">
            <el-input-number v-model="emailConfig.smtpPort" :min="1" :max="65535" />
          </el-form-item>
          <el-form-item label="发件人邮箱">
            <el-input v-model="emailConfig.fromEmail" placeholder="例如: noreply@example.com" />
          </el-form-item>
          <el-form-item label="邮箱账号">
            <el-input v-model="emailConfig.username" />
          </el-form-item>
          <el-form-item label="邮箱密码">
            <el-input v-model="emailConfig.password" type="password" show-password />
          </el-form-item>
          <el-form-item label="启用SSL">
            <el-switch v-model="emailConfig.sslEnabled" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveEmailConfig">保存配置</el-button>
            <el-button @click="testEmailConfig">发送测试邮件</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getSystemBasic, updateAdminSystemBasic } from '@/api/system'

const activeTab = ref('basic')

const basicConfig = ref({
  systemName: '文档管理系统',
  logo: '',
  notice: '',
  maintenanceMode: false
})

const storageConfig = ref({
  type: 'local',
  maxFileSize: 50,
  userStorage: 10,
  allowedTypes: ['pdf', 'doc', 'xls', 'ppt', 'image']
})

const securityConfig = ref({
  captchaEnabled: true,
  minPasswordLength: 6,
  loginLockEnabled: true,
  maxLoginAttempts: 5,
  lockDuration: 30,
  sessionTimeout: 120
})

const emailConfig = ref({
  smtpHost: '',
  smtpPort: 465,
  fromEmail: '',
  username: '',
  password: '',
  sslEnabled: true
})

const saveBasicConfig = async () => {
  try {
    await updateAdminSystemBasic({
      systemName: basicConfig.value.systemName?.trim() || '文档管理系统',
      logo: basicConfig.value.logo || '',
      notice: basicConfig.value.notice ?? '',
      maintenanceMode: !!basicConfig.value.maintenanceMode
    })
    ElMessage.success('基础配置已保存')
  } catch (e) {
    console.error(e)
  }
}

const saveStorageConfig = () => {
  ElMessage.success('存储配置保存成功')
}

const saveSecurityConfig = () => {
  ElMessage.success('安全配置保存成功')
}

const saveEmailConfig = () => {
  ElMessage.success('邮件配置保存成功')
}

const testEmailConfig = () => {
  ElMessage.info('测试邮件发送功能待实现')
}

onMounted(async () => {
  try {
    const res = await getSystemBasic()
    const d = res.data || {}
    basicConfig.value = {
      systemName: d.systemName || '文档管理系统',
      logo: d.logo || '',
      notice: d.notice ?? '',
      maintenanceMode: !!d.maintenanceMode
    }
  } catch (e) {
    console.error(e)
  }
})

/** 前端占位预览（后端未提供通用上传接口时避免请求 /api/upload 404） */
const handleLogoChange = (uploadFile) => {
  const raw = uploadFile.raw
  if (!raw) return
  if (!raw.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  basicConfig.value.logo = URL.createObjectURL(raw)
  ElMessage.success('已选择 Logo（当前仅本地预览，刷新后失效）')
}
</script>

<style scoped>
.system-settings {
  padding: 0;
  max-width: 960px;
  margin: 0 auto;
}

.logo-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
  width: 178px;
  height: 178px;
}

.logo-uploader:hover {
  border-color: var(--app-primary);
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}

.logo-preview {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: contain;
}
</style>
