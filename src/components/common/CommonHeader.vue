<template>
  <div class="header">
    <el-row class="row-bg" justify="space-evenly">
      <el-col :span="60">
        <div class="logo-section">
          <div class="logo-shield">
            <div class="logo-text">上海财经大学浙江学院</div>
          </div>
        </div>
      </el-col>
      <el-col :span="60">
        <div class="title-section">
          <h1 class="main-title">计算机网络虚拟仿真实验系统</h1>
        </div>
      </el-col>
      <el-col :span="60">
        <div class="user-section">
          <el-dropdown>
            <span class="el-dropdown-link">
              <img :src="getImageUrl('user')" class="user" />
              <span class="user-name">{{name}}</span>
            </span>
            
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>退出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
const name=localStorage.getItem('remembered_name')

const getImageUrl = (user) => {
  return new URL(`../../assets/images/${user}.png`, import.meta.url).href
}

</script>

<style scoped>
.header {
  width: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  height: auto;
}

.row-bg {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  min-height: 60px;
}

.el-row {
  margin-bottom: 20px;
}

.el-col {
  border-radius: 4px;
}

.logo-section {
  flex: 0 0 200px;
}

.logo-shield {
  width: 80px;
  height: 100px;
  background: white;
  border-radius: 10px 10px 40px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.logo-shield::before {
  content: '';
  position: absolute;
  top: 10px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 50px;
  border: 3px solid #333;
  border-radius: 50%;
}

.logo-text {
  color: #333;
  font-size: 12px;
  font-weight: bold;
  text-align: center;
  margin-top: 25px;
  line-height: 1.2;
}

.title-section {
  flex: 1;
  text-align: center;
  padding: 0 40px;
}

.main-title {
  font-size: 32px;
  font-weight: bold;
  margin: 0;
  color: white;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  letter-spacing: 2px;
}

.user-section {
  flex: 0 0 200px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.user {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 2px solid white;
}

.user-name {
  color: white;
  margin-left: 12px;
  margin-bottom: 10px;
  font-size: 14px;
}
</style>
