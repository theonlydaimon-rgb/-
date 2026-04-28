<template>
	<el-container>
		<index-header></index-header>
		<el-container>
			<index-aside></index-aside>
			<index-main></index-main>
		</el-container>
	</el-container>
</template>
<script>
	import IndexHeader from '@/components/index/IndexHeader'
	import IndexAside from '@/components/index/IndexAsideStatic'
	import IndexMain from '@/components/index/IndexMain'
	export default {
		components: {
			IndexHeader,
			IndexAside,
			IndexMain
		}
	}
</script>

<style lang="scss" scoped>
	// 铺满全屏
	.el-container {
		position: absolute;
		width: 100%;
		top: 0;
		left: 0;
		bottom: 0;
	}
	
	// 响应式设计
	@media (max-width: 768px) {
		.el-container {
			// 确保在小屏幕上也能正常显示
			flex-direction: column;
			
			.el-container {
				flex-direction: row;
				
				// 侧边栏在小屏幕上自动调整宽度
				.el-aside {
					width: 200px !important;
				}
				
				// 主内容区在小屏幕上占据剩余空间
				.el-main {
					flex: 1;
					min-width: 0;
				}
			}
		}
	}
	
	@media (max-width: 480px) {
		.el-container {
			.el-container {
				// 侧边栏在超小屏幕上进一步缩小
				.el-aside {
					width: 180px !important;
				}
				
				// 主内容区在超小屏幕上减少内边距
				.el-main {
					padding: 12px;
				}
			}
		}
	}
</style>
