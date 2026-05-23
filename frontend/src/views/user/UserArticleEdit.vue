<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b">
      <h3 class="text-lg font-semibold text-gray-800">{{ isEdit ? '编辑文章' : '发布文章' }}</h3>
    </div>
    
    <div class="p-6">
      <div class="max-w-3xl">
        <div class="space-y-6">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">文章标题 <span class="text-red-500">*</span></label>
            <input v-model="form.title" type="text" placeholder="请输入文章标题" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">文章分类 <span class="text-red-500">*</span></label>
            <div class="flex flex-wrap gap-2">
              <label v-for="cat in categories" :key="cat.id" class="inline-flex items-center px-3 py-1.5 rounded-lg cursor-pointer transition"
                :class="form.categoryIds.includes(cat.id) ? 'bg-green-100 text-green-700 border-2 border-green-400' : 'bg-gray-100 text-gray-600 border-2 border-transparent hover:bg-gray-200'">
                <input type="checkbox" :value="cat.id" v-model="form.categoryIds" class="hidden">
                <span class="text-sm font-medium">{{ cat.name }}</span>
              </label>
            </div>
            <p class="text-gray-500 text-sm mt-2">可选择多个分类</p>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">文章标签</label>
            <div class="flex flex-wrap gap-2">
              <label v-for="tag in tags" :key="tag.id" class="inline-flex items-center px-3 py-1.5 rounded-lg cursor-pointer transition"
                :class="form.tagIds.includes(tag.id) ? 'bg-blue-100 text-blue-700 border-2 border-blue-400' : 'bg-gray-100 text-gray-600 border-2 border-transparent hover:bg-gray-200'">
                <input type="checkbox" :value="tag.id" v-model="form.tagIds" class="hidden">
                <span class="text-sm font-medium">{{ tag.name }}</span>
              </label>
            </div>
            <p class="text-gray-500 text-sm mt-2">可选择多个标签</p>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">文章摘要</label>
            <textarea v-model="form.summary" placeholder="请输入文章摘要（可选，不填则自动截取内容前200字）" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition resize-none" rows="3"></textarea>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">文章内容 <span class="text-red-500">*</span></label>
            <div class="border border-gray-300 rounded-lg overflow-hidden">
              <div class="bg-gray-50 px-4 py-2 border-b flex items-center space-x-4">
                <button @click="insertMarkdown('**', '**')" class="text-gray-600 hover:text-blue-600 font-bold">B</button>
                <button @click="insertMarkdown('*', '*')" class="text-gray-600 hover:text-blue-600 italic">I</button>
                <button @click="insertMarkdown('# ', '')" class="text-gray-600 hover:text-blue-600">H1</button>
                <button @click="insertMarkdown('## ', '')" class="text-gray-600 hover:text-blue-600">H2</button>
                <button @click="insertMarkdown('```\n', '\n```')" class="text-gray-600 hover:text-blue-600 text-sm">代码</button>
                <button @click="insertMarkdown('- ', '')" class="text-gray-600 hover:text-blue-600">列表</button>
                <button @click="insertMarkdown('[链接](', ')')" class="text-gray-600 hover:text-blue-600">链接</button>
              </div>
              <textarea v-model="form.content" @input="updatePreview" placeholder="请输入文章内容（支持 Markdown 格式）" class="w-full px-4 py-3 outline-none resize-none font-mono text-sm" rows="15"></textarea>
            </div>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">内容预览</label>
            <div class="border border-gray-300 rounded-lg p-4 min-h-[200px] bg-gray-50 prose prose-sm max-w-none">
              <div v-html="previewContent"></div>
            </div>
          </div>
          
          <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
            <div class="flex items-start space-x-3">
              <svg class="w-5 h-5 text-blue-600 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
              <div>
                <p class="text-blue-800 font-medium">文章提交后将进入审核状态</p>
                <p class="text-blue-600 text-sm mt-1">管理员审核通过后，文章才会对外展示</p>
              </div>
            </div>
          </div>
          
          <div class="flex space-x-4">
            <button @click="handleSubmit" :disabled="submitting" class="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition disabled:opacity-50">
              {{ submitting ? '提交中...' : (isEdit ? '保存修改' : '提交审核') }}
            </button>
            <button @click="handleCancel" class="px-6 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition">
              取消
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { userApi } from '@/api/user'
import { ElMessage } from 'element-plus'
import MarkdownIt from 'markdown-it'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)

const categories = ref<any[]>([])
const tags = ref<any[]>([])

const form = ref({
  id: undefined as number | undefined,
  title: '',
  content: '',
  summary: '',
  categoryIds: [] as number[],
  tagIds: [] as number[]
})

const md = new MarkdownIt()
const previewContent = ref('')

onMounted(async () => {
  // 获取分类和标签列表
  try {
    const [catRes, tagRes] = await Promise.all([
      userApi.getCategoryList(),
      userApi.getTagList()
    ])
    if (catRes.code === 1) {
      categories.value = catRes.data || []
    }
    if (tagRes.code === 1) {
      tags.value = tagRes.data || []
    }
  } catch (error) {
    console.error('获取分类或标签失败', error)
  }

  if (isEdit.value) {
    const id = parseInt(route.params.id as string)
    try {
      const response = await userApi.getMyArticleDetail(id)
      if (response.code === 1) {
        const article = response.data
        form.value = {
          id: article.id,
          title: article.title,
          content: article.content,
          summary: article.summary || '',
          categoryIds: article.categoryIds || [],
          tagIds: article.tagIds || []
        }
        updatePreview()
      }
    } catch (error) {
      ElMessage.error('获取文章详情失败')
      router.push('/user')
    }
  }
})

function updatePreview() {
  previewContent.value = md.render(form.value.content || '')
}

function insertMarkdown(prefix: string, suffix: string) {
  const textarea = document.querySelector('textarea.font-mono') as HTMLTextAreaElement
  if (!textarea) return
  
  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const text = form.value.content || ''
  const selected = text.substring(start, end)
  
  form.value.content = text.substring(0, start) + prefix + selected + suffix + text.substring(end)
  updatePreview()
  
  setTimeout(() => {
    textarea.focus()
    textarea.setSelectionRange(start + prefix.length, end + prefix.length)
  }, 0)
}

async function handleSubmit() {
  if (!form.value.title.trim()) {
    ElMessage.error('请输入文章标题')
    return
  }
  if (!form.value.categoryIds || form.value.categoryIds.length === 0) {
    ElMessage.error('请选择文章分类')
    return
  }
  if (!form.value.content.trim()) {
    ElMessage.error('请输入文章内容')
    return
  }
  
  let summary = form.value.summary.trim()
  if (!summary) {
    summary = form.value.content.replace(/[#*`>\-\[\]]/g, '').substring(0, 200)
  }
  
  submitting.value = true
  try {
    const data = {
      id: form.value.id,
      title: form.value.title.trim(),
      content: form.value.content.trim(),
      summary: summary,
      categoryIds: form.value.categoryIds,
      tagIds: form.value.tagIds
    }
    
    if (isEdit.value) {
      const response = await userApi.updateArticle(data)
      if (response.code === 1) {
        ElMessage.success('文章修改成功')
        router.push('/user')
      }
    } else {
      const response = await userApi.addArticle(data)
      if (response.code === 1) {
        ElMessage.success('文章发布成功')
        router.push('/user')
      }
    }
  } catch (error) {
    ElMessage.error(isEdit.value ? '修改文章失败' : '发布文章失败')
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.push('/user')
}
</script>
