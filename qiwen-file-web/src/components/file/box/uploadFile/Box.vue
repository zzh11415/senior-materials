<template>
	<div class="upload-file-wrapper">
		<!-- 隐藏的文件选择框（替代 vue-simple-uploader 的 uploader-btn） -->
		<input
			ref="fileInput"
			class="select-file-btn"
			type="file"
			multiple
			:accept="attrs.accept"
			@change="handleFileInputChange"
		/>
		<input
			ref="dirInput"
			class="select-file-btn"
			type="file"
			webkitdirectory
			multiple
			@change="handleDirInputChange"
		/>
		<div class="uploader uploader-app">
			<!-- 拖拽 / 粘贴上传遮罩 -->
			<div
				class="drop-box"
				id="dropBox"
				v-show="dropBoxShow"
				@dragover.prevent
				@dragleave.prevent="handleDragLeave"
				@drop.prevent="handleDrop"
			>
				<div class="paste-img-wrapper" v-show="pasteImg.src">
					<div class="paste-name">{{ pasteImg.name }}</div>
					<img
						class="paste-img"
						:src="pasteImg.src"
						:alt="pasteImg.name"
						v-if="pasteImg.src"
					/>
				</div>
				<span class="text" v-show="!pasteImg.src">
					截图粘贴或将文件拖拽至此区域上传
				</span>
				<i
					class="upload-icon el-icon-upload"
					v-show="pasteImg.src"
					@click="handleUploadPasteImg"
					>上传图片</i
				>
				<i
					class="delete-icon el-icon-delete"
					v-show="pasteImg.src"
					@click="handleDeletePasteImg"
					>删除图片</i
				>
				<i class="close-icon el-icon-circle-close" @click="dropBoxShow = false"
					>关闭</i
				>
			</div>
			<!-- 上传列表 -->
			<div class="file-panel" v-show="panelShow">
				<div class="file-title">
					<span class="title-span">
						上传列表<span class="count">（{{ fileList.length }}）</span>
					</span>
					<div class="operate">
						<el-button
							type="text"
							:title="collapse ? '展开' : '折叠'"
							:icon="collapse ? 'el-icon-full-screen' : 'el-icon-minus'"
							@click="collapse = !collapse"
						>
						</el-button>
						<el-button
							@click="handleClosePanel"
							type="text"
							title="关闭"
							icon="el-icon-close"
						>
						</el-button>
					</div>
				</div>
				<!-- 正在上传的文件列表 -->
				<el-collapse-transition>
					<ul class="file-list" v-show="!collapse">
						<li
							class="file-item"
							:class="{
								'custom-status-item': uploadStatus[file.id] !== ''
							}"
							v-for="file in fileList"
							:key="file.id"
						>
							<div class="uploader-file" :status="file.status">
								<div
									class="uploader-file-progress"
									:style="{ width: file.progress + '%' }"
								></div>
								<span class="uploader-file-icon"></span>
								<span class="uploader-file-name" :title="file.name">{{
									file.name
								}}</span>
								<span class="uploader-file-size">{{
									$file.calculateFileSize(file.size)
								}}</span>
								<span class="uploader-file-meta"></span>
								<span class="uploader-file-status">
									<template v-if="file.status === 'uploading'"
										>{{ file.progress }}%</template
									>
									<template v-else>{{
										fileStatusText[file.status] || fileStatusText.waiting
									}}</template>
								</span>
								<span class="uploader-file-actions"></span>
							</div>
							<!-- 自定义状态 -->
							<span class="custom-status">{{ uploadStatus[file.id] }}</span>
						</li>
						<div class="no-file" v-if="!fileList.length">
							<i class="icon-empty-file"></i> 暂无待上传文件
						</div>
					</ul>
				</el-collapse-transition>
			</div>
		</div>
	</div>
</template>

<script>
import axios from 'axios'
import { reactive } from 'vue'
import store from '@/store/index.js'
import SparkMD5 from 'spark-md5'
import { mapState } from 'vuex'

