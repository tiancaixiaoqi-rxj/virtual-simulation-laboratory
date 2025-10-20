<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import Main from './views/Main.vue'
import { useVisibilityStore } from './stores/visiblity';
const visibilityState = useVisibilityStore();
// import sceneOne from './views/sceneOne.vue';
// import sceneTwo from './views/sceneTwo.vue';
</script>

<template>
  <!-- <Main v-show="visibilityState.mainVisible"></Main>
  <sceneOne v-if="!visibilityState.mainVisible"></sceneOne> -->
  <!-- <sceneTwo v-if="!visibilityState.mainVisible"></sceneTwo> -->
   <Main></Main>

</template>


<style>
/* 全局样式 */
body{
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  background: #f2f2f2;
}
#app {
  width: 100%;
  height: 100%;
  overflow: hidden;
}
</style>


