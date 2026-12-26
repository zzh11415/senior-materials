<template>
	<transition name="el-fade-in-linear el-fade-in">
		<div class="code-preview-wrapper" v-show="visible">
			<!-- 顶部信息栏 & 工具栏 -->
			<div class="tip-wrapper" v-if="visible">
				<div class="name" :title="$file.getFileNameComplete(fileInfo)">
					{{ $file.getFileNameComplete(fileInfo) }}
					<span class="un-save" v-show="isModify && !readOnly">（未保存）</span>
				</div>
				<div class="editor-preveiw">
					在线预览{{ readOnly ? '' : ' & 编辑' }}
				</div>
				<div class="tool-wrapper">
					<a
						class="item download-link"
						target="_blank"
						:href="$file.getDownloadFilePath(fileInfo)"
						:download="$file.getFileNameComplete(fileInfo)"
					>
						<i class="el-icon-download" title="下载"></i>
					</a>
					<el-tooltip effect="dark" placement="bottom">
						<template #content>
							<div>
								操作提示: <br />
								1. 按 Esc 键可退出查看；<br />
								2. 支持在线编辑、保存（Ctrl+S）、下载
							</div>
						</template>
						<div class="item text-wrapper">
							<span class="text">操作提示</span>
							<i class="el-icon-s-opportunity"></i>
						</div>
					</el-tooltip>
					<i
						class="item el-icon-close"
						title="关闭预览"
						@click="closeCodePreview"
					></i>
				</div>
			</div>
			<!-- 代码编辑区域 -->
			<div class="code-editor-wrapper">
				<div class="operate-wrapper">
					<i
						class="save-icon iconfont icon-baocun"
						title="保存（ctrl+s）"
						v-show="isModify && !readOnly"
						@click="handleModifyFileContent"
					></i>
					<el-form
						class="editor-set-form"
						:inline="true"
						size="small"
						label-position="right"
						label-suffix=":"
					>
						<el-form-item label-width="0px" class="line-wrapper">
							<el-checkbox v-model="lineWrapping">自动换行</el-checkbox>
						</el-form-item>
						<el-form-item label-width="0px" class="font-size">
							<el-select v-model="fontSize" filterable>
								<el-option
									v-for="(item, index) in fontSizeList"
									:key="index"
									:value="item"
									:label="`${item} px`"
								></el-option>
							</el-select>
						</el-form-item>
						<el-form-item label-width="80px" label="代码语言" class="lanaguage">
							<el-select v-model="mode" filterable>
								<el-option
									v-for="(item, index) in languageList"
									:key="index"
									:value="item.mime"
									:label="item.language || '纯文本'"
								></el-option>
							</el-select>
						</el-form-item>
						<el-form-item label="主题" label-width="56px" class="theme">
							<el-select v-model="theme" filterable>
								<el-option
									v-for="(item, index) in themeList"
									:key="index"
									:label="item"
									:value="item"
								></el-option>
							</el-select>
						</el-form-item>
					</el-form>
				</div>
				<div class="code-editor-box" v-loading="codeMirrorLoading">
					<Codemirror
						class="code-editor"
						v-model="codeMirrorText"
						:extensions="extensions"
						:style="{ fontSize: fontSize + 'px' }"
						:indent-with-tab="true"
						:tab-size="4"
					/>
				</div>
			</div>
		</div>
	</transition>
</template>

<script>
// vue-codemirror（CodeMirror 6 封装），官网地址：https://github.com/surmon-china/vue-codemirror
import { Codemirror } from 'vue-codemirror'
import { basicSetup } from 'codemirror'
import { EditorState } from '@codemirror/state'
import { EditorView, keymap } from '@codemirror/view'
import { indentUnit } from '@codemirror/language'
import { oneDark } from '@codemirror/theme-one-dark'
import { getCodeLanguageExtension } from './languages.js'
import {
	fontSizeList,
	fileSuffixCodeModeMap
} from '@/libs/map.js'
// 文件修改相关
import store from '@/store/index.js'
import { getFilePreview, modifyFileContent } from '_r/file.js'

const THEME_STORAGE_KEY = 'qiwen_file_codemirror_theme'