const CHUNK_SIZE = 1024 * 1024 // 每个分片的大小 1MB
const MAX_CHUNK_RETRIES = 3 // 每个分片的最大重试次数

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

export default {
	name: 'UploadFileBox',
	data() {
		return {
			fileList: [], //  上传任务列表
			uploadStatus: {}, //  自定义状态文案（key 为任务 id）
			// 文件状态文案映射
			fileStatusText: {
				success: '上传成功',
				error: '上传失败',
				uploading: '上传中',
				paused: '暂停中',
				waiting: '等待中',
				hashing: '校验中'
			},
			attrs: {
				accept: '*'
			},
			panelShow: false, //  上传文件面板是否显示
			collapse: false, //	上传文件面板是否折叠
			dropBoxShow: false, //  拖拽上传是否显示
			// 粘贴图片的信息
			pasteImg: {
				src: '',
				name: ''
			},
			pasteImgObj: null, //  粘贴图片 File 对象
			filesLength: 0 //  未完成上传的文件个数
		}
	},
	computed: {
		...mapState(['showUploadMask']),
		// 剩余存储空间
		remainderStorageValue() {
			return store.getters.remainderStorageValue
		}
	},
	watch: {
		// 拖拽遮罩显示时监听全局粘贴事件
		dropBoxShow(newValue) {
			if (newValue) {
				document.addEventListener('paste', this.handlePaste)
			} else {
				document.removeEventListener('paste', this.handlePaste)
			}
		}
	},
	created() {
		// 独立的上传 axios 实例（不走 http.js 的响应拦截，避免上传中的错误弹出两次）
		this.http = axios.create({
			baseURL: this.$config.baseContext,
			timeout: 0
		})
		this.pendingQueue = [] // 等待上传的任务队列
		this.controllers = new Map() // 进行中的请求 AbortController
		this.processingQueue = false
		this.canceled = false
		this.taskSeq = 0
	},
	beforeUnmount() {
		this.canceled = true
		document.removeEventListener('paste', this.handlePaste)
		this.abortPendingRequests()
	},
	methods: {
		/**
		 * 请求头（携带登录 token）
		 */
		getAuthHeaders() {
			return {
				token: this.$common.getCookies(this.$config.tokenKeyName)
			}
		},
		/**
		 * 取消所有进行中的请求
		 */
		abortPendingRequests() {
			this.controllers.forEach((controller) => {
				try {
					controller.abort()
				} catch (e) {
					// ignore
				}
			})
			this.controllers.clear()
		},
		/**
		 * 上传组件预处理（由外部通过 index.js 调用）
		 */
		handlePrepareUpload() {
			switch (this.uploadWay) {
				case 1: {
					this.$refs.fileInput.click()
					break
				}
				case 2: {
					this.$refs.dirInput.click()
					break
				}
				case 3: {
					this.pasteImg.src = ''
					this.pasteImg.name = ''
					this.pasteImgObj = null
					this.dropBoxShow = true
					break
				}
			}
		},
		// 选择文件
		handleFileInputChange(event) {
			const files = event.target.files
			this.handleFilesAdded(files)
			event.target.value = ''
		},
		// 选择目录
		handleDirInputChange(event) {
			const files = event.target.files
			this.handleFilesAdded(files)
			event.target.value = ''
		},
		// 拖拽释放
		handleDrop(event) {
			const files = event.dataTransfer ? event.dataTransfer.files : null
			if (files && files.length) {
				this.dropBoxShow = false
				this.handleFilesAdded(files)
			}
		},
		// 隐藏拖拽上传遮罩
		handleDragLeave(e) {
			e.stopPropagation()
			e.preventDefault()
			// 仅当真正离开拖拽区域时才隐藏（避免经过子元素时触发）
			if (!e.relatedTarget) {
				this.dropBoxShow = false
			}
		},
		// 图片粘贴事件
		handlePaste(event) {
			const clipboardData = event.clipboardData || window.clipboardData
			if (!clipboardData) {
				return
			}
			let imgObj = null
			const items = clipboardData.items
			if (items && items.length) {
				for (let i = 0; i < items.length; i++) {
					const item = items[i]
					if (item.kind === 'file' && item.type.indexOf('image') !== -1) {
						imgObj = item.getAsFile()
						break
					}
				}
			}
			if (!imgObj) {
				this.$message.error('粘贴内容非图片')
				return
			}
			event.preventDefault()
			const ext =
				(imgObj.type && imgObj.type.split('/')[1]) ||
				(imgObj.name && imgObj.name.split('.')[1]) ||
				'png'
			this.pasteImgObj = new File(
				[imgObj],
				`qiwenshare_${new Date().valueOf()}.${ext}`,
				{ type: imgObj.type }
			)
			this.pasteImg.name = this.pasteImgObj.name
			// 预览粘贴的图片
			const reader = new FileReader()
			reader.onload = (e) => {
				this.pasteImg.src = e.target.result
			}
			reader.readAsDataURL(this.pasteImgObj)
		},
		// 上传粘贴的图片
		handleUploadPasteImg() {
			if (!this.pasteImgObj) {
				return
			}
			const file = this.pasteImgObj
			this.handleFilesAdded([file])
			this.pasteImg.src = ''
			this.pasteImg.name = ''
			this.pasteImgObj = null
		},
		// 删除粘贴的图片
		handleDeletePasteImg() {
			this.pasteImg.src = ''
			this.pasteImg.name = ''
			this.pasteImgObj = null
		},
		/**
		 * 添加文件（单个或批量）
		 * @param {FileList|Array} files 文件列表
		 */
		handleFilesAdded(files) {
			const fileArr = Array.from(files || []).filter((item) => !!item)
			if (!fileArr.length) {
				return
			}
			// 批量选择的文件的总体大小
			const filesTotalSize = fileArr.reduce((pre, next) => {
				return pre + next.size
			}, 0)
			const remainder = this.remainderStorageValue
			if (Number.isFinite(remainder) && remainder < filesTotalSize) {
				// 批量选择的文件超出剩余存储空间
				this.$message.warning(
					`剩余存储空间不足，请重新选择${fileArr.length > 1 ? '批量' : ''}文件`
				)
				return
			}
			this.filesLength += fileArr.length
			fileArr.forEach((file) => {
				this.dropBoxShow = false
				this.panelShow = true
				this.collapse = false
				const relativePath = file.webkitRelativePath || ''
				const totalChunks = Math.max(
					1,
					Math.ceil(file.size / CHUNK_SIZE)
				)
				const task = reactive({
					id: `upload_${Date.now()}_${this.taskSeq++}`,
					file,
					name: file.name,
					relativePath,
					size: file.size,
					chunkSize: CHUNK_SIZE,
					totalChunks,
					identifier: '',
					status: 'waiting',
					progress: 0,
					errorMsg: ''
				})
				this.fileList.push(task)
				this.pendingQueue.push(task)
			})
			this.drainQueue()
		},
		/**
		 * 依次处理上传队列
		 */
		async drainQueue() {
			if (this.processingQueue) {
				return
			}
			this.processingQueue = true
			while (this.pendingQueue.length && !this.canceled) {
				const task = this.pendingQueue.shift()
				try {
					const finished = await this.uploadTask(task)
					if (!finished) {
						break
					}
					this.finishTaskSuccess(task)
				} catch (err) {
					if (this.canceled) {
						break
					}
					this.finishTaskError(task, this.getErrorMessage(err))
				}
			}
			this.processingQueue = false
			// 若在收尾时又有新任务入队（且没有取消），继续处理
			if (this.pendingQueue.length && !this.canceled) {
				this.drainQueue()
			}
		},
		/**
		 * 提取错误信息
		 */
		getErrorMessage(err) {
			if (err && err.response) {
				const data = err.response.data
				if (data && data.message) {
					return data.message
				}
				return `上传失败（${err.response.status}）`
			}
			if (err && err.code === 'ERR_CANCELED') {
				return '上传已取消'
			}
			return (err && err.message) || '上传失败'
		},
		/**
		 * 上传单个任务：计算 MD5 -> 分片校验 -> 分片上传
		 * @returns {Promise<boolean>} true 表示上传完成，false 表示被取消
		 */
		async uploadTask(task) {
			task.status = 'hashing'
			this.uploadStatus[task.id] = '计算MD5'
			const md5 = await this.computeMD5(task)
			if (this.canceled) {
				return false
			}
			task.identifier = md5
			// 分片校验（秒传 / 断点续传）
			this.uploadStatus[task.id] = '校验中'
			const params = this.params || {}
			const checkParams = {
				filePath: params.filePath || '/',
				filename: task.name,
				relativePath: task.relativePath,
				identifier: task.identifier,
				chunkSize: task.chunkSize,
				totalChunks: task.totalChunks,
				totalSize: task.size,
				chunkNumber: 1,
				currentChunkSize: Math.min(task.chunkSize, task.size)
			}
			const checkRes = await this.http.get('/filetransfer/uploadfile', {
				params: checkParams,
				headers: this.getAuthHeaders()
			})
			const checkBody = checkRes.data || {}
			if (!checkBody.success) {
				throw new Error(checkBody.message || '上传失败')
			}
			if (this.canceled) {
				return false
			}
			const checkData = checkBody.data || {}
			if (checkData.skipUpload) {
				// 服务器已存在相同文件，直接秒传完成
				this.uploadStatus[task.id] = ''
				return true
			}
			// 已上传的分片编号（从 1 开始）
			const uploadedSet = new Set(
				(checkData.uploaded || []).map((num) => Number(num))
			)
			this.uploadStatus[task.id] = ''
			task.status = 'uploading'
			let done = 0
			for (let n = 1; n <= task.totalChunks; n++) {
				if (uploadedSet.has(n)) {
					done++
				}
			}
			task.progress = Math.min(
				99,
				Math.round((done / task.totalChunks) * 100)
			)
			for (let n = 1; n <= task.totalChunks; n++) {
				if (this.canceled) {
					return false
				}
				if (uploadedSet.has(n)) {
					continue
				}
				const start = (n - 1) * task.chunkSize
				const end = Math.min(task.size, start + task.chunkSize)
				const blob = task.file.slice(start, end)
				await this.uploadChunk(task, n, blob, (ratio) => {
					const progress =
						((done + ratio) / task.totalChunks) * 100
					task.progress = Math.min(99, Math.round(progress))
				})
				done++
				uploadedSet.add(n)
				task.progress = Math.min(
					99,
					Math.round((done / task.totalChunks) * 100)
				)
			}
			return true
		},
		/**
		 * 计算文件 MD5（按分片读取，避免一次性占用大量内存）
		 * @param {object} task 上传任务
		 * @returns {Promise<string>} MD5 值
		 */
		async computeMD5(task) {
			const spark = new SparkMD5.ArrayBuffer()
			const chunkSize = task.chunkSize
			const chunks = Math.max(1, Math.ceil(task.size / chunkSize))
			for (let i = 0; i < chunks; i++) {
				if (this.canceled) {
					return ''
				}
				const start = i * chunkSize
				const end = Math.min(task.size, start + chunkSize)
				const buffer = await task.file.slice(start, end).arrayBuffer()
				if (this.canceled) {
					return ''
				}
				spark.append(buffer)
				// 实时展示 MD5 的计算进度
				const percent = Math.round(((i + 1) / chunks) * 100)
				this.uploadStatus[task.id] = `校验MD5 ${percent}%`
			}
			return spark.end()
		},
		/**
		 * 上传单个分片（失败自动重试）
		 * @param {object} task 上传任务
		 * @param {number} chunkNumber 分片编号（从 1 开始）
		 * @param {Blob} blob 分片数据
		 * @param {Function} onProgress 进度回调（0~1）
		 */
		async uploadChunk(task, chunkNumber, blob, onProgress) {
			const params = this.params || {}
			const formData = new FormData()
			formData.append('filePath', params.filePath || '/')
			formData.append('filename', task.name)
			formData.append('relativePath', task.relativePath || '')
			formData.append('identifier', task.identifier)
			formData.append('chunkNumber', String(chunkNumber))
			formData.append('chunkSize', String(task.chunkSize))
			formData.append('currentChunkSize', String(blob.size))
			formData.append('totalSize', String(task.size))
			formData.append('totalChunks', String(task.totalChunks))
			formData.append('file', blob, task.name)

			let lastError = null
			for (let attempt = 1; attempt <= MAX_CHUNK_RETRIES; attempt++) {
				if (this.canceled) {
					throw new Error('上传已取消')
				}
				const controller = new AbortController()
				const controllerKey = `${task.id}_${chunkNumber}_${attempt}`
				this.controllers.set(controllerKey, controller)
				try {
					const res = await this.http.post(
						'/filetransfer/uploadfile',
						formData,
						{
							headers: this.getAuthHeaders(),
							signal: controller.signal,
							onUploadProgress: (e) => {
								if (typeof onProgress !== 'function') {
									return
								}
								const total = e.total || blob.size
								const loaded = Math.min(e.loaded || 0, total)
								onProgress(total > 0 ? loaded / total : 0)
							}
						}
					)
					const body = res.data || {}
					if (body.success === false) {
						throw new Error(body.message || '上传失败')
					}
					return body
				} catch (err) {
					lastError = err
					if (this.canceled) {
						throw new Error('上传已取消')
					}
					if (attempt < MAX_CHUNK_RETRIES) {
						await sleep(500 * attempt)
					}
				} finally {
					this.controllers.delete(controllerKey)
				}
			}
			throw lastError || new Error('上传失败')
		},
		/**
		 * 单个文件上传成功
		 */
		finishTaskSuccess(task) {
			task.status = 'success'
			task.progress = 100
			this.uploadStatus[task.id] = ''
			this.handleFileSuccess()
		},
		/**
		 * 单个文件上传失败
		 */
		finishTaskError(task, message) {
			task.status = 'error'
			task.errorMsg = message
			this.uploadStatus[task.id] = '上传失败'
			this.$message.error(message)
			this.filesLength = Math.max(0, this.filesLength - 1)
		},
		/**
		 * 上传完成后的回调
		 * @description 所有文件均上传完毕后刷新列表、刷新存储占用并通知调用方
		 */
		handleFileSuccess() {
			if (this.filesLength === 1) {
				// 本次所有的文件均已上传完毕
				this.$message.success(`上传完毕`)
				// callType 调用此服务的方式：1 - 顶部栏，2 - 右键菜单
				if (this.callType === 1) {
					this.serviceEl.$emit('getTableDataByType')
				} else {
					this.serviceEl.getTableDataByType()
				}
				this.serviceEl.$store.dispatch('showStorage')
				this.callback(true)
			}
			this.filesLength--
		},
		/**
		 * 关闭上传面板，并停止上传
		 */
		handleClosePanel() {
			this.canceled = true
			this.pendingQueue.length = 0
			this.abortPendingRequests()
			this.panelShow = false
			this.dropBoxShow = false
			this.callback('cancel')
		}
	}
}
</script>

