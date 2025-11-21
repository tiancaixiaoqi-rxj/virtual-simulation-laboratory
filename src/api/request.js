import axios from 'axios';
import { ElMessage } from 'element-plus';
import globalConfig from '@/api/config'; // 导入全局配置文件

// 创建 axios 实例（初始化 baseURL 为空，由拦截器动态设置）
const service = axios.create({
  baseURL: '', // 初始化为空，后续通过拦截器根据环境动态设置
  timeout: globalConfig.timeout, // 从全局配置中获取超时时间
  headers: globalConfig.headers // 从全局配置中获取请求头
});

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 根据环境动态设置 baseURL（开发环境/生产环境）
    if (globalConfig.env === 'prod') {
      config.baseURL = globalConfig.prodApi; // 生产环境使用 prodApi
    } else {
      config.baseURL = globalConfig.baseApi; // 开发环境使用 baseApi
    }

    // 自动添加 token 到请求头（如果存在）
    
    const token = localStorage.getItem('token');
    console.log('请求拦截器中获取的 token:', token);
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => {
    // 请求发送失败时的统一错误提示
    ElMessage.error('请求发送失败，请稍后重试');
    return Promise.reject(error);
  }
);

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    // 安全解构响应数据，避免后端返回格式异常导致报错
    const res = response.data || {};
    const { code, data, msg } = res;

    // 处理业务状态码
    if (code === "200" || typeof code === 'undefined') {
      // 业务逻辑成功，返回数据
      return data || res;
    } else {
      // 业务逻辑失败，提示错误信息
      ElMessage.error(msg || '操作失败，请稍后重试');
      return Promise.reject(msg || '业务处理错误');
    }
  },
  (error) => {
    // 处理 HTTP 错误（网络错误、服务器错误等）
    let errorMsg = '网络错误，请检查网络连接';
    if (error.response) {
      // 根据 HTTP 状态码定制错误提示
      switch (error.response.status) {
        case 401:
          errorMsg = '登录已过期，请重新登录';
          // 可在此处添加自动跳转登录页逻辑，例如：
          // router.push('/login'); 
          break;
        case 404:
          errorMsg = '请求的接口不存在';
          break;
        case 500:
          errorMsg = '服务器内部错误';
          break;
        default:
          errorMsg = `请求错误 (${error.response.status})`;
      }
    }
    ElMessage.error(errorMsg);
    return Promise.reject(error);
  }
);

// 统一请求方法封装
function request(options) {
  // 确保请求方法存在，默认为 GET 方法
  options.method = options.method || 'get';

  // 处理 GET 请求参数：将 data 转为 params，清除 data 避免 axios 自动拼接
  if (options.method.toLowerCase() === 'get') {
    options.params = options.data || {};
    options.data = undefined;
  }

  // 发送请求
  return service(options);
}



export default request;