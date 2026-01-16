<template>
  <div class="profile-container">
    <div class="profile-card">
      <div class="card-header">
        <div class="logo">
          <div class="logo-icon">🤖</div>
          <div class="logo-text">智能助手</div>
        </div>
        <h2 class="card-title">个人信息</h2>
        <p class="card-subtitle">查看和修改您的个人信息</p>
      </div>
      
      <form @submit.prevent="handleSubmit" class="profile-form">
        <!-- 两列布局容器 -->
        <div class="form-sections-container">
          <!-- 个人基本信息 -->
          <div class="form-section">
            <h3 class="section-title">基本信息</h3>
            
            <div class="form-field">
              <div class="input-wrapper">
                <span class="input-icon">👤</span>
                <input 
                  type="text" 
                  id="username" 
                  v-model="form.username" 
                  disabled
                  class="form-input" 
                  placeholder="用户名"
                >
              </div>
            </div>
            
            <div class="form-field">
              <div class="input-wrapper">
                <span class="input-icon">📛</span>
                <input 
                  type="text" 
                  id="nickname" 
                  v-model="form.nickname"
                  class="form-input"
                  placeholder="昵称"
                >
              </div>
            </div>
            
            <div class="form-field">
              <div class="input-wrapper">
                <span class="input-icon">📧</span>
                <input 
                  type="email" 
                  id="email" 
                  v-model="form.email"
                  class="form-input"
                  placeholder="邮箱"
                >
              </div>
              <div v-if="emailError" class="error-message">
                <span class="error-icon">⚠️</span>
                {{ emailError }}
              </div>
            </div>
          </div>
          
          <!-- 修改密码 -->
          <div class="form-section">
            <h3 class="section-title">修改密码</h3>
            <p class="section-hint">留空表示不修改密码</p>
            
            <div class="form-field">
              <div class="input-wrapper">
                <span class="input-icon">🔒</span>
                <input 
                  type="password" 
                  id="currentPassword" 
                  v-model="form.currentPassword"
                  class="form-input"
                  placeholder="当前密码"
                >
              </div>
            </div>
            
            <div class="form-field">
              <div class="input-wrapper">
                <span class="input-icon">🔒</span>
                <input 
                  type="password" 
                  id="newPassword" 
                  v-model="form.newPassword"
                  class="form-input"
                  placeholder="新密码（至少6位）"
                >
              </div>
            </div>
            
            <div class="form-field">
              <div class="input-wrapper">
                <span class="input-icon">🔒</span>
                <input 
                  type="password" 
                  id="confirmPassword" 
                  v-model="form.confirmPassword"
                  class="form-input"
                  placeholder="确认新密码"
                >
              </div>
              <div v-if="passwordError" class="error-message">
                <span class="error-icon">⚠️</span>
                {{ passwordError }}
              </div>
            </div>
          </div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="btn-secondary" @click="handleCancel">
            取消
          </button>
          <button type="submit" :disabled="isLoading" class="btn-primary">
            <span v-if="!isLoading">保存修改</span>
            <div v-else class="btn-loader"></div>
          </button>
        </div>
      </form>
      
      <!-- 导航链接 -->
      <div class="form-footer">
        <div class="nav-links">
          <button class="nav-link-btn" @click="goToChat">
            <span class="link-icon">💬</span>
            <span>智能对话</span>
          </button>
          <button class="nav-link-btn" @click="goToTasks">
            <span class="link-icon">📅</span>
            <span>任务管理</span>
          </button>
          <button class="nav-link-btn" @click="goToUpload">
            <span class="link-icon">📁</span>
            <span>文档上传</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProfileView',
  data() {
    return {
      isLoading: false,
      // 初始表单数据，用于取消操作时恢复
      initialForm: {
        username: 'test_user', // 实际应从后端获取
        nickname: '测试用户',
        email: 'test@example.com'
      },
      form: {
        username: 'test_user', // 实际应从后端获取
        nickname: '测试用户',
        email: 'test@example.com',
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      emailError: '',
      passwordError: ''
    }
  },
  mounted() {
    // 实际应从后端获取用户信息
    this.fetchUserProfile();
  },
  methods: {
    // 获取用户信息
    async fetchUserProfile() {
      this.isLoading = true;
      try {
        // 调用后端API获取用户信息
        const response = await fetch('/api/auth/profile', {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          }
        });
        const result = await response.json();
        if (result.success) {
          const userData = result.data;
          this.initialForm = { ...userData };
          this.form = { ...userData, currentPassword: '', newPassword: '', confirmPassword: '' };
        } else {
          throw new Error(result.errorMsg || '获取用户信息失败');
        }
      } catch (error) {
        console.error('获取用户信息失败:', error);
        alert('获取用户信息失败，请稍后再试');
      } finally {
        this.isLoading = false;
      }
    },
    
    // 表单验证
    validateForm() {
      let isValid = true;
      
      // 重置错误信息
      this.emailError = '';
      this.passwordError = '';
      
      // 邮箱验证
      if (this.form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.form.email)) {
        this.emailError = '请输入有效的邮箱地址';
        isValid = false;
      }
      
      // 密码验证（如果填写了新密码）
      if (this.form.newPassword) {
        if (!this.form.currentPassword) {
          this.passwordError = '请输入当前密码';
          isValid = false;
        } else if (this.form.newPassword.length < 6) {
          this.passwordError = '新密码至少需要6位';
          isValid = false;
        } else if (this.form.newPassword !== this.form.confirmPassword) {
          this.passwordError = '两次输入的新密码不一致';
          isValid = false;
        }
      } else if (this.form.confirmPassword) {
        this.passwordError = '请输入新密码';
        isValid = false;
      }
      
      return isValid;
    },
    
    // 提交表单
    async handleSubmit() {
      if (!this.validateForm()) {
        return;
      }
      
      this.isLoading = true;
      try {
        // 调用后端API更新用户信息
        const response = await fetch('/api/auth/profile', {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          },
          body: JSON.stringify(this.form)
        });
        const result = await response.json();
        if (result.success) {
          alert('修改成功');
          
          // 更新初始数据，保存最新的用户信息
          this.initialForm = {
            username: this.form.username,
            nickname: this.form.nickname,
            email: this.form.email
          };
        } else {
          alert(result.errorMsg || '修改失败，请稍后再试');
        }
      } catch (error) {
        console.error('修改失败:', error);
        alert('网络错误，请稍后再试');
      } finally {
        this.isLoading = false;
        // 清空密码字段
        this.form.currentPassword = '';
        this.form.newPassword = '';
        this.form.confirmPassword = '';
      }
    },
    
    // 取消修改
    handleCancel() {
      // 恢复初始数据，不调用API
      this.form = {
        ...this.initialForm,
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      // 清空错误信息
      this.emailError = '';
      this.passwordError = '';
    },
    
    // 跳转到聊天页面
    goToChat() {
      this.$router.push('/chat');
    },
    
    // 跳转到任务管理页面
    goToTasks() {
      this.$router.push('/tasks');
    },
    
    // 跳转到文档上传页面
    goToUpload() {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 个人信息容器 */
.profile-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f7f3ff 0%, #f0e9ff 100%);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.profile-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(186, 133, 255, 0.1) 0%, transparent 70%);
  animation: backgroundFloat 20s ease infinite;
}

@keyframes backgroundFloat {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(10%, 10%) rotate(90deg); }
  50% { transform: translate(0, 20%) rotate(180deg); }
  75% { transform: translate(-10%, 10%) rotate(270deg); }
}

