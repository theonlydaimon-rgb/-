
;(()=>{

var vue = new Vue({
  el: '#app',
  data: { baseurl: '', type: '1', list: [] },
  methods: {
    jump: function(url){ jump(url) },
    openGameArticleList: function(item){
      if (!item) return
      var gameId = encodeURIComponent(item.youxiid || '')
      var gameName = encodeURIComponent(item.youximingcheng || '')
      this.jump('../youxiwenzhang/detail.html?gameId=' + gameId + '&gameName=' + gameName)
    },
    formatImage: function(v){ if(!v) return ''; return v.indexOf('http')===0 ? v : this.baseurl + v },
    changeType: function(t){ this.type=t; this.loadList() },
    loadList: function(){
      layui.http.request('remenbangdan/list','get',{leixing:this.type},function(res){ vue.list = res.list || [] })
    },
    refreshHot: function(){
      layui.http.request('remenbangdan/updateHot','post',{},function(){
        layer.msg('已刷新综合榜');
        vue.loadList();
      })
    }
  }
})

layui.use(['http'], function(){
  vue.baseurl = layui.http.baseurl;
  vue.loadList();
})

})();

