<template>
        <Game3 />
  <div class="classroom-container">
    <div class="level-timer">⏱ 已用时：{{ timeStore.formattedDuration}} 秒</div>
    <a-scene renderer="antialias: true" cursor="rayOrigin: mouse">
      <a-entity
        id="screen"
        gltf-model="url(/models/computer_room/scene.gltf)"
        position="3 0 3"
        rotation="0 90 0"
        scale="1 1 1"
      ></a-entity>
      
      <a-entity
        id="computer1"
        gltf-model="url(/models/computer/scene.gltf)"
        position="4.2 1.03 0.9"
        scale="0.0012 0.0012 0.0012"
        rotation="0 0 0"
        class="interactive-device"
        @click="showPingSimulator('pc1')"
      ></a-entity>

      <!-- Modified computer2 click handler to show PC2 simulator -->
      <a-entity
        id="computer2"
        gltf-model="url(/models/computer/scene.gltf)"
        position="-0.6 1.03 0.9"
        scale="0.0012 0.0012 0.0012"
        rotation="0 0 0"
        class="interactive-device"
        @click="showPingSimulator('pc2')"
      ></a-entity>

      <a-entity
        id="router"
        gltf-model="url(/models/router/scene.gltf)"
        position="2.5 1.08 1.1"
        scale="0.03 0.03 0.03"
        rotation="0 180 0"
      ></a-entity>

      <a-entity
        id="switch"
        gltf-model="url(/models/switch/scene.gltf)"
        position="1.7 1.225 0.78"
        scale="0.05 0.05 0.05"
        rotation="180 -90 0"
      ></a-entity>

      <a-entity
        id="pc1"
        gltf-model="url(/models/pc/scene.gltf)"
        position="3.38 1.09 1.05"
        scale="0.0035 0.0035 0.0035"
        rotation="0 180 0"
      ></a-entity>

      <a-entity
        id="pc2"
        gltf-model="url(/models/pc/scene.gltf)"
        position="0.4 1.09 0.85"
        scale="0.0035 0.0035 0.0035"
        rotation="0 180 0"
      ></a-entity>

      <a-camera position="2 1.2 3" rotation="0 0 0" wasd-controls>
        <a-cursor
          color="#4CC3D9"
          fuse="false"
          fuse-timeout="1500"
          raycaster="objects: .interactive-device"
        ></a-cursor>
      </a-camera>

      <a-text value="PC1" position="3.3 2.06 0.84" color="#000000" scale="0.8 0.8 0.8" align="center" look-at="[camera]"></a-text>
      <a-text value="PC2" position="0.4 2.06 0.84" color="#000000" scale="0.8 0.8 0.8" align="center" look-at="[camera]"></a-text>

      <a-light type="ambient" color="#fff" intensity="0.8"></a-light>
      <a-light type="directional" color="#fff" position="-5 15 10" intensity="2.0"></a-light>
    </a-scene>

    <!-- PC1 命令提示符弹窗 - 移除了 @click="closeModal" -->
    <div v-if="showPC1Modal" class="cmd-modal-overlay">
      <div class="cmd-window" @click.stop>
        <div class="cmd-header">
          <span class="cmd-title">pc1的命令提示符</span>
          <button class="cmd-close" @click="closePC1Modal" :disabled="pc1IsExecuting">×</button>
        </div>
        <div class="cmd-content" ref="pc1CmdContent">
          <div v-for="(line, index) in pc1DisplayLines" :key="index" class="cmd-line">
            {{ line }}
          </div>
          <div v-if="pc1ShowPrompt" class="cmd-input-line">
            <span class="cmd-prompt">C:\Users\Administrator></span>
            <input 
              ref="pc1CmdInput"
              v-model="pc1CurrentInput" 
              @keyup.enter="executePC1Command"
              class="cmd-input"
              :disabled="pc1IsExecuting"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- PC2 命令提示符弹窗 - 新增PC2专用弹窗 -->
    <div v-if="showPC2Modal" class="cmd-modal-overlay">
      <div class="cmd-window" @click.stop>
        <div class="cmd-header">
          <span class="cmd-title">pc2的命令提示符</span>
          <button class="cmd-close" @click="closePC2Modal" :disabled="pc2IsExecuting">×</button>
        </div>
        <div class="cmd-content" ref="pc2CmdContent">
          <div v-for="(line, index) in pc2DisplayLines" :key="index" class="cmd-line">
            {{ line }}
          </div>
          <div v-if="pc2ShowPrompt" class="cmd-input-line">
            <span class="cmd-prompt">C:\Users\Administrator></span>
            <input 
              ref="pc2CmdInput"
              v-model="pc2CurrentInput" 
              @keyup.enter="executePC2Command"
              class="cmd-input"
              :disabled="pc2IsExecuting"
            />
          </div>
        </div>
      </div>
    </div>
        <el-dialog
      v-model="showCompletionDialog"
      title="🎉 恭喜完成！"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div class="completion-content">
        <p>您已成功完成网络联通性测试！</p>
        <p>✅ PC1 已执行 ping 192.168.0.11</p>
        <p>✅ PC2 已执行 ping 8.8.8.8</p>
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

