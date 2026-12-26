import { mountComponent, nextTick } from '@/libs/mountComponent.js'
// 导入组件
import AudioPreview from './BoxMask.vue'

let audioPreviewInstance = null
let audioPreviewUnmount = null
/**
 * 初始化音频预览实例
 * @param {string} audioList 音频列表
 * @param {object} defaultIndex 当前查看的音频索引
 */
const initInstanceAudioPreview = (audioList, defaultIndex) => {
	const { instance, unmount } = mountComponent(AudioPreview, {
			audioList,
			defaultIndex
	})
	audioPreviewInstance = instance
	audioPreviewUnmount = unmount
}
/**
 * 音频预览 Promise 函数
 * @returns {Promise} 抛出确认和取消回调函数
 */
const showAudioPreviewBox = (obj) => {
	// 非首次调用服务时，在 DOM 中移除上个实例
	if (audioPreviewInstance !== null) {
		audioPreviewUnmount()
	}
	let { audioList, defaultIndex } = obj
	return new Promise((reslove) => {
		initInstanceAudioPreview(audioList, defaultIndex)
		audioPreviewInstance.callback = (res) => {
			reslove(res)
			// 服务取消时卸载 DOM
			if (res === 'cancel' && audioPreviewInstance !== null) {
				audioPreviewUnmount()
				audioPreviewInstance = null
			}
		}
		nextTick(() => {
			audioPreviewInstance.visible = true //  打开音频预览遮罩层
		})
	})
}

export default showAudioPreviewBox
