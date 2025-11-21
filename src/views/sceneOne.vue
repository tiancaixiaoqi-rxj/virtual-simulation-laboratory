<template>
  <div class="classroom-container">
    <div class="level-timer">⏱ 已用时：{{ timeStore.formattedDuration}} 秒</div>
    <Game1/>
    <a-scene renderer="antialias: true" cursor="rayOrigin: mouse">
      <a-entity
        id="screen"
        gltf-model="url(/models/computer_room/scene.gltf)"
        position="3 0 3"
        rotation="0 90 0"
        scale="1 1 1"
      ></a-entity>

      <a-entity id="line1" gltf-model="url(/models/line/scene.gltf)" position="1.47415, 1.1709, 1.108" rotation="90 0 180" scale="0.0035 0.0035 0.0035" :visible="line1Visible"></a-entity>
      <a-entity id="line2" gltf-model="url(/models/line/scene.gltf)" position="2.4883, 1.1329, 1.2504" rotation="90 0 180" scale="0.0025 0.0025 0.0025" :visible="line2Visible"></a-entity>
      <a-entity id="line3" gltf-model="url(/models/line/scene.gltf)" position="1.3283, 1.1709, 1.108" rotation="90 0 180" scale="0.0035 0.0035 0.0035" :visible="line3Visible"></a-entity>
      <a-entity id="line4" gltf-model="url(/models/line/scene.gltf)" position="1.62, 1.1709, 1.108" rotation="90 0 180" scale="0.0035 0.0035 0.0035" :visible="line4Visible"></a-entity>
      <a-entity id="line5" gltf-model="url(/models/line/scene.gltf)" position="3.315, 1.419, 1.359" rotation="180 90 270" scale="0.00125 0.00125 0.00125" :visible="line5Visible"></a-entity>
      <a-entity id="line6" gltf-model="url(/models/line/scene.gltf)" position="0.34, 1.419, 1.159" rotation="180 90 270" scale="0.00125 0.00125 0.00125" :visible="line6Visible"></a-entity>

      <a-sphere
        id="hit-lan1"
        class="interactive-device port-hitbox"
        position="2.4883 1.1329 1.3504"
        radius="0.04"
        material="color: #ffffff; opacity: 0; transparent: true; depthTest: false; depthWrite: false"
        non-occluding
        @click="onDeviceClick('lan_port_1', $event)"
      ></a-sphere>
      <a-sphere
        id="hit-wan"
        class="interactive-device port-hitbox"
        position="1.3283 1.1709 1.248"
        radius="0.045"
        material="color: #ffffff; opacity: 0; transparent: true; depthTest: false; depthWrite: false"
        non-occluding
        @click="onDeviceClick('wan_port_s', $event)"
      ></a-sphere>
      <a-sphere
        id="hit-lan-s2"
        class="interactive-device port-hitbox"
        position="1.47415 1.1709 1.248"
        radius="0.045"
        material="color: #ffffff; opacity: 0; transparent: true; depthTest: false; depthWrite: false"
        non-occluding
        @click="onDeviceClick('lan_port_s2', $event)"
      ></a-sphere>
      <a-sphere
        id="hit-lan-s4"
        class="interactive-device port-hitbox"
        position="1.62 1.1709 1.248"
        radius="0.045"
        material="color: #ffffff; opacity: 0; transparent: true; depthTest: false; depthWrite: false"
        non-occluding
        @click="onDeviceClick('lan_port_s4', $event)"
      ></a-sphere>
      <a-sphere
        id="hit-pc1"
        class="interactive-device port-hitbox"
        position="3.315 1.419 1.409"
        radius="0.05"
        material="color: #ffffff; opacity: 0; transparent: true; depthTest: false; depthWrite: false"
        non-occluding
        @click="onDeviceClick('pc1', $event)"
      ></a-sphere>
      <a-sphere
        id="hit-pc2"
        class="interactive-device port-hitbox"
        position="0.34 1.419 1.209"
        radius="0.05"
        material="color: #ffffff; opacity: 0; transparent: true; depthTest: false; depthWrite: false"
        non-occluding
        @click="onDeviceClick('pc2', $event)"
      ></a-sphere>

      
      <a-entity
        id="computer1"
        gltf-model="url(/models/computer/scene.gltf)"
        position="4.2 1.03 0.9"
        scale="0.0012 0.0012 0.0012"
        rotation="0 0 0"
      ></a-entity>

            <a-entity
        id="computer2"
        gltf-model="url(/models/computer/scene.gltf)"
        position="-0.6 1.03 0.9"
        scale="0.0012 0.0012 0.0012"
        rotation="0 0 0"
      ></a-entity>

      <a-entity
        id="router"
        gltf-model="url(/models/router/scene.gltf)"
        position="2.5 1.08 1.1"
        scale="0.03 0.03 0.03"
        rotation="0 180 0"
        @click="onDeviceClick('router', $event)"
        class="interactive-device"
      ></a-entity>

      <a-entity
        id="switch"
        gltf-model="url(/models/switch/scene.gltf)"
        position="1.7 1.225 0.78"
        scale="0.05 0.05 0.05"
        rotation="180 -90 0"
        @click="onDeviceClick('switch', $event)"
        class="interactive-device"
      ></a-entity>

      <a-entity
        id="pc1"
        gltf-model="url(/models/pc/scene.gltf)"
        position="3.38 1.09 1.05"
        scale="0.0035 0.0035 0.0035"
        rotation="0 180 0"
        @click="onDeviceClick('pc1', $event)"
        class="interactive-device"
      ></a-entity>

      <a-entity
        id="pc2"
        gltf-model="url(/models/pc/scene.gltf)"
        position="0.4 1.09 0.85"
        scale="0.0035 0.0035 0.0035"
        rotation="0 180 0"
        @click="onDeviceClick('pc2', $event)"
        class="interactive-device"
      ></a-entity>

      <a-text value="PC1" position="3.3 2.06 0.84" color="#000000" scale="0.8 0.8 0.8" align="center" look-at="[camera]"></a-text>
      <a-text value="PC2" position="0.4 2.06 0.84" color="#000000" scale="0.8 0.8 0.8" align="center" look-at="[camera]"></a-text>

      <a-entity v-for="connection in connections" :key="connection.id" :id="`connection-${connection.id}`"></a-entity>

      <a-camera position="2 1.2 3" rotation="0 0 0" wasd-controls>
        <a-cursor
          color="#4CC3D9"
          fuse="false"
          fuse-timeout="1500"
          raycaster="objects: .interactive-device"
        ></a-cursor>
      </a-camera>

      <a-light type="ambient" color="#fff" intensity="0.8"></a-light>
      <a-light type="directional" color="#fff" position="-5 15 10" intensity="2.0"></a-light>
    </a-scene>

    <div class="control-panel">
      <h3>局域网拓扑实验</h3>
      <div class="device-status">
        <div class="status-item">
          <span class="device-name">路由器的LAN1端口:</span>
          <span :class="['status', { active: highlightedDevices.includes('lan_port_1') }]">
            {{ highlightedDevices.includes('lan_port_1') ? '已选择' : '未选择' }}
          </span>
        </div>
        <div class="status-item">
          <span class="device-name">交换机的WAN端口:</span>
          <span :class="['status', { active: highlightedDevices.includes('wan_port_s') }]">
            {{ highlightedDevices.includes('wan_port_s') ? '已选择' : '未选择' }}
          </span>
        </div>
          <div class="status-item">
          <span class="device-name">交换机的LAN2端口:</span>
          <span :class="['status', { active: highlightedDevices.includes('lan_port_s2') }]">
            {{ highlightedDevices.includes('lan_port_s2') ? '已选择' : '未选择' }}
          </span>
        </div>
        <div class="status-item">
          <span class="device-name">交换机的LAN4端口:</span>
          <span :class="['status', { active: highlightedDevices.includes('lan_port_s4') }]">
            {{ highlightedDevices.includes('lan_port_s4') ? '已选择' : '未选择' }}
          </span>
        </div>
        <div class="status-item">
          <span class="device-name">PC1:</span>
          <span :class="['status', { active: highlightedDevices.includes('pc1') }]">
            {{ highlightedDevices.includes('pc1') ? '已选择' : '未选择' }}
          </span>
        </div>
        <div class="status-item">
          <span class="device-name">PC2:</span>
          <span :class="['status', { active: highlightedDevices.includes('pc2') }]">
            {{ highlightedDevices.includes('pc2') ? '已选择' : '未选择' }}
          </span>
        </div>
      </div>

      <div class="connections-list">
        <h4>已建立连接:</h4>
        <ul>
          <li v-for="conn in connections" :key="conn.id">
            {{ getDeviceName(conn.from) }} ↔ {{ getDeviceName(conn.to) }}
            <button @click="removeConnection(conn.id)" class="remove-btn">断开</button>
          </li>
        </ul>
      </div>

      <button @click="resetAll" class="reset-btn">重置所有连接</button>
      
      <!-- 进度显示 -->
      <div class="progress-section">
        <h4>完成进度: {{ connections.length }}/3</h4>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: (connections.length / 3) * 100 + '%' }"></div>
        </div>
      </div>
    </div>

    <!-- 完成任务弹窗 -->
    <el-dialog
      v-model="showCompletionDialog"
      title="🎉 恭喜完成！"
      width="45%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div class="completion-content">
        <p>您已成功完成局域网拓扑！</p>
        <p>所有网络连接都已正确建立：</p>
        <ul class="completion-list">
          <li>✅ 交换机LAN4端口 ↔ PC1</li>
          <li>✅ 交换机LAN2端口 ↔ PC2</li>
          <li>✅ 路由器LAN1端口 ↔ 交换机WAN端口</li>
        </ul>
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
import Game1 from '@/components/GameDialog/Game1.vue';
import 'aframe'
import { ref, onMounted, nextTick, watch,onUnmounted  } from 'vue'
import { useRouter } from 'vue-router'
import * as THREE from 'three'
import { useTimeStore } from '@/stores/time'
onUnmounted(() => {
  if (timeStore.running) {
    // 手动清 interval，不改 startTime / endTime / running
    window.clearInterval(timeStore.timerId)
    timeStore.timerId = null
  }
})
const timeStore = useTimeStore()

