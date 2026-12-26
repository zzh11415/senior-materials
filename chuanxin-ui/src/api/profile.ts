import { getData, putData } from './http'
import type { MaterialVO, PageResult, ProfileForm, UserVO } from '../types'

/** 当前用户资料 */
export const fetchProfile = () => getData<UserVO>('/profile')

/** 更新资料 */
export const updateProfile = (form: ProfileForm) => putData<UserVO>('/profile', form)

/** 修改密码 */
export const changePassword = (payload: { oldPassword: string; newPassword: string }) =>
  putData<null>('/profile/password', payload)

/** 我收藏的资料 */
export const fetchFavorites = (page = 1, size = 10) =>
  getData<PageResult<MaterialVO>>('/profile/favorites', { page, size })
