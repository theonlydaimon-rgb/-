<template>
		<el-main class="index-main">
		<bread-crumbs :title="title" class="bread-crumbs"></bread-crumbs>
		<router-view class="router-view"></router-view>
	</el-main>
</template>

<script>
	import menu from "@/utils/menu";
	export default {
		data() {
			return {
				menuList: [],
				role: "",
				currentIndex: -2,
				itemMenu: [],
				title: '',
			};
		},
		mounted() {
			let menus = menu.list();
			this.menuList = menus;
			this.role = this.$storage.get("role");
		},
		created() {
			this.init();
		},
		methods: {
			init(){
				this.$nextTick(()=>{
					// let h = document.getElementsByClassName('el-aside')[0].clientHeight
					// document.getElementsByClassName('el-main')[0].style.minHeight = "calc(100vh - 80px - " + h+'px)'
				})
			},
			menuHandler(menu) {
				this.$router.push({
					name: menu.tableName
				});
				this.title = menu.menu;
			},
			titleChange(index, menus) {
				this.currentIndex = index
				this.itemMenu = menus;
				console.log(menus);
			},
			homeChange(index) {
				this.itemMenu = [];
				this.title = ""
				this.currentIndex = index
				this.$router.push({
					name: 'home'
				});
			},
			centerChange(index) {
				this.itemMenu = [{
					"buttons": ["新增", "查看", "修改", "删除"],
					"menu": "修改密码",
					"tableName": "updatePassword"
				}, {
					"buttons": ["新增", "查看", "修改", "删除"],
					"menu": "个人信息",
					"tableName": "center"
				}];
				this.title = ""
				this.currentIndex = index
				this.$router.push({
					name: 'home'
				});
				
			}
		}
	};
</script>
<style lang="scss" scoped>
.index-main {
  padding: 24px;
  background: linear-gradient(135deg, #0f0c29 0%, #1a1a2e 100%);
  height: calc(100vh - 64px);
  overflow-y: auto;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &::before {
    content: '';
    position: fixed;
    top: 64px;
    left: 0;
    width: 100%;
    height: calc(100vh - 64px);
    background: radial-gradient(circle at 20% 50%, rgba(0, 255, 204, 0.1) 0%, transparent 50%),
                radial-gradient(circle at 80% 20%, rgba(0, 255, 204, 0.05) 0%, transparent 50%),
                radial-gradient(circle at 40% 80%, rgba(0, 255, 204, 0.08) 0%, transparent 50%);
    pointer-events: none;
    z-index: 1;
  }
  
  ::-webkit-scrollbar {
    width: 10px;
  }
  
  ::-webkit-scrollbar-track {
    background: rgba(0, 0, 0, 0.3);
    border-radius: 5px;
  }
  
  ::-webkit-scrollbar-thumb {
    background: rgba(0, 255, 204, 0.5);
    border-radius: 5px;
    transition: all 0.3s ease;
  }
  
  ::-webkit-scrollbar-thumb:hover {
    background: rgba(0, 255, 204, 0.8);
    box-shadow: 0 0 10px rgba(0, 255, 204, 0.5);
  }
  
  .bread-crumbs {
    margin-bottom: 24px;
    position: relative;
    z-index: 2;
    
    :deep(.el-breadcrumb) {
      background: rgba(15, 15, 35, 0.6);
      padding: 12px 20px;
      border-radius: 12px;
      border: 1px solid rgba(0, 255, 204, 0.2);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
      backdrop-filter: blur(10px);
      transition: all 0.3s ease;
      
      &:hover {
        border-color: rgba(0, 255, 204, 0.4);
        box-shadow: 0 6px 20px rgba(0, 255, 204, 0.1);
      }
      
      .el-breadcrumb__item {
        .el-breadcrumb__inner {
          color: rgba(255, 255, 255, 0.9);
          font-weight: 500;
          transition: all 0.3s ease;
          
          &.is-link:hover {
            color: #00ffcc;
            text-shadow: 0 0 10px rgba(0, 255, 204, 0.8);
          }
        }
        
        .el-breadcrumb__separator {
          color: rgba(255, 255, 255, 0.5);
          margin: 0 12px;
        }
      }
    }
  }
  
  .router-view {
    background: rgba(15, 15, 35, 0.9);
    border-radius: 20px;
    border: 1px solid rgba(0, 255, 204, 0.3);
    padding: 24px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.4), 0 0 40px rgba(0, 255, 204, 0.05);
    backdrop-filter: blur(15px);
    position: relative;
    z-index: 2;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    overflow: hidden;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: -100%;
      width: 100%;
      height: 100%;
      background: linear-gradient(90deg, transparent, rgba(0, 255, 204, 0.05), transparent);
      transition: left 0.8s ease;
    }
    
    &:hover {
      border-color: rgba(0, 255, 204, 0.5);
      box-shadow: 0 20px 40px rgba(0, 0, 0, 0.5), 0 0 60px rgba(0, 255, 204, 0.1);
      transform: translateY(-2px);
      
      &::before {
        left: 100%;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .index-main {
    padding: 16px;
    
    .bread-crumbs {
      margin-bottom: 16px;
      
      :deep(.el-breadcrumb) {
        padding: 8px 16px;
        font-size: 14px;
        
        .el-breadcrumb__item {
          .el-breadcrumb__separator {
            margin: 0 8px;
          }
        }
      }
    }
    
    .router-view {
      padding: 16px;
      border-radius: 16px;
    }
  }
}
</style>