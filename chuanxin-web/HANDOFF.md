# 传薪 · 学长资料传承库 — 前端交接说明

> 给接手修改的 AI / 工程师。本文件自包含：读完即可动手，不需要读历史对话。
> 生成时间：2026-12-23 · 项目路径：`%USERPROFILE%\Desktop\senior-materials\chuanxin-web`

---

## 1. 这是什么

校园「学长资料传承库」的**前端**，实现自接口契约文档。产品定位一句话（首页主文案，不要改）：

> **把学长手里的资料，传到下一个人手上。**

重点是**资料传承**，不只是资料下载。

- 技术栈：Vue 3.5 + Vite 6 + TypeScript 5.7 + Pinia 2 + vue-router 4 + axios
- **没有 UI 库、没有动画库、没有 Tailwind**，全部手写 CSS + 设计令牌
- 规模：src 下 15,041 行
- 后端契约：`%USERPROFILE%\Desktop\senior-materials\chuanxin\docs\接口契约.md`（740 行）
- 风格规范：`%USERPROFILE%\Desktop\senior-materials\chuanxin\docs\前端风格规范.md`（622 行）
- 测试用例：`%USERPROFILE%\Desktop\senior-materials\chuanxin\docs\测试用例表.md`
- 当前用 **mock 数据**跑通（`src/dev/mockApi.ts` + `src/dev/fixtures.ts`），所以页面能独立运行

### 运行

```bash
cd <项目根>/chuanxin-web
npm run dev        # http://localhost:5173/
npm run typecheck  # vue-tsc --noEmit —— 必须退出码 0
npm run build
```

---

## 2. 硬性约束（违反 = 返工）

| 约束                                                                                      | 说明                                                                  |
| ----------------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| 不新增依赖                                                                                | 动效一律用原生 CSS / `requestAnimationFrame` / `IntersectionObserver` |
| 组件内禁止裸 hex                                                                          | 所有颜色必须来自 `src/styles/tokens.css` 的 CSS 变量                  |
| 禁止 `!important`                                                                         | 靠选择器特异性和样式顺序解决                                          |
| 禁止渐变文字、火焰类特效                                                                  | 视觉基调是 Apple 式克制                                               |
| 必须支持 `prefers-reduced-motion: reduce`                                                 | 每个动效都要有降级分支（直接终态）                                    |
| 提交前跑 `npx prettier --write`                                                           | 否则格式漂移会让后续 diff 失真                                        |
| `<script setup>` 里不能写 `export interface`                                              | Vue 编译器拒绝 ES 导出；共享类型放 `src/components/blocks/types.ts`   |
| `withDefaults(defineProps<...>(), {...})` 若模板不用 `props` 就**不要**赋给 `const props` | 否则 `vue-tsc` 报 TS6133 未使用                                       |

---

## 3. 文件地图

```
src/
├─ styles/
│  ├─ tokens.css     ← 唯一色彩/字体/间距/动效来源（含浅色 + 深色两套）
│  ├─ base.css       ← reset、排版、.cx-container / .cx-split / .cx-aside
│  ├─ motion.css     ← 分区明暗、.cx-band 过渡带、揭示动画、页面转场
│  └─ ui.css         ← 按钮、输入、卡片、分页、模态等控件样式
├─ layouts/
│  ├─ DefaultLayout.vue   ← 吸顶导航 + 页脚 + 吉祥物坞 + 回顶按钮（第 451 行 .cx-foot）
│  ├─ AuthLayout.vue
│  └─ AdminLayout.vue
├─ components/
│  ├─ ui/            ← CxButton / CxIcon / CxChip / CxModal / CxPager / CxField / CxTabs / CxToasts / CxAvatar / CxEmpty / CxSkeleton
│  │   └─ icons.ts   ← 图标名 → SVG 路径（唯一的图标来源）
│  ├─ motion/        ← CxSection / CxReveal / CxCountUp / CxMarquee / CxIndexRail /
│  │                   CxMarginNote / CxContribGrid / CxHeroVisual / CxEyeMascot /
│  │                   CxMascotDock / CxHeroMosaic（未挂载）
│  ├─ blocks/        ← 侧栏积木：CxAsideCard / CxRankList / CxTypeBars / CxTagCloud /
│  │                   CxExamCountdown / CxCheckList / CxMiniStats / CxUploadPanel + types.ts
│  └─ MaterialCard.vue   ← 资料文件卡（类型色的主要消费者；`compact` 供详情页侧栏）
├─ pages/            ← Home / Materials / MaterialDetail / Discussions / PostDetail /
│                      Upload / MyMaterials / Profile / Login / Register / Forgot / NotFound
│   └─ admin/        ← Dashboard / CourseManage / MaterialAudit
├─ api/              ← http.ts（axios 封装，含 postMultipart 带进度）+ 各域接口
├─ composables/      ← useTheme / useInView / useAuthGate / useCooldown / useMediaQuery
├─ stores/           ← user.ts / toast.ts
├─ utils/format.ts   ← TYPE_META、typeStyle()、typeIcon()、体积/时间格式化、上传限制常量
├─ types/api.ts      ← 与后端契约 1:1 的 DTO
└─ dev/              ← mockApi.ts + fixtures.ts（本地跑通用）
```

---

## 4. 设计系统要点

### 4.1 唯一强调色

`--cx-accent: #0071e3`（深色 `#2997ff`）。**所有选中态、当前态、hover 主色都用它，不跟随资料类型色变化。**

### 4.2 资料类型固定识别色（全站视觉记忆的核心规则）

```
1 笔记  --cx-h-note  #5e7ce2   tint #dde8fb
2 真题  --cx-h-exam  #b45b6b   tint #fbe0e2
3 课件  --cx-h-slide #4e9e86   tint #d8efe5
4 经验  --cx-h-exp   #9c8246   tint #f4e8cf
5 其他  --cx-h-other #8a8a93   tint #e9e9ee
```

规则（`src/utils/format.ts` 的 `TYPE_META` + `typeStyle()` 是唯一实现处）：

1. 每种类型一个固定色，**永不因场景改变**
2. 卡片背景 = 同色**低饱和 tint**（`--cx-tint-*`）；**例外**：`MaterialCard.vue`（资料库与详情侧栏的文件卡）自 2026-12-24 改版起卡底统一用中性 `--cx-surface`（compact 用 `--cx-surface-2`），类型色只留在顶部 3px 色条 `.cx-mat__band`、类型图标块与类型标签上（见 §13.1）
3. 图标、标签、分类标识 = 这个固定色**本身**
4. 选中/hover/当前态 = **统一蓝** `--cx-accent`

`typeStyle(type)` 返回挂在卡片根节点的三个变量：`--cx-type`（实色）、`--cx-type-bg`（tint 底）、`--cx-type-line`（同色系描边）。**新卡片一律复用这三个变量，不要再手写颜色。**

### 4.3 分区明暗（`src/styles/motion.css:67–110`）

```css
.cx-section            background: var(--cx-page);    color: var(--cx-ink);
.cx-section--white     background: var(--cx-surface);
.cx-section--gray      background: var(--cx-page);
.cx-section--dark      background: #1d1d1f;  /* 内部变量整体改写为深色值 */
.cx-section--black     background: #000000;  /* 同上 */
```

`--dark` / `--black` 会**局部重定义** `--cx-ink/-2/-3`、`--cx-line/-2`、`--cx-surface/-3`，所以深色区里的文字与描边自动正确，不需要额外处理。

### 4.4 过渡带 `.cx-band`（本次修的 bug 就在这）

```css
/* src/styles/motion.css:119–132 */
.cx-band {
  height: 120px;
  margin-block: -1px; /* 压住 1px 接缝 */
  background: linear-gradient(
    180deg,
    var(--cx-band-from, var(--cx-page)) 0%,
    var(--cx-band-to, var(--cx-surface)) 100%
  );
  pointer-events: none;
}
```

### 4.5 排版/间距速查

- 字号：`--cx-fs-hero`(clamp 48–104) / `--cx-fs-sec`(34–64) / `--cx-fs-h2` / `--cx-fs-h3` / `--cx-fs-lead` / `--cx-fs-body: 17px` / `--cx-fs-small: 14.5px` / `--cx-fs-micro: 12.5px`
- 间距：`--cx-s-1`(4) → `--cx-s-12`(160)，常用 `s-4`=16 / `s-5`=24 / `s-6`=32 / `s-7`=48 / `s-8`=64 / `s-9`=96 / `s-10`=128
- 圆角：`--cx-r-sm`(10) → `--cx-r-3xl`(44) / `--cx-r-full`
- 曲线：`--cx-ease` / `--cx-spring`(0.32,0.72,0,1) / `--cx-ease-out` / `--cx-ambient`
- 时长：`--cx-d-micro`(150) / `--cx-d-fast`(250) / `--cx-d-base`(400) / `--cx-d-slow`(700) / `--cx-d-enter`(900) / `--cx-d-spec`(1400) / `--cx-stagger`(80)
- 容器：`.cx-container`(1024) / `--wide`(1200) / `--max`(1280) / `.cx-narrow`(720)
- 两栏：`.cx-split`（`minmax(0,1fr)` + 300px 侧栏），`.cx-aside` 粘性 `top:88px`，`≤1080px` 收单列

### 4.6 动效实现约定

- 进视口一次性触发用 `src/composables/useInView.ts`：`useInView(target, { threshold }) → { inView, el }`，**不要裸 onscroll / setInterval 轮询**
- 数字滚动用 `CxCountUp`（单一 rAF，卸载即取消）
- 图标/箭头类微动效只动 `transform`，**不动布局属性**（避免推动周围元素）

---

## 5. 已修复：暗色模式「错位分层」

### 症状

暗色模式下，首屏 hero 与深色数据带之间出现**「黑 → 白 → 暗」**的横向硬边，横贯整页。用户截图：`%USERPROFILE%\Pictures\Screenshots\屏幕截图 2026-12-22 234558.png`（2557×1480）。

### 根因

`.cx-band` 的**兜底色写死了浅色** `#f5f5f7 → #1d1d1f`。而 `HomePage.vue` 里 hero 之后那条 band **没有内联变量**，于是暗色下 hero 是纯黑 `#000000`（`--cx-page`），过渡带却从**白**开始渐 —— 形成三段错位。

### 已落盘的改动

**① `src/styles/motion.css:119–132`** — 兜底改为跟主题走：

```css
-  background: linear-gradient(180deg, var(--cx-band-from, #f5f5f7) 0%, var(--cx-band-to, #1d1d1f) 100%);
+  background: linear-gradient(
+    180deg,
+    var(--cx-band-from, var(--cx-page)) 0%,
+    var(--cx-band-to, var(--cx-surface)) 100%
+  );
```

**② `src/pages/HomePage.vue:178`** — 该 band 补显式变量：

```html
<div
  class="cx-band"
  style="--cx-band-from: var(--cx-page); --cx-band-to: #1d1d1f"
/>
```

> 终点必须写死 `#1d1d1f`：下方 `.cx-section--dark` 是**硬编码**深色，不随主题变。这是全站 6 条 band 的共同规律 —— **band 的一端是"主题面"（用 var），另一端是"硬编码区"（写死色值）。**

**③ `src/pages/HomePage.vue:278–281`** — 新增一条 band（普查时发现的第二处裸边界）：

```html
<!-- 亮面→暗面的唯一一处裸边界：补上过渡带，暗色下才不出现一道横贯整页的硬边 -->
<div
  class="cx-band"
  style="--cx-band-from: var(--cx-surface); --cx-band-to: var(--cx-page)"
/>
```

位置：bento（`tone="white"`）与「最新上传」（`tone="gray"`）之间。浅色下 Δ=10 几乎不可见所以长期没被发现，暗色下 Δ=29 是道明显的硬边。

### 验证结果

- `npx prettier --write` + `npx vue-tsc --noEmit` → 退出码 **0**
- 像素采样（x=640，每 6px）确认两段过渡均为平滑渐变；**浅色模式与改前逐像素一致，零回归**
- 全站硬边普查：暗色模式现在只剩 3 道全宽硬边（导航玻璃条下沿 + 页脚分隔线 2 行），**全部是刻意设计**；浅色只剩 1 道（页脚分隔线）

### 未改动项及理由

页脚 `.cx-foot`（`src/layouts/DefaultLayout.vue:451`）**故意保留硬边**：

```css
.cx-foot {
  border-top: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
  padding-block: var(--cx-s-7);
  margin-top: var(--cx-s-9);
}
```

有 0.5px 分隔线 + 44px 透明间距，是刻意的footer 分隔语言。**不要给它加 band**，否则会把"有分隔线"和"无分隔线"两种边界语言混为一谈。

---

## 6. 硬边普查方法（可复用，比"看图"可靠）

用 Playwright 截图 + PIL 扫列找 Δ>18 的跳变，取"≥4 列同 y"者为真分层（横贯整页），单列的属于卡片边缘。

```python
from PIL import Image
from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    b = p.chromium.launch(args=["--force-color-profile=srgb"])  # srgb 防止色偏
    for theme in ("dark", "light"):
        pg = b.new_page(viewport={"width": 1278, "height": 740})
        pg.goto("http://localhost:5173/", wait_until="domcontentloaded")
        pg.evaluate("([t]) => localStorage.setItem('cx-theme', t)", [theme])
        pg.reload(wait_until="networkidle")
        pg.wait_for_timeout(2500)          # 等揭示动画跑完
        pg.screenshot(path=f"shots/{theme}-1278.png", full_page=True)
        pg.close()
    b.close()

for theme in ("dark", "light"):
    im = Image.open(f"shots/{theme}-1278.png").convert("RGB")
    w, h = im.size
    edges = {}
    for x in (4, 300, 640, 1000, 1274):
        prev = None
        for y in range(h):
            c = im.getpixel((x, y))
            if prev and max(abs(a - b) for a, b in zip(c, prev)) > 18:
                edges.setdefault(y, []).append((x, prev, c))
            prev = c
    print(theme, [(y, [x for x, _, _ in v]) for y, v in sorted(edges.items()) if len(v) >= 4])
```

要点：

- 主题切换用 `localStorage.setItem('cx-theme', ...)` + `reload`（`src/composables/useTheme.ts` 消费）
- `page.screenshot()` **不接受** `device_scale_factor` 参数（那是 context 选项）
- 已有截图脚本在 `tools/`：`shoot.py`（全页）、`home2.py`、`bento.py`、`btn.py`、`cross.py`、`dock.py`、`mos.py`、`upload.py`

---

## 7. 首页结构（分区顺序 = band 顺序）

