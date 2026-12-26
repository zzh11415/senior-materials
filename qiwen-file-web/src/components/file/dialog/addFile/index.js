import { mountComponent, nextTick } from '@/libs/mountComponent.js'
import router from '@/router/router.js'
// 导入组件
import AddFileDialog from './Dialog.vue'

let addFileInstance = null
let addFileUnmount = null
/**
 * 初始化新建文件实例
 * @param {string} extendName office 文件扩展名
 * @param {string} filePath 新建文件夹的父路径
 */
const initInstanceAddFile = (
	extendName,
	filePath = router.currentRoute.value.query.filePath || '/'
) => {
	const { instance, unmount } = mountComponent(AddFileDialog, {
			extendName,
			filePath
	})
	addFileInstance = instance
	addFileUnmount = unmount
}
/**
 * 新建文件 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showAddFileDialog = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (addFileInstance !== null) {
		addFileUnmount()
	}
	let { extendName, filePath } = obj
	return new Promise((reslove) => {
		initInstanceAddFile(extendName, filePath)
		addFileInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && addFileInstance !== null) {
				addFileUnmount()
				addFileInstance = null
			}
		}
		nextTick(() => {
			addFileInstance.visible = true //  打开对话框
		})
	})
}

export default showAddFileDialog
