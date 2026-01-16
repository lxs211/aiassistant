<template>
  <div class="upload-container">
    <!-- 顶部导航 -->
    <header class="upload-header">
      <div class="header-content">
        <h1 class="logo">
          <span class="logo-icon">🤖</span>
          <span class="logo-text">智能助手</span>
        </h1>
        <nav class="header-nav">
          <button class="nav-btn active">
            <span class="btn-icon">📁</span>
            <span>文档上传</span>
          </button>
          <button class="nav-btn" @click="goToChat">
            <span class="btn-icon">💬</span>
            <span>智能对话</span>
          </button>
          <button class="nav-btn" @click="goToTasks">
            <span class="btn-icon">📝</span>
            <span>任务管理</span>
          </button>
          <button class="nav-btn logout-btn" @click="handleLogout">
            <span class="btn-icon">🚪</span>
            <span>退出登录</span>
          </button>
        </nav>
      </div>
    </header>
    
    <!-- 主要内容区 -->
    <main class="main-content">
      <!-- 左侧上传卡片 -->
      <div class="upload-card">
        <div class="card-header">
          <h2 class="card-title">上传文档</h2>
          <p class="card-subtitle">支持 PDF、Word、TXT、Markdown 格式</p>
        </div>
        
        <!-- 上传区域 -->
        <div class="upload-section">
          <div class="upload-area">
            <input 
              type="file" 
              id="file-upload" 
              ref="fileInput"
              @change="handleFileChange"
              accept=".pdf,.doc,.docx,.txt,.md"
              class="file-input"
            />
            <label for="file-upload" class="upload-label">
              <div class="upload-animation">
                <div class="upload-icon">📁</div>
                <div class="upload-overlay"></div>
              </div>
              <p class="upload-text">点击或拖拽文件到此处上传</p>
              <div v-if="selectedFile" class="file-preview">
                <div class="file-preview-icon">📄</div>
                <div class="file-preview-info">
                  <div class="file-name">{{ selectedFile.name }}</div>
                  <div class="file-meta">
                    <span class="file-size">{{ formatFileSize(selectedFile.size) }}</span>
                    <button class="remove-file-btn" @click="clearFileSelection">×</button>
                  </div>
                </div>
              </div>
            </label>
          </div>
          
          <!-- 文件名检查结果 -->
          <div v-if="checkMessage" class="status-message" :class="fileNameValid ? 'success' : 'error'">
            {{ checkMessage }}
          </div>
          
          <!-- 上传进度 -->
          <div v-if="uploadProgress > 0 && uploadProgress < 100" class="progress-section">
            <div class="progress-label">上传进度</div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
            </div>
            <div class="progress-text">{{ uploadProgress }}%</div>
          </div>
          
          <!-- 上传按钮区域 -->
          <div class="action-buttons">
            <button 
              class="btn primary-btn" 
              @click="uploadFile"
              :disabled="!selectedFile || uploading || checkingFileName || !fileNameValid"
            >
              <span v-if="uploading" class="btn-loading">
                <span class="loading-dots">
                  <span></span>
                  <span></span>
                  <span></span>
                </span>
                上传中...
              </span>
              <span v-if="checkingFileName" class="btn-loading">
                <span class="loading-dots">
                  <span></span>
                  <span></span>
                  <span></span>
                </span>
                检查中...
              </span>
              <span v-else>开始上传</span>
            </button>
            <button 
              class="btn secondary-btn" 
              @click="clearFileSelection"
              :disabled="!selectedFile || uploading"
            >
              取消
            </button>
          </div>
          
          <!-- 上传结果消息 -->
          <div v-if="uploadMessage" class="status-message" :class="uploadSuccess ? 'success' : 'error'">
            {{ uploadMessage }}
          </div>
        </div>
      </div>
      
      <!-- 右侧文档管理卡片 -->
      <div class="documents-card">
        <div class="card-header">
          <h2 class="card-title">
            <span class="card-icon">📋</span>
            已上传文档
          </h2>
          <div class="doc-count">{{ documents.length }} 份文档</div>
        </div>
        
        <!-- 文档列表 -->
        <div class="documents-section">
          <div v-if="loading" class="loading-state">
            <div class="loading-animation">
              <span></span>
              <span></span>
              <span></span>
            </div>
            <span class="loading-text">正在加载文档...</span>
          </div>
          
          <div v-else-if="documents.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <p class="empty-title">暂无已上传文档</p>
            <p class="empty-hint">上传文档后，将显示在这里</p>
            <div class="empty-cta">
              <p>上传文档，让智能助手更好地为您服务</p>
            </div>
          </div>
          
          <div v-else class="documents-grid">
            <div v-for="doc in documents" :key="doc.id" class="document-card">
              <div class="doc-card-header">
                <div class="doc-card-icon">📄</div>
                <div class="doc-card-info">
                  <h3 class="doc-card-title">{{ doc.fileName }}</h3>
                  <div class="doc-card-meta">
                    <span class="doc-size">{{ formatFileSize(doc.fileSize) }}</span>
                    <span class="doc-date">{{ formatDate(doc.uploadTime) }}</span>
                  </div>
                </div>
                <button 
                  class="doc-delete-btn" 
                  @click="deleteDocument(doc.id)"
                  :disabled="deletingId === doc.id"
                  :class="{ 'deleting': deletingId === doc.id }"
                >
                  <span v-if="deletingId === doc.id" class="delete-loading">✕</span>
                  <span v-else>✕</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
    
    <!-- 页脚 -->
    <footer class="upload-footer">
      <p class="footer-text">2026智能平台 @lxs开发</p>
    </footer>
  </div>