```
L120  hero                透明（露出 --cx-page）
L178  band                var(--cx-page) → #1d1d1f
L183  深色数据带           tone="dark" tight   ← 硬编码 #1d1d1f
L227  band                #1d1d1f → var(--cx-surface)
L232  按类型浏览 bento     tone="white"
L280  band                var(--cx-surface) → var(--cx-page)      ← 本次新增
L285  最新上传             tone="gray"
L343  band                var(--cx-page) → #000000
L348  三步（粘性堆叠）      tone="black"
L387  band                #000000 → var(--cx-surface)
L392  讨论区 + 上传节奏     tone="white"
L462  band                var(--cx-surface) → #000000
L467  结尾 CTA            tone="black"
L487  band                #000000 → var(--cx-page)
      页脚                （DefaultLayout，硬边 + 分隔线，刻意）
```

**规律**：`tone="white"` 与 `tone="gray"` 相邻处需要 band；进入/离开 `dark`/`black` 硬编码区时 band 的一端写死色值。新增分区时按此规律补 band，否则又会出现错位分层。

---

## 8. 用户的设计意见与实现状态

用户给了 6 条意见（附 5 张参考图在 `%USERPROFILE%\Pictures\Screenshots\`）。**状态如下，别重复已完成的活儿：**

| #   | 意见                                                                                                                                                               | 状态                                                                                       |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------ |
| ①   | 资料卡未充分继承分类色 → 建立"固定识别色 + 低饱和卡底 + 明显图标标签 + 统一蓝选中"规则                                                                             | ✅ 已实现并验收（见 §4.2）                                                                 |
| ②   | 首页首屏空间利用率不高，导航与主体内容距离较远                                                                                                                     | ⚠️ 部分完成（hero 内边距 `s-8→s-6`、band `200→120px`）。**仍待优化**                       |
| ③   | 索引栏（数字/圆点/连接线）关系不直观，不像滚动进度 → 当前章节用蓝数字+进度线、未选中降权、点击平滑滚动、滚动自动更新                                               | ✅ 已实现并验收（`src/components/motion/CxIndexRail.vue`）                                 |
| ④   | Bento 卡片比例不协调：卡面积与资料数量关系不明、笔记卡过高内容不充实、卡内文字/图标/数量分布不统一 → 保留 Bento 但重定卡片规格，不必把所有信息塞在卡上、可放详情页 | ✅ 已按新规格重建                                                                          |
| ⑤   | 上传页缺上传后反馈，像静态表单 → 上传是核心流程                                                                                                                    | ✅ 已做（`CxUploadPanel`：真实 `onUploadProgress` 进度、体积 vs 上限条、扫光动画、回执态） |
| ⑥   | 四大功能（资料库 / 学习讨论 / 资料上传 / 个人中心）地位不明确；网站整体仍偏围绕资料库，讨论区与上传没形成完整生态                                                  | ❌ **未做 —— 这是当前最大的开放项**                                                        |

### 另外两个未验收项

- **吉祥物「小薪」的工位配色**：用户在 20:33 选了"加描边或投影的深色"方案，但改完就被要求回档，**目前仍是回档后的状态**。相关：`src/components/motion/CxEyeMascot.vue`、`CxMascotDock.vue`
- **`src/components/motion/CxHeroMosaic.vue`** 已写好但**未挂载**（回档遗留）。要不要用，需与用户确认

---

## 9. 数据形状速查

`src/types/api.ts` 与后端契约 1:1。常用：

```ts
MaterialVO { id: number; title; type: MaterialType; courseId; courseName: string|null;
             uploaderName: string|null; downloadCount: number; thanksCount: number; ... }
PostVO     { id: number; title; content; userId; username; commentCount: number; createdAt }
MaterialType = 1|2|3|4|5
```

列表接口：`fetchMaterials({ page, size, keyword, type, courseId })`（`src/api/materials.ts`）。
分页约定：`SIZE = 12`；`CxPager` 整体 `v-if="pages > 1"` —— **mock 数据不足两页时分页器不渲染，这不是 bug**。

上传限制（`src/utils/format.ts`）：`MAX_MATERIAL_SIZE = 200MB`、`BANNED_EXT`（exe/bat/cmd/sh/js/jsp/php/dll/msi/com/scr/vbs/jar/war）、`MAX_AVATAR_SIZE = 10MB`。

---

## 10. 改完之后怎么确认没坏

```bash
cd <项目根>/chuanxin-web
npx prettier --write "src/**/*.{vue,ts,css}"
npx vue-tsc --noEmit            # 必须 0
python tools/shoot.py           # 或 §6 的普查脚本
```

重点自查：**暗色模式**下每条 `.cx-band` 的两端颜色，是否与上下分区的实际背景一致（这是本轮 bug 的类别）。

---

## 11. 本轮首页改版（2026-12-23，按 5 张深色参考稿重建）

> ⚠️ 本节晚于 §7、§8 写成：**首页已不再使用 `.cx-band` / `tone="dark|black"` 的明暗交替分区**，§7 的分区顺序与 §8 里"首屏空间利用率""Bento 比例"两条待办已被本轮整体替换。其余章节（令牌、类型色、上传限制、验证方法）仍然有效。

### 11.1 一句话结论

首页改成一块**恒定的深色「夜航」画布**（`.cx-home`，不随主题开关变化），自上而下 6 段。**按用户后续要求，编辑感故事区已置顶为全页第一段**（首屏就是「365, A Year Of Passing It On」）：

| 顺序            | 锚点      | 组件                                       | 对应参考稿                                                                                                                                                               |
| --------------- | --------- | ------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 01 故事（置顶） | `#story`  | `components/home/CxEditorialCase.vue`      | 稿 4「365, A YEAR OF CARTIER」：巨幅雾蓝思源宋体（全大写）标题 `365, A Year / Of Passing It On` + 5 张倾斜白边相纸 + 5 个缩略图切换 + 底部 Client/Type 元信息            |
| 02 接力星图     | `#top`    | `HomePage.vue` + `CxHeroConstellation.vue` | 稿 3「Introducing Blocks」：主标语「把学长手里的资料，传到下一个人手上。」居中，两侧真实数据卡（接力看板 / 投票 / 图片板 / 类型分布 / 一份资料的旅程 / 我们的初心+上传） |
| 03 为接力       | `#built`  | `components/home/CxBuiltBento.vue`         | 稿 2「Built for creators」bento：`intro intro stat1 / intro intro stat2 / photo feat1 feat2 / photo quote quote`，数字来自真实接口，引用是讨论区第一条真实帖子           |
| 04 资料中心     | `#hub`    | `components/home/CxCommunityHub.vue`       | 稿 1 论坛仪表盘：图标轨 + 搜索 + 横幅 + 类型 tab + 可展开类型行 + 右栏（最新讨论 / 最新资料）+ 底部 4 张类型统计卡（横幅右侧假日历已删）                                 |
| 05 上传         | `#upload` | `components/home/CxUploadSection.vue`      | 稿 5 紫光弹层：真实拖拽/选择文件、校验、已选文件行、下一步两行、取消/继续；继续把 File 存进 `usePendingUpload` 后跳 `/upload`                                            |
| 06 结尾         | `#end`    | `HomePage.vue` 内 `.cx-end`                | 大标语 + 「注册并开始上传 / 先浏览资料库」                                                                                                                               |

### 11.2 关键决定与原因

- **恒定暗色**：首页根 `.cx-home` 里把 `--cx-page/--cx-surface/--cx-ink/--cx-accent/--cx-h-*/--cx-tint-*` 等全部重绑到 `tokens.css` 新增的 `--cx-dark-*` 令牌（`:root[data-theme="dark"]` 也引用同一组令牌），所以首页内组件**不需要知道当前主题**，也没有任何裸 hex。页头、页脚与其他页面保持原有浅/深主题行为。
- **页脚贴边**：`DefaultLayout.vue` 给首页页脚加 `cx-foot--home { margin-top: 0 }`，让结尾 CTA 直接接页脚。页脚本身仍是主题色（浅色主题下是浅底），这是刻意保留的"全局页脚"行为。
- **移除明暗 band**：`.cx-band` 与所有 `tone=` 用法已从首页移除；旧的分区过渡逻辑不再适用。
- **小薪工位（`CxMascotDock`）不再挂载**：参考稿没有悬浮吉祥物，且它会压住首屏左侧卡片与分区内容。`DefaultLayout.vue` 已移除 import 与挂载；组件文件与 `CxEyeMascot.vue` 仍保留，其他页面如需使用可自行挂载。`CxHeroMosaic.vue` 同样仍未使用。
- **索引轨**：`CxIndexRail` 的 5 个条目按新顺序为 `01 故事(#story) / 02 接力(#top) / 03 为接力(#built) / 04 资料中心(#hub) / 05 上传(#upload)`；`<1400px` 隐藏，避免压住 1240px 正文。
- **故事区作为第一屏的适配**（`CxEditorialCase.vue`）：`#story` 紧跟 56px 页头，顶部留白压到 `44px`；舞台高度改为 `clamp(460px, 58vh, 610px)`（≤1080px 宽时 `clamp(440px, 56vh, 540px)`），矮屏笔记本（`max-height: 840px`）再收顶部留白/字幕间距，保证标题 + 相纸 + 字幕在 1366×768 与 1440×900 首屏内完整可见；1920×1080 时连底部 Client/Type 也全部在首屏内。原首屏星图保留 `id="top"`，作为第二段紧随其后。
- **上传交接**：新增 `src/composables/usePendingUpload.ts`（模块级 `shallowRef<File|null>`）。首页「继续」`setPending(file)` → 未登录会经路由守卫去 `/login?redirect=/upload` → 登录成功回 `/upload`；`UploadPage.vue` 在 `onMounted` 里 `takePending()` 并 `accept(pending)`，自动带入文件与文件名标题。**注意：这是内存态，整页刷新会丢**（属预期，兑换一次即清空）。
- **共用校验**：`validateMaterialFile(f)` 从 `UploadPage.vue` 抽到 `src/utils/format.ts`，首页上传区与上传页共用同一套体积/扩展名校验（`MAX_MATERIAL_SIZE`、`BANNED_EXT`、`extOf`）；规则改动只改 `validateMaterialFile` 一处。
- **类型色规则不变**：`TYPE_META / typeStyle() / typeColorVar() / typeIcon()` 未动；深色下通过 `--cx-dark-h-* / --cx-dark-tint-* / --cx-dark-hue-*` 保证对比度。全站统一强调色仍是 `--cx-accent`（首页映射到 `--cx-dark-accent`）。
- **字体（仅首页，含页头/页脚）**：按用户选择改为「标题思源宋体 + 正文思源黑体」，范围是首页全部（页头、页脚一起），其他页面保持系统字体栈。
  - 自托管分片在 `public/fonts/noto-sans-sc/`（101 片，约 4.3MB，可变字重 100–900）与 `public/fonts/noto-serif-sc/`（101 片，约 5.8MB，可变字重 200–900），源出 Google Fonts，OFL 1.1，各自目录有 `OFL.txt`；`src/styles/fonts.css` 合并两类 `@font-face`，`main.ts` 全局只引入声明（不触发下载）。
  - 令牌：`tokens.css` 删除 `--cx-font-display`，新增 `--cx-font-home`（Noto Sans SC 栈）与 `--cx-font-serif`（Noto Serif SC 栈）；`.cx-home { --cx-font: var(--cx-font-home); font-family: var(--cx-font) }`。
  - 页头/页脚：`DefaultLayout.vue` 在首页给 `<header>` 加 `cx-header--home`，与 `cx-foot--home` 一起 `--cx-font: var(--cx-font-home); font-family: var(--cx-font)`；其他页面无此 class，仍是系统栈。
  - 宋体标题选择器（均 `font-family: var(--cx-font-serif)`，字重 600–700，字距由负改回 0–0.01em、行高放开到 1.2–1.35）：`.cx-hero__title`、`.cx-end__title`（HomePage）、`.cx-case__title` + `.cx-case__h`（CxEditorialCase）、`.cx-bento__title`、`.cx-bento__photo-body strong`、`.cx-bento__feat-h`、`.cx-bento__quote-text`（CxBuiltBento）、`.cx-hub-title`（CxCommunityHub）、`.cx-up__title`（CxUploadSection）。仪表盘内部 h3、首屏两侧数据卡标题、`--cx-font-mono` 标签与正文保持黑体/等宽。
  - 故事区巨幅标题改用宋体后：`font-size: clamp(38px, 7vw, 104px)`、`line-height: 0.96`、`letter-spacing: -0.01em`、`font-weight: 700`、去掉 `font-stretch`；≤760px `clamp(26px, 8.5vw, 60px)`、≤380px `26px`（三行最长行宽 958 / 929 / 881 / 495 / 305px，均在版心内）。
  - 实测首页按需加载 18 片黑体 + 10 片宋体，共约 1.65MB；`/materials` 等非首页 0 个字体请求，`h1`/`body`/页头仍为系统字体栈。
- **图片**：`public/images/` 7 张 Unsplash `.webp`（`workspace / library / study-group / notes / writing / graduates / reading`），来源与使用位置见 `README.md`「首页素材署名」。原 8 张里未使用的 `campus.webp` 已删除。

### 11.3 新增/修改文件清单

- 新增：`src/components/home/{CxEditorialCase,CxBuiltBento,CxCommunityHub,CxUploadSection}.vue`、`src/composables/usePendingUpload.ts`、`src/styles/fonts.css`、`public/fonts/noto-sans-sc/*`、`public/fonts/noto-serif-sc/*`、`public/images/*.webp`
- 重写：`src/pages/HomePage.vue`
- 修改：`src/layouts/DefaultLayout.vue`（页脚 `cx-foot--home`、首页页头 `cx-header--home` 跟随首页字体、移除 `CxMascotDock`）、`src/components/motion/CxHeroConstellation.vue`（两侧数据卡；修正 `/images/graduation.webp` → `graduates.webp` 拼写）、`src/utils/format.ts`（`validateMaterialFile`）、`src/pages/UploadPage.vue`（消费 pending + 复用校验）、`src/styles/tokens.css`（`--cx-dark-*` 与首页/仪表盘/上传相关令牌；`--cx-font-home`、`--cx-font-serif`，移除 `--cx-font-display`）、`src/main.ts`（引入 fonts.css）、`README.md`

### 11.4 验证结果（2026-12-23）

