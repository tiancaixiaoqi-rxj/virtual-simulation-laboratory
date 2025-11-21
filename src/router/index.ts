import { createRouter, createWebHashHistory } from "vue-router";

// 路由规则
const routes = [
  {
    path: "/",
    name: "main",
    redirect: "/home",
    children: [
      {
        path: "home",
        name: "home",
        component: () => import("@/views/Home.vue"),
         children: [
          {
            path: "sceneOne",
            name: "sceneOne",
            component: () => import("@/views/sceneOne.vue"),
           },
          {
            path: "sceneTwo",
            name: "sceneTwo",
            component: () => import("@/views/sceneTwo.vue"),
          },
          {
            path: "sceneThree",
            name: "sceneThree",
            component: () => import("@/views/sceneThree.vue"),
          },
          {
            path: "sceneFour",
            name: "sceneFour",
            component: () => import("@/views/sceneFour.vue"),
          },
          {
            path: "sceneFive",
            name: "sceneFive",
            component: () => import("@/views/sceneFive.vue"),
          },
          {
            path: "sceneSix",
            name: "sceneSix",
            component:() => import("@/views/sceneSix.vue"),
          },
         ],
      },
      {
        path: "user",
        name: "user",
        component: () => import("@/views/User.vue"),
      },
    ],
  },
  {
      path: "/login",
      name: "login",
      component: () => import("@/views/Login.vue"),
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

export default router;