<script setup>
import Game3 from '@/components/GameDialog/Game3.vue';
import { ref, nextTick, onMounted, onUnmounted } from 'vue';
import 'aframe';
import { useRouter } from 'vue-router'
import { useTimeStore } from '@/stores/time'


const timeStore = useTimeStore()

const router = useRouter()
// PC1 状态
const showPC1Modal = ref(false);
const pc1DisplayLines = ref([]);
const pc1CurrentInput = ref('');
const pc1ShowPrompt = ref(true);
const pc1IsExecuting = ref(false);
const pc1CmdContent = ref(null);
const pc1CmdInput = ref(null);

// PC2 状态
const showPC2Modal = ref(false);
const pc2DisplayLines = ref([]);
const pc2CurrentInput = ref('');
const pc2ShowPrompt = ref(true);
const pc2IsExecuting = ref(false);
const pc2CmdContent = ref(null);
const pc2CmdInput = ref(null);
const showCompletionDialog = ref(false);
const pc1HasPinged192168011 = ref(false);
const pc2HasPinged8888 = ref(false);

onUnmounted(() => {
  if (timeStore.running) {
    // 手动清 interval，不改 startTime / endTime / running
    window.clearInterval(timeStore.timerId)
    timeStore.timerId = null
  }
})
function checkCompletion() {
   delay(2000).then(() => {
  if (pc1HasPinged192168011.value && pc2HasPinged8888.value && !showCompletionDialog.value) {
    showCompletionDialog.value = true;
  }
   });
}

function showPingSimulator(pcType) {
  // 如果游戏已完成，禁止打开命令行


  if (pcType === 'pc1') {
    showPC1Modal.value = true;
    pc1DisplayLines.value = [''];
    pc1ShowPrompt.value = true;
    pc1CurrentInput.value = '';
    pc1IsExecuting.value = false;
    
    nextTick(() => {
      if (pc1CmdInput.value) {
        pc1CmdInput.value.focus();
      }
    });
  } else if (pcType === 'pc2') {
    showPC2Modal.value = true;
    pc2DisplayLines.value = [''];
    pc2ShowPrompt.value = true;
    pc2CurrentInput.value = '';
    pc2IsExecuting.value = false;
    
    nextTick(() => {
      if (pc2CmdInput.value) {
        pc2CmdInput.value.focus();
      }
    });
  }
}

