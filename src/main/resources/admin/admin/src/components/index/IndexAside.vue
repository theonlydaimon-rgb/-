<template>
  <el-aside class="index-aside" width="200px">
    <div class="index-aside-inner">
      <el-menu default-active="1">
        <el-menu-item @click="menuHandler('/')" index="1">
          <!-- <i class="el-icon-s-home"></i> -->
          首页
        </el-menu-item>
        <sub-menu
          v-for="menu in menuList"
          :key="menu.menuId"
          :menu="menu"
          :dynamicMenuRoutes="dynamicMenuRoutes"
        ></sub-menu>
      </el-menu>
    </div>
  </el-aside>
</template>
<script>
import SubMenu from "@/components/index/IndexAsideSub";
export default {
  data() {
    return {
      menuList: [],
      dynamicMenuRoutes: []
    };
  },
  components: {
    SubMenu
  },
  mounted() {
    // 获取动态菜单数据并且渲染
    this.menuList = JSON.parse(sessionStorage.getItem("menuList") || "[]");
    this.dynamicMenuRoutes = JSON.parse(
      sessionStorage.getItem("dynamicMenuRoutes") || "[]"
    );
  },
  methods: {
    menuHandler(path) {
      this.$router.push({ path: path });
    }
  }
};
</script>
<style lang="scss" scoped>
.index-aside {
  margin-top: 64px;
  overflow: hidden;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  border-right: 1px solid rgba(0, 255, 204, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(0, 255, 204, 0.05), transparent);
    opacity: 0;
    transition: opacity 0.3s ease;
  }
  
  &:hover::before {
    opacity: 1;
  }
  
  .index-aside-inner {
    width: 217px;
    height: 100%;
    overflow-y: auto;
    padding: 16px 0;
    
    ::-webkit-scrollbar {
      width: 8px;
    }
    
    ::-webkit-scrollbar-track {
      background: rgba(0, 0, 0, 0.3);
      border-radius: 4px;
    }
    
    ::-webkit-scrollbar-thumb {
      background: rgba(0, 255, 204, 0.5);
      border-radius: 4px;
      transition: all 0.3s ease;
    }
    
    ::-webkit-scrollbar-thumb:hover {
      background: rgba(0, 255, 204, 0.8);
      box-shadow: 0 0 10px rgba(0, 255, 204, 0.5);
    }
  }
  
  :deep(.el-menu) {
    background: transparent;
    border-right: none;
    padding: 8px 0;
    
    .el-menu-item {
      color: rgba(255, 255, 255, 0.8);
      height: 56px;
      line-height: 56px;
      margin: 4px 12px;
      border-radius: 12px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      position: relative;
      overflow: hidden;
      border: 1px solid transparent;
      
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
        background: rgba(0, 255, 204, 0.15);
        color: #00ffcc;
        border-color: rgba(0, 255, 204, 0.3);
        transform: translateX(8px);
        box-shadow: 0 4px 12px rgba(0, 255, 204, 0.2);
        
        &::before {
          left: 100%;
        }
      }
      
      &.is-active {
        background: rgba(0, 255, 204, 0.25);
        color: #00ffcc;
        border-color: rgba(0, 255, 204, 0.5);
        box-shadow: 0 6px 20px rgba(0, 255, 204, 0.3);
        transform: translateX(8px);
        
        &::after {
          content: '';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 4px;
          height: 32px;
          background: linear-gradient(180deg, #00ffcc, #00b8b0);
          border-radius: 0 2px 2px 0;
        }
      }
    }
    
    .el-submenu {
      .el-submenu__title {
        color: rgba(255, 255, 255, 0.8);
        height: 56px;
        line-height: 56px;
        margin: 4px 12px;
        border-radius: 12px;
        transition: all 0.3s cubic-bezier(0.4, 0, 0, 1);
        position: relative;
        overflow: hidden;
        border: 1px solid transparent;
        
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
          background: rgba(0, 255, 204, 0.15);
          color: #00ffcc;
          border-color: rgba(0, 255, 204, 0.3);
          transform: translateX(8px);
          box-shadow: 0 4px 12px rgba(0, 255, 204, 0.2);
          
          &::before {
            left: 100%;
          }
        }
        
        .el-submenu__icon-arrow {
          color: rgba(255, 255, 255, 0.6);
          transition: all 0.3s ease;
        }
        
        &:hover .el-submenu__icon-arrow {
          color: #00ffcc;
          transform: rotate(180deg);
        }
      }
      
      .el-menu-item {
        padding-left: 50px !important;
        margin: 2px 12px;
        height: 48px;
        line-height: 48px;
        
        &:hover {
          transform: translateX(12px);
        }
        
        &.is-active {
          transform: translateX(12px);
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .index-aside {
    width: 200px !important;
    
    .index-aside-inner {
      width: 217px;
    }
    
    :deep(.el-menu) {
      .el-menu-item {
        font-size: 14px;
        padding: 0 20px;
        
        &:hover,
        &.is-active {
          transform: translateX(4px);
        }
      }
      
      .el-submenu {
        .el-submenu__title {
          font-size: 14px;
          padding: 0 20px;
          
          &:hover {
            transform: translateX(4px);
          }
        }
        
        .el-menu-item {
          padding-left: 40px !important;
          
          &:hover,
          &.is-active {
            transform: translateX(8px);
          }
        }
      }
    }
  }
}
</style>

