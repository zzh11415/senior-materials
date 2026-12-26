# 传薪 · 学长资料传承库（前端）

按 `docs/接口契约.md` 实现的 Vue 3 前端。零 UI 组件库，样式与动效全部自研。

```bash
npm install
npm run dev      # http://localhost:5173
npm run build    # 先 vue-tsc 再 vite build，产物在 dist/
```

后端默认跑在 `http://localhost:8080`，代理配置在 `vite.config.ts`（`/api`、`/uploads`、`/login`）。
换地址只改这一处即可。

## 启动真实后端

默认模式就是接真实后端（`CX_MOCK` 未设置时）。启动顺序：

1. MySQL 独立实例（3307，chuanxin 库在这里，不是系统 3306）：用 `qiwen-runtime/mysql.ini` 启动，等 3307 监听。
2. 后端 jar（8080）：`java -jar chuanxin/target/chuanxin-1.0.0.jar`。
3. 前端：`npm run dev`（注意 Vite 只绑 `[::1]`，浏览器用 `http://localhost:5173`）。

- 登录走根路径 `POST /login`（表单编码），CSRF 同时覆盖登录本身：先 GET `/api/me` 拿 `XSRF-TOKEN` cookie，登录后后端会换发新 token，`http.ts` 每次现读所以无感。
- 跑旧 mock 回归测试（`cx-func-test.py` 等）：另起 `$env:CX_MOCK="1"` 的 dev 实例（可在 5174 端口）。

## 技术栈

Vue 3.5（`<script setup>`）· Vite 6 · TypeScript strict · Pinia 2 · Vue Router 4 · Axios 1

## 目录

```
src/
├─ api/            按资源拆分的请求层（http.ts 统一解包 / CSRF / 401）
├─ components/
│  ├─ ui/          CxButton CxChip CxTabs CxField CxModal CxPager
│  │               CxEmpty CxSkeleton CxAvatar CxIcon
│  ├─ motion/      CxReveal CxCountUp CxSection CxMarquee CxIndexRail
│  │               CxEyeMascot CxPaperBackdrop
│  ├─ auth/        CxAuthMascot（登录页左侧「书堆上的猫」，眼睛跟鼠标 / 密码框聚焦闭眼）
│  ├─ home/        CxEditorialCase CxCommunityHub CxUploadSection
│  └─ MaterialCard.vue
├─ composables/    useInView useTheme useMediaQuery useCooldown useAuthGate usePendingUpload
├─ layouts/        DefaultLayout（吸顶玻璃导航）AuthLayout AdminLayout
├─ pages/          15 个页面（含 admin/ 三个）
├─ stores/         user（probe 去重）toast
├─ dev/            mockApi：本地 mock 后端（默认关，CX_MOCK=1 开）
├─ styles/         fonts.css tokens.css base.css ui.css motion.css
├─ types/api.ts    与契约逐字段对齐的 VO / DTO
└─ utils/format.ts 字节、时间、类型色、校验常量
```

## 契约落地要点

| 契约条目                                   | 实现位置                                             |
| ------------------------------------------ | ---------------------------------------------------- |
| 统一响应 `{code,message,data}`             | `api/http.ts` 拦截器解包，非 0 抛 `ApiError`         |
| CSRF：`X-CSRF-Token` 取自 `cx_csrf` cookie | `http.ts` 每次请求现取现用（不缓存，避免轮换后失效） |
| 401 → 清态跳登录                           | `http.ts` + `main.ts` 的 `setUnauthorizedHandler`    |
| `status` 为 `0\|1` 数字                    | 审核/下架/筛选全部传数字，非字符串枚举               |
| 上传 200MB / 禁用后缀                      | `utils/format.ts` + 上传页 `check()`                 |
| 预览、下载走 `id`                          | `previewUrl(id)` / `downloadUrl(id)`                 |
| 课程按学期分组                             | `api/courses.ts` `groupBySemester()`                 |
| 管理端 `/api/admin/**`                     | `api/admin.ts`，路由 `meta.role` 守卫                |

## 交互约定

- 资料审核通过才对全员可见；未登录访问受限操作会带 `redirect` 跳登录。
- 帖子删除仅作者或管理员；评论没有删除接口，因此界面上也不提供。
- 头像上传走 `PUT /api/profile`，同步更新本地用户态。
- 感谢同一用户重复点击由后端返回 `409/4006`，前端转为「已经感谢过了」提示。

