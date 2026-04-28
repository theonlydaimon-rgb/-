
;(()=>{

var vue = new Vue({
  el: '#app',
  data: { baseurl:'', id:'', comments:[] },
  methods: {
    img: function(v){ if(!v) return '../../img/avator.png'; return v.indexOf('http')===0 ? v : this.baseurl + v },
    load: function(){
      layui.http.request('discussyouxiwenzhang/thread/' + this.id, 'get', { replyLimit: 1000 }, function(res){
        vue.comments = res.list || []
      })
    }
  }
})
layui.use(['http'], function(){
  vue.baseurl = layui.http.baseurl
  vue.id = layui.http.getParam('id')
  vue.load()
})

})();

