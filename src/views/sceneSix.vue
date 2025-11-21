<template>
  <Game6/>
  <div class="level-timer">⏱ 已用时：{{ timeStore.formattedDuration}} 秒</div>
  <!-- 桌面切换按钮 -->
  <div class="desktop-switch">
    <button 
      @click="currentDesktop = 'pc1'" 
      :class="{ active: currentDesktop === 'pc1' }"
      class="switch-btn"
    >
      PC1 桌面
    </button>
    <button 
      @click="currentDesktop = 'pc2'" 
      :class="{ active: currentDesktop === 'pc2' }"
      class="switch-btn"
    >
      PC2 桌面
    </button>
  </div>

  <!-- PC1 桌面 -->
  <div class="image-container" v-show="currentDesktop === 'pc1'">
    <img src="@/assets/images/background.jpg" alt="Full Screen Image" class="full-screen-image">
    
    <!-- 添加Wireshark图标 -->
    <img src="@/assets/images/wireshark.png" alt="wireshark" class="wireshark-image" @click="openWiresharkModal">
    <div class="wireshark-text">wireshark</div>
    
    <img src="@/assets/images/CLI.png" alt="CLI" class="CLI-image" @click="openPC1Modal">
    <div class="CLI-text">PC1 命令提示符</div>

    <!-- PC1 命令行窗口 -->
    <div v-if="showPC1Modal" class="cmd-modal-overlay">
      <div class="cmd-window" @click.stop>
        <div class="cmd-header">
          <span class="cmd-title">PC1 命令提示符</span>
          <button class="cmd-close" @click="closePC1Modal">×</button>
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
  </div>

  <!-- PC2 桌面 -->
  <div class="image-container" v-show="currentDesktop === 'pc2'">
    <img src="@/assets/images/background1.jpg" alt="Full Screen Image" class="full-screen-image">
    <img src="@/assets/images/CLI.png" alt="CLI" class="CLI-image" @click="openPC2Modal">
    <div class="CLI-text">PC2 命令提示符</div>

    <!-- PC2 命令行窗口 -->
    <div v-if="showPC2Modal" class="cmd-modal-overlay">
      <div class="cmd-window" @click.stop>
        <div class="cmd-header">
          <span class="cmd-title">PC2 命令提示符</span>
          <button class="cmd-close" @click="closePC2Modal">×</button>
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
  </div>

  <!-- 添加Wireshark全屏对话框 -->
  <el-dialog
    v-model="showWiresharkModal"
    :fullscreen="true"
    :show-close="false"
    class="wireshark-dialog"
  >
    <div class="wireshark-container">
      <div class="wireshark-titlebar">
        <div class="titlebar-left">
          <img src="@/assets/images/wireshark.png" alt="icon" class="titlebar-icon">
          <span class="titlebar-title">{{ showWLANDetail ? 'Capturing from WLAN 5' : 'The Wireshark Network Analyzer' }}</span>
        </div>
        <div class="titlebar-controls">
          <el-icon class="control-btn minimize"><Minus /></el-icon>
          <el-icon class="control-btn maximize"><CopyDocument /></el-icon>
          <el-icon class="control-btn close" @click="closeWiresharkModal"><Close /></el-icon>
        </div>
      </div>

      <div class="wireshark-menubar">
        <span class="menu-item">文件(F)</span>
        <span class="menu-item">编辑(E)</span>
        <span class="menu-item">视图(V)</span>
        <span class="menu-item">转到(G)</span>
        <span class="menu-item" @click="handleCaptureMenuClick">捕获(C)</span>
        <span class="menu-item">分析(A)</span>
        <span class="menu-item">统计(S)</span>
        <span class="menu-item">电话(T)</span>
        <span class="menu-item">无线(W)</span>
        <span class="menu-item">工具(T)</span>
        <span class="menu-item">帮助(H)</span>
      </div>

      <div class="wireshark-toolbar">
        <el-icon class="toolbar-icon"><Document /></el-icon>
        <el-icon class="toolbar-icon"><FolderOpened /></el-icon>
        <el-icon class="toolbar-icon"><Download /></el-icon>
        <el-icon class="toolbar-icon"><CircleClose /></el-icon>
        <el-icon class="toolbar-icon"><RefreshRight /></el-icon>
        <div class="toolbar-divider"></div>
        <el-icon class="toolbar-icon"><Folder /></el-icon>
        <el-icon class="toolbar-icon"><Document /></el-icon>
        <el-icon class="toolbar-icon"><Delete /></el-icon>
        <el-icon class="toolbar-icon"><Printer /></el-icon>
        <div class="toolbar-divider"></div>
        <el-icon class="toolbar-icon"><Search /></el-icon>
        <el-icon class="toolbar-icon"><Back /></el-icon>
        <el-icon class="toolbar-icon"><Right /></el-icon>
        <el-icon class="toolbar-icon"><Top /></el-icon>
        <el-icon class="toolbar-icon"><Bottom /></el-icon>
        <el-icon class="toolbar-icon"><CaretTop /></el-icon>
        <el-icon class="toolbar-icon"><CaretBottom /></el-icon>
        <el-icon class="toolbar-icon"><Tickets /></el-icon>
        <el-icon class="toolbar-icon"><Menu /></el-icon>
        <div class="toolbar-divider"></div>
        <el-icon class="toolbar-icon"><ZoomIn /></el-icon>
        <el-icon class="toolbar-icon"><ZoomOut /></el-icon>
        <el-icon class="toolbar-icon"><FullScreen /></el-icon>
        <el-icon class="toolbar-icon"><Grid /></el-icon>
        <el-icon class="toolbar-icon"><Operation /></el-icon>
      </div>

      <div class="wireshark-filterbar">
        <el-icon class="filter-icon"><Filter /></el-icon>
        <el-input
          class="filter-input"
          placeholder="应用显示过滤器... <Ctrl+/>"
        />
        <el-icon class="filter-action"><Right /></el-icon>
        <el-icon class="filter-action"><Plus /></el-icon>
      </div>

      <div class="wireshark-content">
        <div v-if="!showWLANDetail" class="welcome-section">
          <div class="welcome-badge">Welcome to Wireshark</div>
          
          <div class="capture-section">
            <h3 class="section-title">捕获</h3>
            <div class="capture-info">...使用这个过滤器:</div>
            <div class="interface-selector">
              <el-icon class="interface-icon"><Connection /></el-icon>
              <span>输入捕获过滤器 ...</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              <button class="show-all-btn">显示所有接口</button>
            </div>

            <div class="interface-list">
              <div 
                v-for="(iface, index) in interfaces" 
                :key="index"
                class="interface-row"
                @click="handleInterfaceClick(iface.name)"
              >
                <el-icon class="interface-status"><Connection /></el-icon>
                <div class="interface-name">{{ iface.name }}</div>
                <canvas 
                  :ref="el => { if (el) canvasRefs[index] = el }"
                  class="interface-canvas"
                  width="800"
                  height="40"
                ></canvas>
              </div>

              <div class="interface-row">
                <el-icon class="interface-status"><Connection /></el-icon>
                <div class="interface-name">Event Tracing for Windows (ETW) reader: etwdump</div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="packet-capture-view">
          <div class="packet-table-container">
            <table class="packet-table">
              <thead>
                <tr>
                  <th class="col-no">No.</th>
                  <th class="col-time">Time</th>
                  <th class="col-source">Source</th>
                  <th class="col-destination">Destination</th>
                  <th class="col-protocol">Protocol</th>
                  <th class="col-length">Length</th>
                  <th class="col-info">Info</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="packet in capturedPackets" :key="packet.no">
                  <td class="col-no">{{ packet.no }}</td>
                  <td class="col-time">{{ packet.time }}</td>
                  <td class="col-source">{{ packet.source }}</td>
                  <td class="col-destination">{{ packet.destination }}</td>
                  <td class="col-protocol">{{ packet.protocol }}</td>
                  <td class="col-length">{{ packet.length }}</td>
                  <td class="col-info">{{ packet.info }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          
          <div class="packet-details-container">
            <div class="packet-detail-panel">
              <div class="panel-content">
                <!-- Packet details will appear here -->
              </div>
            </div>
            <div class="packet-hex-panel">
              <div class="panel-content">
                <!-- Hex dump will appear here -->
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="wireshark-statusbar">
        <span class="status-text">已准备好加载或捕获</span>
        <span class="status-right">无分组</span>
        <span class="status-profile">配置: Default</span>
      </div>
    </div>
  </el-dialog>

  <!-- 修改捕获确认对话框，显示命令完成状态 -->
  <el-dialog
    v-model="showCaptureDialog"
    title="开始捕获"
    width="500px"
    :close-on-click-modal="false"
  >
    <div class="capture-requirements">
      <p style="font-size: 16px; margin-bottom: 20px; font-weight: 600;">
        捕获已经开始，请在PC1和PC2上执行以下命令：
      </p>
      
      <div class="requirement-list">
        <div class="requirement-item" :class="{ completed: pc1PingDone }">
          <span class="requirement-status">{{ pc1PingDone ? '✅' : '⭕' }}</span>
          <span class="requirement-text">在PC1上运行 ping 192.168.0.11</span>
        </div>
        
        <div class="requirement-item" :class="{ completed: pc2TracertDone }">
          <span class="requirement-status">{{ pc2TracertDone ? '✅' : '⭕' }}</span>
          <span class="requirement-text">在PC2上执行 ipconfig /renew</span>
        </div>

        <!-- 添加第三个捕获条件：telnet命令 -->
        <div class="requirement-item" :class="{ completed: pc1TelnetDone }">
          <span class="requirement-status">{{ pc1TelnetDone ? '✅' : '⭕' }}</span>
          <span class="requirement-text">在PC1上运行 telnet 192.168.0.100</span>
        </div>
      </div>
      
      <div v-if="!canStartCapture" class="warning-message">
        ⚠️ 请先完成所有命令后再查看捕获结果
      </div>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="showCaptureDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="startRealCapture"
          :disabled="!canStartCapture"
        >
          查看捕获结果
        </el-button>
      </span>
    </template>
  </el-dialog>


  <!-- 更新完成对话框，包含Wireshark操作 -->
  <el-dialog
    v-model="showCompletionDialog"
    title="🎉 恭喜完成！"
    width="45%"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
  >
    <div class="completion-content">
      <p>您已成功完成抓包实验！</p>
      <p>✅ 已启动Wireshark抓包工具并选择网络接口</p>
      <p>✅ 已在PC1的命令行中执行ping 192.168.0.11命令</p>
      <p>✅ 已在PC2的命令行中执行ipconfig /renew命令</p>
      <p>✅ 已在PC1的命令行中执行telnet 192.168.0.100命令</p>
      <p>⏱ 通关时间为 {{ timeStore.formattedDuration }} 分钟</p>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <button @click="goToNextLevel" class="next-level-btn">
          下一关 🚀
        </button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import Game6 from '@/components/GameDialog/Game6.vue';
import { ref, nextTick, onUnmounted, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Close, Minus, CopyDocument, Document, FolderOpened, Download,
  CircleClose, RefreshRight, Folder, Delete, Printer, Search,
  Back, Right, Top, Bottom, CaretTop, CaretBottom, Tickets,
  Menu, ZoomIn, ZoomOut, FullScreen, Grid, Operation, Filter,
  Plus, Connection, ArrowDown
} from '@element-plus/icons-vue'
import { useTimeStore } from '@/stores/time'
import api from '@/api/api.js'
// 从 localStorage 获取用户ID
const currentUserId = ref(null)

// 组件挂载时获取用户ID
onMounted(() => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    try {
      const userInfo = JSON.parse(userInfoStr)
      // 确保id是数字类型
      currentUserId.value = Number(userInfo.id) || null
      console.log('获取到用户ID:', currentUserId.value)
    } catch (error) {
      console.error('解析用户信息失败:', error)
    }
  } else {
    console.warn('未找到用户信息，请先登录')
  }
})