async function executePC1Command() {
  if (pc1IsExecuting.value || !pc1CurrentInput.value.trim()) return;
  
  const command = pc1CurrentInput.value.trim();
  
  pc1DisplayLines.value.push(`C:\\Users\\Administrator>${command}`);
  
  if (command.toLowerCase() === 'ping') {
    // Return ping usage help
    const pingUsage = `用法: ping [-t] [-a] [-n count] [-l size] [-f] [-i TTL] [-v TOS]
            [-r count] [-s count] [[-j host-list] | [-k host-list]]
            [-w timeout] [-R] [-S srcaddr] [-c compartment] [-p]
            [-4] [-6] target_name

选项:
    -t             Ping 指定的主机，直到停止。
                   若要查看统计信息并继续操作，请键入 Ctrl+Break；
                   若要停止，请键入 Ctrl+C。
    -a             将地址解析为主机名。
    -n count       要发送的回显请求数。
    -l size        发送缓冲区大小。
    -f             在数据包中设置"不分段"标记(仅适用于 IPv4)。
    -i TTL         生存时间。
    -v TOS         服务类型(仅适用于 IPv4。该设置已被弃用，
                   对 IP 标头中的服务类型字段没有任何
                   影响)。
    -r count       记录计数跃点的路由(仅适用于 IPv4)。
    -s count       计数跃点的时间戳(仅适用于 IPv4)。
    -j host-list   与主机列表一起使用的松散源路由(仅适用于 IPv4)。
    -k host-list    与主机列表一起使用的严格源路由(仅适用于 IPv4)。
    -w timeout     等待每次回复的超时时间(毫秒)。
    -R             同样使用路由标头测试反向路由(仅适用于 IPv6)。
                   根据 RFC 5095，已弃用此路由标头。
                   如果使用此标头，某些系统可能丢弃
                   回显请求。
    -S srcaddr     要使用的源地址。
    -c compartment 路由隔离舱标识符。
    -p             Ping Hyper-V 网络虚拟化提供程序地址。
    -4             强制使用 IPv4。
    -6             强制使用 IPv6。`;
    
    pingUsage.split('\n').forEach(line => {
      pc1DisplayLines.value.push(line);
    });
    addPC1NewPrompt();
  } else if (command.toLowerCase() === 'tracert') {
    // Return tracert usage help
    const tracertUsage = 
    `用法: tracert [-d] [-h maximum_hops] [-j host-list] [-w timeout] 
         [-R] [-S srcaddr] [-4] [-6] target_name
                                                                      
选项: 
    -d                 不将地址解析成主机名。
    -h maximum_hops    搜索目标的最大跃点数。
    -j host-list       与主机列表一起的松散源路由(仅适用于 IPv4)。
    -w timeout         等待每个回复的超时时间(以毫秒为单位)。
    -R                 跟踪往返行程路径(仅适用于 IPv6)。
    -S srcaddr         要使用的源地址(仅适用于 IPv6)。
    -4                 强制使用 IPv4。
    -6                 强制使用 IPv6。`;
    
    tracertUsage.split('\n').forEach(line => {
      pc1DisplayLines.value.push(line);
    });
    addPC1NewPrompt();
  } else if (command.toLowerCase() === 'ipconfig /all') {
    // Return ipconfig /all output
    const ipconfigOutput = `Windows IP 配置                                                                                                         
                                                                                                                        
   主机名  . . . . . . . . . . . . . : 小七                                                                             
   主 DNS 后缀 . . . . . . . . . . . :                                                                                  
   节点类型  . . . . . . . . . . . . : 混合                                                                             
   IP 路由已启用 . . . . . . . . . . : 否                                                                               
   WINS 代理已启用 . . . . . . . . . : 否                                                                               
                                                                                                                        
无线局域网适配器 WLAN 3:                                                                                                
                                                                                                                        
   媒体状态  . . . . . . . . . . . . : 媒体已断开连接                                                                   
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Intel(R) Wi-Fi 7 BE200 320MHz #3                                                 
   物理地址. . . . . . . . . . . . . : 24-EB-16-9E-CE-43                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是                                                                               
                                                                                                                        
无线局域网适配器 WLAN 5:                                                                                                
                                                                                                                        
   媒体状态  . . . . . . . . . . . . : 媒体已断开连接                                                                   
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Intel(R) Wi-Fi 7 BE200 320MHz #5                                                 
   物理地址. . . . . . . . . . . . . : 26-EB-16-9E-CE-42                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是                                                                               
                                                                                                                        
无线局域网适配器 WLAN:                                                                                                  
                                                                                                                        
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Intel(R) Wi-Fi 7 BE200 320MHz                                                    
   物理地址. . . . . . . . . . . . . : 24-EB-16-9E-CE-42                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是                                                                               
   本地链接 IPv6 地址. . . . . . . . : fe80::3f73:bf56:8e71:8c98%8(首选)                                                
   IPv4 地址 . . . . . . . . . . . . : 10.3.67.136(首选)                                                                
   子网掩码  . . . . . . . . . . . . : 255.255.240.0                                                                    
   获得租约的时间  . . . . . . . . . : 2025年9月20日 10:55:35                                                           
   租约过期的时间  . . . . . . . . . : 2025年9月20日 16:17:50                                                           
   默认网关. . . . . . . . . . . . . : 10.3.64.1                                                                        
   DHCP 服务器 . . . . . . . . . . . : 10.3.64.3                                                                        
   DHCPv6 IAID . . . . . . . . . . . : 103082774                                                                        
   DHCPv6 客户端 DUID  . . . . . . . : 00-01-00-01-2F-86-C1-7B-3C-18-A0-22-D1-35                                        
   DNS 服务器  . . . . . . . . . . . : 211.140.13.188                                                                   
                                       211.140.188.188                                                                  
   TCPIP 上的 NetBIOS  . . . . . . . : 已启用                                                                           
                                                                                                                        
以太网适配器 蓝牙网络连接:                                                                                              
                                                                                                                        
   媒体状态  . . . . . . . . . . . . : 媒体已断开连接                                                                   
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Bluetooth Device (Personal Area Network)                                         
   物理地址. . . . . . . . . . . . . : 24-EB-16-9E-CE-46                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是`;
    
    ipconfigOutput.split('\n').forEach(line => {
      pc1DisplayLines.value.push(line);
    });
    addPC1NewPrompt();
  } else if (command.toLowerCase().startsWith('ping ')) {
    const ip = command.split(' ')[1];
    if (ip) {
        if (ip === '192.168.0.11') {
            pc1HasPinged192168011.value = true;
        }
      await executePC1PingCommand(ip);
      checkCompletion();
    } else {
      pc1DisplayLines.value.push('请指定要 ping 的主机名或 IP 地址。');
      addPC1NewPrompt();
    }
  } else {
    pc1DisplayLines.value.push(`'${command.split(' ')[0]}' 不是内部或外部命令，也不是可运行的程序`);
    pc1DisplayLines.value.push('或批处理文件。');
    addPC1NewPrompt();
  }
  
  pc1CurrentInput.value = '';
  scrollPC1ToBottom();
}

