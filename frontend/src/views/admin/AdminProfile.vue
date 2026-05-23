<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b">
      <h3 class="text-lg font-semibold text-gray-800">个人信息</h3>
    </div>
    
    <div class="p-6">
      <div class="max-w-md">
        <div class="mb-6">
          <h4 class="text-sm font-medium text-gray-700 mb-4">基本信息</h4>
          <div class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
              <input v-model="form.username" type="text" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
            </div>
          </div>
        </div>
        
        <div class="mb-6">
          <h4 class="text-sm font-medium text-gray-700 mb-4">修改密码</h4>
          <div class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">旧密码</label>
              <input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">新密码</label>
              <input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">确认密码</label>
              <input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
            </div>
          </div>
        </div>
        
        <div class="flex space-x-4">
          <button @click="saveProfile" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
            保存信息
          </button>
          <button @click="savePassword" class="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition">
            修改密码
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const form = reactive({
  username: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(async () => {
  const response = await adminApi.getInfo()
  if (response.code === 200) {
    form.username = response.data.username
  }
})

async function saveProfile() {
  if (!form.username) {
    ElMessage.error('请填写用户名')
    return
  }
  
  const response = await adminApi.updateInfo({ username: form.username })
  if (response.code === 200) {
    ElMessage.success('保存成功')
  }
}

async function savePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword || !pwdForm.confirmPassword) {
    ElMessage.error('请填写完整信息')
    return
  }
  
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  const response = await adminApi.updatePassword({
    oldPassword: pwdForm.oldPassword,
    newPassword: pwdForm.newPassword
  })
  
  if (response.code === 200) {
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  }
}
</script>