const timeStore = useTimeStore()
onUnmounted(() => {
  if (timeStore.running) {
    // 手动清 interval，不改 startTime / endTime / running
    window.clearInterval(timeStore.timerId)
    timeStore.timerId = null
  }
})

const router = useRouter()

// 桌面切换状态
const currentDesktop = ref('pc1')

// PC1 状态
const showPC1Modal = ref(false)
const pc1DisplayLines = ref([])
const pc1CurrentInput = ref("")
const pc1ShowPrompt = ref(true)
const pc1IsExecuting = ref(false)
const pc1CmdContent = ref(null)
const pc1CmdInput = ref(null)

// PC2 状态
const showPC2Modal = ref(false)
const pc2DisplayLines = ref([])
const pc2CurrentInput = ref("")
const pc2ShowPrompt = ref(true)
const pc2IsExecuting = ref(false)
const pc2CmdContent = ref(null)
const pc2CmdInput = ref(null)

const showWiresharkModal = ref(false)
const showWLANDetail = ref(false)
const interfaces = ref([
  { name: '本地连接* 10', type: 'line' },
  { name: '本地连接* 9', type: 'line' },
  { name: '本地连接* 8', type: 'line' },
  { name: '蓝牙网络连接', type: 'line' },
  { name: 'WLAN', type: 'wave' },
  { name: 'VMware Network Adapter VMnet8', type: 'wave' },
  { name: 'VMware Network Adapter VMnet1', type: 'wave' },
  { name: '本地连接*2', type: 'line' },
  { name: '本地连接*1', type: 'line' },
  { name: 'Adapter for loopback traffic capture', type: 'wave' },
  { name: '以太网 2', type: 'line' },
  { name: '以太网', type: 'line' }
])
const canvasRefs = ref([])
const intervalId = ref(null)
const currentProgress = ref(0)
const wavePatterns = ref([])