export default {
	name: 'CodePreview',
	components: {
		Codemirror
	},
	data() {
		const savedTheme = localStorage.getItem(THEME_STORAGE_KEY)
		return {
			fontSizeList,
			themeList: ['default', 'one-dark'],
			visible: false, // 代码预览遮罩层组件是否显示
			originalCodeText: '', // 代码原本的文本
			codeMirrorText: '', // 代码实时修改的文本
			codeMirrorLoading: false, // 代码内容是否加载中
			fontSize: 14, // 代码字体大小（px）
			lineWrapping: true, // 是否自动换行
			mode: 'text/html', // 代码语言对应的 mime，默认按 HTML 解析
			theme: savedTheme === 'one-dark' ? 'one-dark' : 'default' // 代码高亮主题
		}
	},
	computed: {
		// 屏幕宽度
		screenWidth() {
			return store.state.common.screenWidth
		},
		// 是否只读（新建/右键菜单中 isEdit 为 true 时可编辑）
		readOnly() {
			return !this.isEdit
		},
		// 是否修改
		isModify() {
			return this.originalCodeText !== this.codeMirrorText
		},
		// 可选代码语言列表（Vue 3 的 v-for 遍历 Map 得到的是 [key, value] 条目，这里转成数组）
		languageList() {
			return [...fileSuffixCodeModeMap.entries()].map(([key, value]) => ({
				key,
				language: value.language,
				mime: value.mime
			}))
		},
		// CodeMirror 6 扩展集合，随语言 / 主题 / 换行 / 只读状态动态重建
		extensions() {
			return [
				basicSetup,
				EditorState.tabSize.of(4),
				indentUnit.of('    '),
				// Ctrl+S / Cmd+S 保存
				keymap.of([
					{
						key: 'Mod-s',
						preventDefault: true,
						run: () => {
							this.handleModifyFileContent()
							return true
						}
					}
				]),
				this.lineWrapping ? EditorView.lineWrapping : [],
				getCodeLanguageExtension(this.mode),
				this.readOnly
					? [EditorState.readOnly.of(true), EditorView.editable.of(false)]
					: [EditorState.readOnly.of(false), EditorView.editable.of(true)],
				this.theme === 'one-dark' ? oneDark : []
			]
		}
	},
	watch: {
		// 监听代码查看组件 显隐状态变化
		visible(val) {
			if (val) {
				// 根据文件后缀设置 CodeMirror 解析语言
				let fileSuffix = (this.fileInfo.extendName || '').toLowerCase()
				if (fileSuffix === 'yaml') {
					fileSuffix = 'yml'
				}
				const languageInfo = fileSuffixCodeModeMap.get(fileSuffix)
				if (languageInfo) {
					this.mode = languageInfo.mime
				} else {
					this.mode = 'text/html'
				}
				this.getCodeText()
				// 添加键盘 Esc 事件
				document.addEventListener('keyup', this.handleKeyupEsc)
			} else {
				document.removeEventListener('keyup', this.handleKeyupEsc)
			}
		},
		// 监听主题变化
		theme(val) {
			localStorage.setItem(THEME_STORAGE_KEY, val)
		}
	},
	beforeUnmount() {
		document.removeEventListener('keyup', this.handleKeyupEsc)
	},
	methods: {
		/**
		 * Esc 键退出预览
		 */
		handleKeyupEsc(e) {
			if (e.key === 'Escape' || e.keyCode === 27) {
				this.closeCodePreview()
			}
		},
		/**
		 * 获取代码文本内容
		 */
		getCodeText() {
			this.codeMirrorLoading = true
			getFilePreview({
				userFileId: this.fileInfo.userFileId,
				isMin: false,
				shareBatchNum: this.fileInfo.shareBatchNum,
				extractionCode: this.fileInfo.extractionCode,
				token: this.$common.getCookies(this.$config.tokenKeyName)
			})
				.then((res) => {
					this.originalCodeText =
						typeof res === 'object' ? JSON.stringify(res) : res
					this.codeMirrorText = this.originalCodeText + ''
				})
				.catch((err) => {
					this.$message.error((err && err.message) || '获取代码内容失败')
				})
				.finally(() => {
					this.codeMirrorLoading = false
				})
		},
		/**
		 * 修改代码文本内容
		 */
		handleModifyFileContent() {
			// 如果没有修改，或当前为只读状态
			if (!this.isModify || this.readOnly || this.codeMirrorLoading) {
				return false
			}
			this.codeMirrorLoading = true
			modifyFileContent({
				userFileId: this.fileInfo.userFileId,
				fileContent: this.codeMirrorText
			})
				.then((res) => {
					if (res.success) {
						this.$message.success('已保存')
						this.originalCodeText = this.codeMirrorText
					} else {
						this.$message.error(res.message)
					}
				})
				.catch((err) => {
					this.$message.error((err && err.message) || '保存失败')
				})
				.finally(() => {
					this.codeMirrorLoading = false
				})
		},
		/**
		 * 关闭代码预览
		 */
		closeCodePreview() {
			this.visible = false
			this.callback('cancel')
		}
	}
}
</script>

