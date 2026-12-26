import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import ImgPreview from './BoxMask.vue'

let imgPreviewInstance = null
let imgPreviewUnmount = null
/**
 * 初始化图片预览实例
 * @param {string} imgList 图片列表
 * @param {object} defaultIndex 当前查看的图片索引
 */
const initInstanceImgPreview = (imgList, defaultIndex) => {
	const { instance, unmount } = mountComponent(ImgPreview, {
			imgList,
			defaultIndex
	})
	imgPreviewInstance = instance
	imgPreviewUnmount = unmount
}
/**
 * 图片预览 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showImgPreviewBox = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (imgPreviewInstance !== null) {
		imgPreviewUnmount()
	}
	let { imgList, defaultIndex } = obj
	return new Promise((reslove) => {
		initInstanceImgPreview(imgList, defaultIndex)
		imgPreviewInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && imgPreviewInstance !== null) {
				imgPreviewUnmount()
				imgPreviewInstance = null
			}
		}
		nextTick(() => {
			imgPreviewInstance.visible = true //  打开图片预览遮罩层
		})
	})
}

export default showImgPreviewBox