// 任务完成状态追踪
const pc1PingDone = ref(false)
const pc1NetstatDone = ref(false)
const pc2TracertDone = ref(false)
const pc1TelnetDone = ref(false)



const showCompletionDialog = ref(false)

const showCaptureDialog = ref(false)
const capturedPackets = ref([])
const captureIntervalId = ref(null)
const packetNumber = ref(1)

function drawTrafficLine(ctx, width, height, progress, type, interfaceIndex) {
  ctx.clearRect(0, 0, width, height)
  ctx.strokeStyle = '#4a9eff'
  ctx.lineWidth = 1.5
  ctx.beginPath()
  
  const centerY = height / 2
  
  if (type === 'line') {
    ctx.moveTo(0, centerY)
    ctx.lineTo(progress, centerY)
  } else {
    if (!wavePatterns.value[interfaceIndex] || wavePatterns.value[interfaceIndex].length < progress / 5) {
      if (!wavePatterns.value[interfaceIndex]) {
        wavePatterns.value[interfaceIndex] = []
      }
      while (wavePatterns.value[interfaceIndex].length < progress / 5 + 20) {
        wavePatterns.value[interfaceIndex].push(Math.random() * 20 - 10)
      }
    }
    
    ctx.moveTo(0, centerY)
    for (let x = 0; x < progress; x += 5) {
      const patternIndex = Math.floor(x / 5)
      const y = centerY + (wavePatterns.value[interfaceIndex][patternIndex] || 0)
      ctx.lineTo(x, y)
    }
  }
  
  ctx.stroke()
}

