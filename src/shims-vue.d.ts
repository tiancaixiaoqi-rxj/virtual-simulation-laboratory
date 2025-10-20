declare module '*.vue' {
    import { DefineComponent } from 'vue'
    // 为 .vue 文件提供类型信息
    const component: DefineComponent<{}, {}, any>
    export default component
  }
  