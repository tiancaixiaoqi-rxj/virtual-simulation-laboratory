<script setup>
import CommonAside from '@/components/common/CommonAside.vue';
import CommonHeader from '@/components/common/CommonHeader.vue';
import { useRoute } from 'vue-router';
import { computed } from 'vue';
import sceneOne from '@/views/sceneOne.vue';
import sceneTwo from '@/views/sceneTwo.vue';
import sceneThree from '@/views/sceneThree.vue';
import sceneFour from '@/views/sceneFour.vue';
import sceneFive from '@/views/sceneFive.vue';
import sceneSix from '@/views/sceneSix.vue';
import login from '@/views/Login.vue';
const route = useRoute();

// 计算属性决定是否显示侧边栏和头部组件
const showContent = computed(() => !['/login'].includes(route.path));
const showContentArea = computed(() => !['/home/sceneOne'].includes(route.path));
const showContentArea1 = computed(() => !['/home/sceneTwo'].includes(route.path));
const showContentArea2 = computed(() => !['/home/sceneThree'].includes(route.path));
const showContentArea3 = computed(() => !['/home/sceneFour'].includes(route.path));
const showContentArea4 = computed(() => !['/home/sceneFive'].includes(route.path));
const showContentArea5 = computed(() => !['/home/sceneSix'].includes(route.path));
</script>

<template>
  <div class="common-layout">
  <common-header v-show="showContentArea && showContent&&showContentArea1&&showContentArea2&&showContentArea3&&showContentArea4&&showContentArea5"></common-header> <!-- 头部组件 -->
  <div class="content-area" v-show="showContentArea && showContent&&showContentArea1&&showContentArea2&&showContentArea3&&showContentArea4&&showContentArea5">
    <div class="sidebar">
      <common-aside></common-aside>
    </div>
    <div class="main-content">
      <router-view v-if="showContentArea&&showContent&&showContentArea1&&showContentArea2&&showContentArea3&&showContentArea4&&showContentArea5"></router-view>
    </div>
  </div>
  <login v-if="!showContent"> </login>  
  <sceneOne v-if="!showContentArea"></sceneOne>
  <sceneTwo v-if="!showContentArea1"></sceneTwo>
  <sceneThree v-if="!showContentArea2"></sceneThree>
  <sceneFour v-if="!showContentArea3"></sceneFour>
   <sceneFive v-if="!showContentArea4"></sceneFive>
    <sceneSix v-if="!showContentArea5"></sceneSix>
  </div> <!-- 直接渲染 router-view 以适应登录页面和 sceneOne 页面 -->
</template>

<style scoped>

</style>
