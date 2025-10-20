<template>
  <div class="body-login" :class="{ 'register-mode': !isLogin }">
    <div class="auth-card">
      <div class="form-section">
        <!-- 登录表单 -->
        <el-form
          v-if="isLogin"
          ref="loginRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-container"
          label-width="60px"
        >
          <h1>欢迎登录</h1>
          
          <el-form-item label="账号" prop="username">
            <el-input
              v-model.trim="loginForm.username"
              placeholder="请输入账号"
              clearable
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model.trim="loginForm.password"
              type="password"
              show-password
              placeholder="请输入密码"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <div class="flex-row">
            <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
            <el-link type="primary" :underline="false" class="link" @click="onForgot">
              忘记密码？
            </el-link>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              class="w-full"
              :loading="submitting"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>

          <div class="switch-tip">
            还没有账号？
            <el-link type="primary" :underline="false" @click="toggleMode">
              去注册
            </el-link>
          </div>
        </el-form>

        <!-- 注册表单 -->
        <el-form
          v-else
          ref="registerRef"
          :model="registerForm"
          :rules="registerRules"
          class="login-container"
          label-width="80px"
        >
          <h1>注册账号</h1>

          <el-form-item label="账号" prop="username">
            <el-input
              v-model.trim="registerForm.username"
              placeholder="请输入账号（3-20位，字母数字下划线）"
              clearable
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model.trim="registerForm.email"
              type="email"
              clearable
              placeholder="选填：用于找回密码"
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model.trim="registerForm.password"
              type="password"
              show-password
              placeholder="至少 6 位，需包含字母和数字"
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model.trim="registerForm.confirmPassword"
              type="password"
              show-password
              placeholder="请再次输入密码"
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <div class="flex-row">
            <el-checkbox v-model="registerForm.agree">我已阅读并同意</el-checkbox>
            <el-link type="primary" :underline="false" class="link" @click="onViewAgreement">
              用户协议与隐私政策
            </el-link>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              class="w-full"
              :loading="submitting"
              @click="handleRegister"
            >
              注册
            </el-button>
          </el-form-item>

          <div class="switch-tip">
            已有账号？
            <el-link type="primary" :underline="false" @click="toggleMode">
              去登录
            </el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import api from '@/api/api.js'

const router = useRouter()
const isLogin = ref(true)
const submitting = ref(false)

const loginRef = ref()
const registerRef = ref()

// 登录表单
const loginForm = reactive({
  username: '',
  password: '',
  remember: true,
})

// 注册表单
const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  agree: false,
})

// 表单校验规则
const loginRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度 3-20 位', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' },
  ],
}

const registerRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^\w{3,20}$/, message: '3-20 位字母/数字/下划线', trigger: 'blur' },
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (!/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/.test(value || '')) {
          callback(new Error('至少 6 位，含字母和数字'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== registerForm.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: ['blur', 'change'],
    },
  ],
  agree: [
    {
      validator: (_rule, value, callback) => {
        if (!value) callback(new Error('请勾选同意协议'))
        else callback()
      },
      trigger: 'change',
    },
  ],
}

// 记住账号（可选）
const remembered = localStorage.getItem('remembered_username')
if (remembered) loginForm.username = remembered

onMounted(() => {
  // Hook call moved to top level
})

function toggleMode() {
  isLogin.value = !isLogin.value
}

function onForgot() {
  ElMessage.info('请联系管理员或使用找回密码功能（示例占位）')
}

function onViewAgreement() {
  ElMessage.info('这里可以跳转到「用户协议与隐私政策」页面（示例占位）')
}
async function handleLogin() {
  if (!loginRef.value) {
    console.error('登录表单引用无效');
    return;
  }

  let response = null; 

  try {
    console.log('开始表单验证...');
    await loginRef.value.validate();
    submitting.value = true;

    console.log('开始登录请求...');
    const user = {
      username: loginForm.username,
      password: loginForm.password,
    };
    // 调用 API，拦截器已确保返回“业务成功的数据”
    response = await api.login(user); 

    // 此时 response 就是“用户数据 + token”（无需再通过 response.data 读取）
    const userData = response; 

    // 检查用户信息和 token 是否有效
    if (!userData || !userData.token) {
      throw new Error('登录失败：服务器未返回有效的用户信息');
    }

    // 存储 token 和用户信息
    const userInfo = {
      id: userData.id || '',
      username: userData.username || '',
      name: userData.name || '',
      avatar: userData.avatar || ''
    };
    if (loginForm.remember) {
      localStorage.setItem('token', userData.token);
      localStorage.setItem('remembered_username', loginForm.username);
    } else {
      sessionStorage.setItem('token', userData.token);
      localStorage.removeItem('remembered_username');
    }
    localStorage.setItem('userInfo', JSON.stringify(userInfo));

    // 登录成功，跳转首页
    console.log('登录成功，准备跳转...');
    ElMessage.success('登录成功');
    router.push('/home');
  } catch (err) {
    console.error('登录错误（原因）:', err);
    console.error('完整的响应对象（若存在）:', response);
    ElMessage.error(err?.message || '登录失败，请稍后重试');
  } finally {
    submitting.value = false;
  }
}

