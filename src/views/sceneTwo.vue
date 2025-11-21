<template>

  <div class="scene-container">
    <div class="level-timer">⏱ 已用时：{{ timeStore.formattedDuration}} 秒</div>
    <Game2/>
    <!-- Added click prompt overlay -->
    <div class="click-prompt" v-if="!centerDialogVisible">
      <div class="prompt-text">点击电脑屏幕，完成网元配置</div>
    </div>

    <a-scene cursor="rayOrigin: mouse">
      <!-- 3D 模型 -->
      <a-entity
        id="screen"
        gltf-model="url(/models/screen2/scene.gltf)"
        position="1 1 1"
        rotation="0 90 0"
        scale="1 1 1"
        class="clickable-screen"
      ></a-entity>
      
      <!-- Added subtle blue glow effect around clickable area -->
      <a-sphere
        position="1 1 1"
        radius="2"
        material="color: #4CC3D9; opacity: 0.1; transparent: true"
        class="glow-indicator"
        animation="property: material.opacity; to: 0.2; dir: alternate; dur: 2000; loop: true"
      ></a-sphere>

      <!-- 摄像机 + 光标 -->
      <a-camera
        position="-6.4 2.2 -15"
        look-controls
        wasd-controls
        rotation="0 180 0"
      >
        <a-cursor
          color="#4CC3D9"
          fuse="false"
          fuse-timeout="1500"
          raycaster="objects: #screen"
          @click="handleClick"
        ></a-cursor>
      </a-camera>
    </a-scene>

    <!-- Element Plus 网元拓扑弹窗（占满屏幕） -->
    <el-dialog
      v-model="centerDialogVisible"
      title="网元配置"
      fullscreen
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <!-- 网元拓扑内容 -->
      <div class="network-container">
        <!-- 交换机 s1 -->
        <div class="device switch1">
          <img src="@/assets/images/switch.png" alt="交换机" />
          <span>交换机</span>
        </div>
        <!-- 路由器 r1（右移） -->
        <div class="device router1">
          <img src="@/assets/images/router.png" alt="路由器" @click="openRouterConfig" />
          <span>路由器</span>
          <!-- 显示DHCP配置信息 -->
          <div v-if="showDhcpInfoOnRouter && savedDhcpConfig" class="dhcp-info-display">
            <p>DHCP Server: {{ savedDhcpConfig.enabled ? '开启' : '关闭' }}</p>
            <template v-if="savedDhcpConfig.enabled">
              <p>起始IP: {{ savedDhcpConfig.startIp }}</p>
              <p>结束IP: {{ savedDhcpConfig.endIp }}</p>
              <p>子网掩码: {{ savedDhcpConfig.subnetMask }}</p>
              <p>网关: {{ savedDhcpConfig.gateway }}</p>
            </template>
          </div>
        </div>

        <!-- 电脑 pc1 -->
        <div class="device pc1">
          <img src="@/assets/images/pc.png" alt="pc1" @click="openPc1Config" />
          <span>pc1</span>
          <!-- 显示PC1配置信息 -->
          <div v-if="showPc1Info && savedPc1Config" class="pc-info-display">
            <p>IP地址: {{ savedPc1Config.ipAddress }}</p>
            <p>子网掩码: {{ savedPc1Config.subnetMask }}</p>
            <p>默认网关: {{ savedPc1Config.gateway }}</p>
          </div>
        </div>
        <!-- 电脑 pc2（直连路由器） -->
        <div class="device pc2">
          <img src="@/assets/images/pc.png" alt="pc2" @click="openPc2Config" />
          <span>pc2</span>
          <!-- 显示PC2配置信息 -->
          <div v-if="showPc2Info && savedPc2Config" class="pc-info-display">
            <p>IP地址: {{ savedPc2Config.ipAddress }}</p>
            <p>子网掩码: {{ savedPc2Config.subnetMask }}</p>
            <p>默认网关: {{ savedPc2Config.gateway }}</p>
          </div>
        </div>

        <div class="device pc3">
          <img src="@/assets/images/pc.png" alt="pc3" @click="openPc3Config" />
          <span>pc3</span>

          <div v-if="showPc3Info && savedPc3Config" class="pc-info-display">
            <p>IP地址: {{ savedPc3Config.ipAddress }}</p>
            <p>子网掩码: {{ savedPc3Config.subnetMask }}</p>
            <p>默认网关: {{ savedPc3Config.gateway }}</p>
          </div>
        </div>

        <div class="help">
          <img src="@/assets/images/help.png" alt="help" @click="helpVisible = true" />
          <span>帮助</span>
        </div>
        <!-- 连线 -->
        <div class="link s1-to-r1"></div>
        <div class="link s1-to-pc1"></div>
        <div class="link s2-to-pc2"></div>
        <div class="link s3-to-pc3"></div>
      </div>
      <!-- 弹窗底部按钮 -->
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleConfirm">
            确定部署
          </el-button>
          <el-button @click="centerDialogVisible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 路由器的DHCP服务配置弹窗 -->
    <el-dialog
      v-model="routerVisible"
      title="路由器的DHCP服务配置"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div>
        <span>启用DHCP服务器:</span>
        <el-switch
          v-model="DHCPserver"
          active-text="开启"
          inactive-text="关闭"
          @change="toggleDHCP"
        />
        <p class="text-sm text-gray-500 mt-2 mb-4">打勾表示启用DHCP服务器功能，只有启用该功能，DHCP服务器相关配置才能生效。</p>
        <el-form v-if="DHCPserver" :model="dhcpConfig" label-width="100px">
          <el-form-item label="起始IP地址" required>
            <el-input v-model="dhcpConfig.startIp"></el-input>
          </el-form-item>
          <el-form-item label="结束IP地址" required>
            <el-input v-model="dhcpConfig.endIp"></el-input>
          </el-form-item>
          <el-form-item label="子网掩码" required>
            <el-input v-model="dhcpConfig.subnetMask"></el-input>
          </el-form-item>
          <el-form-item label="网关地址" required>
            <el-input v-model="dhcpConfig.gateway"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleDhcpConfirm">确定</el-button>
          <el-button @click="handleDhcpCancel">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- pc1的网络设置弹窗 -->
    <el-dialog
      v-model="pc1Visible"
      title="pc1的网络设置"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div>
        <el-form :model="pc1Config" label-width="100px">
          <el-form-item label="IP地址" required>
            <el-input v-model="pc1Config.ipAddress"></el-input>
          </el-form-item>
          <el-form-item label="子网掩码" required>
            <el-input v-model="pc1Config.subnetMask"></el-input>
          </el-form-item>
          <el-form-item label="默认网关" required>
            <el-input v-model="pc1Config.gateway"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handlePc1Confirm">确定</el-button>
          <el-button @click="handlePc1Cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- pc2的网络设置弹窗 -->
    <el-dialog
      v-model="pc2Visible"
      title="pc2的网络设置"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div>
        <el-form :model="pc2Config" label-width="100px">
          <el-form-item label="IP地址" required>
            <el-input v-model="pc2Config.ipAddress"></el-input>
          </el-form-item>
          <el-form-item label="子网掩码" required>
            <el-input v-model="pc2Config.subnetMask"></el-input>
          </el-form-item>
          <el-form-item label="默认网关" required>
            <el-input v-model="pc2Config.gateway"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handlePc2Confirm">确定</el-button>
          <el-button @click="handlePc2Cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- pc3的网络设置弹窗 -->
    <el-dialog
      v-model="pc3Visible"
      title="pc3的网络设置"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="DHCP-display">
        <img src="@/assets/images/DHCP.png" alt="DHCP" class="DHCP" />
        <p> DHCP客户端</p> 
      </div>
      <button @click="requestDhcp" class="DHCP-btn">自动获取 IP 地址</button>
      <div class="dhcp-result" label-width="100px">
        <h3>获取到的网络配置：</h3>
        <el-form :model="pc3Config" label-width="100px">
          <el-form-item label="IP地址" required>
            <el-input v-model="pc3Config.ipAddress" disabled></el-input>
          </el-form-item>
          <el-form-item label="子网掩码" required>
            <el-input v-model="pc3Config.subnetMask" disabled></el-input>
          </el-form-item>
          <el-form-item label="默认网关" required>
            <el-input v-model="pc3Config.gateway" disabled></el-input>
          </el-form-item>
        </el-form>  
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handlePc3Confirm">确定</el-button>
          <el-button @click="handlePc3Cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="helpVisible"
      title="帮助"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="help-content">
        <p>进入PC1的网络设置，配置以下信息：</p>
        <ul>
          <li>IP地址: 192.168.0.10</li>
          <li>子网掩码: 255.255.255.0</li>
          <li>默认网关: 192.168.0.1</li>
        </ul>
        <p>进入PC2的网络设置，配置以下信息：</p>
        <ul>
          <li>IP地址: 192.168.0.11</li>
          <li>子网掩码: 255.255.255.0</li>
          <li>默认网关: 192.168.0.1</li>
        </ul>
      <p>进入PC3（DHCP客户端），设置网络连接为自动获取IP地址，验证是否能成功获取动态IP</p>
        <p>当前校园网内一般使用保留的IP地址进行部署。网络中心为本次任务分配了可选用IP网络池：</p>
        <ul>
          <li>192.168.0.61 - 192.168.0.200</li>
          <li>子网掩码: 255.255.255.0</li>
          <li>默认网关: 192.168.0.1</li>
        </ul>
        <p>请按照路由器接口IP地址配置规则使用地址完成配置</p>
      </div>
    </el-dialog>
    <!-- 完成实验弹窗 -->
    <el-dialog
      v-model="showCompletionDialog"
      title="🎉 恭喜完成！"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div class="completion-content">
        <p>您已成功完成网元配置！</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button @click="goToNextLevel" class="next-level-btn">
            下一关 🚀
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
/* Added styles for click prompt and scene container */
.scene-container {
  position: relative;
  width: 100vw;
  height: 100vh;
}

