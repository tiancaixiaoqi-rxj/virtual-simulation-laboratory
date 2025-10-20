<template>
  <div class="aside">
    <el-menu
      :default-active="activeIndex"
      mode="horizontal"
      class="el-menu-demo"
      @select="handleSelect"
    >
      <el-menu-item
        v-for="item in list"
        :index="item.path"
        :key="item.path"
      >
        <span>{{ item.label }}</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const list = ref([
  {
    path: '/home',
    name: 'home',
    label: '首页',
    url: 'Home'
  },
  {
    path: '/team',
    name: 'team',
    label: '教学服务团队',
    url: 'Team'
  },
  {
    path: '/discribe',
    name: 'discribe',
    label: '实验描述',
    url: 'discribe'
  },
  {
    path: '/feature',
    name: 'feature',
    label: '实验教学特色',
    url: 'feature'
  },
  {
    path: '/support',
    name: 'support',
    label: '支持与服务',
    url: 'support'
  },
  {
    path: '/requst',
    name: 'requst',
    label: '网络要求',
    url: 'requst'
  },
])

const activeIndex = ref('/home')

const handleSelect = (key) => {
  activeIndex.value = key
  router.push(key)
}
</script>

<style scoped>
.aside {
  width: 100%;
  background: white;
}

.el-menu-demo {
  background: transparent;
  border: none;

  justify-content: center;
  align-items: center;

}

:deep(.el-menu-item) {
  color: black !important; /* 将文字改为黑色 */
  border-bottom: 2px solid transparent !important;
  font-size: 16px;
  font-weight: 500;
}

:deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1) !important;
  border-bottom-color: white !important;
}

:deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.2) !important;
  border-bottom-color: white !important;
}
</style>