</template>

<script>
export default {
  name: 'UploadView',
  data() {
    return {
      selectedFile: null,
      uploading: false,
      uploadProgress: 0,
      uploadSuccess: false,
      uploadMessage: '',
      checkingFileName: false,
      fileNameValid: false,
      checkMessage: '',
      chunkSize: 1024 * 1024 * 5, // 5MB per chunk
      fileId: null,
      totalChunks: 0,
      uploadedChunks: 0,
      chunks: [],
      documents: [],
      loading: false,
      deletingId: null
    }
  },
  methods: {
    // 获取请求头，包含Authorization令牌
    getHeaders() {
      const headers = {
        'Content-Type': 'application/json'
      }
      const token = localStorage.getItem('token')
      if (token) {
        headers['Authorization'] = `Bearer ${token}`
      }
      return headers
    },
    
    handleFileChange(event) {
      const file = event.target.files[0]
      if (file) {
        this.selectedFile = file
        this.uploadMessage = ''
        this.uploadSuccess = false
        this.uploadProgress = 0
        this.fileId = null
        this.totalChunks = 0
        this.uploadedChunks = 0
        this.chunks = []
        this.checkFileName()
      }
    },
    
    checkFileName() {
      if (!this.selectedFile) return
      
      this.checkingFileName = true
      this.checkMessage = '正在检查文件名...'
      this.fileNameValid = false
      
      try {
        const response = fetch(`/api/document/check-name?fileName=${encodeURIComponent(this.selectedFile.name)}`, {
          headers: this.getHeaders()
        })
          .then(res => res.json())
          .then(result => {
            if (result.success) {
              const exists = typeof result.data === 'boolean' ? result.data : result.data?.exists;
              
              if (exists) {
                this.checkMessage = '文件名已存在，请勿重复上传！'
                this.fileNameValid = false
                setTimeout(() => {
                  this.clearFileSelection()
                }, 2000)
              } else {
                this.checkMessage = '文件名可用'
                this.fileNameValid = true
              }
            } else {
              this.checkMessage = '检查失败：' + (result.errorMsg || '未知错误')
              this.fileNameValid = false
            }
          })
          .catch(error => {
            console.error('检查文件名失败:', error)
            this.checkMessage = '检查失败：网络错误'
            this.fileNameValid = false
          })
          .finally(() => {
            this.checkingFileName = false
          })
      } catch (error) {
        console.error('检查文件名失败:', error)
        this.checkMessage = '检查失败：网络错误'
        this.fileNameValid = false
        this.checkingFileName = false
      }
    },
    
    formatFileSize(size) {
      if (size < 1024) {
        return size + ' B'
      } else if (size < 1024 * 1024) {
        return (size / 1024).toFixed(2) + ' KB'
      } else {
        return (size / (1024 * 1024)).toFixed(2) + ' MB'
      }
    },
    
    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    
    generateFileId() {
      return `${Date.now()}-${Math.random().toString(36).substring(2, 15)}`
    },
    
    splitFile() {
      const file = this.selectedFile
      const chunkSize = this.chunkSize
      this.totalChunks = Math.ceil(file.size / chunkSize)
      this.chunks = []
      
      for (let i = 0; i < this.totalChunks; i++) {
        const start = i * chunkSize
        const end = Math.min(start + chunkSize, file.size)
        const chunk = file.slice(start, end)
        this.chunks.push({
          index: i,
          chunk: chunk,
          uploaded: false
        })
      }
    },
    
    async uploadChunk(chunk) {
      const formData = new FormData()
      formData.append('file', chunk.chunk)
      formData.append('fileId', this.fileId)
      formData.append('chunkIndex', chunk.index)
      formData.append('totalChunks', this.totalChunks)
      formData.append('fileName', this.selectedFile.name)
      
      try {
        // 获取认证头，不包含Content-Type（FormData会自动设置）
        const headers = {}
        const token = localStorage.getItem('token')
        if (token) {
          headers['Authorization'] = `Bearer ${token}`
        }
        
        const response = await fetch('/api/document/upload', {
          method: 'POST',
          headers: headers,
          body: formData
        })
        
        if (response.ok) {
          const result = await response.json()
          if (result.success) {
            chunk.uploaded = true
            this.uploadedChunks++
            this.updateProgress()
            return true
          } else {
            throw new Error(result.errorMsg || '上传失败')
          }
        } else {
          throw new Error('上传失败')
        }
      } catch (error) {
        console.error('分片上传失败:', error)
        throw error
      }
    },
    
    async uploadAllChunks() {
      try {
        const concurrency = 3
        let activeUploads = 0
        let currentIndex = 0
        const results = []
        
        const uploadNext = async () => {
          if (currentIndex >= this.chunks.length || activeUploads >= concurrency) {
            return
          }
          
          activeUploads++
          const chunk = this.chunks[currentIndex++]
          
          try {
            const result = await this.uploadChunk(chunk)
            results.push(result)
          } finally {
            activeUploads--
            await uploadNext()
          }
        }
        
        const uploadPromises = Array.from({ length: concurrency }, uploadNext)
        await Promise.all(uploadPromises)
        
        if (this.uploadedChunks === this.totalChunks) {
          await this.mergeChunks()
        } else {
          throw new Error('部分分片上传失败')
        }
      } catch (error) {
        throw error
      }
    },
    
    async mergeChunks() {
      try {
        const response = await fetch('/api/document/merge', {
          method: 'POST',
          headers: this.getHeaders(),
          body: JSON.stringify({
            fileId: this.fileId,
            fileName: this.selectedFile.name,
            totalChunks: this.totalChunks
          })
        });
        
        if (response.ok) {
          const result = await response.json();
          if (result.success) {
            this.uploadSuccess = true;
            this.uploadMessage = '文件上传成功！您可以继续上传其他文件或进入对话页面';
            this.clearFileSelection();
            await this.getDocuments();
            setTimeout(() => {
              this.uploadMessage = '';
              this.uploadSuccess = false;
            }, 3000);
          } else {
            throw new Error(result.errorMsg || '合并失败');
          }
        } else {
          throw new Error('合并失败');
        }
      } catch (error) {
        throw error;
      }
    },
    
    clearFileSelection() {
      this.selectedFile = null
      this.fileNameValid = false
      this.checkMessage = ''
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = ''
      }
    },
    
    updateProgress() {
      this.uploadProgress = Math.round((this.uploadedChunks / this.totalChunks) * 100)
    },
    
    async uploadFile() {
      if (!this.selectedFile || !this.fileNameValid) {
        if (!this.fileNameValid) {
          this.uploadMessage = '文件名不可用，无法上传'
        }
        return
      }
      
      this.uploading = true
      this.uploadProgress = 0
      this.uploadMessage = ''
      this.uploadSuccess = false
      
      try {
        this.fileId = this.generateFileId()
        this.splitFile()
        await this.uploadAllChunks()
      } catch (error) {
        this.uploadMessage = '上传失败：' + error.message
        this.uploadSuccess = false
        setTimeout(() => {
          this.uploadMessage = ''
          this.uploadSuccess = false
        }, 3000)
      } finally {
        this.uploading = false
      }
    },
    
    goToChat() {
      this.$router.push('/chat')
    },
    
    // 跳转到任务管理
    goToTasks() {
      this.$router.push('/tasks')
    },
    
    // 处理登出
    async handleLogout() {
      try {
        // 调用后端登出API
        await fetch('/api/auth/logout', {
          method: 'POST',
          headers: this.getHeaders()
        })
      } catch (error) {
        console.error('登出失败:', error)
      } finally {
        // 清除本地存储中的令牌和用户信息
        localStorage.removeItem('token')
        localStorage.removeItem('username')
        
        // 跳转到登录页面
        this.$router.push('/login')
      }
    },
    
    async getDocuments() {
      this.loading = true
      try {
        const response = await fetch('/api/document/list', {
          headers: this.getHeaders()
        })
        const result = await response.json()
        if (result.success) {
          this.documents = result.data
        } else {
          console.error('获取文档列表失败:', result.errorMsg)
          this.documents = []
        }
      } catch (error) {
        console.error('网络错误:', error)
        this.documents = []
      } finally {
        this.loading = false
      }
    },
    
    async deleteDocument(id) {
      this.deletingId = id
      try {
        const response = await fetch(`/api/document/${id}`, {
          method: 'DELETE',
          headers: this.getHeaders()
        })
        const result = await response.json()
        if (result.success) {
          this.uploadMessage = result.data || '删除成功'
          this.uploadSuccess = true
          await this.getDocuments()
          setTimeout(() => {
            this.uploadMessage = ''
            this.uploadSuccess = false
          }, 3000)
        } else {
          this.uploadMessage = '删除失败：' + (result.errorMsg || '未知错误')
          this.uploadSuccess = false
          setTimeout(() => {
            this.uploadMessage = ''
            this.uploadSuccess = false
          }, 3000)
        }
      } catch (error) {
        console.error('网络错误:', error)
        this.uploadMessage = '删除失败：网络错误'
        this.uploadSuccess = false
        setTimeout(() => {
          this.uploadMessage = ''
          this.uploadSuccess = false
        }, 3000)
      } finally {
        this.deletingId = null
      }
    }
  },
  mounted() {
    this.getDocuments()
  }
}
</script>

