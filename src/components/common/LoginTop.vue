<template>
    <div class="NavTop">
        <div></div>
        <div>{{Text}}</div>
        <div></div>
    </div>
  </template>
  
  <script setup>
  import { defineProps } from 'vue';
  
  const props = defineProps({
    Text: String
  });
  </script>
  
  <style scoped>
  .NavTop{
      height: 8vh;
      background-color: white;
      display: flex;
     
      div{
          flex: 1;
          display: flex;
          justify-content: center;
          align-items: center;
          font-size: 6vh; 
      }
     
  }
  
  </style>
