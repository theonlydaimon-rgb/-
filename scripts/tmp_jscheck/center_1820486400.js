
;(()=>{

var vue = new Vue({
  el: '#app',
  data: { userId: '', userInfo: {}, tasks: [], taskDone: {}, myAchievements: [] },
  methods: {
    loadAll: function(){
      var uid = this.userId
      layui.http.request('userlevel/userInfo/' + uid, 'get', {}, function(res){ vue.userInfo = res.data || {} })
      layui.http.request('userlevel/tasks', 'get', {}, function(res){
        vue.tasks = res.tasks || []
        vue.tasks.forEach(function(t){
          layui.http.request('userlevel/taskStatus/' + uid + '/' + t.id, 'get', {}, function(r){ vue.$set(vue.taskDone, t.id, !!r.completed) })
        })
      })
      layui.http.request('userlevel/userAchievements/' + uid, 'get', {}, function(res){ vue.myAchievements = res.achievements || [] })
    },
    completeTask: function(item){
      layui.http.request('userlevel/completeTask', 'get', {userId:this.userId, taskId:item.id}, function(){
        layer.msg('任务完成');
        vue.$set(vue.taskDone, item.id, true)
        vue.loadAll()
      })
    },
    wear: function(item){
      layui.http.request('userlevel/wearAchievement', 'get', {userId:this.userId, achievementId:item.id}, function(){
        layer.msg('佩戴成功');
        vue.loadAll()
      })
    },
    cancelWear: function(){
      layui.http.request('userlevel/cancelAchievement', 'get', {userId:this.userId}, function(){
        layer.msg('已取消佩戴');
        vue.loadAll()
      })
    }
  }
})

layui.use(['http'], function(){
  vue.userId = localStorage.getItem('userid');
  if(!vue.userId){
    layer.msg('请先登录');
    return;
  }
  vue.loadAll();
})

})();