<style lang="stylus" scoped>
@import '../../../../assets/styles/varibles.styl';
@import '../../../../assets/styles/mixins.styl';

.code-preview-wrapper {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  overflow: auto;
  width: 100%;
  height: 100vh;
  z-index: 2;
  display: flex;
  align-items: center;
  animation: imgPreviewAnimation 0.3s;
  -webkit-animation: imgPreviewAnimation 0.3s; /* Safari and Chrome */
  animation-iteration-count: 0.3;
  -webkit-animation-iteration-count: 0.3;
  animation-fill-mode: forwards;
  -webkit-animation-fill-mode: forwards; /* Safari 和 Chrome */
  @keyframes imgPreviewAnimation {
    0% {
      background: transparent;
    }
    100% {
      background: rgba(0, 0, 0, 0.8);
    }
  }
  @keyframes imgPreviewAnimation {
    0% {
      background: transparent;
    }
    100% {
      background: rgba(0, 0, 0, 0.8);
    }
  }
  .tip-wrapper {
    position: fixed;
    top: 0;
    left: 0;
    z-index: 2;
    background: rgba(0, 0, 0, 0.5);
    padding: 0 48px;
    width: 100%;
    height: 48px;
    line-height: 48px;
    color: #fff;
    font-size: 16px;
    display: flex;
    justify-content: space-between;
    .name {
      flex: 1;
      padding-right: 16px;
      text-align: left;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      .un-save {
        color: Warning;
        font-size: 14px;
      }
    }
    .tool-wrapper {
      flex: 1;
      display: flex;
      justify-content: flex-end;
      .item {
        margin-left: 16px;
        height: 48px;
        line-height: 48px;
        cursor: pointer;
        &:hover {
          opacity: 0.7;
        }
      }
      .download-link {
        color: inherit;
        font-size: 18px;
      }
      .text-wrapper {
        .text {
          margin-right: 8px;
        }
      }
    }
  }

  .code-editor-wrapper {
    margin: 56px auto 0 auto;
    width: 90vw;
    height: calc(100vh - 80px);
    display: flex;
    flex-direction: column;
    .operate-wrapper {
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-radius: 8px 8px 0 0;
      border-bottom: 1px solid BorderBase;
      padding: 8px 16px;
      background: #fff;
      .save-icon {
        font-size: 20px;
        cursor: pointer;
        color: Info;
        font-weight: 550;
        &:hover {
          opacity: 0.5;
        }
      }
      .editor-set-form {
        flex: 1;
        text-align: right;
        :deep(.el-form-item) {
          margin-bottom: 0;
          &.font-size {
            .el-form-item__content {
              .el-select {
                width: 96px;
              }
            }
          }
          &.lanaguage {
            .el-form-item__content {
              .el-select {
                width: 120px;
              }
            }
          }
          &.theme {
            .el-form-item__content {
              .el-select {
                width: 190px;
              }
            }
          }
        }
      }
    }
    .code-editor-box {
      position: relative;
      flex: 1;
      min-height: 0;
      border-radius: 0 0 8px 8px;
      overflow: hidden;
      background: #fff;
      :deep(.cm-editor) {
        height: 100%;
        outline: none;
        * {
          font-family: SFMono-Regular, Consolas, Liberation Mono, Menlo, Courier, monospace !important;
        }
      }
      :deep(.cm-editor .cm-scroller) {
        line-height: 1.5;
        setScrollbar(12px, transparent, #C0C4CC);
      }
      :deep(.cm-editor .cm-content) {
        padding: 8px 0;
      }
    }
  }
}
</style>