function animate() {
  if (!showWiresharkModal.value) return
  
  canvasRefs.value.forEach((canvas, index) => {
    if (canvas && interfaces.value[index]) {
      const ctx = canvas.getContext('2d')
      const width = canvas.width
      const height = canvas.height
      const type = interfaces.value[index].type
      
      drawTrafficLine(ctx, width, height, currentProgress.value, type, index)
    }
  })
  
  currentProgress.value += 5
  
  if (currentProgress.value > 800) {
    currentProgress.value = 800
  }
}

function openWiresharkModal() {
  showWiresharkModal.value = true
  showWLANDetail.value = false
  currentProgress.value = 0
  wavePatterns.value = []
  
  setTimeout(() => {
    intervalId.value = setInterval(animate, 1000)
  }, 100)
}

function closeWiresharkModal() {
  showWiresharkModal.value = false
  if (intervalId.value) {
    clearInterval(intervalId.value)
    intervalId.value = null
  }
  if (captureIntervalId.value) {
    clearInterval(captureIntervalId.value)
    captureIntervalId.value = null
  }
}

function handleInterfaceClick(interfaceName) {
  if (interfaceName === 'WLAN') {
    showWLANDetail.value = true
  }
}

function handleCaptureMenuClick() {
  if (showWLANDetail.value) {
    showCaptureDialog.value = true
  }
}

function startRealCapture() {
  showCaptureDialog.value = false
  capturedPackets.value = []
  packetNumber.value = 1
  
  // 生成ICMP ping请求和超时数据包
  const icmpPackets = [
    { no: 1, time: '0.000000', source: '192.168.0.1', destination: '192.168.0.11', protocol: 'ICMP', length: 74, info: 'Echo (ping) request id=0x0001, seq=1/256, ttl=64' },
    { no: 2, time: '1.000123', source: '192.168.0.1', destination: '192.168.0.11', protocol: 'ICMP', length: 74, info: 'Echo (ping) request id=0x0001, seq=2/512, ttl=64' },
    { no: 3, time: '2.001045', source: '192.168.0.1', destination: '192.168.0.11', protocol: 'ICMP', length: 74, info: 'Echo (ping) request id=0x0001, seq=3/768, ttl=64' },
    { no: 4, time: '3.000987', source: '192.168.0.1', destination: '192.168.0.11', protocol: 'ICMP', length: 74, info: 'Echo (ping) request id=0x0001, seq=4/1024, ttl=64' }
  ]
  
  // 生成DHCP交互数据包 (Discover → Offer → Request → NAK)
  const dhcpPackets = [
    { no: 5, time: '5.123456', source: '0.0.0.0', destination: '255.255.255.255', protocol: 'DHCP', length: 342, info: 'DHCP Discover - Transaction ID 0x3d1d' },
    { no: 6, time: '5.234567', source: '192.168.0.1', destination: '192.168.0.100', protocol: 'DHCP', length: 342, info: 'DHCP Offer - Transaction ID 0x3d1d' },
    { no: 7, time: '5.345678', source: '0.0.0.0', destination: '255.255.255.255', protocol: 'DHCP', length: 342, info: 'DHCP Request - Transaction ID 0x3d1d' },
    { no: 8, time: '5.456789', source: '192.168.0.1', destination: '192.168.0.100', protocol: 'DHCP', length: 342, info: 'DHCP NAK - Transaction ID 0x3d1d (DHCP server rejected request)' }
  ]
  
  // 生成TCP三次握手尝试数据包 (telnet连接失败)
  const tcpPackets = [
    { no: 9, time: '7.100000', source: '192.168.0.1', destination: '192.168.0.100', protocol: 'TCP', length: 66, info: '12345 → 23 [SYN] Seq=0 Win=64240 Len=0 MSS=1460' },
    { no: 10, time: '8.110234', source: '192.168.0.1', destination: '192.168.0.100', protocol: 'TCP', length: 66, info: '12345 → 23 [SYN] Seq=0 Win=64240 Len=0 MSS=1460 (retransmission)' },
    { no: 11, time: '10.120456', source: '192.168.0.1', destination: '192.168.0.100', protocol: 'TCP', length: 66, info: '12345 → 23 [SYN] Seq=0 Win=64240 Len=0 MSS=1460 (retransmission)' }
  ]
  
  // 合并所有数据包
  const allPackets = [...icmpPackets, ...dhcpPackets, ...tcpPackets]
  
  // 每0.8秒添加一个数据包
  let index = 0
  captureIntervalId.value = setInterval(() => {
    if (index >= allPackets.length) {
      clearInterval(captureIntervalId.value)
      return
    }
    
    capturedPackets.value.push(allPackets[index])
    index++
  }, 800)
    setTimeout(() => {
      showCompletionDialog.value = true
      timeStore.setEnd()
      saveLabTime()     

  }, 14000)
}