/* 个人信息卡片 */
.profile-card {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(123, 67, 151, 0.15);
  padding: 3rem;
  width: 100%;
  max-width: 800px;
  position: relative;
  z-index: 1;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.profile-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 25px 70px rgba(123, 67, 151, 0.2);
}

/* 卡片头部 */
.card-header {
  text-align: center;
  margin-bottom: 2.5rem;
}

/* Logo样式 */
.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.logo-icon {
  font-size: 2.5rem;
  animation: logoBounce 2s ease-in-out infinite;
}

@keyframes logoBounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.logo-text {
  font-size: 1.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #8b5cf6 0%, #ec4899 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 卡片标题 */
.card-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 0.5rem;
  letter-spacing: -0.5px;
}

.card-subtitle {
  font-size: 0.95rem;
  color: #6b7280;
  font-weight: 400;
}

/* 表单区域容器 - 两列布局 */
.form-sections-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
  margin-bottom: 1.5rem;
}

/* 表单区域 */
.form-section {
  background: rgba(139, 92, 246, 0.03);
  padding: 1.5rem;
  border-radius: 16px;
  border: 1px solid rgba(139, 92, 246, 0.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #374151;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.section-hint {
  font-size: 0.85rem;
  color: #6b7280;
  margin-bottom: 1.5rem;
}

/* 个人信息表单 */
.profile-form {
  display: flex;
  flex-direction: column;
  gap: 0;
}

/* 表单字段 */
.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

/* 输入包装 */
.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

/* 输入图标 */
.input-icon {
  position: absolute;
  left: 1rem;
  font-size: 1.1rem;
  color: #9ca3af;
  transition: all 0.3s ease;
}

/* 表单输入 */
.form-input {
  width: 100%;
  padding: 1rem 1rem 1rem 3.25rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 400;
  color: #1f2937;
  background: rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
  outline: none;
}

.form-input:focus {
  border-color: #8b5cf6;
  box-shadow: 0 0 0 3px rgba(139, 92, 246, 0.1);
  background: white;
  transform: translateY(-1px);
}

.form-input:focus + .input-icon {
  color: #8b5cf6;
  transform: scale(1.1);
}

.form-input::placeholder {
  color: #9ca3af;
  font-weight: 300;
}

.form-input:disabled {
  background: #f3f4f6;
  color: #6b7280;
  cursor: not-allowed;
}

/* 错误消息 */
.error-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #ef4444;
  font-size: 0.875rem;
  font-weight: 500;
  margin-top: 0.5rem;
  padding: 0.5rem 0.75rem;
  background: rgba(239, 68, 68, 0.05);
  border-radius: 8px;
  border-left: 3px solid #ef4444;
  animation: errorShake 0.3s ease;
}

