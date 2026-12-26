import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import ShareFileDialog from './Dialog.vue'

let shareFileInstance = null
let shareFileUnmount = null
/**
 * 初始化分享文件实例
 * @param {array} fileInfo 要分享的文件数组
 */
const initInstanceShareFile = (fileInfo) => {
	const { instance, unmount } = mountComponent(ShareFileDialog, {
			fileInfo
	})
	shareFileInstance = instance
	shareFileUnmount = unmount
}
/**
 * 分享文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showShareFileDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (shareFileInstance !== null) {
		shareFileUnmount()
	}
	let { fileInfo } = obj
	return new Promise((reslove) => {
		initInstanceShareFile(fileInfo)
		shareFileInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && shareFileInstance !== null) {
				shareFileUnmount()
				shareFileInstance = null
			}
		}
		nextTick(() => {
			shareFileInstance.visible = true //  打开对话框
		})
	})
}

export default showShareFileDialog