async function saveLabTime() {
  try {
    const timeData = {
      userId: currentUserId.value,
      durationMs: timeStore.duration
    }

    console.log('发送数据:', timeData)

    const response = await api.saveLabTime(timeData);

    console.log('保存结果:', response)
    if (!response) {
      throw new Error('登录失败：服务器未返回有效的用户信息');
    }
  } catch (error) {
    console.error('保存实验时间出错:', error)
    return false
  }
}


function goToNextLevel() {
  router.push("/home")
}

// PC1 命令执行
async function executePC1Command() {
  if (pc1IsExecuting.value || !pc1CurrentInput.value.trim()) return

  const command = pc1CurrentInput.value.trim()
  pc1DisplayLines.value.push(`C:\\Users\\Administrator>${command}`)

  const cmd = command.toLowerCase()

  if (cmd.startsWith('ping ')) {
    const target = command.split(' ')[1] || 'localhost'
    pc1IsExecuting.value = true
    pc1ShowPrompt.value = false

    await simulatePing(target, pc1DisplayLines)

    pc1PingDone.value = true

    pc1IsExecuting.value = false
    addPC1NewPrompt()
  } else if (cmd === 'netstat' || cmd === 'netstat -an') {
    const netstatOutput = `
活动连接

  协议  本地地址          外部地址        状态
  TCP   0.0.0.0:80        0.0.0.0:0       LISTENING
  TCP   0.0.0.0:443       0.0.0.0:0       LISTENING
  TCP   192.168.1.100:445 0.0.0.0:0       LISTENING`

    netstatOutput.split('\n').forEach(line => {
      pc1DisplayLines.value.push(line)
    })

    pc1NetstatDone.value = true

    addPC1NewPrompt()
  } 
  else if (cmd.startsWith('telnet ')) {
    const target = command.split(' ')[1] || ''
    pc1IsExecuting.value = true
    pc1ShowPrompt.value = false

    await simulateTelnet(target, pc1DisplayLines)

    pc1TelnetDone.value = true

    pc1IsExecuting.value = false
    addPC1NewPrompt()
  } 
  else {
    pc1DisplayLines.value.push(`'${command.split(' ')[0]}' 不是内部或外部命令`)
    addPC1NewPrompt()
  }

  pc1CurrentInput.value = ""
  scrollPC1ToBottom()
}

// PC2 命令执行
async function executePC2Command() {
  if (pc2IsExecuting.value || !pc2CurrentInput.value.trim()) return

  const command = pc2CurrentInput.value.trim()
  pc2DisplayLines.value.push(`C:\\Users\\Administrator>${command}`)

  const cmd = command.toLowerCase()

  if (cmd === 'ipconfig' || cmd === 'renew') {
    pc2IsExecuting.value = true
    pc2ShowPrompt.value = false

    await simulateIpconfigRenew(pc2DisplayLines)

    pc2TracertDone.value = true

    pc2IsExecuting.value = false
    addPC2NewPrompt()
  } else {
    pc2DisplayLines.value.push(`'${command.split(' ')[0]}' 不是内部或外部命令`)
    addPC2NewPrompt()
  }

  pc2CurrentInput.value = ""
  scrollPC2ToBottom()
}

// 模拟 ping 命令
async function simulatePing(target, displayLines) {
  displayLines.value.push(``)
  displayLines.value.push(`正在 Ping ${target} 具有 32 字节的数据:`)
  
  for (let i = 0; i < 4; i++) {
    await new Promise(resolve => setTimeout(resolve, 800))
    displayLines.value.push(`请求超时。`)
    scrollPC1ToBottom()
  }

  await new Promise(resolve => setTimeout(resolve, 500))
  displayLines.value.push(``)
  displayLines.value.push(`${target} 的 Ping 统计信息:`)
  displayLines.value.push(`    数据包: 已发送 = 4，已接收 = 0，丢失 = 4 (100% 丢失)`)
}