@keyframes errorShake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

.error-icon {
  font-size: 1rem;
}

/* 表单操作 */
.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
}

/* 按钮样式 */
.btn-primary, .btn-secondary {
  flex: 1;
  padding: 1rem;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.btn-primary {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 15px rgba(139, 92, 246, 0.3);
}

.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #7c3aed 0%, #6d28d9 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(139, 92, 246, 0.4);
}

.btn-secondary {
  background: white;
  color: #6b7280;
  border: 2px solid #e5e7eb;
}

.btn-secondary:hover {
  border-color: #8b5cf6;
  color: #8b5cf6;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.2);
}

.btn-primary:disabled, .btn-secondary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 按钮加载器 */
.btn-loader {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top: 2px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 表单底部导航 */
.form-footer {
  margin-top: 2rem;
  padding-top: 1.5rem;
  border-top: 1px solid #e5e7eb;
}

.nav-links {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.nav-link-btn {
  background: transparent;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #6b7280;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.nav-link-btn:hover {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
  transform: translateY(-1px);
}

.link-icon {
  font-size: 1.1rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  /* 小屏幕下切换为单列布局 */
  .form-sections-container {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
}

@media (max-width: 576px) {
  .profile-card {
    padding: 2rem 1.5rem;
    margin: 1rem;
  }
  
  .logo-text {
    font-size: 1.3rem;
  }
  
  .card-title {
    font-size: 1.5rem;
  }
  
  .form-input {
    padding: 0.875rem 0.875rem 0.875rem 2.75rem;
    font-size: 0.95rem;
  }
  
  .btn-primary, .btn-secondary {
    padding: 0.875rem;
    font-size: 0.95rem;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .nav-link-btn {
    padding: 0.5rem 1rem;
    font-size: 0.85rem;
  }
}
</style>