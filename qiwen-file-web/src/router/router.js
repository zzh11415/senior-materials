import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
	history: createWebHistory(import.meta.env.BASE_URL),
	routes: [
		{
			path: '/',
			component: () => import('@/layouts/StudentLayout.vue'),
			children: [
				{
					path: '',
					name: 'MaterialList',
					component: () => import('_v/material/MaterialList.vue'),
					meta: { title: '资料库' }
				},
				{
					path: 'material/:materialId',
					name: 'MaterialDetail',
					component: () => import('_v/material/MaterialDetail.vue'),
					meta: { title: '资料详情' }
				},
				{
					path: 'courses',
					name: 'CourseLibrary',
					component: () => import('_v/material/CourseLibrary.vue'),
					meta: { title: '课程库' }
				},
				{
					path: 'upload',
					name: 'MaterialUpload',
					component: () => import('_v/material/MaterialUpload.vue'),
					meta: { title: '上传资料', requireAuth: true }
				},
				{
					path: 'my',
					name: 'MyMaterial',
					component: () => import('_v/material/MyMaterial.vue'),
					meta: { title: '我的上传', requireAuth: true }
				},
				{
					path: 'discussion',
					name: 'DiscussionList',
					component: () => import('_v/discussion/DiscussionList.vue'),
					meta: { title: '讨论空间' }
				},
				{
					path: 'discussion/:postId',
					name: 'PostDetail',
					component: () => import('_v/discussion/PostDetail.vue'),
					meta: { title: '帖子详情' }
				},
				{
					path: 'profile',
					name: 'Profile',
					component: () => import('_v/profile/Profile.vue'),
					meta: { title: '个人信息', requireAuth: true }
				}
			]
		},
		{
			path: '/admin',
			component: () => import('@/layouts/AdminLayout.vue'),
			meta: { requireAuth: true, requireAdmin: true },
			children: [
				{
					path: '',
					name: 'AdminDashboard',
					component: () => import('_v/admin/Dashboard.vue'),
					meta: { title: '数据概览' }
				},
				{
					path: 'materials',
					name: 'AdminMaterialAudit',
					component: () => import('_v/admin/MaterialAudit.vue'),
					meta: { title: '资料审核' }
				},
				{
					path: 'courses',
					name: 'AdminCourseManage',
					component: () => import('_v/admin/CourseManage.vue'),
					meta: { title: '课程维护' }
				}
			]
		},
		{
			path: '/login',
			name: 'Login',
			component: () => import('_v/material/Login.vue'),
			meta: { title: '登录' }
		},
		{
			path: '/register',
			name: 'Register',
			component: () => import('_v/material/Register.vue'),
			meta: { title: '注册' }
		},
		{
			path: '/forgot-password',
			name: 'ForgotPassword',
			component: () => import('_v/profile/ForgotPassword.vue'),
			meta: { title: '找回密码' }
		},
		{
			path: '/:pathMatch(.*)*',
			name: 'Error_404',
			component: () => import('_v/ErrorPage/404.vue'),
			meta: { title: '链接不存在' }
		}
	]
})

export default router
