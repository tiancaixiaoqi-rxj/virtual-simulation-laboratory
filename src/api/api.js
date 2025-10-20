// api.js
// @/api/api.js
import request from './request' // 假设这是封装好的 axios 实例
import globalConfig from './config'

const api = {
  login: (user) => {
    return request({
      url: globalConfig.api.login, // 登录接口路径（如 /api/login）
      method: 'post',
      data: user
    }); 
    // 注意：不要加 .then(res => res.data)，否则会丢失 code、msg 等外层字段
  },
  // 其他 API 方法...
}

export default api