async function simulateIpconfigRenew(displayLines) {
  displayLines.value.push(``)
  displayLines.value.push(`Windows IP 配置`)
  displayLines.value.push(``)
  
  await new Promise(resolve => setTimeout(resolve, 1000))
  displayLines.value.push(`以太网适配器 本地连接:`)
  displayLines.value.push(``)
  scrollPC2ToBottom()
  
  await new Promise(resolve => setTimeout(resolve, 1500))
  displayLines.value.push(`   DHCP 已启用. . . . . . . . . . . . . : 是`)
  displayLines.value.push(`   自动配置 IPv4 地址  . . . . . . . . : 169.254.1.1`)
  displayLines.value.push(`   子网掩码  . . . . . . . . . . . . . : 255.255.0.0`)
  displayLines.value.push(`   默认网关. . . . . . . . . . . . . . :`)
  displayLines.value.push(``)
  scrollPC2ToBottom()
  
  await new Promise(resolve => setTimeout(resolve, 1000))
  displayLines.value.push(`无法续订适配器 本地连接 的 IP 地址租约: 发生了错误`)
}

// PC1 辅助函数
function addPC1NewPrompt() {
  pc1DisplayLines.value.push("")
  pc1ShowPrompt.value = true
  nextTick(() => {
    if (pc1CmdInput.value) {
      pc1CmdInput.value.focus()
    }
  })
}

function scrollPC1ToBottom() {
  nextTick(() => {
    if (pc1CmdContent.value) {
      pc1CmdContent.value.scrollTop = pc1CmdContent.value.scrollHeight
    }
  })
}

function openPC1Modal() {
  showPC1Modal.value = true
  pc1DisplayLines.value = ["Microsoft Windows [版本 10.0.19045.0]", "(c) Microsoft Corporation. 保留所有权利。", ""]
  pc1ShowPrompt.value = true
  pc1CurrentInput.value = ""
  pc1IsExecuting.value = false
  nextTick(() => {
    if (pc1CmdInput.value) {
      pc1CmdInput.value.focus()
    }
  })
}

function closePC1Modal() {
  showPC1Modal.value = false
}

// PC2 辅助函数
function addPC2NewPrompt() {
  pc2DisplayLines.value.push("")
  pc2ShowPrompt.value = true
  nextTick(() => {
    if (pc2CmdInput.value) {
      pc2CmdInput.value.focus()
    }
  })
}

function scrollPC2ToBottom() {
  nextTick(() => {
    if (pc2CmdContent.value) {
      pc2CmdContent.value.scrollTop = pc2CmdContent.value.scrollHeight
    }
  })
}

function openPC2Modal() {
  showPC2Modal.value = true
  pc2DisplayLines.value = ["Microsoft Windows [版本 10.0.19045.0]", "(c) Microsoft Corporation. 保留所有权利。", ""]
  pc2ShowPrompt.value = true
  pc2CurrentInput.value = ""
  pc2IsExecuting.value = false
  nextTick(() => {
    if (pc2CmdInput.value) {
      pc2CmdInput.value.focus()
    }
  })
}

function closePC2Modal() {
  showPC2Modal.value = false
}

async function simulateTelnet(target, displayLines) {
  displayLines.value.push(``)
  displayLines.value.push(`正在连接 ${target}...`)
  
  await new Promise(resolve => setTimeout(resolve, 1500))
  displayLines.value.push(`无法打开到主机的连接。 在端口 23: 连接失败`)
  scrollPC1ToBottom()
  
  await new Promise(resolve => setTimeout(resolve, 500))
}

onUnmounted(() => {
  if (intervalId.value) {
    clearInterval(intervalId.value)
  }
  if (captureIntervalId.value) {
    clearInterval(captureIntervalId.value)
  }
})

const canStartCapture = computed(() => {
  return pc1PingDone.value && pc2TracertDone.value && pc1TelnetDone.value
})
</script>

<style scoped>
.wireshark-dialog :deep(.el-dialog__body) {
  padding: 0;
  height: 100vh;
  background: #1e1e1e;
}

.wireshark-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #1e1e1e;
  color: #cccccc;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.wireshark-titlebar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #2d2d30;
  padding: 8px 12px;
  border-bottom: 1px solid #3e3e42;
}

.titlebar-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.titlebar-icon {
  width: 16px;
  height: 16px;
}

.titlebar-title {
  font-size: 13px;
  color: #cccccc;
}

.titlebar-controls {
  display: flex;
  gap: 12px;
}

.control-btn {
  font-size: 16px;
  cursor: pointer;
  color: #cccccc;
  transition: color 0.2s;
}

.control-btn:hover {
  color: #ffffff;
}

.control-btn.close:hover {
  color: #ff5555;
}

.wireshark-menubar {
  display: flex;
  gap: 15px;
  background: #2d2d30;
  padding: 6px 12px;
  border-bottom: 1px solid #3e3e42;
  font-size: 13px;
}

.menu-item {
  cursor: pointer;
  color: #cccccc;
  transition: color 0.2s;
}

.menu-item:hover {
  color: #ffffff;
  background: #3e3e42;
  padding: 2px 6px;
  border-radius: 3px;
}

