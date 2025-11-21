<template>
  <div class="home-container" >
    <div class="circle-wrapper">
      <div class="circle-item">
        <div class="circle-icon">
          <el-icon><Edit /></el-icon>
        </div>
        <p class="circle-text">实验简介</p>
      </div>
      <div class="circle-item">
        <div class="circle-icon">
          <el-icon><Postcard /></el-icon>
        </div>
        <p class="circle-text">实验教学目标</p>
      </div>
      <div class="circle-item">
        <div class="circle-icon">
          <el-icon><Search /></el-icon>
        </div>
        <p class="circle-text">过程与方法</p>
      </div>
      <div class="circle-item">
        <div class="circle-icon">
          <el-icon><Document /></el-icon>
        </div>
        <p class="circle-text">结果与结论</p>
      </div>
    </div>
    <!-- 添加开始实验按钮 -->
    <div class="start-button-container">
      <el-button type="primary" class="custom-button" @click="startExperiment ">
      <el-icon ><VideoCamera /></el-icon>
      <span >我要做实验</span>
    </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Edit, Postcard, Search, Document,VideoCamera } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
// import { useVisibilityStore } from '@/stores/visiblity';
import { useRouter } from 'vue-router';
import { useTimeStore } from '@/stores/time'
const timeStore = useTimeStore()
const router = useRouter();
// const route = useRoute();
// import { computed } from 'vue';
// const showContentArea = computed(() => !['/login', '/home/sceneOne'].includes(route.path));
// const visibilityState = useVisibilityStore();
const startExperiment = () => {
  router.push('/home/sceneOne');
  ElMessage.success('实验已开始！');
  timeStore.setStart() 
};

</script>

<style scoped lang="less">
.home-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 0;
  background-color: #f5f5f5;
}
.circle-wrapper {
  display: flex;
  gap: 40px;
}
.circle-item {
  text-align: center;
}
.circle-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: #ffffff;
  border: 2px solid #964B00;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #964B00;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}
.circle-text {
  margin-top: 10px;
  font-size: 14px;
  color: #333333;
}
.start-button-container {
  margin-top: 40px;
}
.custom-button {
  background-color:#2eb8dead; 
  color: #fff; 
  font-size: 16px; 
  padding: 12px 24px;
  border-radius: 24px; 
  display: flex;
  align-items: center;
  gap: 8px; 

  &:hover {
    background-color: #273acb; 
  }
}  
</style>
