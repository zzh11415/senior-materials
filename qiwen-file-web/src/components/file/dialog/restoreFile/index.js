import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import RestoreFileDialog from './Dialog.vue'

let restoreFileInstance = null
let restoreFileUnmount = null
/**
 * 初始化还原文件实例
 * @param {string} deleteBatchNum 删除批次号
 * @param {number} filePath 文件路径
 */
const initInstanceRestoreFile = (deleteBatchNum, filePath) => {
	const { instance, unmount } = mountComponent(RestoreFileDialog, {
			deleteBatchNum,
			filePath
	})
	restoreFileInstance = instance
	restoreFileUnmount = unmount
}
/**
 * 还原文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showRestoreFileDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (restoreFileInstance !== null) {
		restoreFileUnmount()
	}
	let { deleteBatchNum, filePath } = obj
	return new Promise((reslove) => {
		initInstanceRestoreFile(deleteBatchNum, filePath)
		restoreFileInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && restoreFileInstance !== null) {
				restoreFileUnmount()
				restoreFileInstance = null
			}
		}
		nextTick(() => {
			restoreFileInstance.visible = true //  打开对话框
		})
	})
}

export default showRestoreFileDialog
