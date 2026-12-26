/**
 * CodeMirror 6 语言支持映射
 * key: 与 libs/map.js 中 fileSuffixCodeModeMap 的 mime 对应
 * value: 返回 CodeMirror 6 语言扩展的函数
 */
import { StreamLanguage } from '@codemirror/language'
import { cpp } from '@codemirror/lang-cpp'
import { java } from '@codemirror/lang-java'
import { javascript } from '@codemirror/lang-javascript'
import { python } from '@codemirror/lang-python'
import { css } from '@codemirror/lang-css'
import { less } from '@codemirror/lang-less'
import { html } from '@codemirror/lang-html'
import { xml } from '@codemirror/lang-xml'
import { json } from '@codemirror/lang-json'
import { sql } from '@codemirror/lang-sql'
import { php } from '@codemirror/lang-php'
import { rust } from '@codemirror/lang-rust'
import { go } from '@codemirror/lang-go'
import { sass } from '@codemirror/lang-sass'
import { yaml } from '@codemirror/lang-yaml'
// 旧版 CodeMirror 5 模式通过 @codemirror/legacy-modes 以 StreamLanguage 方式接入
import {
	csharp,
	kotlin,
	objectiveC
} from '@codemirror/legacy-modes/mode/clike'
import { powerShell } from '@codemirror/legacy-modes/mode/powershell'
import { properties } from '@codemirror/legacy-modes/mode/properties'
import { r } from '@codemirror/legacy-modes/mode/r'
import { shell } from '@codemirror/legacy-modes/mode/shell'
import { stylus } from '@codemirror/legacy-modes/mode/stylus'
import { http } from '@codemirror/legacy-modes/mode/http'
import { nginx } from '@codemirror/legacy-modes/mode/nginx'
import { swift } from '@codemirror/legacy-modes/mode/swift'

const legacy = (mode) => () => StreamLanguage.define(mode)

export const codeLanguageMap = new Map([
	['text/x-csrc', () => cpp()],
	['text/x-c++src', () => cpp()],
	['text/x-csharp', legacy(csharp)],
	['text/x-objectivec', legacy(objectiveC)],
	['text/x-go', () => go()],
	['text/x-kotlin', legacy(kotlin)],
	['text/css', () => css()],
	['text/x-less', () => less()],
	['text/x-php', () => php()],
	['application/x-powershell', legacy(powerShell)],
	['text/x-python', () => python()],
	['text/x-properties', legacy(properties)],
	['text/x-rsrc', legacy(r)],
	['text/x-rustsrc', () => rust()],
	['text/x-scss', () => sass()],
	['text/x-sass', () => sass({ indented: true })],
	['text/x-sh', legacy(shell)],
	['text/x-styl', legacy(stylus)],
	['text/xml', () => xml()],
	['text/html', () => html()],
	['text/http', legacy(http)],
	['text/x-nginx-conf', legacy(nginx)],
	['text/x-java', () => java()],
	['text/javascript', () => javascript()],
	['text/typescript', () => javascript({ typescript: true })],
	['application/json', () => json()],
	['application/x-jsp', () => html()],
	['text/x-sql', () => sql()],
	['text/x-swift', legacy(swift)],
	['text/x-yaml', () => yaml()]
])

/**
 * 根据 mime 获取 CodeMirror 6 语言扩展
 * @param {string} mime mime 类型（对应 fileSuffixCodeModeMap 中的 mime）
 * @returns {import('@codemirror/state').Extension | never[]} 语言扩展
 */
export const getCodeLanguageExtension = (mime) => {
	const factory = codeLanguageMap.get(mime)
	return factory ? factory() : []
}