window.THREE = THREE

const router = useRouter()
const AFRAME = window.AFRAME

// 让隐形点击球体完全不参与深度测试/写入的组件（更可靠）
if (AFRAME && !AFRAME.components['non-occluding']) {
  AFRAME.registerComponent('non-occluding', {
    init() {
      this._apply = this._apply.bind(this)
      this.el.addEventListener('loaded', this._apply)
      this.el.addEventListener('object3dset', this._apply)
    },
    remove() {
      this.el.removeEventListener('loaded', this._apply)
      this.el.removeEventListener('object3dset', this._apply)
    },
    _apply() {
      this.el.object3D && this.el.object3D.traverse((o) => {
        if (o.isMesh && o.material) {
          o.material.transparent = true
          o.material.opacity = 0
          o.material.depthTest = false
          o.material.depthWrite = false
          o.material.needsUpdate = true
        }
      })
    }
  })
}

const highlightedDevices = ref([])
const connections = ref([])
const selectedDevices = ref([])
const connectionStatus = ref(false)
const connectionMessage = ref('')
const showCompletionDialog = ref(false)
const modelsLoaded = ref({ router: false, switch: false, pc1: false, pc2: false })

const line1Visible = ref(false)
const line2Visible = ref(false)
const line3Visible = ref(false)
const line4Visible = ref(false)
const line5Visible = ref(false)
const line6Visible = ref(false)

