<template>
  <div class="register-container">
    <div class="register-card">
      <div class="card-header">
        <div class="logo">
          <div class="logo-icon">🤖</div>
          <div class="logo-text">智能助手</div>
        </div>
        <h2 class="card-title">创建新账户</h2>
        <p class="card-subtitle">填写以下信息注册您的账户</p>
      </div>
      
      <form @submit.prevent="handleRegister" class="register-form">
        <div class="form-field">
          <div class="input-wrapper">
            <span class="input-icon">👤</span>
            <input 
              type="text" 
              id="username" 
              v-model="form.username" 
              required
              minlength="3"
              maxlength="20"
              placeholder="用户名"
              class="form-input"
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
              placeholder="昵称（可选）"
              class="form-input"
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
              placeholder="邮箱（可选）"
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
              minlength="6"
              placeholder="密码（至少6位）"
              class="form-input"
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
              required
              placeholder="确认密码"
              class="form-input"
            >
          </div>
          <div v-if="form.confirmPassword && form.confirmPassword !== form.password" class="error-message">
            <span class="error-icon">⚠️</span>
            两次输入的密码不一致
          </div>
        </div>
        
        <div class="form-field agreement-field">
          <label class="agreement-label">
            <input 
              type="checkbox" 
              id="agreement" 
              v-model="form.agreement" 
              required
              class="agreement-checkbox"
            >
            <span class="agreement-text">
              我同意<a href="#" class="agreement-link">用户协议</a>和<a href="#" class="agreement-link">隐私政策</a>
            </span>
          </label>
        </div>
        
        <div class="form-actions">
          <button type="submit" :disabled="isLoading || (form.confirmPassword && form.confirmPassword !== form.password)" class="register-btn">
            <span v-if="!isLoading">注册</span>
            <div v-else class="btn-loader"></div>
          </button>
        </div>
        
        <div class="form-footer">
          <p class="switch-text">
            已有账号？
            <a href="/login" class="switch-link">立即登录</a>
          </p>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RegisterView',
  data() {
    return {
      form: {
        username: '',
        nickname: '',
        email: '',
        password: '',
        confirmPassword: '',
        agreement: false
      },
      isLoading: false
    }
  },
  methods: {
    async handleRegister() {
      // 验证密码一致性
      if (this.form.password !== this.form.confirmPassword) {
        alert('两次输入的密码不一致')
        return
      }
      
      this.isLoading = true
      try {
        // 发送注册请求
        const response = await fetch('/api/auth/register', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            username: this.form.username,
            nickname: this.form.nickname,
            email: this.form.email,
            password: this.form.password
          })
        })
        
        // 解析响应
        const result = await response.json()
        
        if (result.success) {
          // 注册成功，跳转到登录页面
          alert('注册成功，请登录')
          this.$router.push('/login')
        } else {
          // 注册失败，显示错误信息
          alert(result.errorMsg || '注册失败，请稍后再试')
        }
      } catch (error) {
        console.error('注册失败:', error)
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

/* 注册容器 */
.register-container {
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
.register-container::before {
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

/* 注册卡片 */
.register-card {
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

.register-card:hover {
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

/* 注册表单 */
.register-form {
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

/* 协议字段 */
.agreement-field {
  margin-top: 0.5rem;
}

.agreement-label {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  cursor: pointer;
  font-size: 0.875rem;
  color: #6b7280;
  font-weight: 400;
  transition: all 0.3s ease;
  user-select: none;
}

.agreement-label:hover {
  color: #4b5563;
}

.agreement-checkbox {
  margin-top: 0.25rem;
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #8b5cf6;
  transition: all 0.3s ease;
}

.agreement-checkbox:checked {
  transform: scale(1.1);
}

.agreement-text {
  line-height: 1.5;
}

.agreement-link {
  color: #8b5cf6;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s ease;
  position: relative;
}

.agreement-link:hover {
  color: #7c3aed;
}

.agreement-link::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  transition: width 0.3s ease;
}

.agreement-link:hover::after {
  width: 100%;
}

/* 表单操作 */
.form-actions {
  margin-top: 1rem;
}

/* 注册按钮 */
.register-btn {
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

.register-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #7c3aed 0%, #6d28d9 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(139, 92, 246, 0.4);
}

.register-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 10px rgba(139, 92, 246, 0.5);
}

.register-btn:disabled {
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
  .register-card {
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
  
  .register-btn {
    padding: 0.875rem;
    font-size: 0.95rem;
  }
  
  .switch-text {
    font-size: 0.85rem;
  }
  
  .agreement-label {
    font-size: 0.8rem;
  }
  
  .error-message {
    font-size: 0.8rem;
    padding: 0.4rem 0.6rem;
  }
}
</style>