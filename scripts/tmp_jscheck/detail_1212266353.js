
;(()=>{

var vue = new Vue({
  el: '#app',
  data: {
    baseurl: '',
    gameId: '',
    gameName: '',
    gameType: '',
    selectedGame: null,
    articleList: [],
    articlePage: 1,
    articleLimit: 8,
    articleTotal: 0,
    articleSort: 'fabushijian',
    gameStats: {
      articleCount: 0,
      commentCount: 0,
      avgScore: 0,
      scoreUserCount: 0,
      thumbsupTotal: 0,
      recentClickTotal: 0,
      lastPublishTime: ''
    },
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
      if (first.indexOf('http') === 0) return first
      return this.baseurl + first
    },
    formatDecimal: function(value) {
      var n = Number(value || 0)
      return isNaN(n) ? '0.0' : n.toFixed(1)
    },
    safeId: function(value) {
      if (value === null || value === undefined) return ''
      return String(value)
    },
    articleKey: function(item, index) {
      return this.safeId(item.id) + '_' + (item.youximingcheng || '') + '_' + index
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
    stripHtml: function(text) {
      if (!text) return ''
      return String(text).replace(/<[^>]*>/g, ' ').replace(/&nbsp;/g, ' ').replace(/\s+/g, ' ').trim()
    },
    resolveGame: function() {
      var done = function(game) {
        vue.selectedGame = game
        vue.gameName = game.youximingcheng || vue.gameName
        vue.gameType = game.youxileixing || vue.gameType
        vue.loadGameStats()
        vue.loadArticles(1)
        vue.loadComments()
      }
      if (this.gameId && !/^\d+$/.test(String(this.gameId))) {
        this.resolveGameByName()
        return
      }
      if (this.gameId) {
        layui.http.request('youxiku/detail/' + this.gameId, 'get', {}, function(res) {
          var g = res.data || null
          if (g && g.id) return done(g)
          vue.resolveGameByName()
        })
        return
      }
      this.resolveGameByName()
    },
    resolveGameByName: function() {
      if (!this.gameName) {
        layer.msg('缂哄皯娓告垙鍙傛暟')
        return
      }
      layui.http.request('youxiku/list', 'get', {
        page: 1,
        limit: 1,
        sort: 'id',
        order: 'desc',
        youximingcheng: this.gameName
      }, function(res) {
        var rows = (res.data && res.data.list) ? res.data.list : []
        if (rows.length) {
          vue.gameId = rows[0].id
          vue.selectedGame = rows[0]
          vue.gameType = rows[0].youxileixing || ''
          vue.loadGameStats()
          vue.loadArticles(1)
          vue.loadComments()
          return
        }
        // fallback from article table
        layui.http.request('youxiwenzhang/list', 'get', {
          page: 1,
          limit: 1,
          sort: 'id',
          order: 'desc',
          youximingcheng: vue.gameName
        }, function(r2) {
          var rs = (r2.data && r2.data.list) ? r2.data.list : []
          if (!rs.length) {
            layer.msg('鏈壘鍒拌娓告垙')
            return
          }
          var a = rs[0]
          vue.selectedGame = {
            id: 'a_' + a.id,
            youximingcheng: a.youximingcheng || '',
            youxileixing: a.youxileixing || '',
            pingtai: '',
            changshang: a.faxingshang || '',
            fengmian: a.youxifengmian || '',
            jianjie: vue.stripHtml(a.youxigonglve || ''),
            sourceUrl: a.laiyuanlianjie || ''
          }
          vue.gameType = a.youxileixing || ''
          vue.loadGameStats()
          vue.loadArticles(1)
          vue.loadComments()
        })
      })
    },
    loadGameStats: function() {
      if (!this.selectedGame) return
      var params = { youximingcheng: this.selectedGame.youximingcheng }
      if (this.gameType) params.youxileixing = this.gameType
      layui.http.request('youxiwenzhang/gameSummary', 'get', params, function(res) {
        var s = res.data || {}
        vue.gameStats = {
          articleCount: s.articleCount || 0,
          commentCount: s.commentCount || 0,
          avgScore: s.avgScore || 0,
          scoreUserCount: s.scoreUserCount || 0,
          thumbsupTotal: s.thumbsupTotal || 0,
          recentClickTotal: s.recentClickTotal || 0,
          lastPublishTime: s.lastPublishTime || ''
        }
      })
    },
    loadArticles: function(page) {
      if (!this.selectedGame) return
      this.articlePage = page || 1
      var params = {
        page: this.articlePage,
        limit: this.articleLimit,
        sort: this.articleSort,
        order: 'desc',
        youximingcheng: this.selectedGame.youximingcheng
      }
      if (this.gameType) params.youxileixing = this.gameType
      layui.http.request('youxiwenzhang/feed', 'get', params, function(res) {
        var data = res.data || {}
        vue.articleList = vue.uniqueByStableKey(data.list || [], function(item, index) {
          return vue.safeId(item.id) + '|' + (item.youximingcheng || '') + '|' + index
        })
        vue.articleTotal = data.total || 0
        vue.renderPager()
      })
    },
    renderPager: function() {
      if (this.articleTotal <= this.articleLimit) return
      layui.laypage.render({
        elem: 'pager',
        count: this.articleTotal,
        limit: this.articleLimit,
        curr: this.articlePage,
        layout: ['prev', 'page', 'next'],
        jump: function(obj, first) {
          if (!first) vue.loadArticles(obj.curr)
        }
      })
    },
    openArticle: function(item) {
      this.jump('../youxiwenzhang/article.html?id=' + encodeURIComponent(item.id))
    },
    openSource: function() {
      if (!this.selectedGame || !this.selectedGame.sourceUrl) return
      window.open(this.selectedGame.sourceUrl, '_blank')
    },
    loadComments: function() {
      if (!this.selectedGame) return
      layui.http.request('discussyouxiwenzhang/threadByGame', 'get', {
        youximingcheng: this.selectedGame.youximingcheng,
        youxileixing: this.gameType,
        replyLimit: 2
      }, function(res) {
        vue.comments = vue.uniqueByStableKey(res.list || [], function(item, index) {
          return vue.safeId(item.id) + '|' + vue.safeId(item.refid) + '|' + index
        })
      })
    },
    submitComment: function() {
      if (!this.ensureLogin()) return
      if (!this.commentForm.content) {
        layer.msg('璇疯緭鍏ヨ瘎璁哄唴瀹?)
        return
      }
      if (!this.articleList.length) {
        layer.msg('璇ユ父鎴忔殏鏃犳枃绔狅紝鏃犳硶鎻愪氦璇勮')
        return
      }
      var refId = this.articleList[0].id
      layui.http.requestJson('discussyouxiwenzhang/save', 'post', {
        refid: refId,
        userid: localStorage.getItem('userid'),
        nickname: localStorage.getItem('adminName'),
        content: this.commentForm.content,
        score: this.commentForm.score
      }, function() {
        layer.msg('璇勮鎴愬姛')
        vue.commentForm.content = ''
        vue.commentForm.score = 0
        vue.loadGameStats()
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
        item.replies = vue.uniqueByStableKey(res.list || [], function(reply, index) {
          return vue.safeId(reply.id) + '|' + index
        })
        vue.$set(vue.replyExpanded, item.id, true)
      })
    },
    uniqueByStableKey: function(list, keyBuilder) {
      var seen = {}
      var result = []
      for (var i = 0; i < list.length; i++) {
        var key = keyBuilder(list[i], i)
        if (seen[key]) continue
        seen[key] = true
        result.push(list[i])
      }
      return result
    },
    collapseReplies: function(commentId) {
      vue.$set(vue.replyExpanded, commentId, false)
      vue.loadComments()
    }
  }
})

layui.use(['http', 'laypage'], function() {
  vue.baseurl = layui.http.baseurl
  vue.gameId = layui.http.getParam('gameId') || ''
  vue.gameName = layui.http.getParam('gameName') || layui.http.getParam('youximingcheng') || ''
  vue.resolveGame()
})

})();

