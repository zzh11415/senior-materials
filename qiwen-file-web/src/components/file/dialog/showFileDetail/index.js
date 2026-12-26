import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import FileDetailDialog from './Dialog.vue'

let fileDetailInstance = null
let fileDetailUnmount = null
/**
 * 初始化文件详情文件实例
 * @param {object | array} fileInfo 文件信息，批量时为数组、单文件时为对象
 */
const initInstanceFileDetail = (fileInfo) => {
	const { instance, unmount } = mountComponent(FileDetailDialog, {
			fileInfo
	})
	fileDetailInstance = instance
	fileDetailUnmount = unmount
}
/**
 * 文件详情文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showFileDetailDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (fileDetailInstance !== null) {
		fileDetailUnmount()
	}
	let { fileInfo } = obj
	return new Promise((reslove) => {
		initInstanceFileDetail(fileInfo)
		fileDetailInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && fileDetailInstance !== null) {
				fileDetailUnmount()
				fileDetailInstance = null
			}
		}
		nextTick(() => {
			fileDetailInstance.visible = true //  打开对话框
		})
	})
}

export default showFileDetailDialog