// 监听连接数量变化，检查是否完成任务
watch(connections, (newConnections) => {
  if (newConnections.length === 3) {
    // 延迟显示完成对话框，让用户看到最后一个连接的成功消息
    setTimeout(() => {
      showCompletionDialog.value = true
    }, 1500)
  }
}, { deep: true })

/* 设备与可见线的映射与便捷控制方法 */
const lineVisibleRefs = {
  lan_port_s2: line1Visible,
  lan_port_1: line2Visible,
  wan_port_s: line3Visible,
  lan_port_s4: line4Visible,
  pc1: line5Visible,
  pc2: line6Visible,
}
const setAllLinesVisible = (value) => {
  line1Visible.value = value
  line2Visible.value = value
  line3Visible.value = value
  line4Visible.value = value
  line5Visible.value = value
  line6Visible.value = value
}

/* 端口检测（用于点击识别，不用于画线） */
const routerPorts = ref({ lan: [], lanPositions: [] })
const switchPorts = ref({ wan: null, lan: [], wanPosition: null, lanPositions: [] })

/* 用固定锚点建立连线（保持你原来的数值） */
const devicePositions = {
  line1: { x: 1.47415,   y: 1.1709, z: 1.248 },
  line2: { x: 2.4883, y: 1.1329, z: 1.3504 },
  line3: { x: 1.3283, y: 1.1709, z: 1.248 },
  line4: { x: 1.62,   y: 1.1709, z: 1.248 },
  line5: { x: 3.315,  y: 1.419,  z: 1.409 },
  line6: { x: 0.34,   y: 1.419,  z: 1.209 },
}