.wireshark-toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #2d2d30;
  padding: 8px 12px;
  border-bottom: 1px solid #3e3e42;
}

.toolbar-icon {
  font-size: 18px;
  color: #cccccc;
  cursor: pointer;
  transition: all 0.2s;
  padding: 4px;
  border-radius: 3px;
}

.toolbar-icon:hover {
  background: #3e3e42;
  color: #ffffff;
}

.toolbar-divider {
  width: 1px;
  height: 20px;
  background: #3e3e42;
  margin: 0 4px;
}

.wireshark-filterbar {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #252526;
  padding: 8px 12px;
  border-bottom: 1px solid #3e3e42;
}

.filter-icon {
  font-size: 18px;
  color: #cccccc;
}

.filter-input {
  flex: 1;
}

.filter-input :deep(.el-input__wrapper) {
  background: #3c3c3c;
  border: 1px solid #555555;
  box-shadow: none;
}

.filter-input :deep(.el-input__inner) {
  color: #cccccc;
}

.filter-input :deep(.el-input__inner)::placeholder {
  color: #888888;
}

.filter-action {
  font-size: 18px;
  color: #cccccc;
  cursor: pointer;
  padding: 4px;
  border-radius: 3px;
  transition: all 0.2s;
}

.filter-action:hover {
  background: #3e3e42;
  color: #ffffff;
}

.wireshark-content {
  flex: 1;
  overflow-y: auto;
  background: #1e1e1e;
  padding: 20px;
}

.welcome-section {
  max-width: 1400px;
}

.welcome-badge {
  display: inline-block;
  background: #4a9eff;
  color: #ffffff;
  padding: 6px 16px;
  border-radius: 4px;
  font-size: 14px;
  margin-bottom: 20px;
}

.capture-section {
  margin-top: 20px;
}

.section-title {
  font-size: 16px;
  color: #ffffff;
  margin-bottom: 15px;
  font-weight: 600;
}

.capture-info {
  color: #cccccc;
  margin-bottom: 10px;
  font-size: 13px;
}

.interface-selector {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #2d2d30;
  padding: 10px 15px;
  border-radius: 4px;
  margin-bottom: 15px;
  border: 1px solid #3e3e42;
}

.interface-icon {
  font-size: 18px;
  color: #4a9eff;
}

.dropdown-icon {
  font-size: 16px;
  color: #cccccc;
  margin-left: auto;
}

.show-all-btn {
  background: #0e639c;
  color: #ffffff;
  border: none;
  padding: 6px 12px;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
  transition: background 0.2s;
}

.show-all-btn:hover {
  background: #1177bb;
}

.interface-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
  background: #252526;
  border-radius: 4px;
  border: 1px solid #3e3e42;
  padding: 10px;
}

.interface-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 10px;
  background: #2d2d30;
  border-radius: 3px;
  transition: background 0.2s;
}

.interface-row:hover {
  background: #353537;
  cursor: pointer;
}

.interface-status {
  font-size: 18px;
  color: #4a9eff;
  flex-shrink: 0;
}

.interface-name {
  font-size: 13px;
  color: #cccccc;
  min-width: 300px;
  flex-shrink: 0;
}

.interface-canvas {
  flex: 1;
  height: 40px;
  background: transparent;
}

.packet-capture-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0;
}

.packet-table-container {
  flex: 0 0 40%;
  overflow: auto;
  background: #1e1e1e;
  border-bottom: 2px solid #3e3e42;
}

.packet-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
  color: #cccccc;
}

.packet-table thead {
  position: sticky;
  top: 0;
  background: #2d2d30;
  z-index: 10;
}

.packet-table thead tr {
  border-bottom: 1px solid #3e3e42;
}

.packet-table th {
  padding: 8px 12px;
  text-align: left;
  font-weight: 600;
  color: #ffffff;
  border-right: 1px solid #3e3e42;
  background: #2d2d30;
  white-space: nowrap;
}

.packet-table th:last-child {
  border-right: none;
}

.packet-table tbody tr {
  border-bottom: 1px solid #2d2d30;
  transition: background 0.2s;
}

.packet-table tbody tr:hover {
  background: #2d2d30;
  cursor: pointer;
}

.packet-table td {
  padding: 6px 12px;
  border-right: 1px solid #2d2d30;
  white-space: nowrap;
}

.packet-table td:last-child {
  border-right: none;
  white-space: normal;
}

.col-no {
  width: 60px;
}

.col-time {
  width: 120px;
}

.col-source {
  width: 180px;
}

.col-destination {
  width: 180px;
}

.col-protocol {
  width: 100px;
}

.col-length {
  width: 80px;
}

.col-info {
  min-width: 300px;
}

.packet-details-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.packet-detail-panel {
  flex: 1;
  background: #1e1e1e;
  border-bottom: 2px solid #3e3e42;
  overflow: auto;
}

.packet-hex-panel {
  flex: 1;
  background: #1e1e1e;
  overflow: auto;
}

