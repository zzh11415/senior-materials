// 保存 Vue 应用实例的 appContext，供命令式挂载的弹窗/预览组件继承全局组件与全局属性
let appContext = null

export function setAppContext(context) {
	appContext = context
}

export function getAppContext() {
	return appContext
}