/* 将设备/端口映射到对应的 line 锚点 */
const deviceToLineMap = {
  lan_port_s2: 'line1',
  lan_port_1: 'line2',
  wan_port_s: 'line3',
  lan_port_s4: 'line4',
  pc1: 'line5',
  pc2: 'line6',
}

const validConnections = [
  ['lan_port_s4', 'pc1'],
  ['lan_port_s2', 'pc2'],
  ['lan_port_1', 'wan_port_s'],
]

/* 缩小高亮半径，避免遮挡 */
const highlightRadius = {
  router: 0.3,
  switch: 0.3,
  lan_port_1: 0.3,
  lan_port_3: 0.3,
  wan_port_s: 0.3,
  lan_port_s4: 0.3,
  pc1: 0.3,
  pc2: 0.3,
}

const getWorldPosition = (object) => {
  const worldPosition = new THREE.Vector3()
  object.getWorldPosition(worldPosition)
  return worldPosition
}

function traverseChildren(object, ports) {
  object.traverse((child) => {
    if (child.isMesh || child.isObject3D) {
      const name = child.name.toLowerCase()
      if (name.includes('lan_port')) {
        const worldPos = getWorldPosition(child)
        ports.value.lan.push(child)
        ports.value.lanPositions.push(worldPos)
      } else if (name.includes('wan_port')) {
        if (object.el.id === 'switch') {
          const worldPos = getWorldPosition(child)
          ports.value.wan = child
          ports.value.wanPosition = worldPos
        }
      }
    }
  })
}

const showConnectionMessage = (message) => {
  connectionMessage.value = message
  connectionStatus.value = true
  setTimeout(() => {
    connectionStatus.value = false
  }, 2000)
}

const addHighlight = (deviceId) => {
  let entityId = deviceId
  if (['lan_port_1', 'lan_port_2', 'lan_port_3'].includes(deviceId)) {
    entityId = 'router'
  } else if (['wan_port_s', 'lan_port_s1','lan_port_s2' ,'lan_port_s4'].includes(deviceId)) {
    entityId = 'switch'
  }
  if (deviceId === 'wan_port_s' || deviceId.startsWith('lan_port_')) return
  const entity = document.getElementById(entityId)
  if (!entity) return
  removeHighlight(deviceId)
  const highlight = document.createElement('a-sphere')
  highlight.setAttribute('radius', highlightRadius[deviceId])
  highlight.setAttribute('color', '#000000')
  highlight.setAttribute('opacity', '0.2')
  highlight.setAttribute('material', 'transparent: true')
  highlight.setAttribute('id', `${deviceId}-highlight`)
  highlight.setAttribute('position', '-300 10 0')
  entity.appendChild(highlight)
}

