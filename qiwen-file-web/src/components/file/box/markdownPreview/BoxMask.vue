<template>
	<transition name="el-fade-in-linear el-fade-in">
		<div
			class="markdown-preview-wrapper"
			v-show="visible"
			@click.self="closeMarkdownPreview"
		>
			<!-- 顶部信息栏 & 工具栏 -->
			<div class="tip-wrapper" v-if="visible">
				<div class="name" :title="$file.getFileNameComplete(fileInfo)">
					{{ $file.getFileNameComplete(fileInfo) }}
					<span class="un-save" v-show="isModify">（未保存）</span>
				</div>
				<div class="editor-preveiw">
					在线预览{{ editable ? ' & 编辑' : '' }}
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
								1. 点击文档以外的区域可退出查看<br />
								2. 按 Esc 键可退出查看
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
						@click="closeMarkdownPreview"
					></i>
				</div>
			</div>
			<!-- md-editor-v3 编辑器：可编辑时使用 MdEditor（编辑 + 预览），否则使用 MdPreview 只读渲染 -->
			<MdEditor
				v-if="editable"
				class="markdown-editor"
				v-model="markdownText"
				language="zh-CN"
				theme="light"
				preview-theme="github"
				code-theme="atom"
				:no-prettier="true"
				:no-mermaid="true"
				:no-katex="true"
				:toolbars-exclude="toolbarsExclude"
				:on-save="handleModifyFileContent"
				v-loading="markdownLoading"
			></MdEditor>
			<MdPreview
				v-else
				class="markdown-viewer"
				:model-value="markdownText"
				language="zh-CN"
				theme="light"
				preview-theme="github"
				code-theme="atom"
				:no-mermaid="true"
				:no-katex="true"
				v-loading="markdownLoading"
			></MdPreview>
		</div>
	</transition>
</template>

<script>
import { MdEditor, MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import store from '@/store/index.js'
import { getFilePreview, modifyFileContent } from '_r/file.js'

export default {
	name: 'MarkdownPreview',
	components: {
		MdEditor,
		MdPreview
	},
	data() {
		return {
			visible: false, //  markdown 预览遮罩层组件是否显示
			originalMarkdownText: '', //  markdown 原本的文本
			markdownText: '', //  markdown 实时修改的文本
			markdownLoading: false, //  markdown 内容是否加载中
			// 工具栏中排除的按钮（暂未接入图片上传，也无需预览模式切换/目录等）
			toolbarsExclude: [
				'image',
				'mermaid',
				'katex',
				'prettier',
				'previewOnly',
				'htmlPreview'
			]
		}
	},
	computed: {
		// 屏幕宽度
		screenWidth() {
			return store.state.common.screenWidth
		},
		// 是否修改
		isModify() {
			return this.originalMarkdownText !== this.markdownText
		}
	},
	watch: {
		// 监听 markdown 查看组件 显隐状态变化
		visible(val) {
			if (val) {
				this.getMarkdownText()
				// 添加键盘 Esc 事件
				document.addEventListener('keyup', this.handleKeyupEsc)
			} else {
				document.removeEventListener('keyup', this.handleKeyupEsc)
			}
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
				this.closeMarkdownPreview()
			}
		},
		/**
		 * 获取 markdown 文本内容
		 */
		getMarkdownText() {
			this.markdownLoading = true
			getFilePreview({
				userFileId: this.fileInfo.userFileId,
				isMin: false,
				shareBatchNum: this.fileInfo.shareBatchNum,
				extractionCode: this.fileInfo.extractionCode,
				token: this.$common.getCookies(this.$config.tokenKeyName)
			})
				.then((res) => {
					const text = typeof res === 'object' ? JSON.stringify(res) : res
					this.originalMarkdownText = text
					this.markdownText = text + ''
				})
				.catch((err) => {
					this.$message.error((err && err.message) || '获取文件内容失败')
				})
				.finally(() => {
					this.markdownLoading = false
				})
		},
		/**
		 * 修改 markdown 文本内容
		 * @description MdEditor 的保存事件（点击保存按钮或 Ctrl+S 触发）
		 */
		handleModifyFileContent() {
			if (!this.isModify || this.markdownLoading) {
				return
			}
			this.markdownLoading = true
			modifyFileContent({
				userFileId: this.fileInfo.userFileId,
				fileContent: this.markdownText
			})
				.then((res) => {
					if (res.success) {
						this.$message.success('已保存')
						this.originalMarkdownText = this.markdownText
					} else {
						this.$message.error(res.message)
					}
				})
				.catch((err) => {
					this.$message.error((err && err.message) || '保存失败')
				})
				.finally(() => {
					this.markdownLoading = false
				})
		},
		/**
		 * 关闭 markdown 预览
		 */
		closeMarkdownPreview() {
			this.visible = false
			this.callback('cancel')
		}
	}
}
</script>

<style lang="stylus" scoped>
@import '../../../../assets/styles/varibles.styl';

.markdown-preview-wrapper {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  overflow: auto;
  width: 100%;
  height: 100vh;
  z-index: 2;
  text-align: center;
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
      .save-img {
        margin: 16px 0;
        width: 16px;
        height: 16px;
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

  :deep(.md-editor) {
    margin: 56px auto 0 auto;
    width: 90vw;
    height: calc(100vh - 80px);
    border: 1px solid BorderBase;
    border-radius: 4px;
    overflow: hidden;
    text-align: left;
    box-shadow: none;
    --md-theme-color: #333;
    --md-theme-bg-color: #fff;
  }
  :deep(.md-editor .md-editor-preview-wrapper) {
    background: #fff;
  }
  :deep(.md-editor.md-editor-preview) {
    display: block;
  }
}
</style>
