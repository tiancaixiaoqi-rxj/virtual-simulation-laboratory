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
  level: 4,
  title: "远程访问测试",
  description: "在这个实验中，你将学习如何通过Telnet服务实现远程访问服务器。通过启动Telnet服务、确保端口开放以及远程登录，了解远程访问的基本流程。",
  objectives: [
    "掌握启用Telnet服务的方法",
    "学会检查端口是否开放",
    "掌握远程登录Telnet服务器的步骤",
    "学会查看服务器网络配置",
  ],
  steps: [
    { id: 1, description: "在路由器或服务器上启动Telnet服务，并允许远程访问（Windows: telnet server enable）" },
    { id: 2, description: "确保Telnet端口23已开放（可使用netstat -an查看）" },
    { id: 3, description: "在PC1的命令行中执行telnet 192.168.0.100连接远程服务器" },
    { id: 4, description: "输入用户名admin、密码123456，成功登录后执行ipconfig或show ip route查看服务器网络配置" },
  ],
  difficulty: "beginner" as const,
  estimatedTime: "5-10分钟",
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