const removeHighlight = (deviceId) => {
  const highlight = document.getElementById(`${deviceId}-highlight`)
  if (highlight) {
    highlight.remove()
  }
}

const updateHighlights = () => {
  Object.keys(highlightRadius).forEach((deviceId) => {
    removeHighlight(deviceId)
  })
  highlightedDevices.value.forEach((deviceId) => {
    addHighlight(deviceId)
  })
}

/* 画线：灰色网线 */
const createConnectionLine = (connectionId, fromPos, toPos) => {
  const start = new THREE.Vector3(fromPos.x, fromPos.y, fromPos.z)
  const end = new THREE.Vector3(toPos.x, toPos.y, toPos.z)
  const length = start.distanceTo(end)

  const material = new THREE.MeshBasicMaterial({
    color: '#9E9E9E',
    transparent: true,
    opacity: 1,
  })

  const cyl = new THREE.CylinderGeometry(0.005, 0.005, length, 16)
  const line = new THREE.Mesh(cyl, material)

  const midPoint = new THREE.Vector3().addVectors(start, end).multiplyScalar(0.5)
  line.position.copy(midPoint)

  const dir = new THREE.Vector3().subVectors(end, start).normalize()
  const q = new THREE.Quaternion().setFromUnitVectors(new THREE.Vector3(0, 1, 0), dir)
  line.setRotationFromQuaternion(q)

  const entity = document.getElementById(`connection-${connectionId}`)
  if (entity && entity.object3D) {
    entity.object3D.clear()
    entity.object3D.add(line)
  }
}

const checkRouterPortClick = (event) => {
  const intersection = event.detail.intersection
  if (!intersection) return 'router'
  const clickPoint = intersection.point

  if (routerPorts.value.lanPositions.length > 0) {
    const lanPos = routerPorts.value.lanPositions[0]
    const lanDistance =
      Math.sqrt(
        Math.pow(clickPoint.x - lanPos.x, 2) +
          Math.pow(clickPoint.y - lanPos.y, 2) +
          Math.pow(clickPoint.z - lanPos.z, 2)
      )
    if (lanDistance < 0.035) return 'lan_port_1'
  }
  if (routerPorts.value.lanPositions.length > 1) {
    const lanPos1 = routerPorts.value.lanPositions[1]
    const lanDistance1 =
      Math.sqrt(
        Math.pow(clickPoint.x - lanPos1.x, 2) +
          Math.pow(clickPoint.y - lanPos1.y, 2) +
          Math.pow(clickPoint.z - lanPos1.z, 2)
      )
    if (lanDistance1 < 0.035) return 'lan_port_2'
  }
  if (routerPorts.value.lanPositions.length > 2) {
    const lanPos2 = routerPorts.value.lanPositions[2]
    const lanDistance2 =
      Math.sqrt(
        Math.pow(clickPoint.x - lanPos2.x, 2) +
          Math.pow(clickPoint.y - lanPos2.y, 2) +
          Math.pow(clickPoint.z - lanPos2.z, 2)
      )
    if (lanDistance2 < 0.035) return 'lan_port_3'
  }
  return 'router'
}

const checkSwitchPortClick = (event) => {
  const intersection = event.detail.intersection
  if (!intersection) return 'switch'
  const clickPoint = intersection.point

  if (switchPorts.value.wanPosition) {
    const wanPos = switchPorts.value.wanPosition
    const wanDistance =
      Math.sqrt(
        Math.pow(clickPoint.x - wanPos.x, 2) +
          Math.pow(clickPoint.y - wanPos.y, 2) +
          Math.pow(clickPoint.z - wanPos.z, 2)
      )
    if (wanDistance < 0.06) return 'wan_port_s'
  }
  if (switchPorts.value.lanPositions.length > 3) {
    const lanPos = switchPorts.value.lanPositions[1]
    const lanDistance =
      Math.sqrt(
        Math.pow(clickPoint.x - lanPos.x, 2) +
          Math.pow(clickPoint.y - lanPos.y, 2) +
          Math.pow(clickPoint.z - lanPos.z, 2)
      )
    if (lanDistance < 0.06) return 'lan_port_s2'
  }
  if (switchPorts.value.lanPositions.length > 3) {
    const lanPos = switchPorts.value.lanPositions[3]
    const lanDistance =
      Math.sqrt(
        Math.pow(clickPoint.x - lanPos.x, 2) +
          Math.pow(clickPoint.y - lanPos.y, 2) +
          Math.pow(clickPoint.z - lanPos.z, 2)
      )
    if (lanDistance < 0.06) return 'lan_port_s4'
  }
  return 'switch'
}

