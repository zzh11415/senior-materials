<template>
	<div class="dashboard">
		<h2>数据概览</h2>
		<div class="cards">
			<div class="stat"><div class="num">{{ stats.userCount || 0 }}</div><div>注册用户</div></div>
			<div class="stat"><div class="num">{{ stats.materialCount || 0 }}</div><div>资料总数</div></div>
			<div class="stat"><div class="num">{{ stats.downloadTotal || 0 }}</div><div>下载总数</div></div>
			<div class="stat"><div class="num">{{ stats.thanksTotal || 0 }}</div><div>感谢总数</div></div>
			<div class="stat"><div class="num">{{ stats.recent7DayDownloads || 0 }}</div><div>近 7 天下载</div></div>
		</div>

		<div class="charts">
			<div class="chart-card">
				<h3>课程资料量 Top3</h3>
				<div ref="courseChart" class="chart"></div>
			</div>
			<div class="chart-card">
				<h3>资料类型分布</h3>
				<div ref="typeChart" class="chart"></div>
			</div>
		</div>

		<div class="tables">
			<el-table :data="stats.topCourses || []" border size="small">
				<el-table-column prop="courseName" label="课程" />
				<el-table-column prop="total" label="资料数" width="100" />
			</el-table>
			<el-table :data="stats.typeDistribution || []" border size="small">
				<el-table-column prop="typeName" label="类型" />
				<el-table-column prop="total" label="数量" width="100" />
			</el-table>
		</div>
	</div>
</template>

<script>
import * as echarts from 'echarts'
import { getStats } from '@/request/material.js'

export default {
	name: 'AdminDashboard',
	data() {
		return { stats: {}, charts: [] }
	},
	created() {
		getStats()
			.then((res) => {
				if (res.success) {
					this.stats = res.data || {}
					this.$nextTick(() => this.renderCharts())
				}
			})
			.catch(() => this.$message.error('加载统计失败'))
	},
	mounted() {
		window.addEventListener('resize', this.resizeCharts)
	},
	beforeUnmount() {
		window.removeEventListener('resize', this.resizeCharts)
		this.charts.forEach((chart) => chart.dispose())
		this.charts = []
	},
	methods: {
		renderCharts() {
			const topCourses = this.stats.topCourses || []
			const types = this.stats.typeDistribution || []
			if (this.$refs.courseChart) {
				const chart = echarts.init(this.$refs.courseChart)
				chart.setOption({
					grid: { left: 50, right: 20, top: 20, bottom: 50 },
					xAxis: {
						type: 'category',
						data: topCourses.map((item) => item.courseName),
						axisLabel: { interval: 0, rotate: topCourses.length > 3 ? 20 : 0 }
					},
					yAxis: { type: 'value', minInterval: 1 },
					series: [
						{
							type: 'bar',
							data: topCourses.map((item) => item.total),
							barMaxWidth: 36,
							itemStyle: { color: '#3a7afe', borderRadius: [6, 6, 0, 0] }
						}
					]
				})
				this.charts.push(chart)
			}
			if (this.$refs.typeChart) {
				const chart = echarts.init(this.$refs.typeChart)
				chart.setOption({
					tooltip: { trigger: 'item' },
					series: [
						{
							type: 'pie',
							radius: ['35%', '65%'],
							itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
							data: types.map((item) => ({ name: item.typeName, value: item.total })),
							label: { formatter: '{b}: {c}' }
						}
					]
				})
				this.charts.push(chart)
			}
		},
		resizeCharts() {
			this.charts.forEach((chart) => chart.resize())
		}
	}
}
</script>

<style scoped>
.cards {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	margin-bottom: 16px;
}
.stat {
	border: 1px solid #eee;
	border-radius: 10px;
	padding: 12px 18px;
	min-width: 120px;
}
.num {
	font-size: 22px;
	font-weight: bold;
}
.charts {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	margin-bottom: 16px;
}
.chart-card {
	flex: 1;
	min-width: 320px;
	border: 1px solid #eee;
	border-radius: 10px;
	padding: 12px;
}
.chart-card h3 {
	margin: 0 0 8px;
	font-size: 15px;
}
.chart {
	height: 260px;
}
.tables {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
}
.tables .el-table {
	flex: 1;
	min-width: 300px;
}
</style>
