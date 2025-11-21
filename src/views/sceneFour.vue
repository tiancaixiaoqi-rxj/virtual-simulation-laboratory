<template>
  <Game4/>
  <div class="image-container">
    <div class="level-timer">⏱ 已用时：{{ timeStore.formattedDuration}} 秒</div>
    <img src="@/assets/images/background.jpg" alt="Full Screen Image" class="full-screen-image">
    <img src="@/assets/images/program.png" alt="program" class="program-image" @click="showProgramModal=!showProgramModal">
    <div class="program-text">pc1的程序</div>
    <img src="@/assets/images/CLI.png" alt="CLI" class="CLI-image" @click="openPC1Modal">
    <div class="CLI-text">pc1的命令提示符</div>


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
            <span class="cmd-prompt">{{ currentPrompt }}</span>
            <input 
              ref="pc1CmdInput"
              v-model="pc1CurrentInput" 
              @keyup.enter="executePC1Command"
              class="cmd-input"
              :disabled="pc1IsExecuting"
              :type="telnetLoginStep === 2 ? 'password' : 'text'"
            />
          </div>
        </div>
      </div>
    </div>


    <el-dialog
      v-model="showProgramModal"
      title="程序"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div>
        <span>启用或关闭Windows功能:  </span>
        <span>Telnet客户端：  </span>
        <el-switch
          v-model="Telnetserver"
          active-text="开启"
          inactive-text="关闭"
        />
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleTelnetConfirm">确定</el-button>
        </div>
      </template>
    </el-dialog>


    <el-dialog
      v-model="showCompletionDialog"
      title="🎉 恭喜完成！"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div class="completion-content">
        <p>您已成功完成 Telnet 服务器配置和连接测试！</p>
        <p>✅ 已启动 Telnet 服务</p>
        <p>✅ 已执行 netstat -an</p>
        <p>✅ 已成功连接并登录 telnet 192.168.0.100</p>
        <p>✅ 已执行 ipconfig 或 show ip route</p>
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
import Game4 from '@/components/GameDialog/Game4.vue';
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// PC1 状态
const showPC1Modal = ref(false)
const pc1DisplayLines = ref([])
const pc1CurrentInput = ref("")
const pc1ShowPrompt = ref(true)
const pc1IsExecuting = ref(false)
const pc1CmdContent = ref(null)
const pc1CmdInput = ref(null)
const showProgramModal = ref(false)
const Telnetserver = ref(false)

// <CHANGE> 添加 telnet 状态管理
const telnetConnected = ref(false)
const telnetLoginStep = ref(0) // 0: not connected, 1: waiting for username, 2: waiting for password, 3: logged in
const telnetUsername = ref("")
const telnetPassword = ref("")

// <CHANGE> 添加完成状态追踪
const hasExecutedNetstat = ref(false)
const hasSuccessfulTelnetLogin = ref(false)
const hasExecutedIpCommand = ref(false)
const showCompletionDialog = ref(false)

const VALID_USERNAME = "admin"
const VALID_PASSWORD = "123456"
import { useTimeStore } from '@/stores/time'


const timeStore = useTimeStore()
onUnmounted(() => {
  if (timeStore.running) {
    // 手动清 interval，不改 startTime / endTime / running
    window.clearInterval(timeStore.timerId)
    timeStore.timerId = null
  }
})
// <CHANGE> 计算当前命令提示符
const currentPrompt = computed(() => {
  if (telnetLoginStep.value === 1) {
    return 'login: '
  } else if (telnetLoginStep.value === 2) {
    return 'password: '
  } else if (telnetLoginStep.value === 3) {
    return `${telnetUsername.value}@192.168.0.100:~$ `
  } else {
    return 'C:\\Users\\Administrator>'
  }
})

// <CHANGE> 检查是否完成所有步骤
function checkCompletion() {
  setTimeout(() => {
    if (
      hasExecutedNetstat.value &&
      hasSuccessfulTelnetLogin.value &&
      hasExecutedIpCommand.value &&
      !showCompletionDialog.value
    ) {
      showCompletionDialog.value = true
    }
  }, 1000)
}