const onDeviceClick = (deviceId, event) => {
  const modelKey = ['lan_port_1', 'lan_port_2', 'lan_port_3'].includes(deviceId)
    ? 'router'
    : ['wan_port_s', 'lan_port_s1','lan_port_s2','lan_port_s4'].includes(deviceId)
    ? 'switch'
    : deviceId

  if (!['lan_port_s2', 'lan_port_3', 'wan_port_s','lan_port_s2', 'lan_port_s4', 'pc1', 'pc2'].includes(deviceId)) {
    if (!modelsLoaded.value[modelKey]) {
      console.log(`模型 ${modelKey} 未加载完成`)
      return
    }
  }

  if (deviceId === 'router') {
    const actualDevice = checkRouterPortClick(event)
    if (actualDevice === null) return
    deviceId = actualDevice
  } else if (deviceId === 'switch') {
    const actualDevice = checkSwitchPortClick(event)
    if (actualDevice === null) return
    deviceId = actualDevice
  }

  if (selectedDevices.value.includes(deviceId)) {
    selectedDevices.value = selectedDevices.value.filter((id) => id !== deviceId)
    highlightedDevices.value = highlightedDevices.value.filter((id) => id !== deviceId)
  } else {
    selectedDevices.value.push(deviceId)
    highlightedDevices.value.push(deviceId)
  }

  updateHighlights()

  if (selectedDevices.value.length === 2) {
    const [device1, device2] = selectedDevices.value
    attemptConnection(device1, device2)
  }
}

const attemptConnection = (device1, device2) => {
  const isValidConnection = validConnections.some(
    (pair) => pair.includes(device1) && pair.includes(device2)
  )

  if (!isValidConnection) {
    showConnectionMessage('无效的连接组合！')
    setTimeout(() => {
      selectedDevices.value = []
      highlightedDevices.value = []
      updateHighlights()
    }, 1000)
    return
  }

  const connectionExists = connections.value.some(
    (conn) =>
      (conn.from === device1 && conn.to === device2) ||
      (conn.from === device2 && conn.to === device1)
  )
  if (connectionExists) {
    showConnectionMessage('这两个设备已经连接！')
    setTimeout(() => {
      selectedDevices.value = []
      highlightedDevices.value = []
      updateHighlights()
    }, 1000)
    return
  }

  const connectionId = `${device1}-${device2}-${Date.now()}`
  connections.value.push({ id: connectionId, from: device1, to: device2 })

  nextTick(() => {
    const lineKeyA = deviceToLineMap[device1]
    const lineKeyB = deviceToLineMap[device2]
    const fromPos = devicePositions[lineKeyA]
    const toPos = devicePositions[lineKeyB]

    if (fromPos && toPos) {
      createConnectionLine(connectionId, fromPos, toPos)
      showConnectionMessage(`${getDeviceName(device1)} 与 ${getDeviceName(device2)} 连接成功！`)

      const refA = lineVisibleRefs[device1]
      const refB = lineVisibleRefs[device2]
      if (refA) refA.value = !refA.value
      if (refB) refB.value = !refB.value
    } else {
      showConnectionMessage('连接失败：无法获取设备位置')
    }
  })

  setTimeout(() => {
    selectedDevices.value = []
    highlightedDevices.value = []
    updateHighlights()
  }, 1000)
}

