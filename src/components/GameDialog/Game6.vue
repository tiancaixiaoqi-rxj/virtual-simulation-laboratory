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
  level: 6,
  title: "网络抓包与协议分析",
  description:
    "在 PC1、PC2 上依次产生 ICMP、DHCP、Telnet 流量，并用 Wireshark 捕获、分析关键协议字段与交互过程。",
  objectives: [
    "掌握 Wireshark 抓包基本流程",
    "能够识别 ICMP、DHCP、TCP 三次握手及 Telnet 报文",
    "学会读取 TTL、RTT、数据包大小等关键字段",
  ],
  steps: [
    { id: 1, description: "在 PC1 启动 Wireshark，选择 WLAN 接口，点击“开始捕获”" },
    { id: 2, description: "PC1 命令行执行 ping 192.168.0.11，Wireshark 捕获 ICMP 报文，记录 TTL/RTT/长度" },
    { id: 3, description: "PC2 命令行执行 ipconfig /renew，Wireshark 捕获完整 DHCP 四步（D-O-R-A）" },
    { id: 4, description: "PC1 命令行执行 telnet 192.168.0.100，Wireshark 观察 TCP 三次握手及后续 Telnet 数据" },
  ],
  difficulty: "intermediate" as const,
  estimatedTime: "15-20分钟",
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