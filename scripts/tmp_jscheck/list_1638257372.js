
;(()=>{

var vue = new Vue({
  el: '#app',
  data: {
    baseurl: '',
    gameList: [],
    filteredGames: [],
    typeOptions: [],
    filters: {
      keyword: '',
      type: ''
    }
  },
  methods: {
    jump: function(url) { jump(url) },
    formatImage: function(value) {
      if (!value) return ''
      var first = String(value).split(',')[0]
      return first.indexOf('http') === 0 ? first : this.baseurl + first
    },
    stripHtml: function(text) {
      if (!text) return ''
      return String(text).replace(/<[^>]*>/g, ' ').replace(/&nbsp;/g, ' ').replace(/\s+/g, ' ').trim()
    },
    brief: function(text) {
      var s = this.stripHtml(text)
      if (!s) return '暂无简介'
      return s.length > 48 ? (s.substring(0, 48) + '...') : s
    },
    normalizeGame: function(raw) {
      return {
        id: this.safeId(raw.id),
        sourceType: 'game',
        articleId: '',
        youximingcheng: raw.youximingcheng || '',
        youxileixing: raw.youxileixing || '',
        pingtai: raw.pingtai || '',
        changshang: raw.changshang || '',
        fengmian: raw.fengmian || raw.youxifengmian || '',
        jianjie: raw.jianjie || '',
        sourceSite: raw.sourceSite || raw.laiyuanwangzhan || '',
        sourceUrl: raw.sourceUrl || raw.laiyuanlianjie || ''
      }
    },
    safeId: function(value) {
      if (value === null || value === undefined) return ''
      return String(value)
    },
    gameKey: function(item, index) {
      var name = (item.youximingcheng || '').trim()
      var type = (item.youxileixing || '').trim()
      var source = item.sourceType || 'game'
      return source + '_' + name + '_' + type + '_' + index
    },
    uniqueGames: function(rows) {
      var map = {}
      var list = []
      for (var i = 0; i < rows.length; i++) {
        var game = this.normalizeGame(rows[i])
        var key = ((game.youximingcheng || '').trim() + '|' + (game.youxileixing || '').trim()).toLowerCase()
        if (!key || map[key]) continue
        map[key] = true
        list.push(game)
      }
      return list
    },
    refreshTypeOptions: function() {
      var typeMap = {}
      for (var i = 0; i < this.gameList.length; i++) {
        var t = (this.gameList[i].youxileixing || '').trim()
        if (t) typeMap[t] = true
      }
      this.typeOptions = Object.keys(typeMap).sort()
    },
    applyFilters: function() {
      var keyword = (this.filters.keyword || '').toLowerCase()
      var type = this.filters.type || ''
      this.filteredGames = this.gameList.filter(function(g) {
        var okKeyword = !keyword || (g.youximingcheng || '').toLowerCase().indexOf(keyword) !== -1
        var okType = !type || g.youxileixing === type
        return okKeyword && okType
      })
    },
    resetFilters: function() {
      this.filters.keyword = ''
      this.filters.type = ''
      this.applyFilters()
    },
    loadGamesFromArticles: function() {
      layui.http.request('youxiwenzhang/list', 'get', {
        page: 1,
        limit: 500,
        sort: 'id',
        order: 'desc'
      }, function(res) {
        var rows = (res.data && res.data.list) ? res.data.list : []
        var uniqueMap = {}
        for (var i = 0; i < rows.length; i++) {
          var r = rows[i]
          var key = (r.youximingcheng || '').trim()
          if (!key || uniqueMap[key]) continue
          uniqueMap[key] = {
            id: 'a_' + vue.safeId(r.id),
            sourceType: 'article',
            articleId: vue.safeId(r.id),
            youximingcheng: r.youximingcheng,
            youxileixing: r.youxileixing || '',
            pingtai: '',
            changshang: r.faxingshang || '',
            fengmian: r.youxifengmian || '',
            jianjie: vue.stripHtml(r.youxigonglve || ''),
            sourceSite: r.laiyuanwangzhan || '',
            sourceUrl: r.laiyuanlianjie || ''
          }
        }
        vue.gameList = Object.keys(uniqueMap).map(function(k) { return uniqueMap[k] })
        vue.refreshTypeOptions()
        vue.applyFilters()
      })
    },
    loadGames: function() {
      layui.http.request('youxiku/list', 'get', {
        page: 1,
        limit: 500,
        sort: 'id',
        order: 'desc'
      }, function(res) {
        var rows = (res.data && res.data.list) ? res.data.list : []
        if (rows.length) {
          vue.gameList = vue.uniqueGames(rows)
          vue.refreshTypeOptions()
          vue.applyFilters()
          return
        }
        vue.loadGamesFromArticles()
      })
    },
    openGameDetail: function(game) {
      if (!game) return
      var gid = encodeURIComponent(game.id || '')
      var gname = encodeURIComponent(game.youximingcheng || '')
      this.jump('../youxiwenzhang/detail.html?gameId=' + gid + '&gameName=' + gname)
    }
  }
})

layui.use(['http'], function() {
  vue.baseurl = layui.http.baseurl
  vue.loadGames()
})

})();

