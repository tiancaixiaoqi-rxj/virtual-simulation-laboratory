<template>
  <Game5/>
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

  <!-- <CHANGE> 添加故障诊断对话框 -->
  <el-dialog
    v-model="showFaultDialog"
    title="猜测故障的原因"
    width="45%"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
  >
    <div class="fault-content">
      <p style="font-size: 18px; margin-bottom: 20px;">根据命令执行结果，请判断故障原因：</p>
      <div v-if="faultErrorMessage" class="error-message">
        {{ faultErrorMessage }}
      </div>
      <div class="fault-options">
        <button @click="checkFaultAnswer('pc1')" class="fault-option-btn">
          PC1 连接交换机的端口故障
        </button>
        <button @click="checkFaultAnswer('pc2')" class="fault-option-btn">
          PC2 连接交换机的端口故障
        </button>
      </div>
    </div>
  </el-dialog>

  <!-- <CHANGE> 完成对话框 -->
  <el-dialog
    v-model="showCompletionDialog"
    title="🎉 恭喜完成！"
    width="45%"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
  >
    <div class="completion-content">
      <p>您已成功完成网络故障诊断！</p>
      <p>✅ 已在PC1的命令行中执行ping 192.168.0.11命令</p>
      <p>✅ 已在PC1的命令行中执行netstat命令</p>
      <p>✅ 已在PC2的命令行中执行tracert 192.168.0.1命令</p>
      <p>✅ 已正确找到故障原因：PC1连接交换机的端口故障</p>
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
import Game5 from '@/components/GameDialog/Game5.vue';
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTimeStore } from '@/stores/time'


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

// <CHANGE> 添加任务完成状态追踪
const pc1PingDone = ref(false)
const pc1NetstatDone = ref(false)
const pc2TracertDone = ref(false)

// <CHANGE> 添加故障诊断对话框状态
const showFaultDialog = ref(false)
const faultErrorMessage = ref('')
const showCompletionDialog = ref(false)

// <CHANGE> 检查是否所有任务完成
function checkAllTasksCompleted() {
  if (pc1PingDone.value && pc1NetstatDone.value && pc2TracertDone.value) {
    showFaultDialog.value = true
  }
}

// <CHANGE> 检查故障答案
function checkFaultAnswer(answer) {
  if (answer === 'pc1') {
    // 正确答案
    faultErrorMessage.value = ''
    showFaultDialog.value = false
    showCompletionDialog.value = true
  } else {
    // 错误答案
    faultErrorMessage.value = '❌ 回答错误！请重新选择。提示：检查ping命令的结果。'
  }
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

    // <CHANGE> 标记ping任务完成
    pc1PingDone.value = true
    checkAllTasksCompleted()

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

    // <CHANGE> 标记netstat任务完成
    pc1NetstatDone.value = true
    checkAllTasksCompleted()

    addPC1NewPrompt()
  } else {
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

  if (cmd.startsWith('tracert ')) {
    const target = command.split(' ')[1] || 'www.example.com'
    pc2IsExecuting.value = true
    pc2ShowPrompt.value = false

    await simulateTracert(target, pc2DisplayLines)

    // <CHANGE> 标记tracert任务完成
    pc2TracertDone.value = true
    checkAllTasksCompleted()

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

// 模拟 tracert 命令
async function simulateTracert(target, displayLines) {
  displayLines.value.push(``)
  displayLines.value.push(`通过最多 30 个跃点跟踪到 ${target} 的路由`)
  displayLines.value.push(``)

  const hops = [
    { hop: 1, ip: '192.168.1.1', times: ['<1 ms', '<1 ms', '<1 ms'] },
    { hop: 2, ip: '10.0.0.1', times: ['5 ms', '4 ms', '6 ms'] },
    { hop: 3, ip: '172.16.0.1', times: ['12 ms', '11 ms', '13 ms'] },
    { hop: 4, ip: target, times: ['25 ms', '24 ms', '26 ms'] }
  ]

  for (const hop of hops) {
    await new Promise(resolve => setTimeout(resolve, 1000))
    const line = `  ${hop.hop}    ${hop.times.join('    ')}  ${hop.ip}`
    displayLines.value.push(line)
    scrollPC2ToBottom()
  }

  await new Promise(resolve => setTimeout(resolve, 500))
  displayLines.value.push(``)
  displayLines.value.push(`跟踪完成。`)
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

function goToNextLevel() {
  router.push("/home/sceneSix")
}
</script>

<style scoped>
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

/* <CHANGE> 添加故障诊断对话框样式 */
.fault-content {
  text-align: center;
  padding: 20px;
}

.fault-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 20px;
}

.fault-option-btn {
  padding: 15px 30px;
  font-size: 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
}

.fault-option-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.error-message {
  background-color: #fee;
  color: #c33;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 15px;
  font-size: 15px;
  font-weight: 500;
  border: 1px solid #fcc;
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

.CLI-image {
  position: absolute;
  top: 20px;
  left: 20px;
  height: 60px;
  width: 60px;
  z-index: 10;
}

.CLI-text {
  position: absolute;
  top: 80px;
  left: 18px;
  font-size: 14px;
  color: white;
  z-index: 10;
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