<style scoped>
/* 全局样式重置与基础设置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
  color: #333;
}

/* 主容器 */
.upload-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 顶部导航栏 */
.upload-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(224, 224, 224, 0.5);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

.logo-icon {
  font-size: 32px;
}

.header-nav {
  display: flex;
  gap: 24px;
}

.nav-btn {
  padding: 10px 20px;
  border: 2px solid rgba(102, 126, 234, 0.3);
  border-radius: 25px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  color: #333;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  min-width: auto;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-left: 10px;
}

.nav-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
  background: rgba(102, 126, 234, 0.05);
}

.nav-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.nav-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

.nav-btn.active:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #5a6fd8, #6b4198);
}

.nav-btn.logout-btn {
    background: white;
    color: #333;
    border: 2px solid rgba(102, 126, 234, 0.3);
    border-radius: 25px;
    padding: 10px 20px;
    font-size: 0.9rem;
    font-weight: 600;
    transition: all 0.3s ease;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    margin-left: 10px;
}

.nav-btn.logout-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(102, 126, 234, 0.2);
    border-color: rgba(102, 126, 234, 0.5);
    background: rgba(102, 126, 234, 0.05);
}

.nav-btn.logout-btn:active {
    transform: translateY(0);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.btn-icon {
  font-size: 16px;
  line-height: 1;
}

/* 主要内容区 */
.main-content {
  flex: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 32px 24px;
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 32px;
  align-items: stretch;
}

/* 卡片基础样式 */
.upload-card,
.documents-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 24px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  padding: 32px;
  border: 1px solid rgba(224, 224, 224, 0.5);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.upload-card:hover,
.documents-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 50px rgba(0, 0, 0, 0.2);
}

