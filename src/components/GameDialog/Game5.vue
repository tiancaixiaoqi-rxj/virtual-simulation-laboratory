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
import { ref } from 'vue';
import StartDialog from '@/components/common/StartDialog.vue';

// 弹窗显示状态
const open = ref(true);

// 示例关卡数据（对应原React的sampleLevel）
const sampleLevel = ref({
  level: 5,
  title: "网络故障诊断",
  description: "在这个实验中，你将学习如何诊断和解决网络连接问题。模拟交换机端口断开的场景，通过执行命令来分析故障原因。",
  objectives: [
    "掌握网络故障诊断的基本方法",
    "学会使用命令行工具分析网络问题",
    "理解交换机端口断开的影响",
  ],
  steps: [
    { id: 1, description: "交换机的某个端口断开，导致网络连接中断" },
    { id: 2, description: "在PC1的命令行中执行ping 192.168.0.11命令，检查网络连接状态" },
    { id: 3, description: "在PC1的命令行中执行netstat命令，查看网络连接和监听端口" },
    { id: 4, description: "在PC2的命令行中执行tracert 192.168.0.1命令，追踪路由路径" },
    { id: 5, description: "分析命令输出，确定故障原因" },
  ],
  difficulty: "intermediate" as const,
  estimatedTime: "10-15分钟",
});

const handleStart = () => {
  // 这里添加开始实验的逻辑
  console.log("开始实验");
  // 示例：可跳转实验页面、初始化实验环境等
};
</script>

<style scoped>
.demo-container {
  padding: 5px;
  background-color: #f9fafb;
  min-height: 200px;
}
</style>