.click-prompt {
  position: absolute;
  top: 18%;
  left: 48.5%;
  transform: translateX(-50%);
  z-index: 1000;
  text-align: center;
  pointer-events: none;
}

.prompt-text {
  background: rgba(76, 195, 217, 0.9);
  color: white;
  padding: 12px 24px;
  border-radius: 25px;
  font-size: 18px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(76, 195, 217, 0.3);
  animation: pulse 2s infinite;
}

.prompt-arrow {
  font-size: 24px;
  color: #4CC3D9;
  margin-top: 8px;
  animation: bounce 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-10px); }
  60% { transform: translateY(-5px); }
}

.clickable-screen {
  cursor: pointer;
}

.glow-indicator {
  pointer-events: none;
}

a-scene {
  width: 100vw;
  height: 100vh;
}

.network-container {
  position: relative;
  width: 100%;
  height: calc(100vh - 160px); /* 适配全屏高度，减去标题和底部按钮区域 */
  background-color: white;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.06);
  display: flex;
  justify-content: center;
  align-items: center;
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

.switch1 {
  top: 35vh;
  left: 44%;
}

.router1 {
  top: 10vh;
  left: 44%;
}

.pc1 {
  bottom: 10vh;
  left: 4%;
}
.pc2{
  bottom: 10vh;
  left: 44%;
}
.pc3 {
  bottom: 10vh;
  right: 11.9%;
}

