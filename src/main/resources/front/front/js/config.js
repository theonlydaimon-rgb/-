var projectName = '游戏分享网站';

var swiper = {
  width: '100%',
  height: '400px',
  arrow: 'none',
  anim: 'default',
  interval: 2000,
  indicator: 'outside'
}

var centerMenu = [{
  name: '个人中心',
  url: '../' + localStorage.getItem('userTable') + '/center.html'
}, {
  name: '我的发布',
  url: '../forum/list-my.html'
}, {
  name: '我的收藏',
  url: '../storeup/list.html'
}, {
  name: '等级与称号',
  url: '../userlevel/center.html'
}]

var indexNav = [{
  name: '游戏文章',
  url: './pages/youxiwenzhang/list.html'
}, {
  name: '热门榜单',
  url: './pages/remenbangdan/list.html'
}, {
  name: '等级称号',
  url: './pages/userlevel/center.html'
}, {
  name: '交流论坛',
  url: './pages/forum/list.html'
}, {
  name: '游戏资讯',
  url: './pages/news/list.html'
}]

var adminurl = 'http://localhost:8080/springboot49c2c/admin/dist/index.html';

var cartFlag = false
var chatFlag = false

var menu = [{
  backMenu: [{
    child: [{
      appFrontIcon: 'cuIcon-album',
      buttons: ['查看', '修改', '删除', '审核'],
      menu: '用户',
      menuJump: '列表',
      tableName: 'yonghu'
    }],
    menu: '用户管理'
  }, {
    child: [{
      appFrontIcon: 'cuIcon-pay',
      buttons: ['新增', '查看', '修改', '删除'],
      menu: '游戏类型',
      menuJump: '列表',
      tableName: 'youxileixing'
    }],
    menu: '游戏类型管理'
  }, {
    child: [{
      appFrontIcon: 'cuIcon-vip',
      buttons: ['查看', '修改', '删除', '审核', '查看评论'],
      menu: '游戏文章',
      menuJump: '列表',
      tableName: 'youxiwenzhang'
    }],
    menu: '游戏文章管理'
  }, {
    child: [{
      appFrontIcon: 'cuIcon-group',
      buttons: ['查看', '删除'],
      menu: '交流论坛',
      tableName: 'forum'
    }],
    menu: '交流论坛'
  }, {
    child: [{
      appFrontIcon: 'cuIcon-link',
      buttons: ['查看', '修改'],
      menu: '轮播图管理',
      tableName: 'config'
    }, {
      appFrontIcon: 'cuIcon-news',
      buttons: ['新增', '查看', '修改', '删除'],
      menu: '游戏资讯',
      tableName: 'news'
    }],
    menu: '系统管理'
  }],
  frontMenu: [{
    child: [{
      appFrontIcon: 'cuIcon-rank',
      buttons: ['查看'],
      menu: '游戏文章列表',
      menuJump: '列表',
      tableName: 'youxiwenzhang'
    }],
    menu: '游戏文章模块'
  }],
  hasBackLogin: '是',
  hasBackRegister: '否',
  hasFrontLogin: '否',
  hasFrontRegister: '否',
  roleName: '管理员',
  tableName: 'users'
}, {
  backMenu: [{
    child: [{
      appFrontIcon: 'cuIcon-vip',
      buttons: ['新增', '查看', '修改', '删除', '查看评论'],
      menu: '游戏文章',
      menuJump: '列表',
      tableName: 'youxiwenzhang'
    }],
    menu: '游戏文章管理'
  }, {
    child: [{
      appFrontIcon: 'cuIcon-favor',
      buttons: ['查看', '删除'],
      menu: '我的收藏管理',
      tableName: 'storeup'
    }],
    menu: '我的收藏管理'
  }],
  frontMenu: [{
    child: [{
      appFrontIcon: 'cuIcon-rank',
      buttons: ['查看'],
      menu: '游戏文章列表',
      menuJump: '列表',
      tableName: 'youxiwenzhang'
    }],
    menu: '游戏文章模块'
  }],
  hasBackLogin: '否',
  hasBackRegister: '否',
  hasFrontLogin: '是',
  hasFrontRegister: '是',
  roleName: '用户',
  tableName: 'yonghu'
}]

var isAuth = function (tableName, key) {
  let role = localStorage.getItem('userTable');
  let menus = menu;
  for (let i = 0; i < menus.length; i++) {
    if (menus[i].tableName == role) {
      for (let j = 0; j < menus[i].backMenu.length; j++) {
        for (let k = 0; k < menus[i].backMenu[j].child.length; k++) {
          if (tableName == menus[i].backMenu[j].child[k].tableName) {
            let buttons = menus[i].backMenu[j].child[k].buttons.join(',');
            return buttons.indexOf(key) !== -1 || false
          }
        }
      }
    }
  }
  return false;
}

var isFrontAuth = function (tableName, key) {
  let role = localStorage.getItem('userTable');
  let menus = menu;
  for (let i = 0; i < menus.length; i++) {
    if (menus[i].tableName == role) {
      for (let j = 0; j < menus[i].frontMenu.length; j++) {
        for (let k = 0; k < menus[i].frontMenu[j].child.length; k++) {
          if (tableName == menus[i].frontMenu[j].child[k].tableName) {
            let buttons = menus[i].frontMenu[j].child[k].buttons.join(',');
            return buttons.indexOf(key) !== -1 || false
          }
        }
      }
    }
  }
  return false;
}
