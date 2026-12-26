import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import DeleteFileDialog from './Dialog.vue'

let deleteFileInstance = null
let deleteFileUnmount = null
/**
 * 初始化删除文件实例
 * @param {boolean} isBatchOperation 是否为批量删除：true - 批量删除，false - 单文件删除
 * @param {object | array} fileInfo 文件信息，批量时为数组、单文件时为对象
 * @param {number} deleteMode 删除模式：1-删除到回收站 2-彻底删除
 */
const initInstanceDeleteFile = (isBatchOperation, fileInfo, deleteMode) => {
	const { instance, unmount } = mountComponent(DeleteFileDialog, {
			isBatchOperation,
			fileInfo,
			deleteMode
	})
	deleteFileInstance = instance
	deleteFileUnmount = unmount
}
/**
 * 删除文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showDeleteFileDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (deleteFileInstance !== null) {
		deleteFileUnmount()
	}
	let { isBatchOperation, fileInfo, deleteMode } = obj
	return new Promise((reslove) => {
		initInstanceDeleteFile(isBatchOperation, fileInfo, deleteMode)
		deleteFileInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && deleteFileInstance !== null) {
				deleteFileUnmount()
				deleteFileInstance = null
			}
		}
		nextTick(() => {
			deleteFileInstance.visible = true //  打开对话框
		})
	})
}

export default showDeleteFileDialog