.help {
  position: absolute;
  display: flex;
  flex-direction: column;
  height: 36px;
  width: 36px;
  bottom: 6vh;
  right: 7vh;
}

.link {
  position: absolute;
  background-color: #4299e1;
  height: 2px;
}

.link.s1-to-r1 {
  top: 28vh;
  left: 42.9%;
  transform: rotate(90deg);
  width: calc(16% - 128px);
}

.link.s1-to-pc1 {
  bottom: 28vh;
  left: 6%; /* adjusted left position for better symmetry */
  transform: rotate(-9deg); /* increased angle for more symmetric appearance */
  width: calc(45% - 100px); /* adjusted width for equal length */
}

.link.s2-to-pc2 {
  top: 52vh;
  left: 44.1%;
  transform: rotate(90deg);
  width: calc(16% - 160px);
}

.link.s3-to-pc3 {
  bottom: 28vh;
  left: 48.6%; /* adjusted left position for better symmetry */
  transform: rotate(9deg); /* increased angle to match the left side */
  width: calc(45% - 100px); /* adjusted width for equal length */
}

.dialog-footer {
  display: flex;
  justify-content: center;
  padding-top: 6px;
}

.dhcp-info-display {
  position: absolute;
  top: -20px;
  left: 76px;
  background-color: rgba(255, 255, 255, 0.9);
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  padding: 8px;
  font-size: 12px;
  color: #333;
  white-space: nowrap;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.dhcp-info-display p {
  margin: 0;
  line-height: 1.4;
}

.pc-info-display {
  position: absolute;
  background-color: rgba(255, 255, 255, 0.9);
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  padding: 8px;
  font-size: 12px;
  color: #333;
  white-space: nowrap;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  top: -80px;
}

.pc-info-display p {
  margin: 0;
  line-height: 1.4;
}

.help-content {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}

.help-content p {
  margin-bottom: 10px;
}

.help-content ul {
  list-style-type: none;
  padding: 0;
}

.help-content li {
  margin-bottom: 5px;
}
.completion-content {
  text-align: center;
  padding: 20px 0;
}

.completion-content p {
  margin: 10px 0;
  font-size: 16px;
  line-height: 1.5;
}
.dialog-footer {
  text-align: center;
  padding: 10px 0;
}

.next-level-btn {
  background: linear-gradient(135deg, #28a745, #20c997);
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.next-level-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(40, 167, 69, 0.3);
  background: linear-gradient(135deg, #20c997, #28a745);
}
.DHCP-display{
  display: flex;
  flex-direction: row;
  justify-content: center;
  padding: 20px;
}
.DHCP{
  height: 40px;
  width: 40px;
  margin-right: 15px;
}
.DHCP-btn{
  background: linear-gradient(135deg, #4299e1, #3182ce);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin: 20px auto;
  display: block;
  box-shadow: 0 2px 8px rgba(66, 153, 225, 0.3);
}

.DHCP-btn:hover {
  background: linear-gradient(135deg, #3182ce, #2c5aa0);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(66, 153, 225, 0.4);
}

.DHCP-btn:disabled {
  background: #a0aec0;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.error-message {
  color: #e53e3e;
  font-size: 12px;
  margin-top: 8px;
  text-align: center;
}
.level-timer {
  position: fixed;
  top: 20px;
  left: 580px;
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 14px;
  z-index: 1000;
}
</style>

<script setup>
import Game2 from '@/components/GameDialog/Game2.vue';
import { ref, onMounted,onUnmounted } from 'vue';
import 'aframe';
import * as THREE from 'three';
import { ElDialog, ElButton, ElSwitch, ElForm, ElFormItem, ElInput } from 'element-plus';
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useTimeStore } from '@/stores/time'


onUnmounted(() => {
  if (timeStore.running) {
    // 手动清 interval，不改 startTime / endTime / running
    window.clearInterval(timeStore.timerId)
    timeStore.timerId = null
  }
})
const timeStore = useTimeStore()
window.THREE = THREE;
const router = useRouter()
const centerDialogVisible = ref(false);

const routerVisible = ref(false);
const DHCPserver = ref(false);

const dhcpConfig = ref({
  startIp: '',
  endIp: '',
  subnetMask: '',
  gateway: '',
});

const savedDhcpConfig = ref(null);
const showDhcpInfoOnRouter = ref(false);
const pc1Visible = ref(false);
const pc1Config = ref({
  ipAddress: '',
  subnetMask: '',
  gateway: '',
});
const savedPc1Config = ref(null);
const showPc1Info = ref(false);

const pc2Visible = ref(false);
const pc2Config = ref({
  ipAddress: '',
  subnetMask: '',
  gateway: '',
});
const savedPc2Config = ref(null);
const showPc2Info = ref(false);

const pc3Visible = ref(false);
const pc3Config = ref({
  ipAddress: '',
  subnetMask: '',
  gateway: '',
});
const savedPc3Config = ref(null);
const showPc3Info = ref(false);

const showCompletionDialog = ref(false);
const helpVisible = ref(false);

const openRouterConfig = () => {
  if (savedDhcpConfig.value) {
    dhcpConfig.value = { ...savedDhcpConfig.value };
    DHCPserver.value = savedDhcpConfig.value.enabled;
  } else {
    dhcpConfig.value = {
      startIp: '',
      endIp: '',
      subnetMask: '',
      gateway: '',
    };
    DHCPserver.value = false;
  }
  routerVisible.value = true;
};

const toggleDHCP = () => {
  if (!DHCPserver.value) {
    dhcpConfig.value = {
      startIp: '',
      endIp: '',
      subnetMask: '',
      gateway: '',
    };
    savedDhcpConfig.value = { ...dhcpConfig.value, enabled: false };
    showDhcpInfoOnRouter.value = true;
  } else {
    if (savedDhcpConfig.value && savedDhcpConfig.value.enabled) {
      dhcpConfig.value = { ...savedDhcpConfig.value };
    } else {
      dhcpConfig.value = {
        startIp: '',
        endIp: '',
        subnetMask: '',
        gateway: '',
      };
    }
  }
};

const handleDhcpConfirm = () => {
  savedDhcpConfig.value = {
    ...dhcpConfig.value,
    enabled: DHCPserver.value
  };
  showDhcpInfoOnRouter.value = true;
  routerVisible.value = false;
};

const handleDhcpCancel = () => {
  routerVisible.value = false;
};

const openPc1Config = () => {
  if (savedPc1Config.value) {
    pc1Config.value = { ...savedPc1Config.value };
  } else {
    pc1Config.value = {
      ipAddress: '',
      subnetMask: '',
      gateway: '',
    };
  }
  pc1Visible.value = true;
};

const handlePc1Confirm = () => {
  savedPc1Config.value = { ...pc1Config.value };
  showPc1Info.value = true;
  pc1Visible.value = false;
};

const handlePc1Cancel = () => {
  pc1Visible.value = false;
};

const openPc2Config = () => {
  if (savedPc2Config.value) {
    pc2Config.value = { ...savedPc2Config.value };
  } else {
    pc2Config.value = {
      ipAddress: '',
      subnetMask: '',
      gateway: '',
    };
  }
  pc2Visible.value = true;
};

const handlePc2Confirm = () => {
  savedPc2Config.value = { ...pc2Config.value };
  showPc2Info.value = true;
  pc2Visible.value = false;
};

const handlePc2Cancel = () => {
  pc2Visible.value = false;
};
const openPc3Config = () => {
  if (savedPc2Config.value) {
    pc3Config.value = { ...savedPc2Config.value };
  } else {
    pc3Config.value = {
      ipAddress: '',
      subnetMask: '',
      gateway: '',
    };
  }
  pc3Visible.value = true;
};
function requestDhcp() { 
  // Check if DHCP server is configured and enabled
  if (!savedDhcpConfig.value || !savedDhcpConfig.value.enabled) {
    ElMessage.error('请先配置并启用路由器的DHCP服务器！');
    return;
  }

  // Check if startIp and endIp are configured
  if (!savedDhcpConfig.value.startIp || !savedDhcpConfig.value.endIp) {
    ElMessage.error('DHCP服务器的起始IP和结束IP地址未配置！');
    return;
  }

  // Validate IP address format
  if (!isValidIp(savedDhcpConfig.value.startIp) || !isValidIp(savedDhcpConfig.value.endIp)) {
    ElMessage.error('DHCP服务器配置的IP地址格式不合法！');
    return;
  }

  try {
    const ip = generateRandomIp();
    pc3Config.value.ipAddress = ip;
    pc3Config.value.subnetMask = savedDhcpConfig.value.subnetMask || '255.255.255.0';
    pc3Config.value.gateway = savedDhcpConfig.value.gateway || '192.168.0.1';
    
    ElMessage.success('成功获取IP地址：' + ip);
  } catch (error) {
    ElMessage.error(error.message);
  }
}
function generateRandomIp() { 
  const startIp = savedDhcpConfig.value.startIp;
  const endIp = savedDhcpConfig.value.endIp;
  
  // Extract the last octet from start and end IPs
  const startParts = startIp.split('.');
  const endParts = endIp.split('.');
  
  // Validate that IPs are in the same subnet (first 3 octets should match)
  if (startParts.slice(0, 3).join('.') !== endParts.slice(0, 3).join('.')) {
    throw new Error('起始IP和结束IP必须在同一子网内！');
  }
  
  const min = parseInt(startParts[3]);
  const max = parseInt(endParts[3]);
  
  // Validate range
  if (min >= max) {
    throw new Error('起始IP的最后一位必须小于结束IP的最后一位！');
  }
  
  if (min < 1 || max > 254) {
    throw new Error('IP地址的最后一位必须在1-254范围内！');
  }
let lastOctet;
while(true) {
  lastOctet = Math.floor(Math.random() * (max - min + 1)) + min;
  if (lastOctet != 10 && lastOctet != 11) {
    break;
  }
}
  const baseIp = startParts.slice(0, 3).join('.');
  return `${baseIp}.${lastOctet}`;
}

function isValidIp(ip) {
  const ipRegex = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/;
  return ipRegex.test(ip);
}

const screenObjects = ref({
  screen1: { object: null, position: null },
  screen2: { object: null, position: null },
  screen3: { object: null, position: null }
});

const DISTANCE_THRESHOLD = 0.6;

const getWorldPosition = (object) => {
  const worldPosition = new THREE.Vector3();
  object.getWorldPosition(worldPosition);
  return worldPosition;
};

function traverseScreens(object) {
  object.traverse((child) => {
    if (child.isObject3D && ['screen1', 'screen2', 'screen3'].includes(child.name)) {
      const pos = getWorldPosition(child);
      screenObjects.value[child.name].object = child;
      screenObjects.value[child.name].position = pos;
      console.log(`找到${child.name}，位置：`, pos);
    }
  });
}

const checkScreenClick = (event) => {
  const intersection = event.detail.intersection;
  if (!intersection) return null;
  const clickPoint = intersection.point;
  for (const screenName of ['screen1', 'screen2', 'screen3']) {
    const screenData = screenObjects.value[screenName];
    if (screenData.position) {
      const distance = Math.sqrt(
        Math.pow(clickPoint.x - screenData.position.x, 2) +
        Math.pow(clickPoint.y - screenData.position.y, 2) +
        Math.pow(clickPoint.z - screenData.position.z, 2)
      );
      if (distance < DISTANCE_THRESHOLD) {
        return {
          name: screenName,
          position: screenData.position
        };
      }
    }
  }
  return null;
};

const handleClick = (event) => {
  const result = checkScreenClick(event);
  if (result) {
    centerDialogVisible.value = true;
    console.log('点击事件触发', {
      objectName: result.name,
      position: result.position,
      event: event
    });
  }
};

const handleConfirm = () => {
  
  // 定义正确答案
  const correctAnswers = {
    pc1: {
      ipAddress: '192.168.0.10',
      subnetMask: '255.255.255.0',
      gateway: '192.168.0.1'
    },
    pc2: {
      ipAddress: '192.168.0.11',
      subnetMask: '255.255.255.0',
      gateway: '192.168.0.1'
    },
    dhcp: {
      enabled: true,
      startIp: '192.168.0.61',
      endIp: '192.168.0.200',
      subnetMask: '255.255.255.0',
      gateway: '192.168.0.1'
    }
  };

  // 验证PC1配置
  const pc1Valid = savedPc1Config.value && 
    savedPc1Config.value.ipAddress === correctAnswers.pc1.ipAddress &&
    savedPc1Config.value.subnetMask === correctAnswers.pc1.subnetMask &&
    savedPc1Config.value.gateway === correctAnswers.pc1.gateway;

  // 验证PC2配置
  const pc2Valid = savedPc2Config.value && 
    savedPc2Config.value.ipAddress === correctAnswers.pc2.ipAddress &&
    savedPc2Config.value.subnetMask === correctAnswers.pc2.subnetMask &&
    savedPc2Config.value.gateway === correctAnswers.pc2.gateway;

  // 验证PC3配置
  const pc3Valid = savedPc3Config.value && 
    savedPc3Config.value.ipAddress && 
    savedPc3Config.value.subnetMask === '255.255.255.0' &&
    savedPc3Config.value.gateway === '192.168.0.1' &&
    // Check if PC3 IP is within DHCP range
    isIpInDhcpRange(savedPc3Config.value.ipAddress);

  // 验证DHCP配置
  const dhcpValid = savedDhcpConfig.value && 
    savedDhcpConfig.value.enabled === correctAnswers.dhcp.enabled &&
    savedDhcpConfig.value.startIp === correctAnswers.dhcp.startIp &&
    savedDhcpConfig.value.endIp === correctAnswers.dhcp.endIp &&
    savedDhcpConfig.value.subnetMask === correctAnswers.dhcp.subnetMask &&
    savedDhcpConfig.value.gateway === correctAnswers.dhcp.gateway;

  if (pc1Valid && pc2Valid && pc3Valid && dhcpValid) {
    // 答案正确，显示完成对话框
    centerDialogVisible.value = false;
    showCompletionDialog.value = true;
    console.log('配置正确！显示完成对话框');
  } else {
    let errorMsg = '配置错误，请检查：';
    if (!pc1Valid) errorMsg += ' PC1网络设置';
    if (!pc2Valid) errorMsg += ' PC2网络设置';
    if (!pc3Valid) errorMsg += ' PC3网络设置';
    if (!dhcpValid) errorMsg += ' DHCP服务器配置';
    
    ElMessage.error(errorMsg);
    errorMsg='';
  }
};

function isIpInDhcpRange(ip) {
  if (!savedDhcpConfig.value || !ip) return false;
  
  const startIp = savedDhcpConfig.value.startIp;
  const endIp = savedDhcpConfig.value.endIp;
  
  if (!startIp || !endIp) return false;
  
  const ipParts = ip.split('.');
  const startParts = startIp.split('.');
  const endParts = endIp.split('.');
  
  // Check if in same subnet
  if (ipParts.slice(0, 3).join('.') !== startParts.slice(0, 3).join('.')) {
    return false;
  }
  
  const ipLastOctet = parseInt(ipParts[3]);
  const startLastOctet = parseInt(startParts[3]);
  const endLastOctet = parseInt(endParts[3]);
  
  return ipLastOctet >= startLastOctet && ipLastOctet <= endLastOctet;
}

const handlePc3Confirm = () => {
  savedPc3Config.value = { ...pc3Config.value };
  showPc3Info.value = true;
  pc3Visible.value = false;
};

const handlePc3Cancel = () => {
  pc3Visible.value = false;
};

// 跳转到下一关
const goToNextLevel = () => {
  router.push('/home/sceneThree')
}

onMounted(() => {
  const screenEntity = document.getElementById('screen');
  if (screenEntity) {
    screenEntity.addEventListener('model-loaded', () => {
      traverseScreens(screenEntity.object3D);
    });
  }
});
</script>
