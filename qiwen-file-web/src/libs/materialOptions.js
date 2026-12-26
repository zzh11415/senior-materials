// 资料类型枚举，与后端约定一致
export const MATERIAL_TYPES = [
	{ value: 1, label: '笔记' },
	{ value: 2, label: '真题' },
	{ value: 3, label: '课件' },
	{ value: 4, label: '经验贴' },
	{ value: 5, label: '其他' }
]

export const typeLabel = (value) => {
	const item = MATERIAL_TYPES.find((t) => t.value === Number(value))
	return item ? item.label : '其他'
}
