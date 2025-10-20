<template>
  <div class="demo-container">
    <!-- 引入关卡介绍弹窗（默认自动打开） -->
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

// 弹窗显示状态：默认true（页面加载后自动弹出实验介绍）
const open = ref(true)

// 实验数据：更新为“网络设备连接（PC+交换机+路由器）”场景
const sampleLevel = ref({
  level: 1, // 关卡序号（可根据实际需求调整）
  title: "网络设备连接与拓扑构建", // 实验标题
  description: "本实验将学习在虚拟仿真平台中连接网络设备：两台PC、一台交换机、一台路由器，通过正确的端口连接构建基础网络拓扑，为后续网络通信与配置实验奠定硬件基础。", // 实验描述
  objectives: [ // 学习目标（匹配设备连接核心技能）
    "理解网络设备的端口功能（如路由器WAN/LAN口、交换机普通端口）",
    "学会通过线缆连接不同设备的端口，构建正确的网络拓扑",
  ],
  steps: [
    { 
      id: 1, 
      description: "连接PC1的网卡端口与交换机的LAN4端口" 
    },
    { 
      id: 2, 
      description: "连接PC2的网卡端口与交换机的LAN2端口" 
    },
    { 
      id: 3, 
      description: "连接交换机的WAN端口与路由器的LAN1端口" 
    }
  ],
  difficulty: "beginner" as const, // 难度：初级（设备连接为网络基础操作）
  estimatedTime: "1-5分钟" // 预计实验时长（含添加+连接+验证）
})

// 开始实验回调（可扩展实际实验逻辑）
const handleStart = () => {
  console.log("进入「网络设备连接与拓扑构建」实验环境")
  // 实际项目中可在此处添加：
  // 1. 跳转至虚拟仿真实验的“设备拓扑”页面
  // 2. 预加载实验所需的设备库（PC、交换机、路由器）
  // 3. 自动打开“设备连接指引”面板，提示用户下一步操作
}
</script>

<style scoped>
.demo-container {
  padding: 5px;
  background-color: #f9fafb;
  min-height: 200px;
  /* 确保页面加载时占满视口，适配弹窗显示 */
  min-height: 100vh;
  display: flex;
  align-items: flex-start;
  justify-content: center;
}
</style>