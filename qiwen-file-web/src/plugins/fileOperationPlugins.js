/**
 * 以服务的方式调用文件相关的一些操作（Vue 3 使用 import.meta.glob 替代 webpack 的 require.context）
 */

const toServiceMap = (modules) => {
	const map = {}
	Object.keys(modules).forEach((key) => {
		const match = key.match(/\/([^/]+)\/index\.js$/)
		if (match) {
			map[match[1]] = modules[key].default
		}
	})
	return map
}

/**
 * 动态加载文件操作弹窗
 * 在 *.vue 文件中，使用 this.$openDialog.addFolder({...}) 调用
 */
const openDialog = toServiceMap(
	import.meta.glob('../components/file/dialog/*/index.js', { eager: true })
)

/**
 * 动态加载文件操作预览框/浮层
 * 在 *.vue 文件中，使用 this.$openBox.imgPreview({...}) 调用
 */
const openBox = toServiceMap(
	import.meta.glob('../components/file/box/*/index.js', { eager: true })
)

export { openDialog, openBox }
export default { openDialog, openBox }