/* 卡片头部 */
.card-header {
  margin-bottom: 32px;
  text-align: center;
}

.card-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.card-icon {
  font-size: 32px;
}

.card-subtitle {
  font-size: 16px;
  color: #666;
  font-weight: 500;
}

/* 上传区域 */
.upload-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.upload-area {
  width: 100%;
}

.file-input {
  display: none;
}

.upload-label {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  border: 2px dashed rgba(102, 126, 234, 0.3);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.4s ease;
  background: rgba(102, 126, 234, 0.05);
  position: relative;
  overflow: hidden;
  min-height: 240px;
}

.upload-label:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
  transform: translateY(-2px);
}

.upload-animation {
  position: relative;
  margin-bottom: 20px;
}

.upload-icon {
  font-size: 64px;
  color: #667eea;
  transition: all 0.3s ease;
  z-index: 1;
}

.upload-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 80px;
  height: 80px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.2), transparent);
  transform: translate(-50%, -50%);
  border-radius: 50%;
  animation: pulse 2s infinite;
  z-index: 0;
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.2); opacity: 0.2; }
}

.upload-label:hover .upload-icon {
  transform: scale(1.1) rotate(5deg);
}

.upload-text {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  z-index: 1;
}

/* 文件预览 */
.file-preview {
  display: flex;
  align-items: center;
  gap: 16px;
  background: white;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(224, 224, 224, 0.5);
  width: 100%;
  margin-top: 16px;
  z-index: 1;
}