- `npx prettier --write "src/**/*.{vue,ts,css}"` → 通过
- `npx vue-tsc --noEmit` → 退出码 **0**
- `npm run build` → 通过（`dist/fonts/noto-sans-sc/` 与 `dist/fonts/noto-serif-sc/` 各含 101 片 + OFL）
- Playwright 截图与尺寸：**1440×900 / 1280×800 / 768×1024 / 390×844** 全页及各分区截图逐张看过；四档均无横向滚动（`scrollWidth === clientWidth`）；唯一控制台报错是未登录时 `/api/me` 的 401（原有预期行为），无 404。
- 新组件内无裸 hex、无 `!important`、无渐变文字；每个有动画的组件都有 `@media (prefers-reduced-motion: reduce)` 分支，实测 `reduce` 下 `.cx-up__beam` 与 `.cx-bento__orbit` 的 `animation-name` 为 `none`。
- 功能测试（Playwright，35 项断言全过；故事置顶后重跑仍全过）：
  - 第一段为 `#story`、位于 `#top` 之上、索引轨初始高亮「01 故事」；首屏卡片/故事缩略图与相纸点击切换、`aria-selected/pressed` 同步；故事「去…」链接随当前故事变化
  - 资料中心：切 tab 只展开对应类型行、点行展开/收起、列表项指向真实资料详情；搜索提交 → `/materials?keyword=…`
  - 首页上传：`.exe` 报「可执行文件，不允许上传」且「继续」禁用；换合法 PDF 后错误消失、显示已选文件行、按钮可用；点继续 → `/login?redirect=/upload` → mock 登录 → 回到 `/upload`，文件与标题「高数期末复习笔记」已预填
  - 首页在 `cx-theme=dark` 下仍是 `rgb(5, 5, 6)` 画布；`/materials` 不请求任何首页字体分片且字体栈仍为系统字体
  - 首页字体实测：主标语/结尾 CTA/故事巨幅标题/故事副标题/bento 标题、照片卡大字、功能卡标题、引用/资料中心标题/上传区标题 computed `font-family` 首项均为 `Noto Serif SC`；`.cx-header__in`、`.cx-foot`、正文、按钮均为 `Noto Sans SC`；四档视口（1440/1280/768/390）一致，`document.fonts.check('700 16px "Noto Serif SC"') === true`
- 复现脚本在 `%USERPROFILE%\AppData\Local\Temp\opencode\`：`cx-home-shots.py`（四档截图 + 溢出/字体/报错统计）、`cx-top-shots.py`（首屏 5 档 + 字体加载量）、`cx-font-check.py`（首页/非首页字体核对）、`cx-func-test.py`（功能断言）、`fetch-home-fonts.py`（重新生成两类字体分片与 `fonts.css`，目录均含 `OFL.txt`）。

### 11.5 已知边界 / 留给下一轮

- 首页上传区与资料中心里的「上传一份资料」直达 `/upload`（未登录会被守卫带去登录），不会带 pending 文件；只有在上传区先选好文件再点「继续」才会带入。
- 资料中心左栏 5 行展开后比右栏矮，底部留一段空面板；若后续想让仪表盘更满，可把右栏「最新资料」挪到左栏下方，或增加「本周新增」折线。
- 字体分片总量约 10MB（黑体 4.3MB + 宋体 5.8MB）在 `public/` 里；如在意仓库体积可改为只打包首页实际用到的分片或做子集化，但会牺牲资料标题等动态中文的覆盖。
- 页脚在浅色主题下仍是浅底（全局页脚行为），深色画布与浅色页脚之间是硬切换；如果产品决定首页页脚也暗色化，需要另加暗色页脚样式而不要动其他页面。
- `CxMascotDock.vue`、`CxHeroMosaic.vue` 目前为未挂载的死代码，保留未删。

---

## 12. 资料库主列改版（2026-12-24）：吸顶工具条 + 文件卡

> 用户反馈 `/materials` 主列「太过于简陋」，选定范围为**主列（筛选条 + 资料卡片）**、方向为**文件卡（CSS 文件预览 + 数据强化）**。右栏与页头未动；接口契约未变。
>
> ⚠️ 同日第二轮评审后，**§12.2 的卡底 tint、66×84 文档预览、`.cx-mat__meta`、7 天「新上架」阈值已被 §13 覆盖**；§12.1 的工具条/吸顶/chips 机制仍有效（`formatRelative` 之外的交互断言见 §13.6）。

### 12.1 工具条与结果行（`src/pages/MaterialsPage.vue`）

- **单行吸顶工具条** `.cx-lib__bar`（`CxReveal` 根节点，本身不加 `transition`，否则会覆盖入场过渡）：顺序 `CxTabs`（类型，`.cx-lib__tabs`）→ 搜索 `CxField`（`.cx-lib__search`）→ 课程 `<select>`（`.cx-lib__select`，`book` 图标 + 右侧 `chevron-down` `.cx-lib__arrow`）。1440 下高 64px、三个控件同一行；≤640px 折成两行（tabs 占满首行，搜索 + 课程在第二行，高 110px，360/390 均无横向溢出）。原工具条内联的「清除筛选」按钮已移除。
- **吸顶态**：工具条前放 1px 哨兵 `<span ref="sentinelEl" class="cx-lib__sentinel">`，`IntersectionObserver`（`rootMargin: -64px` 桌面 / 窄屏 `-60px`）在哨兵滚出页头下方后给 `.cx-lib__bar` 加 `is-stuck` → 实底 `--cx-surface` + `--cx-line-2` 描边 + `box-shadow: var(--cx-shadow)`，卡片从条下干净滑过；`onBeforeUnmount` 里 `disconnect()` 并清 `searchTimer`。**注意**：`--cx-e-2` / `--cx-e-3` 把 `--cx-shadow`（本身就是阴影列表）嵌进 `0 8px 24px -8px var(...)` 是不合法的 `box-shadow`，属原有问题未改，此处直接用 `var(--cx-shadow)`。
- **结果行** `.cx-lib__summary`（不吸顶）：未筛选显示「共 N 份资料」；有筛选显示「筛出 N 份 · 全库 M 份」（`poolTotal || total`，`poolTotal` 来自与筛选并行的全库统计请求）。已激活的筛选以 chips 呈现：类型（`activeTypeStyle` 给圆点上类型色 + `activeTypeLabel`）、课程（`book` 图标 + 课程名）、关键词（`search` 图标 + 引号文本），**点哪个 chip 只移除哪个条件**；右侧「清除筛选」`.cx-lib__clearall` 调 `clearAll()` 一次性清空 type/courseId/keyword、`page=1` 并 `push({ page: 1 })` 同步 URL。深链 `?type=2&keyword=…` 进入时 tab / 输入框 / chips 全部回填。
- **不提供排序控件**：`GET /api/materials` 契约只支持 `courseId, type, keyword, page, size`，按创建时间倒序（mock 虽支持 `sort`，前端不得使用）。
- 网格 `.cx-grid--mat` 改为 `repeat(auto-fill, minmax(320px, 1fr))`（≤640px 单列）。chips / 清除按钮的 hover 过渡有 `prefers-reduced-motion: reduce` 分支。

### 12.2 文件卡（`src/components/MaterialCard.vue`）

- 仍是类型色规则消费者：根 `:style="typeStyle(m.type)"`，卡底 `--cx-type-bg`、描边 `--cx-type-line`，图标/类型标签/文档页眉条用 `--cx-type`，hover / `:focus-visible` 由 `::before` 预铺统一蓝 `--cx-accent` 描边（仅动 opacity）。
- 结构：`.cx-mat__head`（左侧 66×84 **纯 CSS 文档预览** `.cx-mat__doc`：`--cx-surface` 纸面 + 顶部 14px 类型色条 + 3 条文字占位线 + 底部等宽扩展名；右侧 intro：类型图标块 + 类型名、推导角标、17px 标题 2 行截断、课程胶囊）→ 描述 2 行截断 → **数据条** `.cx-mat__stats`（`--cx-surface` 底 + 类型色描边：下载图标类型色 + 20px 主数字 + 「次下载」、心形 + 感谢数、右侧文件体积）→ 页脚（头像 + 上传者 + 相对时间）。
- **角标只由真实字段推导**（`badge` computed）：「热门」优先（`downloadCount >= 1000`），否则「新上架」（`daysSince(createdAt)` 在 0–7 天内）。热门优先的原因：列表按创建时间倒序，最新一页几乎都满足 7 天内，若「新上架」优先会全页重复；实测第一页 12 张为 6 热门 + 6 新上架。`src/utils/format.ts` 新增 `daysSince(raw: string): number | null`（本地时间向下取整，解析失败返回 null）。
- **`compact` prop**（默认 `false`，类 `cx-mat--compact`）：详情页侧栏 `<MaterialCard ... compact />` 用法不变；compact 时隐藏文档预览与数据条，改用右上扩展名胶囊 `.cx-mat__ext` + 底部 `.cx-mat__meta`（体积 · 下载 · 感谢）一行，保留标题 / 课程 / 描述 / 页脚。
- 无裸 hex、无 `!important`、无渐变文字；卡片内唯一 `@media (prefers-reduced-motion: reduce)` 用于 `::before` 过渡。

### 12.3 改动文件与验证（2026-12-24）

- 修改：`src/pages/MaterialsPage.vue`、`src/components/MaterialCard.vue`、`src/utils/format.ts`（`daysSince`）。脚本：`cx-materials-shots.py`（截图 + 吸顶/筛选/compact 探测）、`cx-materials-test.py`（26 项交互断言）、`cx-compact-check.py`（详情页 compact 与角标分布）。
- `npx prettier --write "src/**/*.{vue,ts,css}"` → 通过；`npx vue-tsc --noEmit` → 0；`npm run build` → 通过。
- `cx-materials-test.py` **26/26** 通过：工具条 1440 单行 64px 且 tabs→search→select 无重叠；12 张卡全部有 66×84 文档预览与数据条（下载主数字 20px）；角标含热门与新上架；hover 蓝描边 opacity=1；滚动 700px 后 `is-stuck` + `top=64` + 深色实底 `rgb(29,29,31)` + 阴影，回顶移除；类型 tab → chip → 加关键词（防抖）→ 点 chip 只移除对应条件 → 关键词 chip 清空恢复 26；课程下拉生成 chip；「清除筛选」复位下拉与 URL；深链 `?type=2&keyword=真题` 回填；1440/1024/768/390/360 无横向溢出；浅色主题卡片 tint 为 `rgb(221,232,251)`（与深色不同且非纯白）；详情页 `/materials/1001` 侧栏 2 张 compact 卡（无 doc/plate，有 ext/meta）；无 pageerror / 非预期 console error（仅未登录 `/api/me` 401）。
- `cx-func-test.py` 回归 **35/35** 通过（首页、故事区、上传交接、主题、reduced-motion、非首页字体）。
- 截图逐张看过：`mat-{dark,light}-{1440,390}-top.png`、`mat-{dark,light}-1440-{full,stuck,filtered}.png`、`mat-detail-compact.png`（均在本机 `Temp\opencode\cx-shots\`）。暗色下纸面 `--cx-surface` 为抬升的深色纸、类型 tint 对比正常；浅色下卡底 tint 清晰；移动端两行工具条与单列卡片不挤。
- 已知边界：文档预览是纯 CSS 占位而非真实首页缩略图；角标仅「热门 / 新上架」两种；工具条吸顶偏移写死 64/60px，若改页头高度需同步改 `MaterialsPage.vue` 的 `top` 与两处 `rootMargin`。

---

## 13. 资料库页评审整改（2026-12-24 第二轮）：卡片 / 侧栏 / 页头 / 分页

> 用户对 §12 的截图逐项评审（模板化描述、大号文件占位、卡底发闷、角标泛滥、下载榜细线、胶囊数字难辨、倒计时跳秒、底部留白、页头统计割裂、分页无说明、移动端侧栏顺序等）。本轮覆盖 `/materials` 全页 + 共享组件；**没有新增依赖、没有裸 hex、没有 `!important`**。

### 13.1 卡片（`src/components/MaterialCard.vue`）

- **统一卡底**：`background: var(--cx-surface)`（深色 `#1d1d1f` / 浅色白），中性描边 `--cx-line-2`；类型色只出现在顶部 **3px 色条** `.cx-mat__band`（`--cx-type`）、左上 22px 类型图标块（实色底 + 反相图标）与类型标签文字、下载图标。hover / focus 仍由 `::before` 预铺统一蓝描边。**色条实现**：`.cx-mat__band` 是 `inset: 0; border-radius: inherit` 的透明整卡层，只用 `background: linear-gradient(var(--cx-type), var(--cx-type)) top / 100% 3px no-repeat` 画顶部 3px，让背景随圆角一起裁切，圆角两端不会超出卡片轮廓（第一版直接把 3px 条自身设圆角，3px 高度下圆角被压成直角，悬停时看起来像一条粗线戳出卡片外）。
- **去掉大号文档占位**：原 66×84 `.cx-mat__doc*` 整套删除；右上角只留 20px 高的扩展名胶囊 `.cx-mat__ext`（`PDF` / `MD` / `PPTX` …）。顶行左为类型标签、右为「至多一枚角标 + 扩展名」。
- **具体摘要**：`src/dev/fixtures.ts` 的 `Seed` 元组新增第 9 项 `desc`，26 条全部换成具体知识点/内容摘要（如 TCP「慢启动、拥塞避免、快重传、快恢复与 Cubic 对比」）；`MaterialCard` 里另有防御性正则，命中旧模板句 `^围绕「.+」整理，可直接用于期末复习。?$` 时直接隐藏。真实后端若仍返回模板句，卡片不会显示空 p 或重复课程名。
- **数据行**：`.cx-mat__stats` 改为细分割线上方无卡片底；下载图标用类型色，下载数 18px 加粗主数字，文案统一为 `NNNN 次下载`（侧栏榜单也统一用「次下载」）；感谢数、文件体积退到右侧/次要。页脚保留课程（左）+ 头像/上传者/统一相对时间（右）。
- **角标收敛**：`badge` computed 仍是热门优先（`downloadCount >= 1000`），否则仅 `daysSince(createdAt)` 在 **0–2 天（≤72h）**内给「新上架」（原 0–7 天）。一张卡最多一枚；第一页实测 6 热门 + 2 新上架（20 小时前、约 2 天前）+ 4 张无角标。
- **compact（详情页侧栏）**：`<MaterialCard ... compact />` 用法不变；`.cx-mat--compact` 卡底用 `--cx-surface-2`，隐藏 `.cx-mat__stats` 与角标，保留 `.cx-mat__ext`、标题、摘要、`.cx-mat__cmeta`（`体积 · N 次下载 · N 感谢`，替代旧 `.cx-mat__meta`）、课程与页脚（带顶部分割线）。实测两张卡各高 174px。

### 13.2 时间与单位口径（`src/utils/format.ts`）