async function executePC1Command() {
  if (!Telnetserver.value) {
    const command = pc1CurrentInput.value.trim()
    if (!command) return
    
    pc1DisplayLines.value.push(`C:\\Users\\Administrator>${command}`)
    pc1DisplayLines.value.push(`请先启用Telnet客户端`)
    addPC1NewPrompt()
    pc1CurrentInput.value = ""
    scrollPC1ToBottom()
    return
  }

  if (pc1IsExecuting.value || !pc1CurrentInput.value.trim()) return

  const command = pc1CurrentInput.value.trim()

  // <CHANGE> 处理 telnet 会话中的命令
  if (telnetConnected.value) {
    await handleTelnetSession(command)
    return
  }

  // <CHANGE> 处理 Windows 命令行命令
  pc1DisplayLines.value.push(`C:\\Users\\Administrator>${command}`)

  if (command.toLowerCase() === "netstat -an") {
    hasExecutedNetstat.value = true

    const netstatOutput = `
活动连接                                                                                                                
                                                                                                                        
  协议  本地地址          外部地址        状态                                                                          
  TCP    0.0.0.0:135            0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:445            0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:3306           0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:5040           0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:22331          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:33060          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:49664          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:49665          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:49666          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:49667          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:49668          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:49678          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:50521          0.0.0.0:0              LISTENING                                                        
  TCP    0.0.0.0:62093          0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:4709         0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:10000        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:14013        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:14016        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:14019        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:14022        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:14023        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:49672        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:49674        127.0.0.1:49675        ESTABLISHED                                                      
  TCP    127.0.0.1:49675        127.0.0.1:49674        ESTABLISHED                                                      
  TCP    127.0.0.1:49676        127.0.0.1:49677        ESTABLISHED                                                      
  TCP    127.0.0.1:49677        127.0.0.1:49676        ESTABLISHED                                                      
  TCP    127.0.0.1:52629        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:52647        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:52654        0.0.0.0:0              LISTENING                                                        
  TCP    127.0.0.1:58656        0.0.0.0:0              LISTENING                                                        
  TCP    192.168.4.211:139      0.0.0.0:0              LISTENING                                                        
  TCP    192.168.4.211:50838    120.199.71.91:443      ESTABLISHED                                                      
  TCP    192.168.4.211:53218    39.175.176.212:443     ESTABLISHED                                                      
  TCP    192.168.4.211:54136    120.253.250.226:443    ESTABLISHED                                                      
  TCP    192.168.4.211:54138    216.239.32.223:443     SYN_SENT                                                         
  TCP    192.168.4.211:54140    112.13.210.71:443      TIME_WAIT                                                        
  TCP    192.168.4.211:54141    112.13.210.71:443      TIME_WAIT                                                        
  TCP    192.168.4.211:54142    112.13.210.71:443      TIME_WAIT                                                        
  TCP    192.168.4.211:56965    36.150.102.197:7826    ESTABLISHED                                                      
  TCP    192.168.4.211:56968    140.82.113.21:443      ESTABLISHED                                                      
  TCP    192.168.4.211:57091    223.4.67.160:443       TIME_WAIT                                                        
  TCP    192.168.4.211:57092    112.13.210.71:443      TIME_WAIT                                                        
  TCP    192.168.4.211:57093    112.13.210.71:443      TIME_WAIT                                                        
  TCP    192.168.4.211:57094    112.13.210.71:443      TIME_WAIT                                                        
  TCP    192.168.4.211:57096    20.205.243.168:443     TIME_WAIT                                                        
  TCP    192.168.4.211:57118    202.89.233.100:443     ESTABLISHED                                                      
  TCP    192.168.4.211:57123    116.177.253.45:443     ESTABLISHED                                                      
  TCP    192.168.4.211:57224    4.145.79.81:443        ESTABLISHED                                                      
  TCP    192.168.4.211:57226    4.145.79.81:443        ESTABLISHED                                                      
  TCP    192.168.4.211:57844    103.212.12.46:3000     ESTABLISHED                                                      
  TCP    192.168.4.211:57878    120.46.58.234:11112    ESTABLISHED                                                      
  TCP    192.168.4.211:58330    183.201.125.168:443    ESTABLISHED                                                      
  TCP    192.168.4.211:60132    140.82.114.21:443      ESTABLISHED                                                      
  TCP    192.168.4.211:60133    4.249.131.160:443      ESTABLISHED                                                      
  TCP    192.168.4.211:60134    20.42.73.25:443        ESTABLISHED                                                      
  TCP    192.168.4.211:62009    120.199.71.83:443      ESTABLISHED                                                      
  TCP    192.168.4.211:62154    120.199.71.85:443      ESTABLISHED                                                      
  TCP    192.168.4.211:63996    48.210.190.78:443      ESTABLISHED                                                      
  TCP    192.168.4.211:64043    36.150.102.197:7826    ESTABLISHED                                                      
  TCP    192.168.4.211:64098    34.123.33.186:443      ESTABLISHED                                                      
  TCP    192.168.4.211:65026    120.253.253.169:443    ESTABLISHED                                                      
  TCP    192.168.4.211:65027    223.4.67.160:443       TIME_WAIT                                                        
  TCP    [::]:135               [::]:0                 LISTENING                                                        
  TCP    [::]:445               [::]:0                 LISTENING                                                        
  TCP    [::]:3306              [::]:0                 LISTENING                                                        
  TCP    [::]:22331             [::]:0                 LISTENING                                                        
  TCP    [::]:33060             [::]:0                 LISTENING                                                        
  TCP    [::]:49664             [::]:0                 LISTENING                                                        
  TCP    [::]:49665             [::]:0                 LISTENING                                                        
  TCP    [::]:49666             [::]:0                 LISTENING                                                        
  TCP    [::]:49667             [::]:0                 LISTENING                                                        
  TCP    [::]:49668             [::]:0                 LISTENING                                                        
  TCP    [::]:49678             [::]:0                 LISTENING                                                        
  TCP    [::]:50521             [::]:0                 LISTENING                                                        
  TCP    [::]:62093             [::]:0                 LISTENING                                                        
  TCP    [::1]:5173             [::]:0                 LISTENING                                                        
  TCP    [::1]:5173             [::1]:60131            TIME_WAIT                                                        
  TCP    [::1]:5173             [::1]:63131            ESTABLISHED                                                      
  TCP    [::1]:52610            [::]:0                 LISTENING                                                        
  TCP    [::1]:63131            [::1]:5173             ESTABLISHED                                                      
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:54078  [2409:8c04:1004:a::187]:443  ESTABLISHED                      
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:54133  [2409:8c28:202:6:3::8]:443  ESTABLISHED                       
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:54143  [2409:8c54:1050:fe::b9]:80  TIME_WAIT                         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:55541  [2606:4700:3036::6815:1051]:443  ESTABLISHED                  
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:55544  [2409:8c54:1050:44::3]:80  LAST_ACK                           
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:57119  [2620:1ec:bdf::50]:443  ESTABLISHED                           
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:57121  [2409:8c54:1050:fe::b9]:80  LAST_ACK                          
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:57122  [2402:4e00:36:2fff::8a]:443  ESTABLISHED                      
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:57452  [2409:8c85:0:36:0:ff:b05a:26af]:80  ESTABLISHED               
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:59982  [2409:8c38:c40:100::254]:443  ESTABLISHED                     
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:62010  [2409:8c20:5624::33]:443  ESTABLISHED                         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:62708  [2409:8c28:30b0:6:8000:0:b00:118]:443  ESTABLISHED            
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:63136  [2409:8c04:1001:12b6:0:ff:b0b8:a3b1]:443  CLOSE_WAIT          
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:63854  [2409:8c28:2880:7:3::f]:443  ESTABLISHED                      
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:63999  [2409:8c54:1050:42::1b]:80  ESTABLISHED                       
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64020  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64021  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64022  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64023  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64024  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64025  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  TCP    [2409:8929:6c52:4650:753d:afc2:24de:924e]:64026  [2406:d440:10d:901:658:ce9f:554:6ef9]:443  CLOSE_WAIT         
  UDP    0.0.0.0:500            *:*                                                                                     
  UDP    0.0.0.0:4500           *:*                                                                                     
  UDP    0.0.0.0:5050           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:5353           *:*                                                                                     
  UDP    0.0.0.0:52604          *:*                                                                                     
  UDP    0.0.0.0:65259          *:*                                                                                     
  UDP    127.0.0.1:1900         *:*                                                                                     
  UDP    127.0.0.1:49664        127.0.0.1:49664                                                                         
  UDP    127.0.0.1:53855        *:*                                                                                     
  UDP    192.168.4.211:137      *:*                                                                                     
  UDP    192.168.4.211:138      *:*                                                                                     
  UDP    192.168.4.211:1900     *:*                                                                                     
  UDP    192.168.4.211:53854    *:*                                                                                     
  UDP    [::]:500               *:*                                                                                     
  UDP    [::]:4500              *:*                                                                                     
  UDP    [::]:5353              *:*                                                                                     
  UDP    [::]:5353              *:*                                                                                     
  UDP    [::]:5353              *:*                                                                                     
  UDP    [::]:5353              *:*                                                                                     
  UDP    [::]:5353              *:*                                                                                     
  UDP    [::]:52604             *:*                                                                                     
  UDP    [::]:65259             *:*                                                                                     
  UDP    [::1]:1900             *:*                                                                                     
  UDP    [::1]:53853            *:*                                                                                     
  UDP    [fe80::3f73:bf56:8e71:8c98%8]:1900  *:*                                                                        
  UDP    [fe80::3f73:bf56:8e71:8c98%8]:53852  *:*`;

    netstatOutput.split("\n").forEach((line) => {
      pc1DisplayLines.value.push(line)
    })
    addPC1NewPrompt()
  } else if (command.toLowerCase() === "telnet 192.168.0.100") {
    // <CHANGE> 间隔 2 秒显示三句连接消息
    pc1CurrentInput.value = ""
    pc1ShowPrompt.value = false
    pc1IsExecuting.value = true

    await new Promise(resolve => setTimeout(resolve, 2000))
    pc1DisplayLines.value.push("正在连接192.168.0.100...")
    scrollPC1ToBottom()

    await new Promise(resolve => setTimeout(resolve, 2000))
    pc1DisplayLines.value.push("Connected to 192.168.0.100.")
    scrollPC1ToBottom()

    await new Promise(resolve => setTimeout(resolve, 2000))
    pc1DisplayLines.value.push("Escape character is '^]'.")
    pc1DisplayLines.value.push("")
    scrollPC1ToBottom()

    telnetConnected.value = true
    telnetLoginStep.value = 1
    pc1ShowPrompt.value = true
    pc1IsExecuting.value = false

    nextTick(() => {
      if (pc1CmdInput.value) {
        pc1CmdInput.value.focus()
      }
    })
    return
  } else if (command.toLowerCase() === "ipconfig" || command.toLowerCase() === "show ip route") {
    // <CHANGE> 检查是否已完成 telnet 登录
    if (!hasSuccessfulTelnetLogin.value) {
      pc1DisplayLines.value.push("❌ 错误：请先完成 telnet 登录后再执行此命令")
      addPC1NewPrompt()
    } else {

      ipconfigOutput.split("\n").forEach((line) => {
        pc1DisplayLines.value.push(line)
      })
      
      hasExecutedIpCommand.value = true
      addPC1NewPrompt()
      checkCompletion()
    }
  } else {
    pc1DisplayLines.value.push(`'${command.split(" ")[0]}' 不是内部或外部命令，也不是可运行的程序`)
    pc1DisplayLines.value.push("或批处理文件。")
    addPC1NewPrompt()
  }

  pc1CurrentInput.value = ""
  scrollPC1ToBottom()
}