## 首页（`/`）

- 结构：故事（`#story`）→ 首屏主标语（`#top`）→ 资料中心（`#hub`）→ 上传区（`#upload`）→ 结尾 CTA；侧边索引轨 3 项：`01 故事 / 02 资料中心 / 03 上传`。
- 首屏只保留主标题「把学长手里的资料，传到下一个人手上。」、一句事实说明、`浏览资料库` / `上传一份资料` 两个入口，以及一行真实数字（份数 / 课程数 / 讨论数）；不再有两侧悬浮数据卡、假投票、图片板、类型分布卡、自动轮播时间线、初心卡。
- 「为接力而建」bento 整块移除（口号主张、笔记占比、工作台照片、功能说明卡、假标签、引用帖）；它的统计与讨论内容由资料中心承担。原 `CxHeroConstellation.vue`、`CxBuiltBento.vue` 与只被它们引用的 `workspace.webp`、`reading.webp` 已删除。
- **跟着鼠标走的交互**（只在精细指针设备悬停时生效，触屏与「减少动态效果」下全部静止；静止画面与原首页一致）：胶囊按钮磁吸（首屏 / 结尾 4 个 CTA + 资料中心 2 个按钮，最多偏移 10px，移出后弹回）；「接力瞬间」相纸跟随指针 3D 倾斜（±6°）+ 照片视差与表面柔光；资料中心大面板与上传弹层带边框追光（上传弹层另有表面柔光）。由 `src/directives/cursorFx.ts` 的 `v-magnet` / `v-spotlight` 与 `CxEditorialCase.vue` 内的指针处理驱动，不新增依赖。
- **文案直白、去 AI 味（实用化）**：故事卡片去掉英文小标（The Library / The Notes…）与参考稿模板残留的 `Client / Type` 元信息，五张相纸的小标签改为功能名「资料库 / 讨论区 / 笔记与真题 / 毕业之前 / 经验长文」，底字改为「把资料 / 传下去」；资料中心去掉「✦ 02 — 社区一览 · Community hub」与纯装饰的「本周接力」七日柱状小日历，横幅直接写清归档方式与「PDF 和图片在线预览、其他格式下载后打开」；上传区改为「把资料传上来，只要三步。」并写清上传即上架、事后核对、下载与感谢数显示在个人主页；结尾 CTA 与页脚简介改成实际能做什么。首屏主标语「把学长手里的资料，传到下一个人手上。」及说明句保持不变。
- **背景纸纹掠光**：首页由 `CxPaperBackdrop.vue` 在 `.cx-home` 内铺一层固定底层（炭黑手工纸纹 + 冷白斜向掠光 + 指针暖光池）；`#story` 等五段改为透明底，仍由 `.cx-home` 提供 `rgb(5, 5, 6)` 夜航底并压在纸纹之上。详见下方「纸纹掠光（全站背景）」。

## 资料库页（`/materials`）

