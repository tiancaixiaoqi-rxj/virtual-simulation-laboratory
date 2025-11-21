export default {
  env: 'dev', // 开发环境，生产环境改为 'prod'
  // 后端接口基础路径（根据实际环境调整，如开发/生产环境）
  baseApi: 'http://localhost:8080', 
  prodApi: 'https://xxx.com',

  api: {
    login: '/login',
    register: '/register',          // 登录
    saveLabTime: '/saveLabTime',     
    // getProductList: '/product/list', 
    // addOrder: '/order/add'         
  },
  headers: {    
    'Content-Type': 'application/json;charset=utf-8'
  },
  timeout: 5000
}