async function executePC2Command() {
  if (pc2IsExecuting.value || !pc2CurrentInput.value.trim()) return;
  
  const command = pc2CurrentInput.value.trim();
  
  pc2DisplayLines.value.push(`C:\\Users\\Administrator>${command}`);
  
  if (command.toLowerCase() === 'ping') {
    // Return ping usage help
    const pingUsage = `用法: ping [-t] [-a] [-n count] [-l size] [-f] [-i TTL] [-v TOS]
            [-r count] [-s count] [[-j host-list] | [-k host-list]]
            [-w timeout] [-R] [-S srcaddr] [-c compartment] [-p]
            [-4] [-6] target_name

选项:
    -t             Ping 指定的主机，直到停止。
                   若要查看统计信息并继续操作，请键入 Ctrl+Break；
                   若要停止，请键入 Ctrl+C。
    -a             将地址解析为主机名。
    -n count       要发送的回显请求数。
    -l size        发送缓冲区大小。
    -f             在数据包中设置"不分段"标记(仅适用于 IPv4)。
    -i TTL         生存时间。
    -v TOS         服务类型(仅适用于 IPv4。该设置已被弃用，
                   对 IP 标头中的服务类型字段没有任何
                   影响)。
    -r count       记录计数跃点的路由(仅适用于 IPv4)。
    -s count       计数跃点的时间戳(仅适用于 IPv4)。
    -j host-list   与主机列表一起使用的松散源路由(仅适用于 IPv4)。
    -k host-list    与主机列表一起使用的严格源路由(仅适用于 IPv4)。
    -w timeout     等待每次回复的超时时间(毫秒)。
    -R             同样使用路由标头测试反向路由(仅适用于 IPv6)。
                   根据 RFC 5095，已弃用此路由标头。
                   如果使用此标头，某些系统可能丢弃
                   回显请求。
    -S srcaddr     要使用的源地址。
    -c compartment 路由隔离舱标识符。
    -p             Ping Hyper-V 网络虚拟化提供程序地址。
    -4             强制使用 IPv4。
    -6             强制使用 IPv6。`;
    
    pingUsage.split('\n').forEach(line => {
      pc2DisplayLines.value.push(line);
    });
    addPC2NewPrompt();
  } else if (command.toLowerCase() === 'tracert') {
    // Return tracert usage help
    const tracertUsage = 
    `用法: tracert [-d] [-h maximum_hops] [-j host-list] [-w timeout] 
         [-R] [-S srcaddr] [-4] [-6] target_name
                                                                      
选项:
    -d                 不将地址解析成主机名。
    -h maximum_hops    搜索目标的最大跃点数。
    -j host-list       与主机列表一起的松散源路由(仅适用于 IPv4)。
    -w timeout         等待每个回复的超时时间(以毫秒为单位)。
    -R                 跟踪往返行程路径(仅适用于 IPv6)。
    -S srcaddr         要使用的源地址(仅适用于 IPv6)。
    -4                 强制使用 IPv4。
    -6                 强制使用 IPv6。`;
    
    tracertUsage.split('\n').forEach(line => {
      pc2DisplayLines.value.push(line);
    });
    addPC2NewPrompt();
  } else if (command.toLowerCase() === 'ipconfig /all') {
    // Return ipconfig /all output
    const ipconfigOutput = `Windows IP 配置                                                                                                         
                                                                                                                        
   主机名  . . . . . . . . . . . . . : 小七                                                                             
   主 DNS 后缀 . . . . . . . . . . . :                                                                                  
   节点类型  . . . . . . . . . . . . : 混合                                                                             
   IP 路由已启用 . . . . . . . . . . : 否                                                                               
   WINS 代理已启用 . . . . . . . . . : 否                                                                               
                                                                                                                        
无线局域网适配器 WLAN 3:                                                                                                
                                                                                                                        
   媒体状态  . . . . . . . . . . . . : 媒体已断开连接                                                                   
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Intel(R) Wi-Fi 7 BE200 320MHz #3                                                 
   物理地址. . . . . . . . . . . . . : 24-EB-16-9E-CE-43                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是                                                                               
                                                                                                                        
无线局域网适配器 WLAN 5:                                                                                                
                                                                                                                        
   媒体状态  . . . . . . . . . . . . : 媒体已断开连接                                                                   
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Intel(R) Wi-Fi 7 BE200 320MHz #5                                                 
   物理地址. . . . . . . . . . . . . : 26-EB-16-9E-CE-42                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是                                                                               
                                                                                                                        
无线局域网适配器 WLAN:                                                                                                  
                                                                                                                        
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Intel(R) Wi-Fi 7 BE200 320MHz                                                    
   物理地址. . . . . . . . . . . . . : 24-EB-16-9E-CE-42                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是                                                                               
   本地链接 IPv6 地址. . . . . . . . : fe80::3f73:bf56:8e71:8c98%8(首选)                                                
   IPv4 地址 . . . . . . . . . . . . : 10.3.67.136(首选)                                                                
   子网掩码  . . . . . . . . . . . . : 255.255.240.0                                                                    
   获得租约的时间  . . . . . . . . . : 2025年9月20日 10:55:35                                                           
   租约过期的时间  . . . . . . . . . : 2025年9月20日 16:17:50                                                           
   默认网关. . . . . . . . . . . . . : 10.3.64.1                                                                        
   DHCP 服务器 . . . . . . . . . . . : 10.3.64.3                                                                        
   DHCPv6 IAID . . . . . . . . . . . : 103082774                                                                        
   DHCPv6 客户端 DUID  . . . . . . . : 00-01-00-01-2F-86-C1-7B-3C-18-A0-22-D1-35                                        
   DNS 服务器  . . . . . . . . . . . : 211.140.13.188                                                                   
                                       211.140.188.188                                                                  
   TCPIP 上的 NetBIOS  . . . . . . . : 已启用                                                                           
                                                                                                                        
以太网适配器 蓝牙网络连接:                                                                                              
                                                                                                                        
   媒体状态  . . . . . . . . . . . . : 媒体已断开连接                                                                   
   连接特定的 DNS 后缀 . . . . . . . :                                                                                  
   描述. . . . . . . . . . . . . . . : Bluetooth Device (Personal Area Network)                                         
   物理地址. . . . . . . . . . . . . : 24-EB-16-9E-CE-46                                                                
   DHCP 已启用 . . . . . . . . . . . : 是                                                                               
   自动配置已启用. . . . . . . . . . : 是`;
    
    ipconfigOutput.split('\n').forEach(line => {
      pc2DisplayLines.value.push(line);
    });
    addPC2NewPrompt();
  } else if (command.toLowerCase().startsWith('ping ')) {
    const ip = command.split(' ')[1];
    if (ip) {
      if (ip === '8.8.8.8') {
        if(pc1HasPinged192168011.value){
          pc2HasPinged8888.value = true;
        }
        else{
          pc2DisplayLines.value.push('请先在 PC1中输入ping 192.168.0.11');
          addPC2NewPrompt();
          pc2CurrentInput.value = '';
          return;
        }
      }
      await executePC2PingCommand(ip);
      checkCompletion();
    } else {
      pc2DisplayLines.value.push('请指定要 ping 的主机名或 IP 地址。');
      addPC2NewPrompt();
    }
  } else {
    pc2DisplayLines.value.push(`'${command.split(' ')[0]}' 不是内部或外部命令，也不是可运行的程序`);
    pc2DisplayLines.value.push('或批处理文件。');
    addPC2NewPrompt();
  }
  
  pc2CurrentInput.value = '';
  scrollPC2ToBottom();
}