- **视觉基调（语雀式书卷气）**：浅色为米白纸感页面 `#f3efe6` + 纸白卡片 `#fffdf8` + 暖墨字色；主强调色森林绿 `#16795a`，暖琥珀 `#b07428` 只做小面积点缀（热门角标、感谢心形）；深色为墨绿黑 `#0e120f` / `#161b17` + 浅粉绿 `#5cbf93`。全站 `h1`、资料库标题与资料卡标题使用自托管思源宋体（`--cx-font-serif`）。
- **三级层级：课程 → 类型 → 资料**。桌面端（>1080px）左侧是 196px 宽的吸顶「课程目录」（按学期分组的 8 门课 + 全部资料，带真实份数，当前项绿底绿字），窄屏折叠为工具条里的课程下拉。`MaterialsPage.vue` 拉一次全量池（`size=50`，最多 8 页 = 400 份）只为目录份数，列表仍走正常分页请求。
- 页头只保留标题「资料库」；结果行显示 `26 份资料`（筛选时为 `筛出 N 份`），不再重复堆统计数字和说明句。
- 主列顶部是单行吸顶工具条（类型 `CxTabs` → 搜索；桌面端隐藏课程下拉，由左侧目录承担），搜索占位统一为 `搜索资料`；滚动吸顶后切换为实底 + 投影（哨兵 + `IntersectionObserver`，不监听 scroll）；其下结果行显示份数与当前筛选 chips，点 chip 移除单项、「清除筛选」一键清空并同步 URL。**不提供排序控件**，因为 `GET /api/materials` 契约只支持 `courseId, type, keyword, page, size`（列表固定按创建时间倒序）。**搜索入口去重**：资料库页不再渲染页头的全局搜索框，只保留工具条搜索；其他页面保留页头搜索，提交后跳 `/materials?keyword=…` 并回填工具条（开发 mock 的 `filterMaterials()` 已按契约读取 `keyword` 参数）。
- **精简资料卡**（先减信息再谈装饰）：纸白底 + 轻描边 + 静态纸片阴影（`--cx-card-shadow`），去掉顶部 3px 色条，类型靠彩色图标块 + 类型名区分；右上角一枚胶囊合并 `格式 · 体积`（如 `PDF · 2.3MB`）；摘要展示具体知识点（不重复课程名）；归属降为一行轻文字 `课程 · 年级`（无带框胶囊）；指标只留下载数一个主数字（18px +「次下载」）；页脚单行：首字头像 + 上传者名称，右侧时间（专业身份、感谢数不占列表卡片，详情页保留）。时间统一为「刚刚 / N 分钟前 / N 小时前 / N 天前 / M 月 D 日 / YYYY-MM-DD」。角标只保留下载 ≥ 1000 的琥珀色「热门」；hover / focus 为森林绿描边。
- `MaterialCard` 的 `compact` prop 供详情页「同一门课的其他资料」侧栏使用：改用 `--cx-surface-2` 底，隐藏数据条、归属行、头像与角标，保留纯格式胶囊与紧凑元信息行（`体积 · N 次下载`）。
- 右侧无用侧栏（下载榜、热门课程、考试周倒计时）保持移除；桌面端左目录 + 右主列，1440 下每行 3 张卡（≤1080 目录收起为下拉、2 列，≤640 单列）。`CxAsideCard` 仍由上传页使用；`CxRankList`、`CxExamCountdown`、`CxTagCloud`、`CxTypeBars` 目前无引用但文件保留。
- 分页器只保留页码按钮（不再显示「第 x / y 页 · 每页 12 份」）；空结果只有标题「没有匹配的资料」+「清空筛选」按钮。

## 讨论区（`/discussions`）

- 右侧整块侧栏（回复最多的帖 / 常驻答疑人 / 不知道问什么 / 本页热度 / 提问指南 / 考试周倒计时）已全部移除；帖子列表与搜索栏占满 1280 容器宽度，保留发起讨论、搜索、分页、空状态与详情页「带着问题来」的标题预填。

## 登录 / 注册 / 找回密码页（`/login` `/register` `/forgot`）

