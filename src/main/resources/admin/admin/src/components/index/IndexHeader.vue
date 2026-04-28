<template>
	<!-- <el-header>
		<el-menu background-color="#00c292" text-color="#FFFFFF" active-text-color="#FFFFFF" mode="horizontal">
			<div class="fl title">{{this.$project.projectName}}</div>
			<div class="fr logout" style="display:flex;">
				<el-menu-item index="3">
					<div>{{this.$storage.get('role')}} {{this.$storage.get('adminName')}}</div>
				</el-menu-item>
				<el-menu-item @click="onLogout" index="2">
					<div>退出登录</div>
				</el-menu-item>
			</div>
		</el-menu>
	</el-header> -->
	<div class="navbar" :style="{background:heads.headBgColor,height:heads.headHeight,boxShadow:heads.headBoxShadow,lineHeight:heads.headHeight}">
		<div class="title-menu" :style="{justifyContent:heads.headTitleStyle=='1'?'flex-start':'center'}">
			<el-image v-if="heads.headTitleImg" class="title-img" :style="{width:heads.headTitleImgWidth,height:heads.headTitleImgHeight,boxShadow:heads.headTitleImgBoxShadow,borderRadius:heads.headTitleImgBorderRadius}" :src="heads.headTitleImgUrl" fit="cover"></el-image>
			<div class="title-name" :style="{color:heads.headFontColor,fontSize:heads.headFontSize}">{{this.$project.projectName}}</div>
		</div>
		<div class="right-menu">
			<div class="user-info" :style="{color:heads.headUserInfoFontColor,fontSize:heads.headUserInfoFontSize}">{{this.$storage.get('role')}} {{this.$storage.get('adminName')}}</div>
			<div v-if="this.$storage.get('role')!='管理员'" class="logout" :style="{color:heads.headLogoutFontColor,fontSize:heads.headLogoutFontSize}" @click="onIndexTap">退出到前台</div>
			<div class="logout" :style="{color:heads.headLogoutFontColor,fontSize:heads.headLogoutFontSize}" @click="onLogout">退出登录</div>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				dialogVisible: false,
				ruleForm: {},
				user: {},
				heads: {"headLogoutFontHoverColor":"#fff","headFontSize":"22px","headUserInfoFontColor":"rgba(255, 255, 255, 1)","headBoxShadow":"0 2px 20px rgba(0, 0, 0, 0.5)","headTitleImgHeight":"44px","headLogoutFontHoverBgColor":"rgba(0, 255, 204, 0.2)","headFontColor":"rgba(255, 255, 255, 1)","headTitleImg":false,"headHeight":"64px","headTitleImgBorderRadius":"22px","headTitleImgUrl":"http://codegen.caihongy.cn/20201021/cc7d45d9c8164b58b18351764eba9be1.jpg","headBgColor":"linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%)","headTitleImgBoxShadow":"0 2px 10px rgba(0, 255, 204, 0.3)","headLogoutFontColor":"rgba(0, 255, 204, 1)","headUserInfoFontSize":"14px","headTitleImgWidth":"44px","headTitleStyle":"2","headLogoutFontSize":"14px"},
			};
		},
		created() {
			this.setHeaderStyle()
		},
		mounted() {
			let sessionTable = this.$storage.get("sessionTable")
			this.$http({
				url: sessionTable + '/session',
				method: "get"
			}).then(({
				data
			}) => {
				if (data && data.code === 0) {
					this.user = data.data;
					this.$storage.set('userid',data.data.id);
				} else {
					let message = this.$message
					message.error(data.msg);
				}
			});
		},
		methods: {
			onLogout() {
				let storage = this.$storage
				let router = this.$router
				storage.clear()
				router.replace({
					name: "login"
				});
			},
      			onIndexTap(){
      				window.location.href = `${this.$base.indexUrl}`
    			},
			setHeaderStyle() {
			  this.$nextTick(()=>{
			    document.querySelectorAll('.navbar .right-menu .logout').forEach(el=>{
			      el.addEventListener("mouseenter", e => {
			        e.stopPropagation()
			        el.style.backgroundColor = this.heads.headLogoutFontHoverBgColor
					el.style.color = this.heads.headLogoutFontHoverColor
			      })
			      el.addEventListener("mouseleave", e => {
			        e.stopPropagation()
			        el.style.backgroundColor = "transparent"
					el.style.color = this.heads.headLogoutFontColor
			      })
			    })
			  })
			},
		}
	};
