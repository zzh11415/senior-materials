import { shallowRef } from "vue";

/**
 * 首页上传区和上传页之间的一次性交接。
 * 首页选好文件点「继续」→ setPending(file) → 去 /upload（可能要先去登录）；
 * UploadPage 挂载时 takePending() 取走并清空，所以只生效一次。
 * 放在模块级而不是 Pinia：文件对象不需要响应式深度代理，也不需要持久化。
 */
const pending = shallowRef<File | null>(null);

export function usePendingUpload() {
  return {
    pending,
    setPending(file: File) {
      pending.value = file;
    },
    takePending(): File | null {
      const f = pending.value;
      pending.value = null;
      return f;
    },
  };
}
