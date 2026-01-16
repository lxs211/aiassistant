<template>
  <div class="login-container">
    <div class="login-card">
      <div class="card-header">
        <div class="logo">
          <div class="logo-icon">🤖</div>
          <div class="logo-text">智能助手</div>
        </div>
        <h2 class="card-title">欢迎回来</h2>
        <p class="card-subtitle">请登录您的账户</p>
      </div>
      
      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-field">
          <div class="input-wrapper">
            <span class="input-icon">👤</span>
            <input 
              type="text" 
              id="username" 
              v-model="form.username" 
              required
              placeholder="用户名"
              class="form-input"
            >
          </div>
        </div>
        
        <div class="form-field">
          <div class="input-wrapper">
            <span class="input-icon">🔒</span>
            <input 
              type="password" 
              id="password" 
              v-model="form.password" 
              required
              placeholder="密码"
              class="form-input"
            >
          </div>
        </div>
        
        <div class="form-actions">
          <button type="submit" :disabled="isLoading" class="login-btn">
            <span v-if="!isLoading">登录</span>
            <div v-else class="btn-loader"></div>
          </button>
        </div>
        
        <div class="form-footer">
          <p class="switch-text">
            还没有账号？
            <a href="/register" class="switch-link">立即注册</a>
          </p>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginView',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      isLoading: false
    }
  },
  methods: {
    async handleLogin() {
      this.isLoading = true
      try {
        // 发送登录请求
        const response = await fetch('/api/auth/login', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            username: this.form.username,
            password: this.form.password
          })
        })
        
        // 解析响应
        const result = await response.json()
        
        if (result.success) {
          // 保存令牌和用户名到本地存储
          localStorage.setItem('token', result.data.token)
          localStorage.setItem('username', this.form.username)
          
          // 登录成功，跳转到聊天页面
          this.$router.push('/chat')
        } else {
          // 登录失败，显示错误信息
          alert(result.errorMsg || '登录失败，请检查用户名和密码')
        }
      } catch (error) {
        console.error('登录失败:', error)
        alert('网络错误，请稍后再试')
      } finally {
        this.isLoading = false
      }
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

/* 登录容器 */
.login-container {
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
.login-container::before {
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

/* 登录卡片 */
.login-card {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(123, 67, 151, 0.15);
  padding: 3rem;
  width: 100%;
  max-width: 450px;
  position: relative;
  z-index: 1;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.login-card:hover {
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

/* 登录表单 */
.login-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* 表单字段 */
.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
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

/* 表单操作 */
.form-actions {
  margin-top: 1rem;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(139, 92, 246, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.login-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #7c3aed 0%, #6d28d9 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(139, 92, 246, 0.4);
}

.login-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 10px rgba(139, 92, 246, 0.5);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  background: linear-gradient(135deg, #d8b4fe 0%, #c084fc 100%);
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

/* 表单底部 */
.form-footer {
  text-align: center;
  margin-top: 1rem;
}

/* 切换文本 */
.switch-text {
  font-size: 0.9rem;
  color: #6b7280;
  font-weight: 400;
}

/* 切换链接 */
.switch-link {
  color: #8b5cf6;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s ease;
  position: relative;
}

.switch-link:hover {
  color: #7c3aed;
}

.switch-link::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  transition: width 0.3s ease;
}

.switch-link:hover::after {
  width: 100%;
}

/* 响应式设计 */
@media (max-width: 576px) {
  .login-card {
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
  
  .login-btn {
    padding: 0.875rem;
    font-size: 0.95rem;
  }
  
  .switch-text {
    font-size: 0.85rem;
  }
}
</style>