<style lang="stylus" scoped>
@import '../../../../assets/styles/varibles.styl';
@import '../../../../assets/styles/mixins.styl';

.upload-file-wrapper {
  position: fixed;
  z-index: 20;
  right: 16px;
  bottom: 16px;

  .drop-box {
    position: fixed;
    z-index: 19;
    top: 0;
    left: 0;
    border: 5px dashed #8091a5 !important;
    background: #ffffffd9;
    color: #8091a5 !important;
    text-align: center;
    box-sizing: border-box;
    height: 100%;
    line-height: 100%;
    width: 100%;

    .text {
      position: absolute;
      top: 50%;
      left: 50%;
      width: 100%;
      transform: translate(-50%, -50%);
      font-size: 30px;
    }

    .upload-icon {
      position: absolute;
      right: 176px;
      top: 16px;
      cursor: pointer;

      &:hover {
        color: Primary;
      }
    }

    .delete-icon {
      position: absolute;
      right: 80px;
      top: 16px;
      cursor: pointer;

      &:hover {
        color: Danger;
      }
    }

    .close-icon {
      position: absolute;
      right: 16px;
      top: 16px;
      cursor: pointer;

      &:hover {
        color: Success;
      }
    }

    .paste-img-wrapper {
      width: 100%;
      height: 100%;
    }

    .paste-img {
      margin-top: 16px;
      max-width: 90%;
      max-height: 80%;
    }

    .paste-name {
      height: 24px;
      line-height: 24px;
      font-size: 18px;
      color: PrimaryText;
    }
  }

  .uploader-app {
    width: 560px;
  }

  .file-panel {
    background-color: #fff;
    border: 1px solid #e2e2e2;
    border-radius: 7px 7px 0 0;
    box-shadow: 0 0 10px rgba(0, 0, 0, 0.2);

    .file-title {
      display: flex;
      height: 40px;
      line-height: 40px;
      padding: 0 15px;
      border-bottom: 1px solid #ddd;

      .title-span {
        padding-left: 0;
        margin-bottom: 0;
        font-size: 16px;

        .count {
          color: SecondaryText;
        }
      }

      .operate {
        flex: 1;
        text-align: right;

        :deep(.el-button--text) {
          color: PrimaryText;

          i[class^=el-icon-] {
            font-weight: 600;
          }

          &:hover {
            .el-icon-full-screen, .el-icon-minus {
              color: Success;
            }

            .el-icon-close {
              color: Danger;
            }
          }
        }
      }
    }

    .file-list {
      position: relative;
      height: 240px;
      overflow-x: hidden;
      overflow-y: auto;
      background-color: #fff;
      font-size: 12px;
      list-style: none;
      setScrollbar(6px, #EBEEF5, #C0C4CC);

      .file-item {
        position: relative;
        background-color: #fff;

        .uploader-file {
          position: relative;
          display: flex;
          align-items: center;
          height: 40px;
          line-height: 40px;
          padding: 0 15px;
          overflow: hidden;
          color: PrimaryText;

          .uploader-file-progress {
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            height: 100%;
            background: #e1f3d8;
            border: 1px solid Success;
            border-right: none;
            border-left: none;
            transition: width 0.2s;
            box-sizing: border-box;
          }

          .uploader-file-icon {
            display: none;
          }

          .uploader-file-name {
            position: relative;
            z-index: 1;
            width: 44%;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            text-align: left;
            padding-right: 8px;
            box-sizing: border-box;
          }

          .uploader-file-size {
            position: relative;
            z-index: 1;
            width: 16%;
            text-align: left;
          }

          .uploader-file-meta {
            display: none;
          }

          .uploader-file-status {
            position: relative;
            z-index: 1;
            width: 30%;
            text-indent: 0;
            text-align: left;
            white-space: nowrap;
          }

          .uploader-file-actions {
            display: none;
          }
        }

        .uploader-file[status='success'] {
          .uploader-file-progress {
            border: none;
          }
        }
      }

      .file-item.custom-status-item {
        .uploader-file-status {
          visibility: hidden;
        }

        .custom-status {
          position: absolute;
          top: 0;
          right: 10%;
          width: 24%;
          height: 40px;
          line-height: 40px;
          text-align: left;
          color: SecondaryText;
        }
      }
    }

    &.collapse {
      .file-title {
        background-color: #E7ECF2;
      }
    }
  }

  .no-file {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    font-size: 16px;
  }
}

/* 隐藏上传按钮 */
.select-file-btn {
  display: none;
}
</style>
