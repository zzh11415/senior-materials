import { get } from "./http";
import type { CourseVO } from "@/types/api";

/* ============================================================
   课程（接口契约 §3.1）
   GET /api/courses → CourseVO[]（不分页，按 id 升序，公开）
   ============================================================ */

export function fetchCourses(): Promise<CourseVO[]> {
  return get<CourseVO[]>("/courses");
}

/** 按学期分组，供「学期 → 课程」二级选择使用 */
export function groupBySemester(
  courses: CourseVO[],
): Array<{ semester: string; courses: CourseVO[] }> {
  const map = new Map<string, CourseVO[]>();
  for (const c of courses) {
    const list = map.get(c.semester) ?? [];
    list.push(c);
    map.set(c.semester, list);
  }
  return [...map.entries()].map(([semester, items]) => ({
    semester,
    courses: items,
  }));
}