const removeConnection = (connectionId) => {
  const conn = connections.value.find((c) => c.id === connectionId)
  connections.value = connections.value.filter((conn) => conn.id !== connectionId)
  const entity = document.getElementById(`connection-${connectionId}`)
  if (entity && entity.object3D) {
    entity.object3D.clear()
  }
  if (conn) {
    const refA = lineVisibleRefs[conn.from]
    const refB = lineVisibleRefs[conn.to]
    if (refA) refA.value = !refA.value
    if (refB) refB.value = !refB.value
  }
  showConnectionMessage('连接已断开')
}

const resetAll = () => {
  connections.value.forEach((conn) => {
    const entity = document.getElementById(`connection-${conn.id}`)
    if (entity && entity.object3D) {
      entity.object3D.clear()
    }
  })
  connections.value = []
  selectedDevices.value = []
  highlightedDevices.value = []
  updateHighlights()
  setAllLinesVisible(false)
  showConnectionMessage('所有连接已重置')
  showCompletionDialog.value = false
}

const getDeviceName = (deviceId) => {
  const names = {
    lan_port_s2: '交换机LAN2端口',
    lan_port_1: '路由器LAN1端口',
    wan_port_s: '交换机WAN端口',
    lan_port_s4: '交换机LAN4端口',
    pc1: 'PC1',
    pc2: 'PC2',
  }
  return names[deviceId] || deviceId
}

// 跳转到下一关
const goToNextLevel = () => {
  router.push('/home/sceneTwo')
}

onMounted(() => {
  const routerEntity = document.getElementById('router')
  if (routerEntity) {
    routerEntity.addEventListener('model-loaded', () => {
      modelsLoaded.value.router = true
      setTimeout(() => {
        traverseChildren(routerEntity.object3D, routerPorts)
      }, 100)
    })
  }

  const switchEntity = document.getElementById('switch')
  if (switchEntity) {
    switchEntity.addEventListener('model-loaded', () => {
      modelsLoaded.value.switch = true
      setTimeout(() => {
        traverseChildren(switchEntity.object3D, switchPorts)
      }, 300)
    })
  }

  ;['pc1', 'pc2'].forEach((deviceId) => {
    const entity = document.getElementById(deviceId)
    if (entity) {
      entity.addEventListener('model-loaded', () => {
        modelsLoaded.value[deviceId] = true
      })
    }
  })
})
</script>

<style scoped>
.classroom-container {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.control-panel {
  position: absolute;
  top: 20px;
  right: 20px;
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 20px;
  border-radius: 10px;
  min-width: 280px;
  font-family: Arial, sans-serif;
  z-index: 10;
}

.control-panel h3 {
  margin: 0 0 15px 0;
  color: #4cc3d9;
}

.device-status {
  margin-bottom: 20px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.device-name {
  font-weight: bold;
}

.status {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status.active {
  background: #00ff00;
  color: black;
}

.connections-list {
  margin-bottom: 20px;
}

.connections-list h4 {
  margin: 0 0 10px 0;
  color: #ff6600;
}

.connections-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.connections-list li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 5px 0;
  border-bottom: 1px solid #333;
}

.remove-btn {
  background: #ff4444;
  color: white;
  border: none;
  padding: 2px 8px;
  border-radius: 3px;
  cursor: pointer;
  font-size: 10px;
}

.remove-btn:hover {
  background: #ff6666;
}

.reset-btn {
  background: #4cc3d9;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 5px;
  cursor: pointer;
  width: 100%;
  margin-bottom: 15px;
}

.reset-btn:hover {
  background: #6dd5ed;
}

.progress-section {
  margin-top: 15px;
}

.progress-section h4 {
  margin: 0 0 10px 0;
  color: #4cc3d9;
  font-size: 14px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #333;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4cc3d9, #00ff00);
  transition: width 0.3s ease;
}

/* 完成任务弹窗样式 */
.completion-content {
  text-align: center;
  padding: 20px 0;
}

.completion-content p {
  margin: 10px 0;
  font-size: 16px;
  line-height: 1.5;
}

.completion-list {
  list-style: none;
  padding: 0;
  margin: 20px 0;
  text-align: left;
}

.completion-list li {
  padding: 8px 0;
  color: #28a745;
  font-weight: 500;
  font-size: 14px;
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