.file-preview-icon {
  font-size: 32px;
  color: #667eea;
}

.file-preview-info {
  flex: 1;
  min-width: 0;
}

.file-preview .file-name {
  font-size: 16px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
  word-break: break-all;
}

.file-preview .file-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #666;
}

.remove-file-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 107, 107, 0.1);
  color: #ff6b6b;
  font-size: 18px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.remove-file-btn:hover {
  background: #ff6b6b;
  color: white;
  transform: scale(1.1);
}

/* 状态消息 */
.status-message {
  padding: 16px 24px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  text-align: center;
  border: 1px solid;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.status-message::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, currentColor, transparent);
}

.status-message.success {
  background: rgba(76, 205, 196, 0.1);
  color: #2e7d32;
  border-color: rgba(76, 205, 196, 0.3);
}

.status-message.error {
  background: rgba(255, 107, 107, 0.1);
  color: #c62828;
  border-color: rgba(255, 107, 107, 0.3);
}

/* 进度条 */
.progress-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin: 0 auto;
  width: 100%;
  max-width: 400px;
}

.progress-label {
  font-size: 14px;
  font-weight: 600;
  color: #666;
  text-align: center;
}

.progress-bar {
  width: 100%;
  height: 12px;
  background: rgba(224, 224, 224, 0.8);
  border-radius: 6px;
  overflow: hidden;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.1);
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 6px;
  transition: width 0.3s ease;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.5);
  position: relative;
}

.progress-fill::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  animation: progressShine 2s infinite;
}

@keyframes progressShine {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.progress-text {
  font-size: 16px;
  font-weight: 700;
  color: #667eea;
  text-align: center;
}

/* 按钮区域 */
.action-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
  margin-top: 8px;
}

/* 按钮基础样式 - 统一为TaskView样式 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  position: relative;
  overflow: hidden;
  min-width: auto;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.primary-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

.primary-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #5a6fd8, #6b4198);
}

.primary-btn:disabled {
  background: linear-gradient(135deg, #c8d0f8, #d3c6f6);
  cursor: not-allowed;
  transform: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  opacity: 0.7;
}

/* 次要按钮样式 */
.secondary-btn {
  background: white;
  color: #667eea;
  border: 2px solid rgba(102, 126, 234, 0.3);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.secondary-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
  background: rgba(102, 126, 234, 0.05);
}

.secondary-btn:disabled {
  background: #f8f8f8;
  color: #c8d0f8;
  border-color: rgba(102, 126, 234, 0.1);
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  opacity: 0.7;
}

