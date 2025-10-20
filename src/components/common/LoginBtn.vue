
<template>
  <div class="btnBox">
    <div class="btn">{{btntext}}</div>
  </div>
  </template>

<script setup>
  defineProps({
    btntext: String,
  });
</script>


  <style scoped>
  .btnBox{
    padding: 3vw 3.778vw;
}
.btn{
    height: 8.778vw;
    background-color: #ff9db5;
    border-radius: 5.389vw;
    display: flex;
    justify-content: center;
    align-items: center;
    color: white;
    font-size: 5vw;
}
  </style>