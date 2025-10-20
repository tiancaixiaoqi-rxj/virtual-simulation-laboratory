<template>
  <el-dialog
    v-bind:model-value.sync="open"
    :title="''"
    :width="'80%'"
    :max-width="'768px'"
    :max-height="'100vh'"
    class="level-intro-dialog"
    @close="handleStart"
  >
    <!-- 弹窗内容区（自定义滚动） -->
    <div class="dialog-content-wrapper">
      <!-- 头部信息 -->
      <div class="dialog-header">
        <div class="dialog-header-top">
          <div class="dialog-header-left">
            <!-- 关卡序号 -->
            <div class="level-number">
              {{ level }}
            </div>
            <div class="level-title-wrap">
              <!-- 关卡标题 -->
              <h2 class="level-title">{{ title }}</h2>
              <!-- 难度与预计时间 -->
              <div class="level-meta">
                <el-tag :class="difficultyTagClass" size="small">
                  {{ difficultyLabel }}
                </el-tag>
                <el-tag v-if="estimatedTime" type="success" size="small">
                  预计时间: {{ estimatedTime }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
        <!-- 关卡描述 -->
        <p class="level-desc">{{ description }}</p>
      </div>

      <!-- 主体内容（学习目标 + 实验步骤 + 提示） -->
      <div class="main-content">
        <!-- 学习目标 -->
        <el-card shadow="hover">
          <div class="card-content">
            <div class="card-header">
                <el-icon class="icon-target"><Reading /></el-icon>
              <h3 class="card-title">学习目标</h3>
            </div>
            <ul class="objective-list">
              <li 
                v-for="(objective, index) in objectives" 
                :key="index" 
                class="objective-item"
              >
              <el-icon class="icon-check"><SuccessFilled /></el-icon>
                <span class="objective-text">{{ objective }}</span>
              </li>
            </ul>
          </div>
        </el-card>

        <!-- 实验步骤 -->
        <el-card shadow="hover">
          <div class="card-content">
            <div class="card-header">
                <el-icon class="icon-lightbulb"><List /></el-icon>
              <h3 class="card-title">实验步骤</h3>
            </div>
            <div class="step-list">
              <div 
                v-for="(step, index) in steps" 
                :key="step.id" 
                class="step-item"
              >
                <!-- 步骤序号 -->
                <div class="step-number">
                  {{ index + 1 }}
                </div>
                <!-- 步骤描述 -->
                <p class="step-text">{{ step.description }}</p>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 实验提示 -->
        <div class="tip-box">
          <div class="tip-content">
            <el-icon class="icon-tip-lightbulb"><Opportunity /></el-icon>
            <div class="tip-text">
              <p class="tip-title">实验提示</p>
              <p class="tip-desc">请按照步骤顺序完成实验，如遇到问题可以查看帮助文档或重新开始。完成所有步骤后将自动进入下一关。</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 弹窗底部按钮 -->
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="handleStart">
            <el-icon class="icon-play"><CaretRight /></el-icon>
          开始实验
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { defineProps, defineEmits } from 'vue'
import { ElDialog, ElTag, ElCard, ElButton, ElIcon } from 'element-plus'


// 定义步骤类型
interface LevelStep {
  id: number
  description: string
  completed?: boolean
}

// 定义组件Props
const props = defineProps<{
  open: boolean
  level: number
  title: string
  description: string
  objectives: string[]
  steps: LevelStep[]
  difficulty?: 'beginner' | 'intermediate' | 'advanced'
  estimatedTime?: string
}>()

// 定义组件事件
const emit = defineEmits<{
  (e: 'update:open', value: boolean): void
  (e: 'start'): void
}>()

// 难度等级配置（颜色+文案）
const difficultyConfig = {
  beginner: {
    class: 'tag-beginner',
    label: '初级'
  },
  intermediate: {
    class: 'tag-intermediate',
    label: '中级'
  },
  advanced: {
    class: 'tag-advanced',
    label: '高级'
  }
}

// 计算属性：难度标签类名
const difficultyTagClass = computed(() => {
  const currentDifficulty = props.difficulty || 'beginner'
  return difficultyConfig[currentDifficulty].class
})

// 计算属性：难度标签文案
const difficultyLabel = computed(() => {
  const currentDifficulty = props.difficulty || 'beginner'
  return difficultyConfig[currentDifficulty].label
})

// 关闭弹窗（同步父组件open状态）
const handleStart = () => {
  emit('update:open', false)
  emit('start')
}
</script>

<style scoped>
/* 弹窗基础样式 */
.level-intro-dialog {
  --el-dialog-padding-primary: 0;
  padding-top: 0 !important;
}

/* 弹窗内容区：自定义滚动 + 高度限制 */
.dialog-content-wrapper {
  overflow-y: auto;
  max-height: calc(90vh - 0px);
  padding: 0 10px;
}

/* 头部区域样式 */
.dialog-header {
  margin-bottom: 6px;
}
.dialog-header-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}
.dialog-header-left {
  display: flex;
  align-items: center;
  gap: 6px; /* 原gap-3（12px） */
}
/* 关卡序号 */
.level-number {
  width: 40px; /* 原w-10（40px） */
  height: 40px; /* 原h-10（40px） */
  border-radius: 50%;
  background-color: var(--el-color-primary); /* 原bg-primary */
  color: white; /* 原text-white */
  font-weight: bold; /* 原font-bold */
  display: flex;
  align-items: center;
  justify-content: center;
}
/* 关卡标题容器 */
.level-title-wrap {
  display: flex;
  flex-direction: column;
}
.level-title {
  font-size: 20px; /* 原text-xl（20px） */
  font-weight: bold; /* 原font-bold */
  text-align: left;
  margin: 0 0 4px 0;
}
/* 难度与时间容器 */
.level-meta {
  display: flex;
  align-items: center;
  gap: 8px; /* 原gap-2（8px） */
  margin-top: 4px; /* 原mt-1（4px） */
}
/* 关卡描述 */
.level-desc {
  font-size: 16px; /* 原text-base（16px） */
  line-height: 1.5; /* 原leading-relaxed */
  color: #666; /* 原text-gray-600 */
  margin: 0;
}