/* 加载状态 */
.btn-loading {
  display: flex;
  align-items: center;
  gap: 12px;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: white;
  border-radius: 50%;
  animation: dots 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes dots {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 文档管理卡片 */
.documents-card {
  min-height: 400px;
}

.documents-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  text-align: left;
}

.doc-count {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.documents-section {
  max-height: 500px;
  overflow-y: auto;
  padding-right: 8px;
}

.documents-section::-webkit-scrollbar {
  width: 6px;
}

.documents-section::-webkit-scrollbar-track {
  background: rgba(240, 240, 240, 0.5);
  border-radius: 3px;
}

.documents-section::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.5);
  border-radius: 3px;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  gap: 16px;
}

.loading-animation {
  display: flex;
  gap: 8px;
}

.loading-animation span {
  width: 12px;
  height: 12px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-animation span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-animation span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.loading-text {
  font-size: 18px;
  color: #667eea;
  font-weight: 600;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
  background: rgba(102, 126, 234, 0.05);
  border: 2px dashed rgba(102, 126, 234, 0.2);
  border-radius: 20px;
  gap: 16px;
}

.empty-icon {
  font-size: 80px;
  color: rgba(102, 126, 234, 0.4);
}

.empty-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0;
}

.empty-hint {
  font-size: 16px;
  color: #666;
  margin: 0;
  max-width: 400px;
  line-height: 1.5;
}

.empty-cta {
  margin-top: 16px;
  padding: 16px 24px;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 12px;
  font-size: 14px;
  color: #667eea;
  font-weight: 600;
}

/* 文档网格 */
.documents-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 文档卡片 */
.document-card {
  background: white;
  border: 1px solid rgba(224, 224, 224, 0.5);
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.document-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #667eea, #764ba2);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.document-card:hover {
  transform: translateY(-2px);
  border-color: rgba(102, 126, 234, 0.5);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.document-card:hover::before {
  transform: scaleX(1);
}

.doc-card-header {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.doc-card-icon {
  font-size: 36px;
  color: #667eea;
  flex-shrink: 0;
  margin-top: 2px;
}

.doc-card-info {
  flex: 1;
  min-width: 0;
}

.doc-card-title {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 8px;
  word-break: break-all;
  line-height: 1.4;
}

.doc-card-meta {
  display: flex;
  gap: 16px;
  font-size: 14px;
  color: #666;
}

.doc-delete-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 107, 107, 0.1);
  color: #ff6b6b;
  font-size: 18px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.doc-delete-btn:hover:not(:disabled) {
  background: #ff6b6b;
  color: white;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
}

.doc-delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.doc-delete-btn.deleting {
  animation: pulseDelete 1s infinite;
}

@keyframes pulseDelete {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

.delete-loading {
  animation: rotate 1s infinite linear;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 页脚 */
.upload-footer {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(224, 224, 224, 0.5);
  padding: 24px;
  text-align: center;
  color: #666;
  font-size: 14px;
}

.footer-text {
  max-width: 1400px;
  margin: 0 auto;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
    gap: 24px;
    padding: 24px 16px;
  }
  
  .documents-section {
    max-height: 400px;
  }
  
  .logo-text {
    display: none;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 12px 16px;
  }
  
  .logo {
    font-size: 20px;
  }
  
  .header-nav {
    gap: 12px;
  }
  
  .nav-btn {
    padding: 8px 16px;
    font-size: 14px;
  }
  
  .upload-card,
  .documents-card {
    padding: 24px 16px;
  }
  
  .card-title {
    font-size: 24px;
  }
  
  .upload-label {
    padding: 32px 16px;
    min-height: 200px;
  }
  
  .upload-icon {
    font-size: 56px;
  }
  
  .upload-text {
    font-size: 18px;
  }
  
  .btn {
    padding: 12px 24px;
    min-width: 140px;
    font-size: 15px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .documents-card .card-header {
    flex-direction: column;
    gap: 12px;
    align-items: center;
    text-align: center;
  }
  
  .document-card {
    padding: 16px;
  }
  
  .doc-card-title {
    font-size: 16px;
  }
  
  .doc-card-meta {
    flex-direction: column;
    gap: 4px;
    font-size: 13px;
  }
}
</style>