import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import SaveShareFileDialog from './Dialog.vue'

let saveShareFileInstance = null
let saveShareFileUnmount = null
/**
 * 初始化保存分享文件实例
 * @param {array} fileInfo 要保存的文件数组
 */
const initInstanceSaveShareFile = (userFileIds, shareBatchNum) => {
	const { instance, unmount } = mountComponent(SaveShareFileDialog, {
			userFileIds,
			shareBatchNum
	})
	saveShareFileInstance = instance
	saveShareFileUnmount = unmount
}
/**
 * 保存分享文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showSaveShareFileDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (saveShareFileInstance !== null) {
		saveShareFileUnmount()
	}
	let { userFileIds, shareBatchNum } = obj
	return new Promise((reslove) => {
		initInstanceSaveShareFile(userFileIds, shareBatchNum)
		saveShareFileInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && saveShareFileInstance !== null) {
				saveShareFileUnmount()
				saveShareFileInstance = null
			}
		}
		nextTick(() => {
			saveShareFileInstance.visible = true //  打开对话框
		})
	})
}

export default showSaveShareFileDialog
