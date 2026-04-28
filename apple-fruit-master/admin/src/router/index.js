import { createRouter, createWebHashHistory } from "vue-router";
import Layout from "@/layouts/index.vue";
import { publicPath } from "@/config";

export const constantRoutes = [
  {
    path: "/",
    redirect: "/admin/list",
    hidden: true,
  },
  {
    path: "/login",
    component: () => import("@/views/login/index.vue"),
    hidden: true,
  },
  {
    path: "/401",
    name: "401",
    component: () => import("@/views/401.vue"),
    hidden: true,
  },
  {
    path: "/404",
    name: "404",
    component: () => import("@/views/404.vue"),
    hidden: true,
  },
];

export const asyncRoutes = [
  {
    path: "/admin",
    component: Layout,
    redirect: "/admin/list",
    meta: { title: "管理员管理", icon: "UserFilled" },
    children: [
      {
        path: "list",
        name: "AdminManage",
        component: () => import("@/views/admin/index.vue"),
        meta: {
          title: "管理员管理",
          icon: "UserFilled",
          permissions: ["superAdmin", "admin"],
        },
      },
    ],
  },
  {
    path: "/user",
    component: Layout,
    redirect: "/user/list",
    meta: { title: "用户管理", icon: "User" },
    children: [
      {
        path: "list",
        name: "UserManage",
        component: () => import("@/views/user/index.vue"),
        meta: {
          title: "用户管理",
          icon: "User",
        },
      },
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    redirect: "/404",
    hidden: true,
  },
];

const router = createRouter({
  history: createWebHashHistory(publicPath),
  routes: constantRoutes,
  scrollBehavior() {
    return { top: 0 };
  },
});

export function resetRouter() {
  try {
    router.getRoutes().forEach((route) => {
      const { name } = route;
      if (name && name !== "Login") {
        router.hasRoute(name) && router.removeRoute(name);
      }
    });
  } catch (error) {
    window.location.reload();
  }
}

export default router;
