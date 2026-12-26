import { createVNode, render, nextTick } from 'vue'
import { getAppContext } from './appContext.js'

/**
 * 以命令式方式挂载一个组件（替代 Vue 2 的 Vue.extend + new Component({ el, data })）
 *
 * @param {object} Component 组件对象
 * @param {object} initialData 初始 data 数据（合并进组件 data）
 * @returns {{ instance: object, unmount: Function, container: HTMLElement }}
 */
export function mountComponent(Component, initialData = {}) {
	const container = document.createElement('div')
	document.body.appendChild(container)

	// 通过 extends 继承原组件，并把调用方传入的初始数据合并进 data
	const Wrapped = {
		name: `Mounted${Component.name || 'Component'}`,
		extends: Component,
		data() {
			return { ...initialData }
		}
	}

	const vnode = createVNode(Wrapped)
	const appContext = getAppContext()
	if (appContext) {
		vnode.appContext = appContext
	}
	render(vnode, container)

	const instance = vnode.component.proxy
	let unmounted = false
	const unmount = () => {
		if (unmounted) return
		unmounted = true
		render(null, container)
		if (container.parentNode) {
			container.parentNode.removeChild(container)
		}
	}

	return { instance, unmount, container, vnode }
}

export { nextTick }