</script>


<style lang="scss" scoped>
	.navbar {
		height: 64px;
		line-height: 64px;
		width: 100%;
		padding: 0 24px;
		box-sizing: border-box;
		background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
		position: relative;
		z-index: 111;
		box-shadow: 0 2px 30px rgba(0, 0, 0, 0.6);
		border-bottom: 1px solid rgba(0, 255, 204, 0.3);
		transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
		
		&::before {
			content: '';
			position: absolute;
			top: 0;
			left: -100%;
			width: 100%;
			height: 100%;
			background: linear-gradient(90deg, transparent, rgba(0, 255, 204, 0.1), transparent);
			transition: left 0.6s ease;
		}
		
		&:hover::before {
			left: 100%;
		}
		
		.right-menu {
			position: absolute;
			right: 24px;
			top: 0;
			height: 100%;
			display: flex;
			justify-content: flex-end;
			align-items: center;
			z-index: 111;
			gap: 12px;
			
			.user-info {
				font-size: 14px;
				color: rgba(255, 255, 255, 0.9);
				padding: 8px 16px;
				font-weight: 500;
				border-radius: 20px;
				background: rgba(255, 255, 255, 0.05);
				border: 1px solid rgba(255, 255, 255, 0.1);
				transition: all 0.3s ease;
				
				&:hover {
					background: rgba(255, 255, 255, 0.1);
					border-color: rgba(0, 255, 204, 0.3);
				}
			}
			
			.logout {
				font-size: 14px;
				color: #00ffcc;
				padding: 10px 20px;
				cursor: pointer;
				border-radius: 20px;
				transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
				position: relative;
				overflow: hidden;
				border: 1px solid rgba(0, 255, 204, 0.3);
				background: rgba(0, 255, 204, 0.05);
				
				&::before {
					content: '';
					position: absolute;
					top: 0;
					left: -100%;
					width: 100%;
					height: 100%;
					background: linear-gradient(90deg, transparent, rgba(0, 255, 204, 0.2), transparent);
					transition: left 0.6s ease;
				}
				
				&:hover {
					background: rgba(0, 255, 204, 0.2);
					color: #fff;
					transform: translateY(-2px);
					box-shadow: 0 5px 15px rgba(0, 255, 204, 0.3);
					
					&::before {
						left: 100%;
					}
				}
			}
			
		}
		
		.title-menu {
			display: flex;
			justify-content: center;
			align-items: center;
			width: 100%;
			height: 100%;
			gap: 16px;
			
			.title-img {
				width: 48px;
				height: 48px;
				border-radius: 50%;
				box-shadow: 0 0 30px rgba(0, 255, 204, 0.6);
				margin-right: 16px;
				border: 2px solid rgba(0, 255, 204, 0.4);
				transition: all 0.3s ease;
				
				&:hover {
					transform: scale(1.05) rotate(5deg);
					box-shadow: 0 0 40px rgba(0, 255, 204, 0.8);
				}
			}
			
			.title-name {
				font-size: 24px;
				color: #fff;
				font-weight: 700;
				letter-spacing: 3px;
				text-shadow: 0 0 30px rgba(0, 255, 204, 0.6);
				transition: all 0.3s ease;
				
				&:hover {
					text-shadow: 0 0 40px rgba(0, 255, 204, 0.8);
					transform: translateY(-2px);
				}
			}
		}
	}
	
	// 响应式设计
	@media (max-width: 768px) {
		.navbar {
			padding: 0 16px;
			
			.title-menu {
				.title-name {
					font-size: 20px;
					letter-spacing: 2px;
				}
				
				.title-img {
					width: 40px;
					height: 40px;
				}
			}
			
			.right-menu {
				right: 16px;
				gap: 8px;
				
				.user-info {
					padding: 6px 12px;
					font-size: 12px;
				}
				
				.logout {
					padding: 8px 16px;
					font-size: 12px;
				}
			}
		}
	}
</style>