- `formatRelative()` 全站统一为：`刚刚` → `N 分钟前` → `N 小时前` → `N 天前`（<7 天）→ `M 月 D 日`（同年）→ `YYYY-MM-DD`（跨年）。删除了 `WEEKDAYS` 与「周X HH:mm」「MM-DD」混用。`formatFull()` 不变。
- `parse()` 修复 mock/真实 ISO 串时区偏移：结尾带 `Z` 或 `±HH:MM` 的串交给 `new Date(s)` 按真实时区解析；无时区后缀的后端 `yyyy-MM-dd HH:mm:ss` 仍按本地（东八区）构造。此前 mock 的 `toISOString()` 被当本地时间导致 8 小时偏移。
- 下载量单位全页统一为「NNNN 次下载」：卡片数据行 `.cx-mat__stat--dl`、compact 元信息、侧栏下载榜 `unit="次下载"`。

### 13.3 侧栏与共享积木

- **数据口径 24 → 26**：`loadPool()` 改为先取 `size: 50` 第 1 页，再按 `total` 并行拉剩余页（最多 8 页 = 400 份），`poolTotal` 取服务端 `total`。`rankHint` 在拿全时显示「全库 26 份里下载最多的」，未拿全才退化为「最近 N 份里下载最多的」。类型分布合计、课程权重合计、页头统计与结果行「全库 26 份」完全一致。
- **下载榜** `.cx-rank`（`CxRankList.vue`，讨论区共用）：序号色块（前三 `--cx-accent-soft` 底 + `--cx-accent` 字，其余 `--cx-surface-3` 底）→ 标题 + 课程副标题 → 右对齐数值列（加粗数字 + 小号单位）；每行下方是带轨道的进度条 `.cx-rank__track`（4px，`--cx-surface-3`）+ `.cx-rank__fill`（`--cx-accent`，按占最大值比例，进视口 `is-in` 时从 0 长起，`transitionDelay: i*40ms`；`prefers-reduced-motion: reduce` 直接给最终宽度且无过渡）。资料库取前 8 名；≤1080px 折叠时 `:nth-child(n+6)` 隐藏，只留前 5。讨论区 `unit="回复"` / `"活跃"` 照旧，2 组榜单共 10 行正常渲染。
- **热门课程** `CxTagCloud.vue`：标签名保留插值字号 `--r`；计数拆成独立固定 20px 圆徽章 `.cx-cloud__n`（t0 用 `--cx-accent` 底 + `--cx-accent-ink` 字，其余 `--cx-surface` 底 + `--cx-ink-2`）。文字与数字不再混成一行。
- **考试周倒计时** `CxExamCountdown.vue`（讨论区共用）：去掉秒与每秒跳动；改为每 30s 校准一次。默认标题「距离 `<dateLabel>` 考试周」，`dateLabel` 形如 `1 月 8 日（周五）`；`over` 时显示「`dateLabel` 考试周进行中」。下方三格「天 / 小时 / 分钟」。`label` prop 默认空串，传入时替换默认标题。`MaterialsPage` 与 `DiscussionsPage` 提示统一为「按校历估算，具体以教务通知为准」。
- **布局**：`.cx-lib__split { column-gap: 64px }` 拉开主列与侧栏；`.cx-lib__aside { position: static }`（资料库侧栏比一屏高，sticky 会让下方卡片永远留在视口外）。侧栏五项包在 `.cx-lib__aside-item--rank/types/courses/countdown/ask`；≤1080px 折叠顺序为 类型分布 → 热门课程 → 下载榜 → 倒计时 → 求助 CTA。`.cx-asknote` 提为 `--cx-ink-2`。
- **类型分布** `CxTypeBars.vue` 未改结构，百分比/计数随 `--cx-ink-3` 提亮。

### 13.4 页头 / 筛选 / 分页 / 页脚

- **页头概览**：删除右上角 `.cx-lib__meta` 大数字组与 `headMeta`；标题与 lead 下方改为一行 `.cx-lib__stats`：`26 份资料 · 8 门课程 · 5 种类型`（`libCount = poolTotal || total`，数字加粗 `--cx-ink`，分隔点 `--cx-ink-3`），与标题左对齐。
- **对比度**：搜索输入与课程下拉描边改用新增 `--cx-line-3`，放大镜与课程图标 `--cx-ink-2`，placeholder `--cx-ink-3` + `opacity: 1`。≤420px 时占位文案经 `useMediaQuery` 换成「搜索标题、课程…」，避免 390px 下被裁成半个字。**仍无排序控件**：`GET /api/materials` 契约只接受 `courseId, type, keyword, page, size`，不能前端伪造排序。
- **分页** `CxPager.vue` + `ui.css`：新增 `showInfo?: boolean`（默认 false）。资料库传 `show-info`，右侧绝对定位显示 `第 1 / 3 页 · 每页 12 份`（`.cx-pager__info`，`--cx-ink-3`）；≤640px 变 `position: static` 落到按钮下方一行、占满宽度。当前页仍为反相实底（深色下 `--cx-ink` 底/`--cx-page` 字）。
- **页脚**：布局未动；链接与版权文字随 `--cx-ink-3` 提亮（浅色 `#5f5f68`、深色 0.58 透明度）。

### 13.5 令牌与修改清单

- `src/styles/tokens.css`：浅色 `--cx-ink-3: #5f5f68`；深色 `--cx-ink-2: rgba(245,245,247,.78)`、`--cx-ink-3: rgba(245,245,247,.58)`；新增 `--cx-line-3`（浅 `rgba(0,0,0,.24)` / 深 `rgba(255,255,255,.28)`）；`HomePage.vue` 的 `.cx-home` 同步映射 `--cx-line-3: var(--cx-night-line-3)`。
- 修改文件：`src/pages/MaterialsPage.vue`、`src/pages/DiscussionsPage.vue`（倒计时提示文案）、`src/pages/HomePage.vue`（映射 `--cx-line-3`）、`src/components/MaterialCard.vue`、`src/components/blocks/{CxRankList,CxTagCloud,CxExamCountdown}.vue`、`src/components/ui/CxPager.vue`、`src/styles/{ui.css,tokens.css}`、`src/utils/format.ts`、`src/dev/fixtures.ts`、`src/layouts/DefaultLayout.vue`、`src/dev/mockApi.ts`。

### 13.6 验证结果（2026-12-24）

