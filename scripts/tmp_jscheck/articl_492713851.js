
;(()=>{

var vue = new Vue({
  el: '#app',
  data: {
    baseurl: '',
    id: '',
    detail: { id: 0 },
    comments: [],
    replyTarget: null,
    replyExpanded: {},
    commentForm: { content: '', score: 0 },
    replyForm: { content: '' }
  },
  methods: {
    jump: function(url) { jump(url) },
    formatImage: function(value, isAvatar) {
      if (!value) return isAvatar ? '../../img/avator.png' : ''
      var first = String(value).split(',')[0]
      return first.indexOf('http') === 0 ? first : this.baseurl + first
    },
    safeId: function(value) {
      if (value === null || value === undefined) return ''
      return String(value)
    },
    commentKey: function(item, index) {
      return this.safeId(item.id) + '_' + this.safeId(item.refid) + '_' + index
    },
    replyKey: function(item, index) {
      return this.safeId(item.id) + '_' + index
    },
    ensureLogin: function() {
      if (!localStorage.getItem('userid')) {
        layer.msg('璇峰厛鐧诲綍')
        return false
      }
      return true
    },
    loadDetail: function() {
      layui.http.request('youxiwenzhang/detail/' + this.id, 'get', {}, function(res) {
        vue.detail = res.data || {}
        vue.loadComments()
      })
    },
    loadComments: function() {
      if (!this.id) return
      layui.http.request('discussyouxiwenzhang/thread/' + this.id, 'get', { replyLimit: 2 }, function(res) {
        vue.comments = res.list || []
      })
    },
    vote: function(type) {
      if (!this.ensureLogin()) return
      layui.http.request('youxiwenzhang/thumbsup/' + this.id, 'get', { type: type }, function() {
        layer.msg(type === '1' ? '鐐硅禐鎴愬姛' : '鐐硅俯鎴愬姛')
        vue.loadDetail()
      })
    },
    submitComment: function() {
      if (!this.ensureLogin()) return
      if (!this.commentForm.content) {
        layer.msg('璇疯緭鍏ヨ瘎璁哄唴瀹?)
        return
      }
      layui.http.requestJson('discussyouxiwenzhang/save', 'post', {
        refid: this.id,
        userid: localStorage.getItem('userid'),
        nickname: localStorage.getItem('adminName'),
        content: this.commentForm.content,
        score: this.commentForm.score
      }, function() {
        layer.msg('璇勮鎴愬姛')
        vue.commentForm.content = ''
        vue.commentForm.score = 0
        vue.loadComments()
      })
    },
    openReply: function(item) {
      if (!this.ensureLogin()) return
      this.replyTarget = item.id
      this.replyForm.content = ''
    },
    cancelReply: function() {
      this.replyTarget = null
      this.replyForm.content = ''
    },
    submitReply: function(item) {
      if (!this.replyForm.content) {
        layer.msg('璇疯緭鍏ュ洖澶嶅唴瀹?)
        return
      }
      layui.http.requestJson('discussyouxiwenzhang/save', 'post', {
        refid: item.refid,
        parentid: item.id,
        userid: localStorage.getItem('userid'),
        nickname: localStorage.getItem('adminName'),
        replyuserid: item.userid,
        replynickname: item.nickname,
        content: this.replyForm.content
      }, function() {
        layer.msg('鍥炲鎴愬姛')
        vue.replyForm.content = ''
        vue.replyTarget = null
        if (vue.replyExpanded[item.id]) vue.expandReplies(item)
        else vue.loadComments()
      })
    },
    expandReplies: function(item) {
      layui.http.request('discussyouxiwenzhang/replies/' + item.id, 'get', {}, function(res) {
        item.replies = res.list || []
        vue.$set(vue.replyExpanded, item.id, true)
      })
    },
    collapseReplies: function(commentId) {
      vue.$set(vue.replyExpanded, commentId, false)
      vue.loadComments()
    },
    backToGameDetail: function() {
      var gname = encodeURIComponent(this.detail.youximingcheng || '')
      this.jump('../youxiwenzhang/detail.html?gameName=' + gname)
    }
  }
})

layui.use(['http'], function() {
  vue.baseurl = layui.http.baseurl
  vue.id = layui.http.getParam('id') || ''
  if (!vue.id) {
    layer.msg('缂哄皯鏂囩珷ID')
    return
  }
  vue.loadDetail()
})

})();

