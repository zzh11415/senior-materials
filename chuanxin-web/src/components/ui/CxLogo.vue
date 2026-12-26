<script setup lang="ts">
/**
 * 传薪品牌标（全 lockup 版）：火焰 + 书 + 星轨 + 宋体「传薪」。
 * 照用户参考图手工重绘的矢量，非字体非图片。
 * - 印章场景用 :word="false" 只出 mark（火/书/轨，viewBox 居中裁切）
 * - currentColor 控制前景；轨道/星光用低透明度分层
 */
withDefaults(defineProps<{ size?: number; word?: boolean }>(), {
  size: 18,
  word: true,
});
</script>

<template>
  <span class="cx-logo-lockup">
    <!-- 完整版：火+书+轨+字 -->
    <svg
      v-if="word"
      class="cx-logo-full"
      viewBox="0 0 360 170"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      role="img"
      aria-label="传薪"
    >
      <defs>
        <linearGradient id="cxlg-f1" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="currentColor" stop-opacity="1" />
          <stop offset="1" stop-color="currentColor" stop-opacity="0.25" />
        </linearGradient>
        <linearGradient id="cxlg-f2" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="currentColor" stop-opacity="0.92" />
          <stop offset="1" stop-color="currentColor" stop-opacity="0.55" />
        </linearGradient>
        <mask id="cxlg-om">
          <rect x="0" y="0" width="360" height="170" fill="white" />
          <circle cx="118" cy="54" r="48" fill="black" />
          <rect x="152" y="44" width="162" height="126" fill="black" />
        </mask>
      </defs>

      <!-- 星轨 -->
      <g transform="rotate(-10 180 104)" mask="url(#cxlg-om)">
        <ellipse
          cx="180"
          cy="104"
          rx="168"
          ry="62"
          stroke="currentColor"
          stroke-width="1.5"
          fill="none"
          opacity="0.9"
        />
      </g>
      <circle cx="38" cy="118" r="4" fill="currentColor" />

      <!-- 四角星光 ×2 -->
      <g fill="currentColor">
        <path
          d="M298 26 C 299.5 33.5 301 35 308.5 36.5 C 301 38 299.5 39.5 298 47 C 296.5 39.5 295 38 287.5 36.5 C 295 35 296.5 33.5 298 26 Z"
        />
        <path
          d="M106 150 C 107 155.5 108 156.5 113.5 157.5 C 108 158.5 107 159.5 106 165 C 105 159.5 104 158.5 98.5 157.5 C 104 156.5 105 155.5 106 150 Z"
        />
      </g>

      <!-- 火焰：外焰飘带 + 内焰月牙 -->
      <path
        fill="url(#cxlg-f1)"
        d="M110 8 C 122 26 128 44 126 60 C 124 74 116 84 104 88 C 96 90 89 88 85 84 C 94 84 102 78 106 68 C 110 58 108 44 102 32 C 99 26 102 14 110 8 Z"
      />
      <path
        fill="url(#cxlg-f2)"
        d="M100 30 C 106 42 107 56 102 68 C 99 76 93 82 86 84 C 92 74 92 60 87 47 C 90 40 94 34 100 30 Z"
      />

      <!-- 书 -->
      <g fill="currentColor">
        <path
          d="M52 117 C 72 100 96 97 105 110 L 105 138 C 94 127 72 127 52 139 Z"
        />
        <path
          d="M158 117 C 138 100 114 97 105 110 L 105 138 C 116 127 138 127 158 139 Z"
        />
      </g>

      <!-- 字标：思源宋体（自托管，回退系统宋体） -->
      <text
        x="196"
        y="116"
        font-family="'Noto Serif SC', 'Songti SC', 'STSong', 'SimSun', serif"
        font-weight="600"
        font-size="68"
        fill="currentColor"
      >
        传薪
      </text>
    </svg>

    <!-- 印章版：只出火+书（viewBox 裁到图形区） -->
    <svg
      v-else
      :width="`${size}px`"
      :height="`${size}px`"
      viewBox="34 6 132 136"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
      focusable="false"
    >
      <g stroke="currentColor" stroke-width="4" fill="none" opacity="0.9">
        <path
          d="M164 116 A 150 56 -6 0 1 96 36"
          transform="rotate(-10 180 104)"
        />
      </g>
      <g fill="currentColor">
        <path
          d="M110 8 C 122 26 128 44 126 60 C 124 74 116 84 104 88 C 96 90 89 88 85 84 C 94 84 102 78 106 68 C 110 58 108 44 102 32 C 99 26 102 14 110 8 Z"
        />
        <path
          d="M100 30 C 106 42 107 56 102 68 C 99 76 93 82 86 84 C 92 74 92 60 87 47 C 90 40 94 34 100 30 Z"
          opacity="0.75"
        />
        <path
          d="M52 117 C 72 100 96 97 105 110 L 105 138 C 94 127 72 127 52 139 Z"
        />
        <path
          d="M158 117 C 138 100 114 97 105 110 L 105 138 C 116 127 138 127 158 139 Z"
        />
      </g>
    </svg>

    <span v-if="word" class="cx-logo-sr">传薪</span>
  </span>
</template>

<style scoped>
.cx-logo-lockup {
  display: inline-flex;
  align-items: center;
}

.cx-logo-full {
  height: calc(v-bind(size) * 2.4px);
  width: auto;
  display: block;
}

.cx-logo-sr {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0 0 0 0);
  white-space: nowrap;
}

@media (prefers-reduced-motion: reduce) {
  .cx-logo-lockup,
  .cx-logo-full {
    transition: none;
  }
}
</style>
