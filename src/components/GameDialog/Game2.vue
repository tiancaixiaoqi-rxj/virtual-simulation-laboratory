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

// 实验数据：更新为“配置静态IP + DHCP服务器”场景
const sampleLevel = ref({
  level: 2, // 关卡序号（可根据实际需求调整）
  title: "网络IP配置实验（静态IP + DHCP服务器）", // 实验标题
  description: "本实验将学习网络IP地址的两种配置方式：手动设置静态IP地址、通过路由器DHCP服务自动获取IP地址。通过实操掌握IP、子网掩码、网关的配置逻辑，理解DHCP服务器的IP池分配原理，为后续网络连通性测试奠定基础。", // 实验描述
  objectives: [ // 学习目标（匹配IP配置核心技能）
    "掌握PC端静态IP地址、子网掩码、默认网关的手动配置方法",
    "学会在PC端设置自动获取IP（DHCP客户端），并验证获取结果",
    "区分静态IP与动态IP的适用场景，理解两者的核心差异"
  ],
  steps: [
    { 
      id: 1, 
      description: "点击电脑屏幕，打开「网元设置」界面" 
    },
    { 
      id: 2, 
      description: "点击「路由器」图标，在路由器DHCP设置中，勾选「启用DHCP服务」，设置IP地址池范围为 192.168.0.61 - 192.168.0.200，输入：子网掩码 255.255.255.0、默认网关 192.168.0.1，点击「确定」" 
    },
    { 
      id: 3, 
      description: "点击「PC1」图标，在PC1网络设置中输入：IP地址 192.168.0.10、子网掩码 255.255.255.0、默认网关 192.168.0.1，点击「确定」" 
    },
    { 
      id: 4, 
      description: "点击「PC2」图标，在PC2网络设置中输入：IP地址 192.168.0.11、子网掩码 255.255.255.0、默认网关 192.168.0.1，点击「确定」" 
    },
    { 
      id: 5, 
      description: "点击「PC3」图标，在PC3网络设置中,点击「自动获取IP地址」，动态IP地址会自动分配，点击「确定」" 
    },
    { 
      id: 6, 
      description: "对比PC1（静态IP）、PC3（动态IP）的IP信息，记录两者在获取方式、地址范围上的差异" 
    }
  ],
  difficulty: "beginner" as const, // 难度：初级（IP配置为网络基础操作）
  estimatedTime: "3-8分钟" // 预计实验时长（含配置+验证）
})

// 开始实验回调（可扩展实际实验逻辑）
const handleStart = () => {
  console.log("进入「静态IP + DHCP服务器」实验环境")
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