/* 主体内容区域 */
.main-content {
  display: flex;
  flex-direction: column;
  gap: 24px; /* 原space-y-6（24px） */
  margin-top: 16px; /* 原mt-4（16px） */
}

/* 卡片内容通用样式 */
.card-content {
  padding: 6px 0; /* 原pt-4（16px） */
}
/* 卡片头部（图标+标题） */
.card-header {
  display: flex;
  align-items: center;
  gap: 4px; /* 原gap-2（8px） */
  margin-bottom: 12px; /* 原mb-3（12px） */
}
.card-title {
  font-weight: 600; /* 原font-semibold */
  margin: 0;
}
/* 图标大小调整 */
.icon-target  {
  width: 24px; /* 原w-5（20px） */
  height: 24px; /* 原h-5（20px） */
  color: var(--el-color-primary); /* 原text-primary */
}
.icon-lightbulb {
  width: 24px; /* 原w-5（20px） */
  height: 24px; /* 原h-5（20px） */
  color: var(--el-color-primary); /* 原text-primary */
}

/* 学习目标列表 */
.objective-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 8px; /* 原space-y-2（8px） */
}
.objective-item {
  display: flex;
  align-items: flex-start;
  gap: 8px; /* 原gap-2（8px） */
  font-size: 14px; /* 原text-sm（14px） */
}
/* 勾选图标样式 */
.icon-check {
  width: 16px; /* 原w-4（16px） */
  height: 16px; /* 原h-4（16px） */
  color: #10b981; /* 原text-green-500（Tailwind默认绿色） */
  margin-top: 2px; /* 原mt-0.5（2px） */
  flex-shrink: 0; /* 原flex-shrink-0 */
}
.objective-text {
  margin: 0;
}

/* 实验步骤列表 */
.step-list {
  display: flex;
  flex-direction: column;
  gap: 12px; /* 原space-y-3（12px） */
}
.step-item {
  display: flex;
  align-items: flex-start;
  gap: 12px; /* 原gap-3（12px） */
}
/* 步骤序号 */
.step-number {
  width: 24px; /* 原w-6（24px） */
  height: 24px; /* 原h-6（24px） */
  border-radius: 50%;
  background-color: #e5e7eb; /* 原bg-gray-200 */
  color: #4b5563; /* 原text-gray-700 */
  font-size: 12px; /* 原text-xs（12px） */
  font-weight: 500; /* 原font-medium */
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0; /* 原flex-shrink-0 */
}
.step-text {
  font-size: 14px; /* 原text-sm（14px） */
  line-height: 1.5; /* 原leading-relaxed */
  margin-top: 2px;
}

/* 实验提示框 */
.tip-box {
  background-color: #eff6ff; /* 原bg-blue-50 */
  border: 1px solid #dbeafe; /* 原border-blue-200 */
  border-radius: 8px; /* 原rounded-lg */
  padding: 16px; /* 原p-4（16px） */
}
.tip-content {
  display: flex;
  align-items: flex-start;
  gap: 8px; /* 原gap-2（8px） */
}
.icon-tip-lightbulb {
  width: 24px; /* 原w-5（20px） */
  height: 24px; /* 原h-5（20px） */
  color: #3b82f6; /* 原text-blue-600 */
  margin-top: 2px; /* 原mt-0.5（2px） */
  flex-shrink: 0; /* 原flex-shrink-0 */
}
.tip-text {
  font-size: 14px; /* 原text-sm（14px） */
  color: #1e40af; /* 原text-blue-800 */
}
.tip-title {
  font-weight: 600; /* 原font-medium */
  margin: 0 0 4px 0;
}
.tip-desc {
  margin: 0;
}

/* 弹窗底部按钮区 */
.dialog-footer {
  display: flex;
  justify-content: flex-end; /* 原justify-content:flex-end */
  margin-right: 30px;
  gap: 8px; /* 原gap-2（8px） */
}
/* 播放图标大小 */
.icon-play {
  width: 24px; /* 原w-4（16px） */
  height: 24px; /* 原h-4（16px） */
  margin-right: 5px; /* 原mr-1（4px） */
}

/* 难度标签自定义样式（替代Tailwind类） */
.tag-beginner {
  background-color: #dcfce7; /* 原bg-green-100 */
  color: #166534; /* 原text-green-800 */
  border-color: #bbf7d0; /* 原border-green-200 */
}
.tag-intermediate {
  background-color: #fef3c7; /* 原bg-yellow-100 */
  color: #78350f; /* 原text-yellow-800 */
  border-color: #fde68a; /* 原border-yellow-200 */
}
.tag-advanced {
  background-color: #fecdd3; /* 原bg-red-100 */
  color: #7c2d12; /* 原text-red-800 */
  border-color: #fca5a5; /* 原border-red-200 */
}

/* 自定义滚动条 */
.dialog-content-wrapper::-webkit-scrollbar {
  width: 6px;
}
.dialog-content-wrapper::-webkit-scrollbar-thumb {
  background-color: #e5e7eb;
  border-radius: 3px;
}
</style>