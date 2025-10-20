import { defineStore } from 'pinia';

export const useVisibilityStore = defineStore('visibility', {
  state: () => ({
    mainVisible: true, 
  }),
  actions: {
    toggleVisibility(): void {
      this.mainVisible = !this.mainVisible; 
    },
  },
});