// <CHANGE> 处理 telnet 会话交互
async function handleTelnetSession(input) {
  if (telnetLoginStep.value === 1) {
    // <CHANGE> 保留 login: 提示行，添加用户输入
    pc1DisplayLines.value.push(`login: ${input}`)
    telnetUsername.value = input
    telnetLoginStep.value = 2

    pc1CurrentInput.value = ""
    scrollPC1ToBottom()
    
    nextTick(() => {
      if (pc1CmdInput.value) {
        pc1CmdInput.value.focus()
      }
    })
  } else if (telnetLoginStep.value === 2) {
    // <CHANGE> 保留 password: 提示行，显示掩码
    telnetPassword.value = input
    const maskedPassword = "*".repeat(input.length)
    pc1DisplayLines.value.push(`password: ${maskedPassword}`)

    pc1CurrentInput.value = ""
    pc1ShowPrompt.value = false
    pc1IsExecuting.value = true

    await new Promise(resolve => setTimeout(resolve, 1000))

    if (telnetUsername.value === VALID_USERNAME && telnetPassword.value === VALID_PASSWORD) {
      pc1DisplayLines.value.push("")
      pc1DisplayLines.value.push("✅ 登录成功！")
      pc1DisplayLines.value.push("")
      pc1DisplayLines.value.push("欢迎使用 Telnet 服务器")
      pc1DisplayLines.value.push(`当前用户: ${telnetUsername.value}`)
      pc1DisplayLines.value.push("")

      // <CHANGE> 登录成功后返回 Windows 命令行
      telnetConnected.value = false
      telnetLoginStep.value = 0
      hasSuccessfulTelnetLogin.value = true

      addPC1NewPrompt()
      pc1IsExecuting.value = false
    } else {
      pc1DisplayLines.value.push("")
      pc1DisplayLines.value.push("❌ 登录失败：用户名或密码错误")
      pc1DisplayLines.value.push(`提示：用户名是 '${VALID_USERNAME}'，密码是 '${VALID_PASSWORD}'`)
      pc1DisplayLines.value.push("")
      pc1DisplayLines.value.push("Connection closed by foreign host.")
      pc1DisplayLines.value.push("")

      // 重置 Telnet 状态
      telnetConnected.value = false
      telnetLoginStep.value = 0
      telnetUsername.value = ""
      telnetPassword.value = ""

      addPC1NewPrompt()
      pc1IsExecuting.value = false
    }

    scrollPC1ToBottom()
  } else if (telnetLoginStep.value === 3) {
    // <CHANGE> 在 telnet 远程会话中执行命令
    const cmd = input.toLowerCase()
    pc1DisplayLines.value.push(`${telnetUsername.value}@192.168.0.100:~$ ${input}`)

    if (cmd === "ipconfig" || cmd === "show ip route") {
      hasExecutedIpCommand.value = true

      const ipconfigOutput = `Windows IP 配置

以太网适配器 Tailscale:
连接特定的 DNS 后缀 . . . . : tailnet2098.ts.net
IPv6 地址 . . . . . . . . . . . . . . . . . . . : fd7a:115c:a1e0:4001:6d30
本地链接 IPv6 地址 . . . . . . . . . . . . . . . . . . : fe80::d8ff:5060:f230:9168%9
IPv4 地址 . . . . . . . . . . . . . . . . . . . . . . . . . : 100.68.109.47
子网掩码 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 255.255.255.255
默认网关 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 无

以太网适配器 以太网:
连接特定的 DNS 后缀 . . . . . . . . . . . . . . . . . . . . . . . : 无
本地链接 IPv6 地址 . . . . . . . . . . . . . . . . . . . . . . . . . . : fe80::db16:d64:7c17:be7b%5
IPv4 地址 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 192.168.0.10
子网掩码 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 255.255.255.0
默认网关 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 192.168.0.1

以太网适配器 以太网 2:
连接特定的 DNS 后缀 . . . . . . . . . . . . . . . . . . . . . . . . . : 无
IPv4 地址 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 172.16.0.3
子网掩码 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 255.255.252.0
默认网关 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 172.0.0.1

以太网适配器 蓝牙网络连接 3:
媒体状态 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 媒体已断开连接
连接特定的 DNS 后缀 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 无

以太网适配器 vEthernet (Default Switch):
连接特定的 DNS 后缀 . . . . . . . . . . . . . . . . . . . . . . . . . . . : 无
本地链接 IPv6 地址 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : fe80::b161:d3:2272:34cc%31
IPv4 地址 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 172.30.64.1
子网掩码 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 255.255.240.0
默认网关 . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . . : 无`;

      ipconfigOutput.split("\n").forEach((line) => {
        pc1DisplayLines.value.push(line)
      })

      pc1DisplayLines.value.push("")
      pc1ShowPrompt.value = true

      checkCompletion()
    } else if (cmd === "exit" || cmd === "logout" || cmd === "quit") {
      pc1DisplayLines.value.push("")
      pc1DisplayLines.value.push("退出 Telnet 会话...")
      pc1DisplayLines.value.push("Connection closed.")
      pc1DisplayLines.value.push("")

      // 重置 Telnet 状态
      telnetConnected.value = false
      telnetLoginStep.value = 0
      telnetUsername.value = ""
      telnetPassword.value = ""

      addPC1NewPrompt()
    } else {
      pc1DisplayLines.value.push(`bash: ${input}: command not found`)
      pc1DisplayLines.value.push("")
      pc1ShowPrompt.value = true
    }

    pc1CurrentInput.value = ""
    scrollPC1ToBottom()
  }
}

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
  pc1DisplayLines.value = [""]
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

