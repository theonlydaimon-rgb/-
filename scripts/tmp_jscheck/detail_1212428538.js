
;(()=>{

    var vue = new Vue({
      el: '#app',
      data: {
        swiperList: [{ img: '../../img/banner.jpg' }],
        detail: {},
        baseurl: '',
        titleParam: ''
      },
      methods: {
        stripHtml: function(value) {
          if (!value) return ''
          return String(value)
            .replace(/<[^>]*>/g, ' ')
            .replace(/&nbsp;/g, ' ')
            .replace(/\s+/g, ' ')
            .trim()
        },
        buildSummary: function(value) {
          var text = this.stripHtml(value)
          if (!text) return '鏆傛棤鎽樿'
          var marks = ['銆?, '锛?, '锛?, '.', '!', '?', ';', '锛?]
          var idx = -1
          for (var i = 0; i < marks.length; i++) {
            var current = text.indexOf(marks[i])
            if (current !== -1 && (idx === -1 || current < idx)) {
              idx = current
            }
          }
          if (idx !== -1) return text.substring(0, idx + 1)
          return text.length > 120 ? text.substring(0, 120) + '...' : text
        },
        resolveNewsPicture: function(picture) {
          var p = (picture || '').toString().trim()
          if (!p) {
            p = 'upload/news_picture1.jpg'
          }
          if (/^https?:\/\//i.test(p) || /^data:image\//i.test(p)) {
            return p
          }
          if (p.indexOf('//') === 0) {
            return window.location.protocol + p
          }
          var base = (this.baseurl || '').replace(/\/+$/, '')
          if (p.charAt(0) === '/') {
            return base + p
          }
          if (p.indexOf('upload/') === 0) {
            return base + '/' + p
          }
          if (p.indexOf('/') === -1) {
            return base + '/upload/' + p
          }
          return base + '/' + p
        },
        enhanceContent: function(content) {
          var html = content == null ? '' : String(content)
          html = html.replace(/<img/gi, '<img style="max-width:100%;height:auto;"')
          return html || '<p>鏆傛棤鍐呭</p>'
        },
        applyDetail: function(detail) {
          detail = detail || {}
          if (detail && detail.id) {
            detail.content = this.enhanceContent(detail.content)
          }
          this.detail = detail
        },
        loadDetailFallback: function(http) {
          if (!this.titleParam) {
            this.applyDetail({})
            return
          }
          http.request('news/list', 'get', {
            page: 1,
            limit: 1,
            sort: 'addtime',
            order: 'desc',
            title: this.titleParam
          }, function(res) {
            var data = res && res.data ? res.data : {}
            var list = data.list || []
            if (list.length) {
              vue.applyDetail(list[0])
            } else {
              vue.applyDetail({})
            }
          })
        },
        goBack: function() {
          window.location.href = '../news/list.html'
        }
      }
    })

    layui.use(['carousel', 'http'], function() {
      var carousel = layui.carousel
      var http = layui.http
      var id = http.getParam('id')
      vue.titleParam = decodeURIComponent(http.getParam('title') || '')

      vue.baseurl = http.baseurl

      http.request('config/list', 'get', { page: 1, limit: 5 }, function(res) {
        var rows = res && res.data && res.data.list ? res.data.list : []
        var swiperList = []
        for (var i = 0; i < rows.length; i++) {
          var item = rows[i]
          if (item && item.value) {
            swiperList.push({
              img: http.baseurl + item.value
            })
          }
        }
        if (!swiperList.length) {
          swiperList.push({ img: '../../img/banner.jpg' })
        }
        vue.swiperList = swiperList
        vue.$nextTick(function() {
          carousel.render({
            elem: '#swiper',
            width: '100%',
            height: '250px',
            arrow: 'hover',
            anim: 'fade',
            autoplay: true,
            interval: 3200,
            indicator: 'inside'
          })
        })
      })

      if (id) {
        var detailUrl = 'news/detail/' + id
        if (vue.titleParam) {
          detailUrl += '?title=' + encodeURIComponent(vue.titleParam)
        }
        http.request(detailUrl, 'get', {}, function(res) {
          var detail = res && res.data ? res.data : {}
          if (detail && detail.id) {
            vue.applyDetail(detail)
          } else {
            vue.loadDetailFallback(http)
          }
        })
      } else {
        vue.loadDetailFallback(http)
      }
    })
  
})();

