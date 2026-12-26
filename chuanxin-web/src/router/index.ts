import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import { useUserStore } from "@/stores/user";

/* ============================================================
   路由
   - meta.guest: 仅未登录可看（登录/注册页）
   - meta.auth:  需要登录
   - meta.admin: 需要 ROLE_ADMIN（前端守卫不是安全边界，后端仍会 403）
   ============================================================ */

const routes: RouteRecordRaw[] = [
  {
    path: "/",
    component: () => import("@/layouts/DefaultLayout.vue"),
    children: [
      {
        path: "",
        name: "home",
        component: () => import("@/pages/HomePage.vue"),
        meta: { title: "传薪 · 学长资料传承库" },
      },
      {
        path: "materials",
        name: "materials",
        component: () => import("@/pages/MaterialsPage.vue"),
        meta: { title: "资料库" },
      },
      {
        path: "materials/:id",
        name: "material-detail",
        component: () => import("@/pages/MaterialDetailPage.vue"),
        props: true,
        meta: { title: "资料详情" },
      },
      {
        path: "upload",
        name: "upload",
        component: () => import("@/pages/UploadPage.vue"),
        meta: { title: "上传资料", auth: true },
      },
      {
        path: "discussions",
        name: "discussions",
        component: () => import("@/pages/DiscussionsPage.vue"),
        meta: { title: "讨论区" },
      },
      {
        path: "discussions/:id",
        name: "post-detail",
        component: () => import("@/pages/PostDetailPage.vue"),
        props: true,
        meta: { title: "帖子详情" },
      },
      {
        path: "me",
        name: "profile",
        component: () => import("@/pages/ProfilePage.vue"),
        meta: { title: "个人中心", auth: true },
      },
      {
        path: "me/materials",
        name: "my-materials",
        component: () => import("@/pages/MyMaterialsPage.vue"),
        meta: { title: "我的上传", auth: true },
      },
    ],
  },
  {
    path: "/",
    component: () => import("@/layouts/AuthLayout.vue"),
    children: [
      {
        path: "login",
        name: "login",
        component: () => import("@/pages/LoginPage.vue"),
        meta: { title: "登录", guest: true },
      },
      {
        path: "register",
        name: "register",
        component: () => import("@/pages/RegisterPage.vue"),
        meta: { title: "注册", guest: true },
      },
      {
        path: "forgot",
        name: "forgot",
        component: () => import("@/pages/ForgotPage.vue"),
        meta: { title: "找回密码", guest: true },
      },
    ],
  },
  {
    path: "/admin",
    component: () => import("@/layouts/AdminLayout.vue"),
    meta: { admin: true },
    children: [
      { path: "", name: "admin", redirect: { name: "admin-dashboard" } },
      {
        path: "dashboard",
        name: "admin-dashboard",
        component: () => import("@/pages/admin/DashboardPage.vue"),
        meta: { title: "数据看板", admin: true },
      },
      {
        path: "materials",
        name: "admin-materials",
        component: () => import("@/pages/admin/MaterialAuditPage.vue"),
        meta: { title: "资料审核", admin: true },
      },
      {
        path: "courses",
        name: "admin-courses",
        component: () => import("@/pages/admin/CourseManagePage.vue"),
        meta: { title: "课程管理", admin: true },
      },
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: () => import("@/pages/NotFoundPage.vue"),
    meta: { title: "页面不存在" },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(_to, _from, saved) {
    return saved ?? { top: 0 };
  },
});

router.beforeEach(async (to) => {
  const user = useUserStore();
  // 首屏之前先确认会话（probe 内部已做并发去重）
  if (!user.ready) await user.probe();

  const authed = user.isLogin();

  if (to.meta.guest && authed) {
    return {
      name:
        typeof to.query.redirect === "string"
          ? (to.query.redirect as string)
          : "home",
    };
  }
  if ((to.meta.auth || to.meta.admin) && !authed) {
    return { name: "login", query: { redirect: to.fullPath } };
  }
  if (to.meta.admin && authed && !user.isAdminRole()) {
    return { name: "home" };
  }
  return true;
});

router.afterEach((to) => {
  const title = typeof to.meta.title === "string" ? to.meta.title : "传薪";
  document.title =
    title === "传薪 · 学长资料传承库" ? title : `${title} · 传薪`;
});

export default router;
