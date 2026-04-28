<template>
  <el-aside class="index-aside" width="230px">
    <div class="index-aside-inner">
      <div v-for="item in menuList" :key="item.roleName" v-if="role==item.roleName" class="menu-container">
        <el-menu :mode="'vertical'" :unique-opened="true" class="game-menu" default-active="0">
          <el-menu-item index="0" @click="menuHandler('')">
            <svg-icon icon-class="dashboard" />
            <span slot="title">首页</span>
          </el-menu-item>
          <el-submenu :index="1+''">
            <template slot="title">
              <svg-icon icon-class="people" />
              <span>个人中心</span>
            </template>
            <el-menu-item index="1-1" @click="menuHandler('updatePassword')">
              <span>修改密码</span>
            </el-menu-item>
            <el-menu-item index="1-2" @click="menuHandler('center')">
              <span>个人信息</span>
            </el-menu-item>
          </el-submenu>
          <el-submenu v-for="(menu, index) in item.backMenu" :key="menu.menu" :index="index+2+''">
            <template slot="title">
              <svg-icon :icon-class="getMenuIcon(index)" />
              <span>{{ menu.menu }}</span>
            </template>
            <el-menu-item v-for="(child, sort) in menu.child" :key="sort" :index="(index+2)+'-'+sort" @click="menuHandler(child.tableName)">
              <span>{{ child.menu }}</span>
            </el-menu-item>
          </el-submenu>
        </el-menu>
      </div>
    </div>
  </el-aside>
</template>

<script>
import menu from '@/utils/menu'
export default {
  data() {
    return {
      menuList: [],
      role: '',
      menuIcons: [
        'forum',
        'news',
        'category',
        'user',
        'comment',
        'article',
        'star',
        'config'
      ]
    }
  },
  mounted() {
    const menus = menu.list()
    if(menus) {
        this.menuList = menus
    } else {
        let params = {
            page: 1,
            limit: 1,
            sort: 'id',
        }
        this.$http({
            url: "menu/list",
            method: "get",
            params: params
        }).then(({
            data
        }) => {
            if (data && data.code === 0) {
                this.menuList = JSON.parse(data.data.list[0].menujson);
                this.$storage.set("menus", this.menuList);
            }
        })
    }
    this.role = this.$storage.get('role')
  },
  methods: {
    menuHandler(name) {
      const router = this.$router
      const targetPath = '/' + name
      if (this.$route.fullPath === targetPath) {
        return
      }
      router.push(targetPath).catch((err) => {
        if (!err || err.name !== 'NavigationDuplicated') {
          throw err
        }
      })
    },
    getMenuIcon(index) {
      return this.menuIcons[index] || 'menu'
    }
  }
}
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
    width: 230px;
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
  
  .menu-container {
    width: 100%;
    padding: 0 12px;
  }
  
  :deep(.el-menu) {
    background: transparent;
    border-right: none;
    padding: 8px 0;
    
    .el-menu-item {
      color: rgba(255, 255, 255, 0.8);
      height: 56px;
      line-height: 56px;
      margin: 4px 0;
      border-radius: 12px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      position: relative;
      overflow: hidden;
      border: 1px solid transparent;
      padding-left: 24px !important;
      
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
      
      .svg-icon {
        margin-right: 12px;
        font-size: 18px;
        color: inherit;
        transition: all 0.3s ease;
      }
      
      &:hover .svg-icon,
      &.is-active .svg-icon {
        color: #00ffcc;
        filter: drop-shadow(0 0 8px rgba(0, 255, 204, 0.6));
      }
    }
    
    .el-submenu {
      .el-submenu__title {
        color: rgba(255, 255, 255, 0.8);
        height: 56px;
        line-height: 56px;
        margin: 4px 0;
        border-radius: 12px;
        transition: all 0.3s cubic-bezier(0.4, 0, 0, 1);
        position: relative;
        overflow: hidden;
        border: 1px solid transparent;
        padding-left: 24px !important;
        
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
        
        .svg-icon {
          margin-right: 12px;
          font-size: 18px;
          color: inherit;
          transition: all 0.3s ease;
        }
        
        &:hover .svg-icon {
          color: #00ffcc;
          filter: drop-shadow(0 0 8px rgba(0, 255, 204, 0.6));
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
        margin: 2px 0;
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
        padding-left: 20px !important;
        height: 48px;
        line-height: 48px;
        
        &:hover,
        &.is-active {
          transform: translateX(4px);
        }
        
        .svg-icon {
          font-size: 16px;
          margin-right: 8px;
        }
      }
      
      .el-submenu {
        .el-submenu__title {
          font-size: 14px;
          padding-left: 20px !important;
          height: 48px;
          line-height: 48px;
          
          &:hover {
            transform: translateX(4px);
          }
          
          .svg-icon {
            font-size: 16px;
            margin-right: 8px;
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
