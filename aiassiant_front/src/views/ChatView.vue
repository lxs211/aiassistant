<template>
  <div class="chat-container">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <h3>对话记录</h3>
      </div>
      
      <div class="session-list">
        <button class="btn-new-session" @click="createNewSession">
          + 新建对话
        </button>
        
        <div 
          v-for="session in sessions" 
          :key="session.id"
          :class="['session-item', { 'active': session.id === currentSessionId }]"
          @click="switchSession(session.id)"
        >
          <div class="session-info">
            <div class="session-title">{{ session.title }}</div>
            <div class="session-time">{{ new Date(session.updateTime).toLocaleString() }}</div>
          </div>
          <button class="btn-delete-session" @click.stop="deleteSession(session.id)">
            🗑️
          </button>
        </div>
        
        <!-- 用户信息显示 -->
        <div class="sidebar-footer">
          <div class="user-info-badge" @click="goToProfile">
            <span class="user-avatar">👤</span>
            <span class="user-name">{{ getUsername() }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 右侧聊天区域 -->
    <div class="chat-main">
      <div class="chat-header">
        <div class="header-left">
          <div class="avatar">🤖</div>
          <div class="header-info">
            <h2 class="header-title">智能助手</h2>
            <p class="header-status">在线</p>
          </div>
        </div>
        <div class="header-right">
          <button class="btn new-session-btn" @click="createNewSession">
            <span class="btn-icon">✨</span>
            <span>新对话</span>
          </button>
          <button class="btn back-btn" @click="goBack">
            <span class="btn-icon">📁</span>
            <span>文档上传</span>
          </button>
          <button class="btn task-btn" @click="goToTasks">
            <span class="btn-icon">📝</span>
            <span>任务管理</span>
          </button>
          <button class="btn logout-btn" @click="handleLogout">
            <span class="btn-icon">🚪</span>
            <span>退出登录</span>
          </button>
        </div>
      </div>
      
      <div class="chat-messages" ref="messagesContainer">
        <div v-if="!currentSessionId" class="message-system">
          <span>请先创建或选择一个对话会话开始聊天</span>
        </div>
        <div v-else>
          <div class="message-system">
            <span>欢迎{{ getWelcomeText() }}！我已经准备好回答您的问题。</span>
          </div>
          
          <div 
          v-for="(message, index) in messages" 
          :key="index"
          :class="['message-item', message.sender]"
        >
          <div class="message-content">
            <div class="message-text" v-html="parseMarkdown(message.content)"></div>
            <div class="message-time">{{ message.createTime ? new Date(message.createTime).toLocaleTimeString() : message.time }}</div>
          </div>
        </div>
          
          <div v-if="isTyping" class="message-item bot">
            <div class="message-content">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="chat-input-area">
        <div class="input-container">
          <textarea 
            v-model="inputMessage"
            @keyup.enter.exact="sendMessage"
            @keyup.enter.shift.prevent
            placeholder="请输入您的问题...（按 Enter 发送，Shift + Enter 换行）"
            class="message-input"
            rows="1"
            ref="messageInput"
            :disabled="!currentSessionId"
          ></textarea>
          <button 
            class="btn send-btn" 
            @click="sendMessage"
            :disabled="!inputMessage.trim() || !currentSessionId"
          >
            发送
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ChatView',
  data() {
    return {
      messages: [],
      inputMessage: '',
      isTyping: false,
      sessions: [],
      currentSessionId: null
    }
  },
  methods: {
    goBack() {
      this.$router.push('/')
    },
    
    // 跳转到任务管理
    goToTasks() {
      this.$router.push('/tasks')
    },
    
    // 跳转到个人信息
    goToProfile() {
      this.$router.push('/profile')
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
    
    // API基础URL
    getApiUrl() {
      return '/api/chat'
    },
    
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
    
    // 加载会话列表
    async loadSessions() {
      try {
        const response = await fetch(`${this.getApiUrl()}/sessions`, {
          headers: this.getHeaders()
        })
        const result = await response.json()
        if (result.success) {
          this.sessions = result.data
          
          // 加载当前会话ID或选择第一个会话，但不自动创建新会话
          if (this.currentSessionId) {
            this.loadSessionMessages(this.currentSessionId)
          } else if (this.sessions.length > 0) {
            this.switchSession(this.sessions[0].id)
          }
        } else {
          console.error('获取会话列表失败:', result.errorMsg)
          this.sessions = []
        }
      } catch (error) {
        console.error('网络错误:', error)
        this.sessions = []
      }
    },
    
    // 创建新会话
    async createNewSession() {
      try {
        const response = await fetch(`${this.getApiUrl()}/sessions`, {
          method: 'POST',
          headers: this.getHeaders(),
          body: JSON.stringify({ title: '新会话' })
        })
        const result = await response.json()
        if (result.success) {
          const newSession = result.data
          this.sessions.unshift(newSession)
          this.currentSessionId = newSession.id
          this.messages = []
          this.scrollToBottom()
        } else {
          console.error('创建会话失败:', result.errorMsg)
        }
      } catch (error) {
        console.error('网络错误:', error)
      }
    },
    
    // 切换会话
    async switchSession(sessionId) {
      this.currentSessionId = sessionId
      await this.loadSessionMessages(sessionId)
    },
    
    // 删除会话
    async deleteSession(sessionId) {
      try {
        const response = await fetch(`${this.getApiUrl()}/sessions/${sessionId}`, {
          method: 'DELETE',
          headers: this.getHeaders()
        })
        const result = await response.json()
        if (result.success) {
          this.sessions = this.sessions.filter(session => session.id !== sessionId)
          // 如果删除的是当前会话，切换到第一个会话或清空当前会话ID
          if (this.currentSessionId === sessionId) {
            if (this.sessions.length > 0) {
              this.switchSession(this.sessions[0].id)
            } else {
              this.currentSessionId = null
              this.messages = []
            }
          }
        } else {
          console.error('删除会话失败:', result.errorMsg)
        }
      } catch (error) {
        console.error('网络错误:', error)
        // 网络错误时本地删除
        this.sessions = this.sessions.filter(session => session.id !== sessionId)
        if (this.currentSessionId === sessionId) {
          if (this.sessions.length > 0) {
            this.switchSession(this.sessions[0].id)
          } else {
            this.currentSessionId = null
            this.messages = []
          }
        }
      }
    },
    
    // 加载会话消息
    async loadSessionMessages(sessionId) {
      try {
        const response = await fetch(`${this.getApiUrl()}/sessions/${sessionId}/messages`, {
          headers: this.getHeaders()
        })
        const result = await response.json()
        if (result.success) {
          this.messages = result.data
        } else {
          console.error('获取会话消息失败:', result.errorMsg)
          this.messages = []
        }
      } catch (error) {
        console.error('网络错误:', error)
        this.messages = []
      } finally {
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }
    },
    
    // 发送消息 - 仅使用流式接口
    async sendMessage() {
      const message = this.inputMessage.trim()
      if (!message || !this.currentSessionId) {
        if (!this.currentSessionId) {
          console.warn('请先创建或选择一个对话会话')
        }
        return
      }
      
      // 检查是否是第一条消息，如果是则更新会话标题
      const isFirstMessage = this.messages.length === 0
      
      // 添加用户消息到本地
      const userMessage = {
        id: Date.now(),
        sender: 'user',
        content: message,
        time: this.getCurrentTime()
      }
      this.messages.push(userMessage)
      this.inputMessage = ''
      this.scrollToBottom()
      
      // 设置打字状态
      this.isTyping = true
      this.scrollToBottom()
      
      try {
        // 调用非流式接口
        const response = await fetch(`${this.getApiUrl()}/messages`, {
          method: 'POST',
          headers: this.getHeaders(),
          body: JSON.stringify({
            sessionId: this.currentSessionId,
            content: message
          })
        })
        
        if (!response.ok) {
          throw new Error('Network response was not ok')
        }
        
        // 处理完整的JSON响应
        const result = await response.json()
        this.isTyping = false
        
        if (result.success) {
          // 流式传输结束
          if (isFirstMessage) {
            // 更新会话标题
            const newTitle = message.length > 15 ? message.substring(0, 15) + '...' : message
            this.updateSessionTitle(this.currentSessionId, newTitle)
          }
          
          // 添加AI回复到消息列表
          const aiMessage = {
            id: Date.now() + 1,
            sender: 'bot',
            content: result.data,
            time: this.getCurrentTime()
          }
          this.messages.push(aiMessage)
          this.scrollToBottom()
        } else {
          console.error('发送消息失败:', result.errorMsg)
          // 添加错误提示消息
          const errorMessage = {
            id: Date.now() + 1,
            sender: 'bot',
            content: result.errorMsg || '抱歉，服务器暂时无法响应，请稍后再试',
            time: this.getCurrentTime()
          }
          this.messages.push(errorMessage)
          this.scrollToBottom()
        }
      } catch (error) {
        console.error('网络错误:', error)
        this.isTyping = false
        // 添加错误提示消息
        const errorMessage = {
          id: Date.now() + 1,
          sender: 'bot',
          content: '抱歉，服务器暂时无法响应，请稍后再试',
          time: this.getCurrentTime()
        }
        this.messages.push(errorMessage)
        this.scrollToBottom()
      }
    },
    
    // 更新会话标题
    async updateSessionTitle(sessionId, title) {
      try {
        const response = await fetch(`${this.getApiUrl()}/sessions/${sessionId}`, {
          method: 'PUT',
          headers: this.getHeaders(),
          body: JSON.stringify({ title })
        })
        const result = await response.json()
        if (result.success) {
          // 更新本地会话列表中的标题
          const sessionIndex = this.sessions.findIndex(session => session.id === sessionId)
          if (sessionIndex !== -1) {
            this.sessions[sessionIndex].title = title
          }
        } else {
          console.error('更新会话标题失败:', result.errorMsg)
        }
      } catch (error) {
        console.error('网络错误:', error)
      }
    },
    
    // 改进的Markdown解析方法
    parseMarkdown(text) {
      if (!text) return ''
      
      // 先处理粗体：**text** → <strong>text</strong>
      text = text.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
      
      // 处理斜体：*text* → <em>text</em>
      text = text.replace(/\*(.*?)\*/g, '<em>$1</em>')
      
      // 先处理换行，确保每行独立
      const lines = text.split('\n')
      let result = ''
      let inList = false
      let listType = '' // 'ul' 或 'ol'
      
      for (let line of lines) {
        line = line.trim()
        
        if (!line) {
          // 空行处理
          if (inList) {
            result += `</${listType}>`
            inList = false
            listType = ''
          }
          continue
        }
        
        // 处理标题
        if (line.startsWith('#')) {
          if (inList) {
            result += `</${listType}>`
            inList = false
            listType = ''
          }
          const level = Math.min(line.match(/^#+/)[0].length, 6)
          const titleContent = line.replace(/^#+\s*/, '')
          result += `<h${level} class="markdown-heading">${titleContent}</h${level}>`
          continue
        }
        
        // 处理有序列表项
        if (/^\d+\.\s/.test(line)) {
          if (inList && listType !== 'ol') {
            result += `</${listType}>`
            inList = false
            listType = ''
          }
          if (!inList) {
            result += '<ol class="markdown-list">'
            inList = true
            listType = 'ol'
          }
          // 提取列表内容，去掉开头的数字标记和空格
          const listContent = line.replace(/^\d+\.\s*/, '')
          result += `<li class="markdown-list-item">${listContent}</li>`
        }
        // 处理无序列表项
        else if (line.startsWith('- ') || line.startsWith('* ')) {
          if (inList && listType !== 'ul') {
            result += `</${listType}>`
            inList = false
            listType = ''
          }
          if (!inList) {
            result += '<ul class="markdown-list">'
            inList = true
            listType = 'ul'
          }
          // 提取列表内容，去掉开头的标记和空格
          const listContent = line.replace(/^[-*]\s*/, '')
          result += `<li class="markdown-list-item">${listContent}</li>`
        } else {
          // 非列表项
          if (inList) {
            result += `</${listType}>`
            inList = false
            listType = ''
          }
          
          // 处理段落
          result += `<p class="markdown-paragraph">${line}</p>`
        }
      }
      
      // 关闭未结束的列表
      if (inList) {
        result += `</${listType}>`
      }
      
      return result
    },
    
    // 添加错误提示消息
    addErrorMessage() {
      const errorMessage = {
        id: Date.now() + 1,
        sender: 'bot',
        content: '抱歉，服务器暂时无法响应，请稍后再试',
        time: this.getCurrentTime()
      }
      this.messages.push(errorMessage)
      this.scrollToBottom()
    },
    getCurrentTime() {
      const now = new Date()
      const hours = String(now.getHours()).padStart(2, '0')
      const minutes = String(now.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    },
    
    // 获取个性化欢迎文本
    getWelcomeText() {
      const username = localStorage.getItem('username')
      return username ? `，${username}` : ''
    },
    
    // 获取当前用户名
    getUsername() {
      return localStorage.getItem('username') || '未知用户'
    }
  },
  mounted() {
    // 加载会话列表和当前会话消息
    this.loadSessions()
  }
}
</script>

<style scoped>
/* 网页端布局：全屏设计，类似主流AI聊天界面 */
.chat-container {
  display: flex;
  height: 100vh;
  background: linear-gradient(135deg, #e0e6ff 0%, #f0e7ff 100%);
  width: 100%;
  margin: 0;
  overflow: hidden;
}

/* 左侧会话列表 - 固定宽度 */
.chat-sidebar {
  width: 280px;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-right: 1px solid rgba(224, 224, 224, 0.5);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 2px 0 20px rgba(0, 0, 0, 0.1);
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 20px;
  border-bottom: 1px solid rgba(224, 224, 224, 0.5);
  background-color: rgba(255, 255, 255, 0.98);
}

.sidebar-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #333333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.sidebar-header h3::before {
  content: "💬";
  font-size: 18px;
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
  display: flex;
  flex-direction: column;
}

/* 滚动条样式 */
.session-list::-webkit-scrollbar {
  width: 6px;
}

.session-list::-webkit-scrollbar-track {
  background: rgba(240, 240, 240, 0.5);
}

.session-list::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.5);
  border-radius: 3px;
}

/* 侧边栏底部用户信息 */
.sidebar-footer {
  margin-top: auto;
  padding: 12px 16px;
  border-top: 1px solid rgba(224, 224, 224, 0.5);
  background-color: rgba(255, 255, 255, 0.95);
}

.user-info-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: rgba(123, 145, 248, 0.1);
  border-radius: 16px;
  font-size: 14px;
  font-weight: 500;
  color: #667eea;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.user-info-badge:hover {
  background: linear-gradient(135deg, #7b91f8 0%, #9b7cf6 100%);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(123, 145, 248, 0.3);
  border-color: rgba(123, 145, 248, 0.5);
}

.user-avatar {
  font-size: 16px;
}

.user-name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 180px;
}

.btn-new-session {
  width: calc(100% - 16px);
  margin: 8px;
  padding: 14px 16px;
  background: linear-gradient(135deg, #7b91f8 0%, #9b7cf6 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: left;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(123, 145, 248, 0.3);
}

.btn-new-session:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(123, 145, 248, 0.4);
  background: linear-gradient(135deg, #6e85f1 0%, #8d6ce6 100%);
}

/* 会话项样式 */
.session-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 14px 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin: 0 8px 8px 8px;
  background-color: transparent;
  border: none;
  border-left: 3px solid transparent;
}

.session-item:hover {
  background-color: rgba(102, 126, 234, 0.08);
  transform: translateX(2px);
}

.session-item.active {
  background-color: rgba(102, 126, 234, 0.15);
  border-left-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
}

.session-info {
  flex: 1;
  min-width: 0;
  margin-right: 8px;
}

.session-title {
  font-size: 14px;
  font-weight: 600;
  color: #333333;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.session-time {
  font-size: 12px;
  color: #888888;
}

/* 删除按钮样式 */
.btn-delete-session {
  background: none;
  border: none;
  color: #cccccc;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s ease;
  font-size: 14px;
  opacity: 0;
}

.session-item:hover .btn-delete-session {
  opacity: 1;
}

.btn-delete-session:hover {
  color: #ff6b6b;
  background-color: rgba(255, 107, 107, 0.1);
}

/* 右侧聊天区域 - 占据剩余所有宽度 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  margin: 8px;
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 100%;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 40px;
  background-color: rgba(255, 255, 255, 0.98);
  border-bottom: 1px solid rgba(224, 224, 224, 0.5);
  border-radius: 20px 20px 0 0;
  z-index: 10;
}

.header-right {
  display: flex;
  gap: 24px;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar {
  font-size: 36px;
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #7b91f8 0%, #9b7cf6 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(123, 145, 248, 0.4);
  border: 3px solid white;
}

.header-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.header-title {
  font-size: 20px;
  font-weight: 700;
  color: #333333;
  margin: 0;
}

.header-status {
  font-size: 14px;
  color: #4ecdc4;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
}

.header-status::before {
  content: "";
  width: 8px;
  height: 8px;
  background-color: #4ecdc4;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

/* 用户信息样式 */
.user-info {
  display: flex;
  align-items: center;
  margin-right: 20px;
  padding: 8px 16px;
  background: rgba(123, 145, 248, 0.1);
  border-radius: 16px;
  border: 1px solid rgba(123, 145, 248, 0.2);
  box-shadow: 0 2px 8px rgba(123, 145, 248, 0.1);
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #7b91f8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 150px;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.1); }
}

/* 聊天消息区域 - 宽屏设计 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 30px 40px;
  background-color: rgba(255, 255, 255, 0.95);
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
  box-sizing: border-box;
}

/* 消息区域滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 8px;
}

.chat-messages::-webkit-scrollbar-track {
  background: rgba(240, 240, 240, 0.5);
  border-radius: 4px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.6);
  border-radius: 4px;
}

/* 消息项样式 */
.message-item {
  display: flex;
  width: 100%;
  margin-bottom: 8px;
  animation: messageSlide 0.3s ease-out;
  max-width: 100%;
}

@keyframes messageSlide {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message-item.user {
  justify-content: flex-end;
  width: 100%;
  padding-right: 40px;
}

.message-item.bot {
  justify-content: flex-start;
  align-items: flex-start;
  width: 100%;
  padding-left: 40px;
}

.message-content {
  max-width: 60%;
  padding: 18px 24px;
  border-radius: 20px;
  position: relative;
  word-wrap: break-word;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  font-size: 15px;
  line-height: 1.6;
}

.message-item.user .message-content {
  background: linear-gradient(135deg, #7b91f8 0%, #9b7cf6 100%);
  color: white;
  border-bottom-right-radius: 8px;
  max-width: 60%;
}

.message-item.bot .message-content {
  background: white;
  color: #333333;
  border-bottom-left-radius: 8px;
  border: 1px solid rgba(224, 224, 224, 0.5);
  max-width: 60%;
}

/* 时间戳样式 */
.message-time {
  font-size: 12px;
  opacity: 0.7;
  margin-top: 8px;
  text-align: right;
  font-weight: 500;
}

.message-item.bot .message-time {
  text-align: left;
  color: #888888;
}

/* Markdown标题样式 */
.markdown-heading {
  margin: 16px 0 8px 0;
  font-weight: 700;
  line-height: 1.4;
  color: inherit;
}

.markdown-heading:nth-child(1) { margin-top: 0; }

.markdown-heading:nth-child(2) { margin-top: 0; }

.markdown-heading:nth-child(3) { margin-top: 0; }

.markdown-heading:nth-child(4) { margin-top: 0; }

.markdown-heading:nth-child(5) { margin-top: 0; }

.markdown-heading:nth-child(6) { margin-top: 0; }

/* 标题级别样式 */
.markdown-heading:nth-child(1) {
  font-size: 1.8em;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  padding-bottom: 8px;
}

.markdown-heading:nth-child(2) {
  font-size: 1.5em;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  padding-bottom: 6px;
}

.markdown-heading:nth-child(3) {
  font-size: 1.3em;
}

.markdown-heading:nth-child(4) {
  font-size: 1.1em;
}

.markdown-heading:nth-child(5) {
  font-size: 1em;
}

.markdown-heading:nth-child(6) {
  font-size: 0.9em;
  color: #666;
}

/* Markdown段落样式 */
.markdown-paragraph {
  margin: 10px 0;
  line-height: 1.6;
}

/* Markdown列表样式 */
.markdown-list {
  margin: 10px 0;
  padding-left: 24px;
}

.markdown-list-item {
  margin: 6px 0;
  line-height: 1.6;
}

/* 粗体样式 */
.message-text strong {
  font-weight: 700;
  color: inherit;
}

/* 斜体样式 */
.message-text em {
  font-style: italic;
  color: inherit;
}

/* 输入区域 - 宽屏设计 */
.chat-input-area {
  padding: 24px 40px;
  background-color: rgba(255, 255, 255, 0.98);
  border-top: 1px solid rgba(224, 224, 224, 0.5);
  border-radius: 0 0 20px 20px;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.05);
}

.input-container {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  margin: 0 auto;
  background: white;
  padding: 8px;
  border-radius: 30px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: 2px solid rgba(102, 126, 234, 0.1);
  transition: all 0.3s ease;
  width: 100%;
  max-width: 100%;
}

.input-container:focus-within {
  border-color: rgba(102, 126, 234, 0.3);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.15);
}

.message-input {
  flex: 1;
  padding: 16px 20px;
  border: none;
  border-radius: 24px;
  font-size: 15px;
  resize: none;
  outline: none;
  transition: all 0.2s ease;
  min-height: 56px;
  max-height: 180px;
  overflow-y: auto;
  font-family: inherit;
  background-color: transparent;
  color: #333333;
  line-height: 1.5;
}

.message-input::placeholder {
  color: #b0b0b0;
  font-style: italic;
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  margin-left: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
}

.btn-secondary {
  background: white;
  color: #666;
  border: 1px solid #ddd;
}

.btn-secondary:hover {
  background: #f8f9fa;
  border-color: #667eea;
  color: #667eea;
}

.send-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  align-self: flex-end;
  padding: 10px 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 25px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  min-width: 100px;
  margin: 0;
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
}

.send-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  background: linear-gradient(135deg, #d8b4fe 0%, #c084fc 100%);
}

.btn-new-session {
  width: calc(100% - 16px);
  margin: 8px;
  padding: 14px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: left;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-new-session:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
  background: linear-gradient(135deg, #5a6fd8 0%, #6b4198 100%);
}

.new-session-btn, .back-btn, .task-btn, .logout-btn {
  background: white;
  color: #666;
  border: 1px solid #ddd;
  margin-left: 10px;
  padding: 10px 20px;
  border-radius: 25px;
}

.new-session-btn:hover, .back-btn:hover, .task-btn:hover, .logout-btn:hover {
  background: #f8f9fa;
  border-color: #667eea;
  color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.new-session-btn:active, .back-btn:active, .task-btn:active, .logout-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

  .btn-icon {
    font-size: 16px;
    line-height: 1;
  }

/* 系统消息样式 */
.message-system {
  width: 100%;
  text-align: center;
  padding: 12px 20px;
  margin: 0 auto 20px auto;
  background-color: rgba(123, 145, 248, 0.1);
  color: #7b91f8;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  max-width: 600px;
  box-shadow: 0 2px 8px rgba(123, 145, 248, 0.1);
}

/* 打字指示器样式 */
.typing-indicator {
  display: flex;
  gap: 6px;
  padding: 12px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background-color: #667eea;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 响应式调整 - 保持宽屏体验 */
@media (max-width: 1200px) {
  .chat-messages {
    padding: 24px 30px;
  }
  
  .chat-header, .chat-input-area {
    padding: 20px 30px;
  }
  
  .message-content {
    max-width: 80%;
  }
}

@media (max-width: 768px) {
  /* 移动端保持原有功能，但调整为全屏 */
  .chat-container {
    width: 100%;
  }
  
  .chat-main {
    margin: 0;
    border-radius: 0;
  }
  
  .chat-header {
    border-radius: 0;
  }
  
  .chat-sidebar {
    width: 260px;
    position: fixed;
    left: 0;
    top: 0;
    height: 100vh;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
    z-index: 100;
    box-shadow: 4px 0 20px rgba(0, 0, 0, 0.15);
  }
  
  .chat-sidebar.open {
    transform: translateX(0);
  }
  
  .message-content {
    max-width: 85%;
  }
}
</style>