- **两栏结构**（`AuthLayout.vue`）：顶部品牌栏（传薪 logo + 明暗切换）；主区左右两栏——左侧是圆角「舞台」面板（薄荷绿到米白的渐变 + 右上角淡点阵纸 + 淡投影），面板里只有一幅插画；右侧是表单卡片（`--cx-surface` + 1px 描边 + 与舞台同级的轻投影）。整组内容在视口内垂直居中，舞台高度 `clamp(560px, 68vh, 656px)`；舞台在左、卡片在右，二者中线对齐。左侧不再有任何标题、标语或类型 chip，插画上的气泡是唯一的文字。
- **插画「书堆上的猫」**（`src/components/auth/CxAuthMascot.vue`，600×520 矢量场景，纯 SVG + CSS 变量）：橘猫坐在三本叠放的书上，尾巴垂在书堆右侧，周围有圆形柔光、虚线轨道、两张倾斜飘卡（「笔记」「真题」）与零星纸屑；头顶右上角是一只带小尾巴的对话气泡（默认「你输密码，我闭眼。」，闭眼时换成「闭眼了，放心输。」）。
- **眼睛跟随**：精细指针设备上监听 `pointermove`，以双眼连线中点为原点把指针方向压成 `[-1, 1]`（`1 − exp(−距离/280)`），用 rAF 缓动写入 `--cx-mascot-x / y / tilt` 三个 CSS 变量：瞳孔平移（±12px / ±8px）、猫身随 `tilt` 轻微旋转、两脚落地微移；缓动收敛后自动停 rAF、失焦 / 滚出时回到中位。触屏（无 hover / 非精细指针）不绑定任何指针监听。
- **密码框即闭眼**：`AuthLayout.vue` 在根节点用 `focusin / focusout` 委托判断焦点元素是否为密码域（`input[type=password]` 或 `autocomplete=current-password / new-password`），是则给插画传 `closed`：睁眼椭圆压扁淡出、弧形闭眼线淡入、两只小爪从书沿抬到脸颊、腮红放大加深、猫整体下沉 5px、气泡换词。路由切换时复位。
- **明文切换**：`LoginPage.vue` 密码框通过 `CxField` 的 `#tail` 插槽放了显示 / 隐藏按钮（`eye` / `eye-off` 图标，新增 `eye-off` 图标 key），`@mousedown.prevent` 让焦点留在输入框上，所以点眼睛切换明文时猫不会睁眼；显示状态由 `autocomplete` 判断，不依赖 `type=password`。注册 / 找回页的 `autocomplete=new-password` 同样触发闭眼。
- **响应式**：≤980px 单栏，舞台缩成卡片上方的横幅（猫宽 `min(280px, 58vw)`）；≤600px 只留猫与气泡（`min(248px, 76vw)`），卡片圆角与内边距收紧；两处都没有横向溢出、插画不被裁切。
- **动效约束**：飘卡上下浮动与尾巴摆动为 CSS keyframes（4.2–5.6s）；`prefers-reduced-motion: reduce` 下全部 keyframes 关闭、不绑定指针监听、不启动 rAF、不随机眨眼，但闭眼 / 睁眼状态仍即时切换（无过渡）。随机眨眼间隔 2.6–5.6s，仅精细指针、非减弱动态且页面可见时进行；`document.hidden` 时取消未完成的眨眼。
- 全部颜色走 `tokens.css` 的 `--cx-auth-*`（浅色在 `:root`、深色在 `:root[data-theme="dark"]`），组件内无原始色值。

## 动效

进场（`CxReveal` 分级延迟、`cx-mask-line` 遮罩行、sticky 双栏）、状态（tab 滑动下划线、开关、toast 滑入、弹窗 spring 缩放、骨架扫光）、强调（`CxCountUp` 数字滚动、`CxMarquee` 跑马灯、下载进度条、hover 微交互）。
全部尊重 `prefers-reduced-motion`：动效直接塌成无位移的淡入。

## 明暗主题

`index.html` 内联脚本在首帧前写入 `data-theme`（localStorage → 系统偏好），避免闪白；`useTheme()` 负责切换与持久化。

## 环境背景（非首页）

- 由 `DefaultLayout.vue` 统一渲染一层固定底层 `.cx-ambient`（`position: fixed; inset: 0; pointer-events: none; aria-hidden`），首页不渲染、沿用夜航画布；资料库、详情、讨论区、上传、后台等页面共享。
- 参考 GitHub 上的 Aurora Grid / Magic UI Animated Grid Pattern，纯 CSS 实现四层效果：44px 细线方格纸（暖墨 / 浅绿线）；对齐网格的 40px 呼吸亮格（按视口随机 8–20 个，固定种子、resize 时 rAF 重建，约两成为琥珀色）；左上森林绿 / 右上琥珀 / 下方青绿三团缓慢漂移的柔光；一条 18s 斜向扫光。
- 网格与亮格整体由椭圆 `mask-image` 蒙版向四周和底部淡出；所有颜色走 `tokens.css` 的 `--cx-ambient-*` 令牌（浅色 / 深色各一套）。
- 性能与动效约束：只动画 `transform` / `opacity`；`prefers-reduced-motion: reduce` 下停止漂移与扫光、隐藏扫光、亮格改为静态低透明度。

## 纸纹掠光（全站背景）

