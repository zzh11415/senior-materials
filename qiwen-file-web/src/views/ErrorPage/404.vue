<template>
	<div class="error-404-wrapper">
		<h2 class="title">您的页面飞走了……</h2>
		<img :src="error_404_img" />
	</div>
</template>

<script>
import _asset0 from '_a/images/error/404.png'
export default {
	name: 'Error_404',
	data() {
		return {
			error_404_img: _asset0
		}
	}
}
</script>

<style lang="stylus" scoped>
.error-404-wrapper {
  display: initial !important;
  padding: 100px 0;
  text-align: center;

  .title {
    padding-bottom: 20px;
  }
}
</style>
