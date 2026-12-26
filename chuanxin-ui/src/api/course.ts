import { getData } from './http'
import type { CourseVO } from '../types'

/** 课程列表 */
export const fetchCourses = () => getData<CourseVO[]>('/courses')

/** 课程详情 */
export const fetchCourse = (id: number | string) => getData<CourseVO>(`/courses/${id}`)