function handleTelnetConfirm() {
  showProgramModal.value = false
}

function goToNextLevel() {
  router.push("/home/sceneFive")
}
</script>



<style scoped>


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

.image-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0; /* 确保没有外边距 */
  padding: 0; /* 确保没有内边距 */
}

.full-screen-image {
  width: 100%;
  height: 100%;
  object-fit: cover; /* 确保图片覆盖整个容器 */
  display: block; /* 确保图片不会超出容器 */
}
.exit-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  padding: 10px 20px;
  font-size: 16px;
  background-color: gainsboro;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  z-index: 10; /* 确保按钮在图片之上 */
}
.program-image {
  position: absolute;
  top: 20px;
  left: 20px;
  height: 60px;
  width: 60px;
  z-index: 10; /* 确保图片在背景图片之上 */
}
.CLI-image {
  position: absolute;
  top: 110px;
  left: 20px;
  height: 60px;
  width: 60px;
  z-index: 10; /* 确保图片在背景图片之上 */
}
.program-text {
  position: absolute;
  top: 76px;
  left: 22px;
  font-size: 16px;
  color: white;
  z-index: 10; /* 确保文字在背景图片之上 */
}
.CLI-text {
  position: absolute;
  top: 168px;
  left: 16px;
  font-size: 14px;
  color: white;
  z-index: 10; /* 确保文字在背景图片之上 */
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