async function handleRegister() {
  if (!registerRef.value) return
  
  try {
    await registerRef.value.validate()
    submitting.value = true

    // 调用注册API
    const response = await api.register({
      username: registerForm.username,
      email: registerForm.email || undefined,
      password: registerForm.password,
    })
    
    if (response.code !== '200') {
      throw new Error(response.msg || '注册失败')
    }

    ElMessage.success('注册成功，请登录')
    // 切回登录，顺便把用户名带过去
    loginForm.username = registerForm.username
    isLogin.value = true
  } catch (err) {
    console.log('注册错误:', err)
    ElMessage.error(err?.message || '注册失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.body-login {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.3s ease;
  padding: 20px;
  /* 登录页面绿色背景 */
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
}

/* 注册页面深蓝色背景 */
.body-login.register-mode {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
}

/* 统一的白色卡片容器 */
.auth-card {
  display: flex;
  align-items: center;
  background-color: #f8f9ff;
  border-radius: 20px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  max-width: 700px;
  width: 100%;
  max-height: 480px;
  min-height: 360px;
}


.form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px;
  background-color: #ffffff;
  border-radius: 0 20px 20px 0;
}

.login-container {
  width: 100%;
  max-width: 350px;
  
  h1 {
    text-align: center;
    margin-bottom: 15px;
    color: #333;
    font-size: 28px;
    font-weight: 600;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }
  
  :deep(.el-form-item__label) {
    color: #666;
    font-weight: 500;
  }
  
  :deep(.el-input) {
  .el-input__wrapper {
    background-color: #f5f7ff;
    border: 1px solid #e8eaff;
    border-radius: 8px;
    height: 45px;
    transition: all 0.3s ease;
  }
  
  .el-input__wrapper:hover {
    border-color: #c0c4cc;
  }
  
  .el-input__wrapper.is-focus {
    border-color: #409eff;
    background-color: #ffffff;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
  }
  
  .el-input__inner {
    height: 43px;
    line-height: 43px;
    background-color: transparent;
    border: none;
    color: #333;
  }
  
  .el-input__inner::placeholder {
    color: #a8abb2;
  }
}
  
  :deep(.el-button) {
    height: 45px;
    border-radius: 8px;
    font-size: 16px;
    font-weight: 500;
    transition: all 0.3s ease;
  }
  
  :deep(.el-button--primary) {
    background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
    border: none;
  }
  
  :deep(.el-button--primary:hover) {
    background: linear-gradient(135deg, #66b1ff 0%, #409eff 100%);
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  }
}

.flex-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 10px 0 0 0;
}

.switch-tip {
  text-align: center;
  margin-top: 20px;
  color: #666;
  font-size: 14px;
}

.w-full {
  width: 100%;
}

.link {
  font-size: 13px;
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .auth-card {
    flex-direction: column;
    margin: 10px;
    min-height: auto;
  }
  
  .image-section {
    padding: 30px 20px 20px 20px;
  }
  
  .auth-image {
    max-width: 250px;
  }
  
  .form-section {
    padding: 20px 30px 40px 30px;
  }
  
  .login-container {
    max-width: 100%;
    
    h1 {
      font-size: 24px;
      margin-bottom: 25px;
    }
  }
}

@media (max-width: 480px) {
  .body-login {
    padding: 10px;
  }
  
  .auth-card {
    margin: 0;
    border-radius: 15px;
  }
  
  .image-section {
    padding: 20px;
  }
  
  .auth-image {
    max-width: 200px;
  }
  
  .form-section {
    padding: 20px;
  }
  
  .login-container {
    h1 {
      font-size: 22px;
    }
  }
}
</style>
