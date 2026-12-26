import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import CodePreview from './BoxMask.vue'

let codePreviewInstance = null
let codePreviewUnmount = null
/**
 * 初始化代码预览实例
 * @param {string} fileInfo 文件信息
 * @param {boolean} isEdit 是否可编辑
 */
const initInstanceCodePreview = (fileInfo, isEdit) => {
	const { instance, unmount } = mountComponent(CodePreview, {
			fileInfo,
			isEdit
	})
	codePreviewInstance = instance
	codePreviewUnmount = unmount
}
/**
 * 代码预览 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showCodePreviewBox = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (codePreviewInstance !== null) {
		codePreviewUnmount()
	}
	let { fileInfo, isEdit } = obj
	return new Promise((reslove) => {
		initInstanceCodePreview(fileInfo, isEdit)
		codePreviewInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && codePreviewInstance !== null) {
				codePreviewUnmount()
				codePreviewInstance = null
			}
		}
		nextTick(() => {
			codePreviewInstance.visible = true //  打开代码预览遮罩层
		})
	})
}

export default showCodePreviewBox