- `npx prettier --write "src/**/*.{vue,ts,css}"` → 通过；`npx vue-tsc --noEmit` → 0；`npm run build` → 通过。
- `cx-materials-test.py` **55/55** 通过：页头概览文案/位置与旧 meta 移除；工具条单行 64px、顺序与吸顶；`/materials` 不渲染页头搜索、工具条搜索保留且无溢出，详情页 / 讨论区 / 首页保留页头搜索，讨论区提交页头搜索「高数」跳转 `/materials?keyword=高数`、工具条回填、渠道 chip「“高数”」、`筛出 2 份 · 全库 26 份`、2 张卡；12 张卡无 `.cx-mat__doc`、每张 20px `.cx-mat__ext` + 3px 类型色条（≥3 种色）且卡底统一 `rgb(29,29,31)`、描边统一；摘要无模板句；统一时间格式（无「周X」「MM-DD」）；角标每卡 ≤1 且第一页 6 热门 + 2 新上架 + 4 无；数据行 18px 下载主数字 + `次下载`；hover 蓝描边；分页 `第 1 / 3 页 · 每页 12 份` 且翻到第 2 页同步；侧栏 gap=64、static、同顶；下载榜 8 行轨道 + 填充宽度 + 右对齐值；hint「全库 26 份里下载最多的」；类型分布 14/5/3/3/1 与 54/19/12/12/4%；课程徽章 20px 且权重和 26；倒计时日期 + 天/小时/分钟；chips / 清除 / 深链 / 下拉全部正常；1440/1024/768/390/360 无横向溢出；≤1080 侧栏顺序 types→courses→rank→countdown→ask 且榜单 5 行；390 分页说明换行、搜索占位缩短、工具条 110px；浅色卡底白 + `ink-3=#5f5f68`；详情页 `/materials/1001` 2 张 compact 卡（无 doc/stats，有 ext/cmeta/band，底 `rgb(38,38,40)`，高 174）；讨论区 2 组榜单 10 条轨道、单位「回复/活跃」、倒计时 3 格；无 pageerror / 非预期 console error。
- `cx-func-test.py` 回归 **35/35** 通过（首页、故事区、上传交接、主题、reduced-motion、非首页字体不受令牌/共享组件改动影响）。
- 截图看过：`mat-{dark,light}-{1440,1024,390}-top.png`、`mat-{dark,light}-{1440,390}-full.png`、`mat-{dark,light}-1440-{stuck,filtered}.png`、`mat-detail-compact-{dark,light}.png`、`disc-aside.png`、`header-{dark,light}-{materials,detail,discussions,home}.png`、`card-band-{dark,light}-{normal,hover}.png`（`Temp\opencode\cx-shots\`）。
- 已知边界：① 排序控件仍缺，受 `GET /api/materials` 契约限制；② 侧栏全量最多拉 400 份（`POOL_PAGE=50 × POOL_MAX_PAGES=8`），超过时下载榜/分布只代表前 400 份且 hint 会标注「最近 N 份」；③ 卡片描述来自后端 `description`，模板句只在卡片层隐藏，若要给所有历史数据补知识点摘要需后端/导入侧处理；④ 工具条吸顶偏移仍写死 64/60px。

### 13.7 搜索框去重与页头对比度（2026-12-24 追加）

- **为什么**：`/materials` 同时出现页头全局搜索与工具条搜索两个输入框（截图评审「两个搜索框」），且页头搜索与工具条共用同一跳转目标，属于重复入口。
- **做法**：`DefaultLayout.vue` 页头搜索 `<form class="cx-header__search">` 加 `v-if="activeName !== 'materials'"` —— 只在资料库页不渲染；首页、讨论区、资料详情、其他页面保留，提交仍 `router.push({ name: 'materials', query: { keyword } })`，由资料库页 URL 同步回填工具条输入框并走防抖检索。1440px 下资料库页头 `.cx-nav` 自然伸展，导航右缘 1021 / 右侧控件左缘 1045，无新增占位或溢出；<900px 页头搜索本就隐藏。
- **页头搜索对比度**：描边由 `1px var(--cx-line)` 改为 `0.5px var(--cx-line-3)`（浅 `rgba(0,0,0,.24)` / 深 `rgba(255,255,255,.28)`），放大镜 `--cx-ink-2`，placeholder 补 `opacity: 1`，与工具条搜索观感一致。
- **mock 检索修复**：`src/dev/mockApi.ts` 的 `filterMaterials()` 之前只读旧调试参数 `q`，而前端按契约发 `keyword`，导致 dev mock 下所有关键词检索都不生效。现改为 `(q.get("keyword") || q.get("q") || "").trim().toLowerCase()`；「高数」得 2 份，`type=2 & keyword=真题` 得 2 份（修复前为 5 份）。
- **验证**：`cx-header-check.py` 确认 light/dark × materials/detail/discussions/home 的页头搜索有无、宽度 260、描边 `rgba(0,0,0,.24)` / `rgba(255,255,255,.28)` 与无横向溢出；`cx-materials-test.py` 已扩展到 55 项覆盖去重与跨页检索；`cx-func-test.py` 35/35 仍通过。

## 14. 资料库页砍信息（2026-12-24 第三轮）：先删再加背景

> 用户评审三点：背景全是纯色太空、信息太密集、文案啰嗦有 AI 感。本轮只做第一步「砍信息 + 压文案」，背景纹理与柔光留到下一轮。

### 14.1 删掉的内容

- **页头**：删英文眉题 `Materials`、引导句「按课程与类型筛选，找你要的那一份。」、统计行「26 份资料 · 8 门课程 · 5 种类型」；只留 `<h1>资料库</h1>`。
- **结果行**：未筛选显示 `26 份资料`（原「共 26 份资料」），筛选显示 `筛出 N 份`（去掉「· 全库 N 份」）。
- **工具条**：搜框占位统一为 `搜索资料`；删 `useMediaQuery` 窄屏分支（占位不再需要两套）。
- **分页**：资料库不再传 `show-info`，页面不再显示「第 x / y 页 · 每页 12 份」；`CxPager` 的 `showInfo` prop 本身保留未动。
- **卡片（`MaterialCard.vue`）**：数据行只留「下载数 + 体积」，删感谢数；compact 元信息同步去掉「N 感谢」；页脚删 18px 头像，`上传者 · 时间` 用文本间隔点；角标只保留下载 ≥1000 的「热门」，「新上架」连同 `daysSince` 依赖与 `--new` 样式一起删除。顶部 3px 类型色条、20px 扩展名胶囊、hover 蓝描边不变。
- **侧栏（`MaterialsPage.vue`）**：5 张卡砍到 3 张 —— 下载榜 / 热门课程 / 考试周倒计时；删除「类型分布」整卡（与工具条类型 tabs 同构，`CxTypeBars.vue` 文件保留未删）与「没找到要的资料？」求助卡（含 `.cx-asknote` 样式）。下载榜 8 行减为 5 行，并去掉每行课程副标题（`CxRankList` 的 `sub` 能力保留，讨论区不受影响）；`poolTotal` / `rankHint` / `slices` 等随之删除。≤1080px 折叠顺序变为 热门课程 → 下载榜 → 倒计时，删掉旧的隐藏 n+6 行规则。
- **空结果**：`CxEmpty` 只留标题「没有匹配的资料」+「清空筛选」按钮（调 `clearAll`），删说明句与「上传一份」按钮。

### 14.2 文案口径（以后新增文案照此）

| 位置       | 现文案                                                                             |
| ---------- | ---------------------------------------------------------------------------------- |
| 页头       | `资料库`                                                                           |
| 搜索占位   | `搜索资料`                                                                         |
| 结果行     | `26 份资料` / `筛出 N 份` / `正在加载…`                                            |
| 侧栏卡提示 | 仅倒计时 `按校历估算`（原「按校历估算，具体以教务通知为准」缩短）；其余卡片无 hint |
| 空结果     | `没有匹配的资料` + 按钮 `清空筛选`                                                 |

原则：只写标签、数字、动作；不写解释功能的句子；不用比喻、口号、感叹句。讨论区页面的 hint 文案本轮未动。

### 14.3 验证（2026-12-24）

- `cx-materials-test.py` 重写为 **58 项**：页头只剩标题；占位 `搜索资料`；`/materials` 无页头搜索；未筛选 `26 份资料`、筛选 `筛出 N 份`；卡片数据行仅 2 个子项且无「感谢」、无 `.cx-avatar`、页脚 `上传者 · 时间`；第一页 6 枚「热门」+ 6 张无角标、无「新上架」；分页无 `.cx-pager__info`；侧栏恰好 3 张卡（下载榜/热门课程/考试周倒计时）、无 `.cx-bars` 与 `.cx-asknote`、hint 仅 `["按校历估算"]`、榜单 5 行无 subtitle；空结果只有标题 + 清空筛选按钮且点击恢复 26 份；≤1080 侧栏顺序 courses → rank → countdown；详情 compact 卡无感谢数/头像；讨论区与跨页搜索回归不变。
- `cx-materials-test.py` **58/58**、`cx-func-test.py` **35/35** 通过；`npx prettier --write` 改动文件已格式化；`npx vue-tsc --noEmit` → 0；`npm run build` 通过。
- 截图复查：`cut-{dark,light}-{1440,390}-top.png`、`cut-{dark,light}-1440-full.png`、`cut-dark-1440-empty.png`。砍后首屏在 1440 下已能完整看到工具栏、结果行、两行卡片与侧栏前两张卡；空结果态只剩标题 + 清空筛选按钮。下一步（未做）：给背景加纸纹点阵 + 淡柔光层（见 §14 开头）。

## 15. 首页减法（2026-12-24 第四轮）：删掉装饰卡与假互动

> 用户指出首页首屏「接力星图」与「为接力而建」bento「也是为了加而加」，要求先做减法，把无用的假消息 / 假互动删掉。本轮只删不加；首页由 6 段缩为 5 段（实际内容区 4 段 + 结尾 CTA）。

### 15.1 删掉的内容

- **首屏「接力星图」两侧 7 张卡全部删除**（`CxHeroConstellation.vue` 整文件删除）：
  - ① 接力看板「资料正在往下走」：26 份 / 8 门课 / 最近上传头像，与其它区重复；
  - ② 投票「下一份，你想找什么？」：并非真投票，把类型链接画成带 ✓ 的单选，制造假互动；
  - ③ 图片板：4 张 Unsplash 占位图 + 站外图裂图（截图里的 `CAPS LOCK OFF`）；
  - ④ 资料库入口卡：与中间「浏览资料库」按钮重复；
  - ⑤ 类型分布「五条支流，汇进同一个库」：与资料库 / 资料中心重复；
  - ⑥ 时间线「一份资料的旅程」：自编 3 步流程 + 2.6s 自动轮播高亮；
  - ⑦ 我们的初心「把一份资料，交到下一个人手里」+ 1st/2nd/3rd 信条 + 「下一位，是你吗？」：复述主标题。
- **首屏文案**：删顶部条（`✦ 传薪 · 2026 资料接力` + `打开资料库 ↗`）、眉题 `✦ 资料传承，不止下载`、滚动提示 `向下看看，一份资料怎么接力 ↓`；说明句由两句话压成一句事实句 `课程笔记、历年真题、课件与经验，按课程归档。`；保留主标题、两个 CTA 与真实数字一行（份数 / 课程数 / 讨论数）。首屏不再有 `<img>`。
- **「为接力而建」bento 整块删除**（`CxBuiltBento.vue` 整文件删除）：主张格口号「给复习的人一份底气，给上传的人一个回音。」、在库资料 / 笔记占比两卡、工作台照片「为专注而留」、找得很快 / 传得更远两张功能说明卡 + 不可点的假标签、讨论帖引用卡。其统计与讨论内容由资料中心承担。
- **结尾 CTA**：删眉题 `✦ 接力还没有结束`，标题与副文案保留。
- **索引轨**：由 5 项改为 3 项 `01 故事(#story) / 02 资料中心(#hub) / 03 上传(#upload)`；资料中心与上传区的序号眉题同步从 `04 / 05` 改为 `02 / 03`。
- **资源**：删除 `public/images/workspace.webp`、`reading.webp`（仅被已删组件引用）；`notes / reading / study-group / graduates / library / writing` 中其余 5 张仍由 `CxEditorialCase` 使用。

### 15.2 保留（本轮未动）

- `CxEditorialCase`（故事，5 张图切换）、`CxCommunityHub`（资料中心，真实数据 + 站内搜索）、`CxUploadSection`（上传区，真实文件校验与交接）、结尾 CTA。这些区块内部的解释性文案 / 眉题尚未逐句压缩，留待下一轮。

### 15.3 验证（2026-12-24）

- `npx prettier --write` 改动文件已格式化；`npx vue-tsc --noEmit` → 0；`npm run build` 通过（首页 JS 43.45 kB → 28.26 kB，CSS 77.12 kB → 51.04 kB）。
- `cx-func-test.py` 更新为 **36 项** 并全部通过：`#built` / `.cx-gx` / `.cx-bento` 不存在；索引轨 `['故事','资料中心','上传']`；首屏只有 `/materials`、`/upload` 两个链接；首屏文本只含标题 + 事实句 + 真实数字，且不含「投票 / 接力看板 / 图片板 / 类型分布 / 时间线 / 我们的初心 / 资料传承 / 向下看看 / 2026 资料接力 / 工作台」；首屏无图片；全页不再出现 bento 口号与假功能卡文案；reduced-motion 只再检查上传区光柱动画；故事切换、资料中心筛选 / 搜索、上传交接、字体、主题回归不变。
- 截图复查：`home2-hero-1440.png`、`home2-hero-390.png`、`home2-full-1440.png`：首屏只剩居中的标题、事实句、两枚按钮、一行数字；「故事」末尾的 Client/Type 信息条与首屏之间留白正常。

## 16. 资料库侧栏整块删除（2026-12-24 第五轮）

> 用户看过 §14 的截图后指出剩余三张侧栏卡（下载榜 / 热门课程 / 考试周倒计时）「也没啥用」。本轮把 `/materials` 的整套侧栏删掉，主列占满整行。

### 16.1 改动

- **`MaterialsPage.vue`**：删掉 `<aside class="cx-lib__aside">` 及三张 `CxAsideCard`；移除 `CxAsideCard / CxRankList / CxTagCloud / CxExamCountdown` 引入与 `RankItem / TagItem` 类型引入；删除 `loadPool()`（原来为侧栏拉全量池，最多 8 页 × 50）、`pool`、`rank`、`courseTags`、`POOL_PAGE / POOL_MAX_PAGES`；外层 `cx-split cx-lib__split` 改为普通 `cx-container cx-container--max cx-lib__body`，主列 `.cx-lib__main` 占满容器宽度；删除 `.cx-lib__split / .cx-lib__aside / .cx-lib__aside-item` 样式与 ≤1080px 的侧栏顺序规则。
- **未动**：筛选、搜索、chips、空结果、分页、卡片、吸顶工具条全部不变；`CxRankList / CxExamCountdown / CxAsideCard` 仍被讨论区 / 上传页使用；`CxTagCloud.vue` 自此无引用（与 `CxTypeBars.vue` 一样保留文件未删）。
- **布局结果**：1440 下一行 3 张卡（原 2 张），1024 / 768 两列，≤640 单列；首屏可直接看到工具栏、`26 份资料` 与两行共 6 张卡。

### 16.2 验证（2026-12-24）

- `cx-materials-test.py` 更新为 **50 项** 并 **50/50** 通过：原先 6 项侧栏断言 + 4 项窄屏顺序断言替换为「`/materials` 无 `.cx-aside / .cx-lib__aside`、无 `.cx-rank__row / .cx-cloud__t / .cx-cdown`，页面文本不含 下载榜 / 热门课程 / 考试周倒计时 / 按校历估算」与「主列宽度 = 容器内容宽，1440 三列 / 1024 两列 / 768 两列 / 390 与 360 单列，全宽无横向溢出」；其余筛选 / 空结果 / 分页 / compact 卡 / 讨论区 / 跨页搜索断言全部保持通过。
- `cx-func-test.py` **36/36** 通过；`npx prettier --write`、`npx vue-tsc --noEmit` → 0、`npm run build` 通过（`MaterialsPage` 独立包 JS 9.64 → 7.01 kB、CSS 6.37 → 4.05 kB；构建模块 226 → 223）。
- 截图复查：`cut-{dark,light}-{1440,390}-top.png`（已覆盖旧图）。

## 17. 语雀式改版（2026-12-24 第六轮）：纸感视觉 → 课程目录 → 平台化卡片

> 用户给出新参考方向（语雀 / BJUT-Helper / Figma Community / GitHub Explore / Scribd），优先级：视觉基调 → 信息层级 → 卡片密度。本轮按这个顺序实施，不改接口契约。

### 17.1 视觉基调（`tokens.css` / `base.css`）

- **浅色纸感**：`--cx-page #f3efe6`、`--cx-surface #fffdf8`、`--cx-surface-2 #f9f5ec`、`--cx-surface-3 #ebe5d9`；墨色带绿调（`--cx-ink #1b211c` / `--cx-ink-2 #414a42` / `--cx-ink-3 #5c665d`），描边改用墨绿透明。
- **主强调色**：冷蓝 `#0071e3` → 森林绿 `#16795a`（hover `#0f6a4d` / pressed `#0b5740` / soft `rgba(22,121,90,.1)`）；`--cx-info` 同步指向绿。新增暖琥珀令牌 `--cx-amber #b07428` / `--cx-amber-2` / `--cx-amber-soft` / `--cx-amber-line`。
- **深色**：`--cx-page #0e120f`、`--cx-surface #161b17`、`--cx-surface-2 #1c221d`、`--cx-surface-3 #252d27`，文字 `#f0f3ee`；`--cx-dark-accent` 由 `#2997ff` 改为 `#5cbf93`（`--cx-dark-accent-ink #07130d`），深色区琥珀 `--cx-dark-amber #d9a45c`。首页 `.cx-home` 的 `--cx-accent: var(--cx-dark-accent)` 自动跟随变绿，夜航画布仍保持近黑。
- **类型色**：按纸感重新校了 5 个 hue（笔记 `#4f6fd0` / 真题 `#b3555f` / 课件 `#2f8a7a` / 经验 `#a6792c` / 其他 `#7c8078`）及对应 tint / hue 透明度；贡献方格渐变改为绿阶。
- **新令牌 `--cx-card-shadow`**：浅色为暖墨纸片阴影，深色退成一条极轻的底部黑线；`CxGlass` 改成暖白半透明。
- **字体**：全局 `h1`、`.cx-lib__title`、`.cx-mat__title` 改用 `--cx-font-serif`（自托管思源宋体）；正文仍系统字体栈，首页仍用 Noto Sans SC。

### 17.2 课程 → 类型 → 资料三级目录（`MaterialsPage.vue`）

- 桌面端（>1080px）`.cx-lib__body` 改为 `196px + 1fr` 两栏：左侧 `<aside class="cx-lib__toc">`「课程目录」吸顶（`top: 84px`，自身可滚动），顶部「全部资料 26」，下面按 `groupBySemester()` 分 4 个学期列出 8 门课程，每项带真实份数（`courseCounts`）；当前项 `is-active` 为绿 soft 底 + 绿字 + `aria-current`。点击直接改 `courseId`，沿用原有 URL 同步 / chips / 列表重载。
- 份数来自 `loadCounts()`：拉一次全量池（`size=50`，最多 8 页 = 400 份）只用于目录计数，不参与列表渲染；失败静默为 0。
- ≤1080px 目录隐藏，工具条里的课程下拉重新出现（`@media (min-width:1081px) { .cx-lib__select { display: none } }`）；工具条在桌面端变成「类型 tabs + 搜索」单行。
- 结果网格改为 `repeat(auto-fill, minmax(316px, 1fr))`、gap 20px：1440 下 3 列、1024/768 两列、≤640 单列。
- 右侧无用侧栏继续保持删除；分页 / 空结果 / 吸顶 / 筛选 chips 逻辑未动。

### 17.3 平台化卡片密度（`MaterialCard.vue`）

- 卡片：`--cx-surface` 底 + `--cx-line-2` 描边 + `--cx-r-lg` + `--cx-card-shadow`；标题思源宋体 16.5px。
- **标签**（仅非 compact，只用真实字段）：课程归属胶囊（书本图标绿）+ 年级胶囊（`grade`，如「2024 级」）。
- **指标**：下载数（18px 主数字 + 次下载）+ 感谢数（`thanksCount`，琥珀心形）+ 体积，三项；compact 的 `cmeta` 仍只保留 `体积 · N 次下载`。
- **作者 / 身份**：26px 圆形首字头像（`uploaderName` 首字，绿 soft 底）+ 上传者名称 + 专业身份行（`major`，如「计算机科学与技术」），右侧相对时间；compact 不渲染头像 / 专业，只保留上传者 + 时间。
- 「热门」角标改为琥珀底 / 琥珀字 / 琥珀点；hover + focus 描边改走 `--cx-accent` 森林绿。
- 未新增任何字段或假标签；`thanksCount / major / grade` 全部来自既有 `MaterialVO` 与 fixtures。

### 17.4 验证（2026-12-24）

- `npx prettier --write` 已格式化改动文件；`npx vue-tsc --noEmit` 退出 0；`npm run build` 通过（223 modules）。
- `cx-materials-test.py` 更新并扩展到 **53 项，53/53** 通过：新增「浅色 `--cx-page=#f3efe6` / 卡片 `rgb(255,253,248)`」「绿 `#16795a` + 琥珀 `#b07428` + ink-3 `#5c665d`」「深色卡底 `rgb(22,27,23)` + `--cx-card-shadow`」「标题 Noto Serif SC」「指标三项 + 感谢数」「头像 / 上传者 / 专业身份」「内容标签 2 枚（课程 + 年级）」「左侧目录：sticky、196px、gap 28、4 学期、8 课 + 全部资料、计数和 26、`全部资料` 初始 active」「桌面隐藏下拉 / 窄屏隐藏目录」「点击目录课程筛选 + chip + active + 筛出 3 份」「清除筛选复位目录」「卡片高度 ≤300px」「hover 绿描边 `rgb(92,191,147)`」「吸顶栏深色实底 `rgb(22,27,23)`」「分页 active 底 `rgb(240,243,238)`」；compact 深色底 `rgb(28,34,29)`；1440/1024/768/390/360 无溢出。
- `cx-func-test.py` 36/36 通过：字体断言改为「非首页正文无 Noto Sans + 系统栈；h1 用 Noto Serif SC 且加载 13 片宋体分片」；其余首页 / 故事 / 上传 / 主题 / reduced-motion 回归不变。
- 截图复查：`yq-{home,mat,detail,disc}-1440.png`、`yq-mat-1024.png`、`yq-mat-390.png`。
- 已知边界：桌面目录计数来自最多 400 份的全量池，与之前侧栏同一边界；资料数超过 400 时目录计数只代表前 400 份。

## 18. 非首页环境特效背景（2026-12-25）：Aurora Grid + 呼吸亮格

> 用户反馈详情页 / 讨论区 / 资料库的背景「太空白」，要求从 GitHub 找好看的特效背景；选定 Magic UI Animated Grid Pattern（随机亮格呼吸）+ Aurora Grid（柔光 + 网格），全部用纯 CSS + 少量视口计算实现，不加依赖、不加图片。

### 18.1 改动

- **`src/layouts/DefaultLayout.vue`**
  - 模板：`.cx-shell` 内新增 `v-if="activeName !== 'home'"` 的 `.cx-ambient`（`aria-hidden="true"`），包含 3 个 `.cx-ambient__glow` 柔光球、`.cx-ambient__mesh`（网格 + `v-for` 亮格 + 扫光带）。首页不渲染，避免叠加在夜航画布上。
  - 脚本：`buildAmbientCells()` 以 44px 为单元、固定种子 LCG 生成 `count = clamp(round(w*h / 72000), 8, 20)` 个不重复格子（1440×900 ≈ 18 个，390×844 = 8 个），位置 `col*44+2 / row*44+2`，随机负延迟 `-0..-9s`，约 22% 标为琥珀；`onResize` 用 rAF 防抖重建；`onMounted` 绑定 `resize`，`onBeforeUnmount` 移除并取消 rAF。
  - 样式：`.cx-main` / `.cx-foot` 加 `position: relative; z-index: 1`，`.cx-ambient` 固定 `z-index: 0`；`.cx-ambient__mesh` 用椭圆 `mask-image: radial-gradient(ellipse 92% 84% at 50% 24%, black 6%, transparent 80%)` 让网格与亮格在页面上方 / 中部可见、边缘融入背景；`.cx-ambient__cell` 40px / 圆角 6px，`cx-ambient-breathe` 9s（0→0.85→0）；`.cx-ambient__scan` 200px 高斜向光带 18s 线性扫过；三团柔光 28s / 34s / 40s 漂移缩放。只动画 `transform` 与 `opacity`。
  - `prefers-reduced-motion: reduce`：柔光停止漂移、扫光 `animation: none; display: none`、亮格 `animation: none; opacity: 0.32`。
- **`src/styles/tokens.css`**：新增浅色环境令牌 `--cx-ambient-grid rgba(27,33,28,.06)`、`--cx-ambient-cell rgba(22,121,90,.15)`、`--cx-ambient-cell-2 rgba(176,116,40,.14)`、`--cx-ambient-glow-a/b/c`、`--cx-ambient-scan`；深色覆盖为浅绿线 `.075`、绿格 `.2`、琥珀格 `.16`、柔光 `.2/.12/.2`、扫光 `.09`。原未使用的 `--cx-ambient-dot` 已移除。

### 18.2 验证（2026-12-25）

- `npx prettier --write` 已格式化；`npx vue-tsc --noEmit` 退出 0；`npm run build` 通过（223 modules；`DefaultLayout` CSS 8.88 kB、JS 7.65 kB）。
- 回归：`cx-materials-test.py` **53/53**、`cx-func-test.py` **36/36** 通过（环境层 `pointer-events: none`，不挡点击；首页字体 / 主题 / reduced-motion 断言不变）。
- 截图复查：`amb-{light,dark}-{mat,detail,disc,post}.png`、`amb-light-mat-m.png`（`Temp\opencode\cx-shots\`）：浅色纸面上可见低对比方格纸、零散绿 / 琥珀亮格与左上绿、右上琥珀柔光；深色墨绿底上网格与亮格更清晰；正文与卡片对比度不受影响，移动端单列正常。
- 可调参数：`AMBIENT_CELL`（44px 网格步长）、`count`（72000 面积密度）、`--cx-ambient-*` 透明度、`cx-ambient-breathe` 与 `cx-ambient-scan` 时长。

## 19. 资料卡减密（2026-12-25）：从「数据太密集」做减法

> 用户看过 §17 / 视觉方案对照后指出「数据太密集了」。不再加类型封皮、热度条等装饰；先把列表卡片的信息量减回单层。

### 19.1 改动（`src/components/MaterialCard.vue`）

- **删顶部 3px 类型色条**：类型识别只保留彩色图标块（实色底 + 反相线性图标）+ 类型名，减少整屏重复色带。
- **格式 + 体积合并**：右上角胶囊由 `PDF` 改为 `PDF · 2.3MB`（compact 仍只显示 `PDF`，体积留在 `cmeta`）。
- **归属行降噪**：两个带描边胶囊（课程 / 年级）改为一行轻文字 `计算机网络 · 2023 级`（课程绿书本图标 + 中点分隔）。
- **指标只留一个**：数据行只保留下载数（18px 主数字 +「次下载」）；感谢数、体积（已并入胶囊）不再出现在卡片；卡片里 `--cx-mat__stat--thanks` / `--cx-mat__size` 样式删除。
- **页脚单行**：首字头像 + 上传者名称；删除专业身份第二行（`.cx-mat__by` / `.cx-mat__role` / `major` computed 删除）；右侧时间保留。
- 间距略收：padding `16px 20px 14px`、gap 9px；1440 下卡片高度约 256px（原约 330px+ 含标签与双行页脚）。
- `compact` 模式只受「删色条」影响，其余（无 stats / 无 meta / 无头像 / `cmeta`）保持不变。

### 19.2 验证（2026-12-25）

- `npx prettier --write`、`npx vue-tsc --noEmit` 退出 0、`npm run build` 通过。
- `cx-materials-test.py` 更新为 **54 项，54/54** 通过：新增「无 band，类型图标块 ≥3 色」「右上角 `格式 · 体积` 合并胶囊」「指标仅下载数且 `statsKids == [1]`、无感谢」「页脚单行（高 ≤30px、无 `.cx-mat__role`）」「`课程 · 年级` 轻文字行且无 `.cx-mat__tag`」「卡片高 ≤270px」；compact 断言改为 `band == 0`。keyword chip 测试加了等待 12 张卡恢复的 `wait_for_function` 以避免测试竞态。
- `cx-func-test.py` 36/36 仍通过。
- 截图复查：`amb-light-mat.png` / `amb-dark-mat.png`：卡片信息行从 6 行压到 4 行（顶行 / 标题 / 摘要 / 归属 / 指标 / 页脚），留白明显增加，两列视觉更轻。
- 未采用（用户嫌密）：类型封皮、下载热度条、书签丝带、hover「查看」动作都只留在 `Temp\opencode\cx-card-mock.html` 对照稿里，未进代码。

## 20. 讨论区侧栏整块删除（2026-12-25）

> 用户贴出「回复最多的帖 / 常驻答疑人」截图：「讨论区这块完全没必要有」。与 §16 资料库侧栏同理，整块 `<aside>` 删除。

### 20.1 改动（`src/pages/DiscussionsPage.vue`）

- 模板：外层 `cx-container cx-container--max cx-split` 改为 `cx-container cx-container--max`；删除整个 `<aside class="cx-aside">`（6 张 `CxAsideCard`：回复最多的帖、常驻答疑人、不知道问什么、本页热度、提问指南、考试周倒计时）。
- 脚本：删除 `hot`、`activeUsers`、`stats` 三个 `computed` 与 `guide`、`prompts` 常量；删除 `computed` 引入与 `CxAsideCard / CxRankList / CxExamCountdown / CxCheckList / CxMiniStats / RankItem / MiniStat` 引入；保留 `usePrompt()` 供 `?ask=` 详情页跳转预填标题，弹窗内表单与发布逻辑不动。
- 样式：删除 `.cx-prompt / .cx-prompt__b` 相关规则；`.cx-disc__main`、列表、搜索栏、分页、空状态不变；帖子列表占满 1280 容器。
- 组件库：`CxAsideCard` 仍由 `UploadPage.vue` 使用；`CxRankList`、`CxExamCountdown` 自此无引用（与 `CxTagCloud`、`CxTypeBars` 一样保留文件未删）。

### 20.2 验证（2026-12-25）

- `npx prettier --write`、`npx vue-tsc --noEmit` 退出 0、`npm run build` 通过。
- `cx-materials-test.py` 更新为 **55 项，55/55** 通过：讨论区断言改为「1 个 `.cx-disc__main`、6 条 `.cx-prow`、无 `.cx-aside / .cx-aside-card / .cx-rank / .cx-cdown / .cx-check`、页面文本不含 回复最多的帖 / 常驻答疑人 / 不知道问什么 / 本页热度 / 提问指南 / 考试周倒计时 / 按校历估算」「主列宽度 = 容器内容宽（满宽）」；页头搜索跳转资料库、跨页检索等回归不变。
- `cx-func-test.py` **36/36** 通过。
- 截图复查：`amb-{light,dark}-disc.png`：标题 / 搜索栏 / 帖子行均满宽，无侧栏空列；深色与浅色环境背景正常。

## 21. 首页「跟着鼠标走」交互（2026-12-25）：磁吸 + 相纸倾斜 + 边框追光

> 此前首页常驻动效尝试（网格 / 极光 / 扫描 / 流星 / 悬浮相纸 / 滚动显现）被用户整体否决并全部还原（首页回到 §18 前状态，非首页环境背景不受影响）。用户随后要「找不同类型的，比如说跟着鼠标移动的相关的」：改为只响应鼠标悬停的三种轻量交互，借鉴 GitHub 上的 React Bits / Vue Bits（`Magnet`、`TiltedCard`、`SpotlightCard`）思路，零依赖用 CSS 变量 + pointer 事件实现；静止时首页与还原后截图一致，不加常驻动画、不加图片、不加依赖。

### 21.1 改动

- **新增 `src/directives/cursorFx.ts`**：两个 `Directive<HTMLElement>`，`mounted` 时若 `!(hover: hover) and (pointer: fine)` 直接返回（触屏不挂任何监听）；事件内再跳过 `pointerType === "touch"` 与 `prefers-reduced-motion: reduce`。
  - `vMagnet`（可传强度，默认 0.28，最大位移 10px）：`pointerenter` 加 `.is-magnet` 并把 `pointermove` 挂到 `window`，`--cx-mag-x / -y` 经 rAF 写入；用元素当前矩阵平移量 `m41/m42` 还原出「未位移外框」，以还原外框（±2px 容差）判定指针是否还在按钮上，避免按钮移开后边缘抖动；离开外框 / `blur` / `pointerleave` / 减少动态效果时归零并去掉类名，由组件 CSS 弹簧过渡弹回；`beforeUnmount` 解绑。
  - `vSpotlight`：在元素上监听 `pointermove`，rAF 写 `--cx-spot-x / -y`（指针在元素内的 px 坐标）并切 `.is-lit`，离开移除。
- **`src/pages/HomePage.vue`**：首屏与结尾 4 个胶囊 CTA 加 `v-magnet`（`--ghost` 传 `0.24`）；`.cx-pill` 默认 `transform: translate3d(var(--cx-mag-x, 0px), var(--cx-mag-y, 0px), 0)`，常态 `transform 0.55s var(--cx-spring)`、`.is-magnet` 时 `0.14s ease-out`，`:active` 保留位移并 `scale(0.98)`；`.is-magnet` 与 `:hover` 共用变色 / 箭头位移规则避免边缘闪烁；reduced-motion 块补 `.cx-pill.is-magnet`。
- **`src/components/home/CxEditorialCase.vue`**：相纸 3D 倾斜。`tilt` ref + `onTilt / resetTilt / frameStyle`（rAF 节流）：指针相对相纸中心归一化为 `nx/ny`，`--tilt-x = -ny*6deg`、`--tilt-y = nx*6deg`、照片视差 `--pic-x/y = nx/ny*9px`、反光圆心 `--glare-x/y = 50±50%`；`.cx-case__frame` 的变换统一加 `perspective(900px) rotateX(var(--tilt-x, 0deg)) rotateY(var(--tilt-y, 0deg))`（当前 / 非当前 / 移动端覆盖都合成该变量，未倾斜时为 0deg），`.is-tilting` 时 `transform 0.16s ease-out`；`.cx-case__pic` 加 `position: relative` 与 `::after` 径向柔光（220px，`mix-blend-mode: screen`，仅 `.is-tilting` 时显现）；触屏 / reduced-motion 下反光层 `display: none`。
- **`src/components/home/CxCommunityHub.vue`**：`<div class="cx-hub">` 加 `v-spotlight`；`.cx-hub` 加 `position: relative`，`::after` 为 1.5px 蒙版边框环（`mask-composite: exclude`，`inset: 0`，`padding: 1.5px`，260px 径向渐变 `--cx-home-spot-edge`），`.is-lit` 时淡入；两个 `.cx-hub__cta` 加 `v-magnet="0.22"`，位移与弹簧过渡、`.is-magnet` 与 `:hover` 共用规则；触屏媒体查询与 reduced-motion 下 `::after` 不渲染。
- **`src/components/home/CxUploadSection.vue`**：`.cx-up__panel` 加 `v-spotlight` 与 `isolation: isolate`；`::before`（`z-index: -1`）在面板底色上画 380px 表面柔光 `--cx-home-spot-fill`，`::after` 画与 hub 同款的边框追光（`inset: -1px` 压在边框上），`.is-lit` 时两层淡入；触屏与 reduced-motion 下 `display: none`。
- **`src/styles/tokens.css`**：新增 `--cx-home-glare rgba(255,255,255,.34)`（照片反光）、`--cx-home-spot-edge rgba(224,236,252,.9)`（边框亮段）、`--cx-home-spot-fill rgba(143,185,223,.13)`（上传面板表面柔光）。

### 21.2 验证（2026-12-25）

- `npx prettier --write "src/**/*.{vue,ts,css}"`、`npx vue-tsc --noEmit` 退出 0、`npm run build` 通过（`HomePage` JS 由还原后的 28.26 kB 增至 32.16 kB）。
- 新增 `Temp\opencode\cx-home-cursor-test.py`（Playwright）：**39/39** 通过——桌面精细指针、静止无 `.is-magnet/.is-lit/.is-tilting` 且 `home/hero` 底色仍 `rgb(5,5,6)`、追光层静止 opacity 0；主按钮磁吸方向跟随并翻转、位移落在 matrix、移出归零；次按钮 / 资料中心 CTA / 结尾按钮同样磁吸；相纸倾斜 ±6°、`matrix3d`、照片视差与反光、翻转方向、移出复位、非当前相纸也生效；hub 边框追光坐标跟随、悬停 CTA 时同步、移出淡出；上传面板表面 + 边框双层追光、坐标跟随、离开淡出、拖放区点击不受影响；`prefers-reduced-motion` 下三处都不进入交互态且光层 `display: none`；390px 触屏上下文不绑定、无横向溢出、无页面报错。
- 回归：`cx-func-test.py` **36/36**、`cx-materials-test.py` **55/55** 通过；非首页环境背景不受影响。
- 截图复查（`Temp\opencode\cx-shots\`）：`cur-rest-story.png`（静止态与 `restore-home-story.png` 一致）、`cur-hero-magnet.png`、`cur-hub-magnet.png`、`cur-story-tilt.png`、`cur-hub-edge-crop.png`、`cur-hub-left-crop.png`、`cur-upload-edge-crop.png`、`cur-story-tilt-crop.png`、`cur-hub-spot.png`、`cur-upload-spot.png`、`cur-end-magnet.png`。
- 可调参数：磁吸强度（`v-magnet` 参数，默认 0.28）与上限 `LIMIT = 10`；倾斜幅度 6°、照片视差 9px；追光半径 260px / 380px 与 tokens 透明度。

## 22. 全站「纸纹掠光」背景（2026-12-25）：炭黑 / 米白手工纸 + 缓慢斜掠光带 + 指针光池

> 背景动效先试「顶部光缕」（Canvas 2D 光束），用户看过截图后觉得「太丑了」，已彻底撤除（`CxHomeRays.vue` 与 `--cx-home-ray-*` 令牌均删除，页面恢复原状）。随后用户从墨流 / 纸纹掠光 / 夜雾 / 等高线中选定「纸纹掠光」：首页炭黑纸纹、浅色页米白纸纹，缓慢斜掠柔光 + 跟随指针的暖光池。参考 Paper Shaders 的 grain / paper texture 思路，零依赖用 Canvas 2D + CSS 自写。

### 22.1 改动

- **新增 `src/components/motion/CxPaperBackdrop.vue`**（自包含，无新依赖）：
  - 根层 `.cx-paper`：`position: fixed; inset: 0; z-index: 0; overflow: hidden; pointer-events: none`，`aria-hidden="true"`；`onMounted` 从计算样式读 `--cx-paper-grain-hi / lo`，固定种子（`mulberry32`）生成 256×256 无缝纸纹贴图并平铺到视口画布，画布 DPR 封顶 1.5。
  - 纸纹：逐像素「细颗粒纸齿 + 低频云斑」（高光/暗粒按正负分色，峰值透明度高光约 0.115、暗粒约 0.17），再叠 50 根短弯曲纤维（高光/暗色各半）与 76 个纸屑小点；同一贴图在浅色纸面显暗粒、在深色夜航底显暖白纤维。
  - 掠光 `.cx-paper__sweep`：`150vmax × 50vmax` 的斜向柔光带（`rotate(-22deg)`，`28s ease-in-out infinite alternate`，位移 ±54vmax / ∓22vmax）；长轴用 7 段 `linear-gradient` 渐隐，短轴加 `mask-image: linear-gradient(180deg, transparent, black 24%, black 76%, transparent)` 消除旋转后的直边接缝。
  - 光池 `.cx-paper__lamp`：`92vmax × 66vmax` 径向暖光（`--cx-paper-lamp-core / mid`），`transform: translate3d(var(--cx-paper-lamp-x, 50vw), var(--cx-paper-lamp-y, 34vh), 0)`；精细指针设备才监听 `pointermove`（`(hover: hover) and (pointer: fine)` 且非 `prefers-reduced-motion`），rAF 用指数缓动追随指针（2.4/s）并写 `--cx-paper-lamp-x / -y / --cx-paper-px`（轻推掠光 ±36px）；靠拢后自动停表不再占 rAF；`pointerType === "touch"` 跳过。
  - 生命周期：`resize` rAF 防抖重绘画布并夹紧光池坐标；`visibilitychange` 隐藏时停表并解绑监听、回来恢复；`beforeUnmount` 取消 rAF 与全部监听。`prefers-reduced-motion: reduce` 下不绑定指针事件、不启动 rAF、不写 CSS 变量；CSS 把掠光带定格在静止位、光池固定在 (50vw, 34vh)。`(hover: hover) and (pointer: fine)` 变化时即时启用 / 清除变量。
- **`src/styles/tokens.css`**：
  - 浅色纸面：`--cx-paper-grain-hi: 255, 249, 238`、`--cx-paper-grain-lo: 34, 27, 18`；掠光 `--cx-paper-sweep-cool / soft / mid`（rgba 0.12 / 0.2 / 0.44 的暖米白与冷调），光池 `--cx-paper-lamp-core / mid`（rgba 0.3 / 0.12）。
  - 深色一组 `*-dark`（掠光 0.045 / 0.05 / 0.11，光池 0.13 / 0.055）；`:root[data-theme="dark"]` 末尾把浅色 5 个令牌重映射到深色一组，`.cx-home` 也重映射同一组（首页恒为炭黑纸面）。
- **`src/pages/HomePage.vue`**：在 `.cx-home` 内首先挂载 `<CxPaperBackdrop />`；`.cx-home` 加 `isolation: isolate`（独立层叠上下文，纸纹 `z-index: 0` 压在夜航底 `rgb(5,5,6)` 上、五段 `z-index: 1` 之下）；`.cx-home` 内重映射 `--cx-paper-sweep-* / --cx-paper-lamp-*` 到深色一组；新增 `.cx-home > .cx-case / .cx-hero / .cx-hub-sec / .cx-up / .cx-end { z-index: 1 }`。
  - 去掉 `.cx-hero`、`.cx-end` 的 `background: var(--cx-night-0)`，让两段透出纸面；`.cx-hero__glow` 三团径向柔光收进段内（右上改 `28% 28% at 78% 24%`、左下改 `24% 28% at 20% 60%`），避免在段上缘被裁出接缝；`.cx-end__glow` 改 `50% 26% at 50% 80%` / `30% 20% at 50% 82%`，光晕在页脚边界前自然淡出。
- **`src/components/home/CxEditorialCase.vue`**：`.cx-case` 去掉不透明夜底（靠 `.cx-home` 统一底色 + 纸纹），保留 `isolation: isolate` 与 `__aura` 柔光。
- **`src/components/home/CxCommunityHub.vue`**：`.cx-hub-sec` 背景去掉 `var(--cx-night-0)` 实底，只保留半透明蓝色径向柔光，并改为 `40% 20% at 88% 15%` 收在段内，消除与首屏交界的裁切横线。
- **`src/components/home/CxUploadSection.vue`**：`.cx-up` 背景去掉 `var(--cx-night-0)` 实底，径向柔光改 `44% 36% at 68% 66%`（收在段内）；`.cx-up__scene` 加 `mask-image / -webkit-mask-image: linear-gradient(180deg, transparent 0%, black 10%, black 86%, transparent 100%)`，让 3 条光束与底核在段上下缘淡出、不再出现裁切接缝。
- **`src/layouts/DefaultLayout.vue`**：引入 `CxPaperBackdrop`，在 `.cx-ambient` 之后渲染 `v-if="activeName !== 'home'"` 的同一纸纹层（`z-index: 0`，在 `.cx-main` `z-index: 1` 之下、ambient 之上）；首页自带深色一套，不重复挂载，页头 / 页脚 / 非首页环境层不动。
- **资料中心右栏**：按用户反馈删去「常驻学长」卡（模板块、`uploaders` 计算属性、`.cx-hub__people / .cx-hub__person-* / .cx-hub__box-hd > span` 样式）；右栏只留「最新讨论」「最新资料」，≤1100px 双列排布。
- **测试口径**：`Temp\opencode\cx-home-cursor-test.py` 修正原「hero 不透底」断言为「`.cx-home` 仍 `rgb(5,5,6)`，`.cx-hero` 透出纸纹底层（`rgba(0,0,0,0)`）」。

### 22.2 验证（2026-12-25）

- `npx prettier --write`、`npx vue-tsc --noEmit` 退出 0、`npm run build` 通过（2.14s：`HomePage` JS 32.21 kB / CSS 55.35 kB；`DefaultLayout` JS 7.75 kB / CSS 8.88 kB；index JS 194.20 kB / CSS 218.15 kB）。
- 新增 `Temp\opencode\cx-paper-test.py`（Playwright）：**34/34** 通过——首页唯一纸纹层、fixed 铺满视口 / z-index 0 / 不拦指针 / `aria-hidden`、画布颗粒非空白、`.cx-home` 夜航底与 isolation、五段透明且 z-index 1、首页深色令牌、掠光动画与蒙版、光池跟到指针左右位置、窗口缩放后画布重排、无横向溢出；资料库浅色 / 深色两套令牌与底色、纸纹在 ambient 之后且在 `.cx-main` 之下、光池与掠光、无报错；首页在深色主题下仍保持炭黑纸纹；390px 触屏 DPR2 下画布 585×1266（DPR 封顶 1.5）、不启用光池、保留掠光、无横向溢出；`prefers-reduced-motion: reduce` 下首页与资料库掠光 `animation: none` 定格、无光池变量、纸纹仍绘制。
- 回归：`cx-home-cursor-test.py` **39/39**（修正 1 条透底断言后）、`cx-func-test.py` **36/36**、`cx-materials-test.py` **55/55** 全部通过。
- 截图复查（`Temp\opencode\cx-shots\`）：`paper-home-story.png`、`paper-home-hero.png`、`paper-home-hub.png`、`paper-home-upload.png`、`paper-home-end.png`（炭黑纸纹 + 纤维 + 掠光，段间无横线）；`paper-materials.png`（米白纸纹 + 暖掠光，原 ambient 网格 / 柔光保留）；`paper-materials-dark.png`（墨绿深色纸纹）；`paper-reduced-home.png`（静态定格）；`paper-mobile-home.png`、`paper-mobile-materials.png`（390px 移动端）。
- 迭代记录：首版掠光旋转矩形上下缘留下两条斜直边、资料中心 / 上传段的径向柔光与光束在段边界被裁出横线；已分别用短轴 `mask-image` 与调整渐变落点 / 上传场景上下蒙版修掉，并把纸纹高光颗粒峰值从 0.20 降到 0.115，避免炭黑底被噪点洗灰。
- 可调参数：纸纹颗粒透明度（`buildTile` 中 `0.115 / 0.17`）、纤维 50 根 / 纸屑 76 个、DPR 上限 1.5；掠光时长 28s、位移幅度 54vmax / 22vmax、`--cx-paper-sweep-*` 透明度；光池半径 92vmax × 66vmax、跟随缓动 2.4/s、`--cx-paper-lamp-*` 透明度。

## 23. 首页文案实用化、去 AI 味与无用装饰（2026-12-25）

> 用户贴出首页全部可见文案，反馈「文案需要的是实用，ai 感太强，或者是没用的是改了」。本轮只改文案与无信息量的装饰块，不动版式骨架、交互与测试断言的首屏主标语；原则是：每句话交代「这里有什么、能做什么、怎么用」，写不出实际信息的修辞与模板残留删掉。

### 23.1 改动

- **`src/components/home/CxEditorialCase.vue`**：
  - 五张相纸的 `kicker` 由文艺场景词改为功能名：`资料库 / 讨论区 / 笔记与真题 / 毕业之前 / 经验长文`；删掉 `Slide.en` 字段与说明区 `{{ en }} · {{ kicker }}` 的英文小标（The Library / The Discussion / The Notes / The Handover / The Long Read）。
  - 标题与正文改为直白说明：①「按课程找资料，打开就能用」——写清可筛选、可搜关键词、PDF 与图片可在线预览；②「题目没答案、课件对不上，直接发帖问」；③「整理好的笔记和真题，省下重新整理的时间」；④「毕业清资料，别让笔记跟着 U 盘一起丢」；⑤「选课、保研、实习，把过程和踩过的坑写清楚」。
  - 顶栏 `传薪 — ©2026` → `传薪 · 学长资料库`；删掉「一年 365 天 · 接力不停」；巨幅底字 `365, A Year / Of Passing It On` → `把资料 / 传下去`。
  - 底部删掉参考稿模板残留的 `Client / 传薪 · 学长资料传承库` 与 `Type / 校园资料传承` 两块元信息，`.cx-case__foot` 由三列网格改为居中 flex，只留缩略图切换条；同步删除 `.cx-case__fact*`、`.cx-case__meta--mid` 样式。
- **`src/components/home/CxCommunityHub.vue`**：
  - 眉题 `✦ 02 — 社区一览 · Community hub` → `02 · 资料中心`；标题「一块屏，看清资料库现在走到了哪。」→「按分类查资料，最新上传和讨论都在这。」；说明改为「分类数量来自资料库实时统计；点任意一行展开该分类的最新资料，搜索会带着关键词跳到资料库。」。
  - 横幅：小标 `资料接力 · 正在进行` → `当前在库`；标题 →「笔记、真题、课件与经验长文，按课程和类型归档。」；正文写清「覆盖 N 门课程、N 份资料。PDF 和图片支持在线预览，其他格式下载后打开；有细节对不上，可以去讨论区问。」。
  - **删除横幅右侧纯装饰的「本周接力」七日柱状小日历**（`week` 假数据常量、`latestDoc` 计算、`CxAvatar / typeColorVar` 引用及 `.cx-hub__cal*` 样式，横幅随之改为单栏）；「其他」分类说明改为「以上四类之外的资料（模板、工具、书单等）」；空态「这一类还没有资料，等你来放第一份。」→「这一类还没有资料。」。
- **`src/components/home/CxUploadSection.vue`**：眉题 `✦ 03 — 上传资料 · Pass it on` → `03 · 上传资料`；标题「下一位上传的人，会不会就是你？」→「把资料传上来，只要三步。」；正文写清「先选好文件，到上传页填课程、标题、类型和说明，提交后立即上架。管理员会事后核对，不合规的会被下架并写明原因。」；步骤改为 `选文件 / 填信息 / 提交之后`，第三条改为「提交后立即上架；被下载和被感谢的次数会显示在你的主页。」（与上传页「数字会回到你自己的主页」口径一致，去掉无依据的「被讨论都会回到你这里」）；信任行改为「没登录会先去登录；登录后自动回到上传页，文件已经填好。」；辅助说明改为「写清覆盖哪些章节、适合谁看，别人更好判断要不要下载」；删除 `.cx-up__eyebrow i` 样式。
- **`src/pages/HomePage.vue`**：结尾 CTA 标题「你手上那份资料，可能正是下一个人要的。」→「手上有多余的课件、笔记和真题？传上来，下一届还用得上。」；副文案改为「资料库已有 N 份资料、M 门课程。上传后立即上架，管理员事后核对。」。首屏主标语、说明句与三个真实数字未动。
- **`src/layouts/DefaultLayout.vue`**：页脚简介「学长资料的存放处，也是它继续往下的地方。」→「课程笔记、历年真题、课件与经验长文，按课程归档，可在线预览和下载。」。

### 23.2 验证（2026-12-25）

- `npx prettier --write`（改动文件全部符合格式）、`npx vue-tsc --noEmit` 退出 0、`npm run build` 通过（2.40s）。
- 回归：`cx-func-test.py` **36/36**、`cx-home-cursor-test.py` **39/39**、`cx-paper-test.py` **34/34**、`cx-materials-test.py` **55/55** 全部通过。
- 重新截图复查 `Temp\opencode\cx-shots\paper-home-story.png`、`paper-home-hub.png`、`paper-home-upload.png`、`paper-home-end.png`：故事区底字与缩略图条居中、资料中心横幅单栏无空位、上传三步排版正常、结尾 CTA 两行标题与页脚简介不溢出。

## 24. 登录 / 注册 / 找回密码页：两栏 + 书堆上的猫（2026-12-25）

> 需求几经确认：用户最初要「左侧会跟着鼠标转眼睛的吉祥物插画 + 右侧登录卡片」，否决了复用站内「小薪」，给出的网图参考（四块几何角色登录页等）最终也没采用，最后拍板「算了就用这个了（书堆上的猫），把文案删了」，随后要求「界面稍微美学对齐一些」。本节记录最终落盘状态与后续微调。

### 24.1 终稿结构

- **`src/layouts/AuthLayout.vue`**（重写）：顶栏（传薪 logo 回首页 + 明暗切换）下方为两栏网格 `minmax(0,1fr) minmax(360px,420px)`，间距 48px、左右 24px、最大宽 1184px（顶栏与主区左右边线对齐）。
  - 左栏 `.cx-auth__stage`：`position: sticky; top: 24px`，`min-height: clamp(560px, 68vh, 656px)`，圆角 `--cx-r-3xl`（44px），1px `--cx-line` 描边，底色 `linear-gradient(155deg, var(--cx-auth-stage-a), var(--cx-auth-stage-b))`，`::before` 为右上角淡点阵纸（22px 网格、径向蒙版向左下淡出），投影 `--cx-e-2`。面板内只有插画，**没有任何标题、标语、眉题或类型 chip**（首版曾放「传薪 · 学长资料库 / 把学长手里的资料，传到下一个人手上。」和四枚类型 chip，按用户「把文案删了」全部删除）。
  - 右栏 `.cx-auth__col`：`align-self: center`，表单卡片 `max-width: 420px`、`--cx-surface` 底、`1px solid var(--cx-line)` 描边、圆角 `--cx-r-2xl`（32px）、投影与舞台同用 `--cx-e-2`（首版 0.5px 描边 + `--cx-e-3` 大灰影，美学微调后统一为轻投影），内边距 `48px 32px`、间距 24px。
  - `.cx-auth__main` 用 `align-content: center`：登录 / 找回这类矮内容在视口剩余高度里垂直居中（之前 `start` 导致舞台贴顶、底部空 200px）；注册这类高内容自然撑开，舞台在滚动时吸顶。
  - 密码框聚焦检测：根节点 `@focusin / @focusout` 委托，`SECRET_SELECTOR = input[type="password"], input[autocomplete="current-password"], input[autocomplete="new-password"]`；`focusout` 的 `relatedTarget` 仍是密码框时保持闭眼（点明文切换按钮时），离开到任意非密码元素或路由变化（`watch(route.fullPath)`）即睁眼。用 `autocomplete` 判定后，密码切成 `type=text` 仍是同一输入框、仍保持闭眼。
- **`src/components/auth/CxAuthMascot.vue`**（新增，600×520 SVG + CSS 变量，无原始色值）：
  - 场景：圆形柔光 + 虚线轨道 + 地面椭圆投影；三本书（深绿底册 / 米白中册 / 琥珀上册，书脊与书页线）；酒红书签带；橘猫（头 + 身、耳朵与耳内粉、额头三条虎斑、白胡须、白眼白 + 绿虹膜 + 高光、鼻子与 W 形嘴、腮红、尾巴垂到书堆右侧白尾尖）；两张倾斜飘卡「笔记」「真题」；少量琥珀 / 绿色纸屑；头顶右上角带 45° 小尾巴的对话气泡（默认「你输密码，我闭眼。」/ 闭眼「闭眼了，放心输。」，用 `<Transition mode="out-in">` 切词）。
  - 闭眼状态（`closed` prop）：睁眼椭圆 `scaleY(0.08)` 淡出、弧形闭眼线淡入；两只前爪从书沿（opacity 0）抬到脸颊；腮红 `scale(1.16)` 加深；整只猫下沉 5px；尾巴仍轻摆。
  - 跟随：仅 `(hover: hover) and (pointer: fine)` 且非 `prefers-reduced-motion: reduce` 时绑定 `pointermove`、`blur`、`scroll`、`resize`；以双眼连线中点（舞台盒 50% / 252/520 高度）为原点，`k = 1 − exp(−距离 / 280)`，`target = 方向 · k`，rAF 以 `1 − exp(−dt·10)` 缓动到目标，写入 `--cx-mascot-x / y / tilt`（`tilt = x · 2.6`）；差值 < 0.0015 后补写末值并停 rAF。CSS 侧：瞳孔 `translate(x·12px, y·8px)`、猫 `rotate(tilt·1deg)`（`transform-origin: 50% 77%`）。
  - 随机眨眼：每 2.6–5.6s 一次 150ms 的 `is-blinking`（与 `is-closed` 共用睁 / 闭眼过渡），页面隐藏时取消；`reduce` 下不排程。
  - 减弱动效：`@media (prefers-reduced-motion: reduce)` 关闭飘卡浮动、尾巴摆动与全部过渡；眼状态切换仍即时生效。触屏 / 粗指针设备不跟踪，靠 `focus` 闭眼照常工作。
- **`src/pages/LoginPage.vue`**：新增 `showPwd` 状态，密码框 `:type="showPwd ? 'text' : 'password'"`，`#tail` 插槽内放 30px 圆形按钮（`eye` / `eye-off` 图标、`aria-label` 显示 / 隐藏密码、`aria-pressed`），`@mousedown.prevent` 保住输入框焦点；卡片内 `:deep(.cx-input-wrap:has(.cx-input-wrap__tail) .cx-input)` 右侧留 44px。注册页（`new-password`）、找回页无需改动即共享闭眼逻辑。
- **`src/components/ui/icons.ts`**：新增 `eye-off` 图标（仅新增 key，未动已有图标）。
- **`src/styles/tokens.css`**：新增 `--cx-auth-*` 29 个令牌（浅色在 `:root`、深色在 `:root[data-theme="dark"]` 末尾）：舞台渐变 / 点阵、柔光 / 轨道 / 地面、猫身三阶 + 奶油色 / 耳 / 鼻 / 眼白 / 瞳孔 / 虹膜 / 墨线 / 胡须 / 腮红、气泡与飘卡纸色 / 线 / 字、书封琥珀 / 奶油 / 深绿与书页 / 书签。
- **`README.md`**：目录补 `auth/`、`CxEyeMascot`、`CxPaperBackdrop`，新增「登录 / 注册 / 找回密码页」一节。

### 24.2 美学微调（用户「稍微美学对齐一些」）

- 主区垂直居中（`align-content: center`）+ 卡片与舞台中线对齐；标题文案删除后舞台仅留插画，猫由 480px 放大到 512px 填住面板。
- 卡片投影 `--cx-e-3` → `--cx-e-2`、描边 0.5px → 1px，和舞台的投影 / 描边同一套语言，去掉下方的重灰影。
- 气泡：圆角统一 16px、加 10px 旋转 45° 小尾巴指向猫、字号上限 13.5px、位置上移贴右上；更明确是「猫在说话」。
- 浅色胡须由近白 `rgba(255,248,236,.92)`（在薄荷底上几乎看不见）改为暖棕 `rgba(150,92,48,.5)`，深色仍用浅色胡须；腮红默认不透明度 0.72 → 0.85，闭眼时更明显。
- 地面椭圆补上 `fill: var(--cx-auth-ground)`（此前缺 class 样式显示为默认黑色）。

### 24.3 验证（2026-12-25）

- `npx prettier --write`（4 个改动文件全部符合格式）、`npx vue-tsc --noEmit` 退出 0、`npm run build` 通过（2.19–2.20s；`AuthLayout` 产物 14.16 kB JS）。
- 新增 `Temp\opencode\cx-auth-test.py`（Playwright）：**69/69** 通过——`/login` 舞台在左 / 卡片在右且中线对齐、舞台无任何文案元素、插画完整在舞台内、初始睁眼与气泡文案、鼠标右上 / 左下移动时 `--cx-mascot-x/y` 与瞳孔位移 / 歪头方向正确、聚焦密码框闭眼（睁眼 opacity 0、闭眼线 1、爪子抬起、气泡换词、腮红存在）、输入保持闭眼、点明文切换后 type=text 且焦点仍在该输入框 / 保持闭眼 / 图标与 aria 状态切换 / 再点回密码仍闭眼、点用户名或空白处睁眼、注册页 5 个输入框与吸顶舞台 / 两个 new-password 闭眼 / 邮箱睁眼、路由切换复位、找回页 new-password 闭眼与返回登录复位、明暗主题令牌（舞台渐变 / 卡片 / 气泡 / 标题颜色）、登录提交后离开 `/login` 且目标页无插画、平板 820（舞台在卡片上方、完整不裁切、保持 600:520 比例、无横向溢出）、手机 390 触屏（同上 + 点密码闭眼 / 点用户名睁眼）、`prefers-reduced-motion: reduce`（飘卡与尾巴 `animation: none`、过渡关闭、指针不移动眼睛、4.2s 内无随机眨眼、密码框仍即时闭眼 / 失焦睁眼）。
- 回归：`cx-func-test.py` **36/36**（含 /upload → 登录 → 回填流程）、`cx-home-cursor-test.py` **39/39**、`cx-paper-test.py` **34/34**、`cx-materials-test.py` **55/55** 全部通过（前三个回归在美学微调前跑过，微调后复跑 `cx-auth-test.py` 69/69 与 `cx-func-test.py` 36/36、`npm run build` 通过）。
- 截图复查（`Temp\opencode\cx-shots\`）：`auth-login-light.png`、`auth-login-closed.png`、`auth-login-open-left.png`、`auth-login-dark-closed.png`、`auth-register.png`、`auth-register-closed.png`、`auth-register-dark.png`、`auth-forgot.png`、`auth-forgot-closed.png`、`auth-tablet-login.png`、`auth-mobile-login.png`、`auth-mobile-closed.png`（截图脚本 `Temp\opencode\cx-auth-shots.py`）。
- 可调参数：`CxAuthMascot.vue` 的 `AIM_RADIUS = 280`、`EASE = 10`、`SETTLE = 0.0015`、眨眼 2600–5600ms / 150ms、瞳孔最大位移 12px / 8px、倾斜系数 2.6；`AuthLayout.vue` 的舞台 `clamp(560px, 68vh, 656px)` 与插画宽度 512px；平板 / 手机断点 980px / 600px。

## 25. 接入真实后端：登录走根路径 POST /login，mock 改 opt-in（2026-12-25）

> 前端从 mock 模式切换为默认接真实后端（chuanxin Spring Boot，端口 8080；MySQL 独立实例 3307）。本节记录契约细节与启动顺序。

### 25.1 代码改动

- **`src/api/http.ts`**：删掉 `postForm`，新增 `postLogin`——`POST /login` 打根路径（`baseURL: ""`，不经过 `/api` 代理的 baseURL），表单编码（`application/x-www-form-urlencoded`）+ `Accept: application/json`；CSRF 头照常从 `document.cookie` 现读 `XSRF-TOKEN`。
- **`src/api/auth.ts`**：`login()` 改用 `postLogin<never>({ username, password })`。
- **`vite.config.ts`**：mock 逻辑反转——默认接真实后端，`CX_MOCK=1` 才挂 mock 插件；新增 `/login` 代理到 8080，`bypass` 只让 POST 走代理、GET 留给 SPA（`GET /login` 必须返回 `index.html`，否则登录页路由被代理吞掉）。
- **`src/dev/mockApi.ts`**：同时支持根路径 `POST /login` 与 `/api/login`（mock 回归用）；注释更新为「默认关，CX_MOCK=1 开」。

### 25.2 后端契约注意（踩过的坑）

- **CSRF 覆盖登录本身**：`POST /login` 也要求 `X-XSRF-TOKEN` 头（先 GET `/api/me` 拿 `XSRF-TOKEN` cookie 再提交）；不带直接 403。登录成功后后端**换发新 `XSRF-TOKEN` + `JSESSIONID`**，`http.ts` 每次现读 cookie 所以写请求链路不断。
- 列表分页字段是 `data.list`（不是 `data.content`）；评论在讨论详情 `GET /api/discussions/{id}` 内嵌 `comments` 数组，无独立列表端点。
- 限流：注册 / 邮件验证码 / 重置密码按 IP 限流（1 小时 5/10 次，内存级），重启后端清零；跑冒烟脚本别连着来。

### 25.3 环境启动顺序

1. **MySQL 3307**（chuanxin 库在独立实例，不是系统 3306）：`Start-Process -FilePath "C:\Program Files\MySQL\MySQL Server 9.6\bin\mysqld.exe" -ArgumentList "--defaults-file=%USERPROFILE%\Desktop\senior-materials\qiwen-runtime\mysql.ini"`，等 3307 监听（root / change-me）。
2. **后端 8080**：`java -jar chuanxin/target/chuanxin-1.0.0.jar`（WorkingDirectory=chuanxin，日志 `logs/console.out.log`）。
3. **前端 5173**：`npm run dev`（默认 real-backend；**Vite 只绑 `[::1]`，curl/脚本要用 `localhost` 而不是 `127.0.0.1`**，否则连接拒绝）。

跑旧 mock 回归（`cx-func-test.py` 等）：另起 `$env:CX_MOCK="1"` 的 dev 实例（可用 5174 端口）。

### 25.4 验证记录（2026-12-25）

- 静态检查：Prettier 4 文件 ✅、`vue-tsc --noEmit` 退出 0 ✅、`npm run build` 通过 ✅。
- Playwright 真实后端全链路（`Temp\opencode\cx-verify-login-pages.py`）：**33/33**——GET /login 拿 XSRF cookie、POST 确实打根路径 `/login`（非 /api/login）、JSESSIONID + 换发 token、`/api/me` 返回 admin/ROLE_ADMIN、页面上下文发帖 / 评论 / 感谢均非 403、测试帖清理成功；首页、/materials、/materials/:id、/discussions、/discussions/:id、/upload、/me 及全部 /admin/** 页面真实数据渲染 **0 console error**。
- 后端冒烟：`chuanxin/scripts/api-smoke-test.mjs`（BASE_URL=http://127.0.0.1:8080）**59/59** 全绿。
- curl 侧验证：无 token 写请求 403、匿名写 403、错密码 401、登出后 /api/me 401、GET /login 返回 html（bypass 生效）、/uploads 代理与下载均 200。
- 剩余测试数据：material id=8（test-upload.txt，已下架）、probe 用户若干；测试帖 / 评论 / 课程均已清理。
