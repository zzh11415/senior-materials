import type { MaterialType } from "@/types/api";

/** 排行榜一行 */
export interface RankItem {
  id: string | number;
  label: string;
  sub?: string;
  value: number;
  to?: string;
}

/** 类型分布一段 */
export interface TypeSlice {
  type: MaterialType;
  count: number;
}

/** 标签云一颗 */
export interface TagItem {
  id: string | number;
  label: string;
  weight?: number;
  to?: string;
}

/** 一小排关键数字里的一格 */
export interface MiniStat {
  label: string;
  value: number;
  suffix?: string;
}
