import type { MaterialType } from "@/types/api";

/* ============================================================
   格式化工具（依据 docs/前端风格规范.md §9）
   ============================================================ */

/** 200MB 上限、字节展示：>1MB 用 MB 保留 1 位小数 */
export function formatBytes(bytes: number): string {
  if (!Number.isFinite(bytes) || bytes <= 0) return "0B";
  if (bytes < 1024) return `${bytes}B`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(0)}KB`;
  const mb = kb / 1024;
  if (mb < 1024) return `${mb.toFixed(1)}MB`;
  return `${(mb / 1024).toFixed(2)}GB`;
}

const pad = (n: number) => String(n).padStart(2, "0");

/** 后端时间：yyyy-MM-dd HH:mm:ss（东八区，无时区后缀）；带 Z / 偏移的 ISO 串按真实时区解析 */
function parse(raw: string): Date | null {
  if (!raw) return null;
  const s = raw.trim();
  if (/(?:Z|[+-]\d{2}:?\d{2})$/i.test(s)) {
    const iso = new Date(s);
    return Number.isNaN(iso.getTime()) ? null : iso;
  }
  const m = /^(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})(?::(\d{2}))?/.exec(s);
  if (!m) {
    const d = new Date(s);
    return Number.isNaN(d.getTime()) ? null : d;
  }
  return new Date(
    Number(m[1]),
    Number(m[2]) - 1,
    Number(m[3]),
    Number(m[4]),
    Number(m[5]),
    Number(m[6] ?? 0),
  );
}

/**
 * 全站统一的时间口径（不再混用「周三 04:21」与「12-16」）：
 * 刚刚 → N 分钟前 → N 小时前 → N 天前 → M 月 D 日（同年）→ YYYY-MM-DD（跨年）
 */
export function formatRelative(raw: string): string {
  const d = parse(raw);
  if (!d) return raw || "—";
  const diff = Date.now() - d.getTime();
  if (diff < 60000) return "刚刚";
  const mins = Math.floor(diff / 60000);
  if (mins < 60) return `${mins} 分钟前`;
  const hours = Math.floor(mins / 60);
  if (hours < 24) return `${hours} 小时前`;
  const days = Math.floor(hours / 24);
  if (days < 7) return `${days} 天前`;
  if (d.getFullYear() === new Date().getFullYear()) {
    return `${d.getMonth() + 1} 月 ${d.getDate()} 日`;
  }
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

export function formatFull(raw: string): string {
  const d = parse(raw);
  if (!d) return raw || "—";
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

/** 距今天数（本地时间向下取整，用于「新上架」等角标）；解析失败返回 null */
export function daysSince(raw: string): number | null {
  const d = parse(raw);
  if (!d) return null;
  return Math.floor((Date.now() - d.getTime()) / 86400000);
}

/**
 * 类型 → 三色角色（全站唯一来源）
 * - varName：固定识别色，只给图标 / 标签 / 分类标识
 * - tint：同色的低饱和版，只给卡片底
 * - hue：同色描边，给卡片边框与内部弱分割
 * 选中 / hover / 当前态一律用统一蓝 --cx-accent，不跟随类型色。
 */
export const TYPE_META: Record<
  MaterialType,
  { label: string; varName: string; tint: string; hue: string }
> = {
  1: {
    label: "笔记",
    varName: "--cx-h-note",
    tint: "--cx-tint-note",
    hue: "--cx-hue-note",
  },
  2: {
    label: "真题",
    varName: "--cx-h-exam",
    tint: "--cx-tint-exam",
    hue: "--cx-hue-exam",
  },
  3: {
    label: "课件",
    varName: "--cx-h-slide",
    tint: "--cx-tint-slide",
    hue: "--cx-hue-slide",
  },
  4: {
    label: "经验",
    varName: "--cx-h-exp",
    tint: "--cx-tint-exp",
    hue: "--cx-hue-exp",
  },
  5: {
    label: "其他",
    varName: "--cx-h-other",
    tint: "--cx-tint-other",
    hue: "--cx-hue-other",
  },
};

/**
 * 类型 → 绑在卡片根节点上的三个 CSS 变量。
 * 子元素一律写 var(--cx-type) / var(--cx-type-bg) / var(--cx-type-line)，
 * 这样同一张卡的色彩语义只由根节点决定，改类型就整体跟着变。
 */
export function typeStyle(type: MaterialType): Record<string, string> {
  const m = TYPE_META[type] ?? TYPE_META[5];
  return {
    "--cx-type": `var(${m.varName})`,
    "--cx-type-bg": `var(${m.tint})`,
    "--cx-type-line": `var(${m.hue})`,
  };
}

export function typeLabel(type: MaterialType, fallback?: string): string {
  return fallback || TYPE_META[type]?.label || "其他";
}

export function typeColorVar(type: MaterialType): string {
  return `var(${TYPE_META[type]?.varName || "--cx-h-other"})`;
}

/** 类型 → 图标（与首页 bento 共用一套，保证同一类型全站同一个符号） */
const TYPE_ICON: Record<MaterialType, string> = {
  1: "book",
  2: "file",
  3: "layers",
  4: "award",
  5: "folder",
};

export function typeIcon(type: MaterialType): string {
  return TYPE_ICON[type] ?? "folder";
}

/** 资料禁用扩展名（前端预校验，避免白跑一次上传） */
export const BANNED_EXT = [
  "exe",
  "bat",
  "cmd",
  "sh",
  "js",
  "jsp",
  "php",
  "dll",
  "msi",
  "com",
  "scr",
  "vbs",
  "jar",
  "war",
];

export const MAX_MATERIAL_SIZE = 200 * 1024 * 1024;

/** 上传前校验单个资料文件：返回空串表示通过，否则返回给用户看的原因 */
export function validateMaterialFile(f: File): string {
  if (f.size > MAX_MATERIAL_SIZE)
    return `文件 ${formatBytes(f.size)}，超过 200MB 上限`;
  const ext = extOf(f.name);
  if (!ext) return "文件名缺少扩展名（如 .pdf / .zip）";
  if (BANNED_EXT.includes(ext)) return `.${ext} 属于可执行文件，不允许上传`;
  return "";
}

export const MAX_AVATAR_SIZE = 10 * 1024 * 1024;
export const AVATAR_EXT = ["jpg", "jpeg", "png", "gif", "webp", "bmp"];

/** 详情页可直接内嵌预览的图片扩展名 */
export const IMG_EXT = ["png", "jpg", "jpeg", "gif", "webp", "bmp", "svg"];

export function extOf(name: string): string {
  const i = name.lastIndexOf(".");
  return i < 0 ? "" : name.slice(i + 1).toLowerCase();
}

/** 分页总页数（接口不返回 pages，用 total 算） */
export function totalPages(total: number, size: number): number {
  return Math.max(1, Math.ceil(total / Math.max(1, size)));
}
