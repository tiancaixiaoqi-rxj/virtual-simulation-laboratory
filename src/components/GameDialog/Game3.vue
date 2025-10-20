<template>
  <div class="demo-container">


    <!-- 引入关卡介绍弹窗 -->
    <StartDialog
      v-model:open="open"
      :level="sampleLevel.level"
      :title="sampleLevel.title"
      :description="sampleLevel.description"
      :objectives="sampleLevel.objectives"
      :steps="sampleLevel.steps"
      :difficulty="sampleLevel.difficulty"
      :estimated-time="sampleLevel.estimatedTime"
      @start="handleStart"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import StartDialog from '@/components/common/StartDialog.vue'


// 弹窗显示状态
const open = ref(true)

// 示例关卡数据（对应原React的sampleLevel）
const sampleLevel = ref({
  level: 3,
  title: "网络连通性测试",
  description: "在这个实验中，你将学习如何使用ping命令测试网络连通性。通过在不同的计算机之间执行ping命令，了解网络通信的基本原理。",
  objectives: [
    "掌握ping命令的基本用法",
    "理解网络连通性的概念",
    "学会分析ping命令的输出结果",
  ],
  steps: [
    { id: 1, description: "点击PC1，打开命令行终端,在PC1中输入命令：ping 192.168.0.11" },
    { id: 2, description: "点击PC2，打开命令行终端,在PC2中输入命令：ping 8.8.8.8" },
    { id: 3, description: "对比两次ping命令的结果差异" },
  ],
  difficulty: "beginner" as const,
  estimatedTime: "1-5分钟",
})


const handleStart = () => {
  // 这里添加开始实验的逻辑
  console.log("开始实验")
  // 示例：可跳转实验页面、初始化实验环境等
}
</script>

<style scoped>
.demo-container {
 padding: 5px;
  background-color: #f9fafb;
  min-height: 200px;
}
</style>