async function executePC1PingCommand(ip) {
  pc1IsExecuting.value = true;
  pc1ShowPrompt.value = false;
  
  pc1DisplayLines.value.push('');
  pc1DisplayLines.value.push(`正在 Ping ${ip} 具有 32 字节的数据:`);
  scrollPC1ToBottom();
  
  await delay(1500);
  
  const replies = [
    `来自 ${ip} 的回复: 无法访问目标主机。`,
    `来自 ${ip} 的回复: 无法访问目标主机。`,
    `来自 ${ip} 的回复: 无法访问目标主机。`,
    `来自 ${ip} 的回复: 无法访问目标主机。`
  ];
  
  for (const reply of replies) {
    pc1DisplayLines.value.push(reply);
    scrollPC1ToBottom();
    await delay(1500);
  }
  
  await delay(1500);
  pc1DisplayLines.value.push('');
  pc1DisplayLines.value.push(`${ip} 的 Ping 统计信息:`);
  pc1DisplayLines.value.push('    数据包: 已发送 = 4，已接收 = 0，丢失 = 4 (100% 丢失)，');
  
  pc1IsExecuting.value = false;
  addPC1NewPrompt();
  scrollPC1ToBottom();
}

async function executePC2PingCommand(ip) {
  pc2IsExecuting.value = true;
  pc2ShowPrompt.value = false;
  
  pc2DisplayLines.value.push('');
  pc2DisplayLines.value.push(`正在 Ping ${ip} 具有 32 字节的数据:`);
  scrollPC2ToBottom();
  
  await delay(1500);
  
  const replies = [
    `来自 ${ip} 的回复: 字节=32 时间=37ms TTL=112`,
    `来自 ${ip} 的回复: 字节=32 时间=34ms TTL=112`,
    `来自 ${ip} 的回复: 字节=32 时间=34ms TTL=112`,
    `来自 ${ip} 的回复: 字节=32 时间=34ms TTL=112`
  ];
  
  for (const reply of replies) {
    pc2DisplayLines.value.push(reply);
    scrollPC2ToBottom();
    await delay(1500);
  }
  
  await delay(1500);
  pc2DisplayLines.value.push('');
  pc2DisplayLines.value.push(`${ip} 的 Ping 统计信息:`);
  pc2DisplayLines.value.push('    数据包: 已发送 = 4，已接收 = 4，丢失 = 0 (0% 丢失)，');
  pc2DisplayLines.value.push('往返行程的估计时间(以毫秒为单位):');
  pc2DisplayLines.value.push('    最短 = 34ms，最长 = 37ms，平均 = 34ms');
  
  pc2IsExecuting.value = false;
  addPC2NewPrompt();
  scrollPC2ToBottom();
}