- `src/components/motion/CxPaperBackdrop.vue`（零依赖：Canvas 2D 纸纹 + CSS 掠光 + 指针光池）是整页固定背景层，`position: fixed; inset: 0; z-index: 0; pointer-events: none; aria-hidden="true"`。
- **纸纹**：程序生成的 256×256 无缝贴图（固定种子，局部颗粒 + 低频云斑 + 短纤维 + 少量纸屑）；同一张画布同时含「暖白纤维高光」与「深色纸齿暗粒」，浅色纸面显暗粒，夜航深底显纤维。画布按 `min(devicePixelRatio, 1.5)` 生成并重复平铺。
- **掠光**：一条由右上向左下缓慢摆动的大柔光带（`28s` 往复，只动 `transform`）；长轴用渐变收光，短轴用 `mask-image` 淡出两端，旋转后不出现直边接缝。纸纹/掠光/光池用色全部走 `tokens.css` 的 `--cx-paper-*`。
- **指针光池**：精细指针设备上，一片暖光带缓动跟随鼠标并轻推掠光横向偏移；靠拢后自动停止 rAF，静止时无逐帧开销。触屏 / 无悬停设备不绑定指针事件，光池停在默认位置。
- **页面接入**：首页 `HomePage.vue` 在 `.cx-home` 内挂载，并强制用深色一组令牌（不随主题变亮），五段内容背景透明以透出纸纹；非首页由 `DefaultLayout.vue` 在既有 `.cx-ambient` 之后挂载同一组件，浅色米白纸 / 深色墨绿纸随主题切换。`.cx-main`（`z-index: 1`）与各卡片保持原层级，纸面不拦截点击。
- **减弱动效**：`prefers-reduced-motion: reduce` 下掠光带 `animation: none` 定格在静止位置，不绑定指针事件、不启动 rAF，只保留静态纸纹。

## 已知边界

- 未内置真实后端的 mock 数据，接口不通时页面会显示错误态而非假数据。
- 后台三页只按契约做增删改查，不含批量操作。
- 移动端做了适配（触屏禁用 hover 动效、导航折叠），但没有做原生级手势。

## 首页素材署名

首页改版（2026-12）的视觉素材全部本地化在 `public/` 下，离线可用。

### 图片（Unsplash License）

五张照片来自 [Unsplash](https://unsplash.com/license)（可免费商用、无需署名，此处自愿列出来源），已压缩为 `.webp` 存放在 `public/images/`：

| 文件               | Unsplash 原图 ID                   | 使用位置                      |
| ------------------ | ---------------------------------- | ----------------------------- |
| `library.webp`     | `photo-1507842217343-583bb7270b66` | `#story` 书架之间             |
| `study-group.webp` | `photo-1523240795612-9a054b0db644` | `#story` 讨论区里             |
| `notes.webp`       | `photo-1517842645767-c639042777db` | `#story` 笔记与真题（默认卡） |
| `writing.webp`     | `photo-1455390582262-044cdead277a` | `#story` 经验长文             |
| `graduates.webp`   | `photo-1541339907198-e08756dedf3f` | `#story` 毕业之前             |

原图地址格式：`https://images.unsplash.com/<上表中的 ID>`。

### 字体（SIL Open Font License 1.1）

- **Noto Sans SC（思源黑体）** 可变字重 `100..900`：首页正文、按钮、页头与页脚。自托管在 `public/fonts/noto-sans-sc/`（101 个 unicode-range 分片 woff2，共约 4.3 MB）。
- **Noto Serif SC（思源宋体）** 可变字重 `200..900`：首页各级标题与展示字。自托管在 `public/fonts/noto-serif-sc/`（101 个 unicode-range 分片 woff2，共约 5.8 MB）。
- 两类字体的 `@font-face` 声明都在 `src/styles/fonts.css`（由 Google Fonts CSS 重写为本地路径生成），许可证分别见各自目录下的 `OFL.txt`。`main.ts` 全局只引入声明文件，不触发下载。
- 字体令牌在 `tokens.css`：`--cx-font-home`（Noto Sans SC 栈）与 `--cx-font-serif`（Noto Serif SC 栈）。
- **作用范围**：黑体只在首页生效（`.cx-home` 覆盖 `--cx-font: var(--cx-font-home)`，`DefaultLayout` 在首页给页头/页脚加 `cx-header--home` / `cx-foot--home`）；宋体用于首页全部标题类 + 全站 `h1`、资料库标题与资料卡标题（`--cx-font-serif`）。其他页面正文仍用系统字体栈，不请求黑体分片；进入 `/materials` 等非首页会按需加载宋体分片。
- 实测（1440×900 首页）：按需加载 18 片黑体 + 10 片宋体，共约 1.65 MB；`/materials` 实测 0 片黑体 + 13 片宋体（仅标题 / 卡片标题字形）。等宽标签（`--cx-font-mono`）与首页仪表盘内部的小标题保持系统 / 黑体，不额外加载字体。原 `--cx-font-display`（Bahnschrift / Arial Narrow）已移除。
