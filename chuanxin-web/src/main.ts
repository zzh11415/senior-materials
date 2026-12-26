import { createApp } from "vue";
import { createPinia } from "pinia";
import App from "./App.vue";
import router from "./router";
import { setUnauthorizedHandler } from "./api/http";
import { useUserStore } from "./stores/user";

import "./styles/fonts.css";
import "./styles/tokens.css";
import "./styles/base.css";
import "./styles/motion.css";
import "./styles/ui.css";

const app = createApp(App);
app.use(createPinia());
app.use(router);

const user = useUserStore();

// 请求返回 401 → 清空本地登录态。
// 只有「本来需要登录」的页面才跳去登录页；公共页面上这只是静默登出，
// 不能因为一次会话探测失败就把正在浏览资料库的人整页踢走。
setUnauthorizedHandler((from) => {
  user.clear();
  const route = router.currentRoute.value;
  if (!route.meta.auth && !route.meta.admin) return;
  if (route.name !== "login") {
    router.replace({
      name: "login",
      query: from && from !== "/" ? { redirect: from } : {},
    });
  }
});

app.config.errorHandler = (err, _vm, info) => {
  console.error(`[chuanxin] ${info}`, err);
};

app.mount("#app");