// PC1 辅助函数
function addPC1NewPrompt() {
  pc1DisplayLines.value.push('');
  pc1ShowPrompt.value = true;
  
  nextTick(() => {
    if (pc1CmdInput.value) {
      pc1CmdInput.value.focus();
    }
  });
}

function scrollPC1ToBottom() {
  nextTick(() => {
    if (pc1CmdContent.value) {
      pc1CmdContent.value.scrollTop = pc1CmdContent.value.scrollHeight;
    }
  });
}

function closePC1Modal() {
  showPC1Modal.value = false;
}

function addPC2NewPrompt() {
  pc2DisplayLines.value.push('');
  pc2ShowPrompt.value = true;
  
  nextTick(() => {
    if (pc2CmdInput.value) {
      pc2CmdInput.value.focus();
    }
  });
}

function scrollPC2ToBottom() {
  nextTick(() => {
    if (pc2CmdContent.value) {
      pc2CmdContent.value.scrollTop = pc2CmdContent.value.scrollHeight;
    }
  });
}

function closePC2Modal() {
  showPC2Modal.value = false;
}

function delay(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

function goToNextLevel() {
  router.push('/home/sceneFour')
}
</script>

<style scoped>
.classroom-container {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* 新增命令提示符样式 */
.cmd-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.cmd-window {
  width: 80%;
  max-width: 800px;
  height: 70%;
  background-color: #000000;
  border: 2px solid #808080;
  border-radius: 0;
  font-family: 'Consolas', 'Courier New', monospace;
  display: flex;
  flex-direction: column;
}

.cmd-header {
  background-color: #000080;
  color: white;
  padding: 5px 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.cmd-title {
  font-weight: normal;
}

.cmd-close {
  background: none;
  border: none;
  color: white;
  font-size: 18px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cmd-close:hover {
  background-color: #ff0000;
}

.cmd-content {
  flex: 1;
  padding: 10px;
  background-color: #000000;
  color: #ffffff;
  font-size: 14px;
  line-height: 1.2;
  overflow-y: auto;
  white-space: pre-wrap;
}

.cmd-line {
  margin: 0;
  padding: 0;
  min-height: 1.2em;
}

.cmd-input-line {
  display: flex;
  align-items: center;
  margin-top: 0;
}

.cmd-prompt {
  color: #ffffff;
  margin-right: 0;
}

.cmd-input {
  background: transparent;
  border: none;
  color: #ffffff;
  font-family: inherit;
  font-size: inherit;
  outline: none;
  flex: 1;
  margin-left: 0;
  padding: 0;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

/* 滚动条样式 */
.cmd-content::-webkit-scrollbar {
  width: 12px;
}

.cmd-content::-webkit-scrollbar-track {
  background: #000000;
}

.cmd-content::-webkit-scrollbar-thumb {
  background: #808080;
  border-radius: 0;
}

.cmd-content::-webkit-scrollbar-thumb:hover {
  background: #a0a0a0;
}
.completion-content{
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
