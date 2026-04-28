
;(()=>{

var vue = new Vue({
  el: '#app',
  data: {
    baseurl: '',
    id: '',
    gameName: '',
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
        layer.msg('Please login first')
        return false
      }
      return true
    },
    loadDetail: function() {
      layui.http.request('youxiwenzhang/detail/' + this.id, 'get', {}, function(res) {
        vue.detail = res.data || {}
        vue.id = vue.safeId(vue.detail.id)
        vue.loadComments()
      })
    },
    loadByGameName: function() {
      if (!this.gameName) {
        this.loadLatestDetail()
        return
      }
      layui.http.request('youxiwenzhang/list', 'get', {
        page: 1,
        limit: 1,
        sort: 'id',
        order: 'desc',
        youximingcheng: this.gameName
      }, function(res) {
        var data = res.data || {}
        var rows = data.list || []
        if (!rows.length) {
          vue.loadLatestDetail()
          return
        }
        vue.detail = rows[0] || {}
        vue.id = vue.safeId(vue.detail.id)
        vue.loadComments()
        vue.loadDetail()
      })
    },
    loadByIdWithFallback: function() {
      if (!this.id) {
        this.loadByGameName()
        return
      }
      layui.http.request('youxiwenzhang/list', 'get', {
        page: 1,
        limit: 1,
        id: this.id
      }, function(res) {
        var data = res.data || {}
        var rows = data.list || []
        if (!rows.length) {
          vue.loadByGameName()
          return
        }
        vue.detail = rows[0] || {}
        vue.id = vue.safeId(vue.detail.id)
        vue.loadComments()
        vue.loadDetail()
      })
    },
    loadLatestDetail: function() {
      layui.http.request('youxiwenzhang/list', 'get', {
        page: 1,
        limit: 1,
        sort: 'id',
        order: 'desc'
      }, function(res) {
        var data = res.data || {}
        var rows = data.list || []
        if (!rows.length) {
          layer.msg('No article data')
          return
        }
        vue.detail = rows[0] || {}
        vue.id = vue.safeId(vue.detail.id)
        vue.loadComments()
        vue.loadDetail()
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
        layer.msg(type === '1' ? 'Like success' : 'Dislike success')
        vue.loadDetail()
      })
    },
    submitComment: function() {
      if (!this.ensureLogin()) return
      if (!this.commentForm.content) {
        layer.msg('Please input comment')
        return
      }
      layui.http.requestJson('discussyouxiwenzhang/save', 'post', {
        refid: this.id,
        userid: localStorage.getItem('userid'),
        nickname: localStorage.getItem('adminName'),
        content: this.commentForm.content,
        score: this.commentForm.score
      }, function() {
        layer.msg('Comment success')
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
        layer.msg('Please input reply')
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
        layer.msg('Reply success')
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
  vue.id = vue.safeId(layui.http.getParam('id') || '')
  vue.gameName = layui.http.getParam('gameName') || ''
  if (vue.id && /^\d+$/.test(vue.id)) {
    vue.loadByIdWithFallback()
    return
  }
  if (vue.gameName) {
    vue.loadByGameName()
    return
  }
  vue.loadLatestDetail()
})

})();

