import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import RenameFileDialog from './Dialog.vue'

let renameFileInstance = null
let renameFileUnmount = null
/**
 * 初始化重命名文件实例
 * @param {string} oldFileName 文件原本的名称
 * @param {string} userFileId 文件 ID
 */
const initInstanceRenameFile = (oldFileName, userFileId) => {
	const { instance, unmount } = mountComponent(RenameFileDialog, {
			oldFileName,
			userFileId
	})
	renameFileInstance = instance
	renameFileUnmount = unmount
}
/**
 * 重命名文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showRenameFileDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (renameFileInstance !== null) {
		renameFileUnmount()
	}
	let { oldFileName, userFileId } = obj
	return new Promise((reslove) => {
		initInstanceRenameFile(oldFileName, userFileId)
		renameFileInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && renameFileInstance !== null) {
				renameFileUnmount()
				renameFileInstance = null
			}
		}
		nextTick(() => {
			renameFileInstance.visible = true //  打开对话框
		})
	})
}

export default showRenameFileDialog