.panel-content {
  padding: 15px;
  color: #888888;
  font-size: 12px;
  font-family: 'Courier New', monospace;
}

.packet-table-container::-webkit-scrollbar,
.packet-detail-panel::-webkit-scrollbar,
.packet-hex-panel::-webkit-scrollbar {
  width: 12px;
  height: 12px;
}

.packet-table-container::-webkit-scrollbar-track,
.packet-detail-panel::-webkit-scrollbar-track,
.packet-hex-panel::-webkit-scrollbar-track {
  background: #1e1e1e;
}

.packet-table-container::-webkit-scrollbar-thumb,
.packet-detail-panel::-webkit-scrollbar-thumb,
.packet-hex-panel::-webkit-scrollbar-thumb {
  background: #424242;
  border-radius: 6px;
}

.packet-table-container::-webkit-scrollbar-thumb:hover,
.packet-detail-panel::-webkit-scrollbar-thumb:hover,
.packet-hex-panel::-webkit-scrollbar-thumb:hover {
  background: #4e4e4e;
}

.wireshark-statusbar {
  display: flex;
  align-items: center;
  gap: 20px;
  background: #007acc;
  padding: 6px 12px;
  font-size: 12px;
  color: #ffffff;
  border-top: 1px solid #005a9e;
}

.status-text {
  flex: 1;
}

.status-right {
  margin-left: auto;
}

.status-profile {
  padding-left: 20px;
  border-left: 1px solid #ffffff33;
}

.desktop-switch {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 1000;
  display: flex;
  gap: 10px;
}

.switch-btn {
  padding: 10px 20px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  border: 2px solid #00ff00;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.switch-btn:hover {
  background: rgba(0, 255, 0, 0.2);
  transform: translateY(-2px);
}

.switch-btn.active {
  background: #00ff00;
  color: black;
  font-weight: bold;
}

.image-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0;
  padding: 0;
}

.full-screen-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.wireshark-image {
  position: absolute;
  top: 20px;
  left: 20px;
  height: 60px;
  width: 60px;
  z-index: 10;
  cursor: pointer;
  transition: transform 0.3s;
}

.wireshark-image:hover {
  transform: scale(1.1);
}

.wireshark-text {
  position: absolute;
  top: 85px;
  left: 18px;
  font-size: 14px;
  color: white;
  z-index: 10;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.8);
}

.CLI-image {
  position: absolute;
  top: 120px;
  left: 20px;
  height: 60px;
  width: 60px;
  z-index: 10;
  cursor: pointer;
  transition: transform 0.3s;
}

.CLI-image:hover {
  transform: scale(1.1);
}

.CLI-text {
  position: absolute;
  top: 180px;
  left: 14px;
  font-size: 14px;
  color: white;
  z-index: 10;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.8);
}

.cmd-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.cmd-window {
  width: 800px;
  height: 500px;
  background: #0c0c0c;
  border-radius: 8px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.cmd-header {
  background: #1f1f1f;
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #333;
}

.cmd-title {
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.cmd-close {
  background: none;
  border: none;
  color: #fff;
  font-size: 24px;
  cursor: pointer;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: background 0.2s;
}

.cmd-close:hover {
  background: #ff4444;
}

.cmd-content {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 14px;
  color: #fff;
  background: #0c0c0c;
}

.cmd-line {
  margin: 2px 0;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.cmd-input-line {
  display: flex;
  margin-top: 4px;
}

.cmd-prompt {
  color: #fff;
  margin-right: 4px;
}

.cmd-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: #fff;
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 14px;
  caret-color: #fff;
}

.cmd-content::-webkit-scrollbar {
  width: 12px;
}

.cmd-content::-webkit-scrollbar-track {
  background: #1a1a1a;
}

.cmd-content::-webkit-scrollbar-thumb {
  background: #333;
  border-radius: 6px;
}

.cmd-content::-webkit-scrollbar-thumb:hover {
  background: #444;
}

.fault-content {
  padding: 20px;
}

.error-message {
  color: #ff4444;
  background: #ffe6e6;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 20px;
  font-size: 15px;
  border-left: 4px solid #ff4444;
}

.fault-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.fault-option-btn {
  padding: 15px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.fault-option-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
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

/* 添加捕获要求对话框样式 */
.capture-requirements {
  padding: 10px 0;
}

.requirement-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.requirement-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 15px;
  background: #f5f5f5;
  border-radius: 6px;
  border-left: 4px solid #ddd;
  transition: all 0.3s;
}

.requirement-item.completed {
  background: #e8f5e9;
  border-left-color: #4caf50;
}

.requirement-status {
  font-size: 20px;
  flex-shrink: 0;
}

.requirement-text {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.warning-message {
  padding: 12px;
  background: #fff3cd;
  border: 1px solid #ffc107;
  border-radius: 6px;
  color: #856404;
  font-size: 14px;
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
