<template>
  <el-dialog
    v-model="dialogVisible"
    title="网元配置"
    width="80%"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <div class="network-container">
      <div class="device switch s1">
        <img src="@/assets/images/switch" alt="Switch s1" />
        <span>s1</span>
      </div>
      <div class="device router r1">
        <img src="@/assets/images/router" alt="Router r1" />
        <span>r1</span>
      </div>
      <div class="device switch s2">
        <img src="@/assets/images/switch" alt="Switch s2" />
        <span>s2</span>
      </div>
      <div class="device pc h1">
        <img src="@/assets/images/pc" alt="PC h1" />
        <span>pc1</span>
      </div>
      <div class="device pc h2">
        <img src="@/assets/images/pc" alt="PC h2" />
        <span>pc2</span>
      </div>

      <div class="link s1-to-r1"></div>
      <div class="link r1-to-s2"></div>
      <div class="link s1-to-h1"></div>
      <div class="link s2-to-h2"></div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="handleConfirm">确定部署</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue';
import { ElDialog, ElButton } from 'element-plus';

const dialogVisible = ref(true);

const handleConfirm = () => {
  console.log('确定部署 button clicked!');
};
</script>

<style scoped>
.network-container {
  position: relative;
  width: 100%;
  height: 450px;
  background-color: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.06);
}

.device {
  position: absolute;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.device img {
  width: 64px;
  height: 64px;
  object-fit: contain;
}

.device span {
  font-size: 14px;
  color: #4a5568;
  margin-top: 4px;
}

.switch.s1 {
  top: 80px;
  left: 150px;
}

.router.r1 {
  top: 80px;
  left: calc(50% - 32px);
}

.switch.s2 {
  top: 80px;
  right: 150px;
}

.pc.h1 {
  bottom: 80px;
  left: 150px;
}

.pc.h2 {
  bottom: 80px;
  right: 150px;
}

.link {
  position: absolute;
  background-color: #4299e1;
  height: 2px;
}

.link.s1-to-r1 {
  top: 108px;
  left: 214px;
  width: 200px;
}

.link.r1-to-s2 {
  top: 108px;
  right: 214px;
  width: 200px;
}

.link.s1-to-h1 {
  top: 140px;
  left: 180px;
  width: 240px;
  transform: rotate(50deg);
  transform-origin: top left;
}

.link.s2-to-h2 {
  top: 140px;
  right: 180px;
  width: 240px;
  transform: rotate(-50deg);
  transform-origin: top right;
}

.dialog-footer {
  display: flex;
  justify-content: center;
  padding-top: 16px;
}
</style>