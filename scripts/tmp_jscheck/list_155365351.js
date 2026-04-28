
;(()=>{

    var vue = new Vue({
      el: '#app',
      data: {
        swiperList: [],
        dataList: [],
        baseurl: '',
        total: 0,
        limit: 10,
        keyword: ''
      },
      methods: {
        jump: function(url) {
          jump(url)
        },
        openDetail: function(item) {
          if (!item) return
          var id = item.id == null ? '' : encodeURIComponent(String(item.id))
          var title = item.title == null ? '' : encodeURIComponent(String(item.title))
          this.jump('../news/detail.html?id=' + id + '&title=' + title)
        },
        stripHtml: function(val) {
          if (!val) return ''
          return String(val)
            .replace(/<[^>]*>/g, ' ')
            .replace(/&nbsp;/g, ' ')
            .replace(/\s+/g, ' ')
            .trim()
        },
        firstSentence: function(val) {
          var text = this.stripHtml(val)
          if (!text) return '鏆傛棤姝ｆ枃鎽樿'
          var marks = ['銆?, '锛?, '锛?, '.', '!', '?', ';', '锛?]
          var index = -1
          for (var i = 0; i < marks.length; i++) {
            var current = text.indexOf(marks[i])
            if (current !== -1 && (index === -1 || current < index)) {
              index = current
            }
          }
          if (index !== -1) {
            return text.substring(0, index + 1)
          }
          return text.length > 86 ? text.substring(0, 86) + '...' : text
        },
        resolveNewsPicture: function(picture) {
          var p = (picture || '').toString().trim();
          if (!p) {
            p = 'upload/news_picture1.jpg';
          }
          if (/^https?:\/\//i.test(p) || /^data:image\//i.test(p)) {
            return p;
          }
          if (p.indexOf('//') === 0) {
            return window.location.protocol + p;
          }
          var base = (this.baseurl || '').replace(/\/+$/, '');
          if (p.charAt(0) === '/') {
            return base + p;
          }
          if (p.indexOf('upload/') === 0) {
            return base + '/' + p;
          }
          if (p.indexOf('/') === -1) {
            return base + '/upload/' + p;
          }
          return base + '/' + p;
        }
      }
    });

    layui.use(['layer', 'carousel', 'laypage', 'http', 'jquery'], function() {
      var carousel = layui.carousel;
      var laypage = layui.laypage;
      var http = layui.http;
      var jquery = layui.jquery;

      vue.baseurl = http.baseurl;

      http.request('config/list', 'get', {
        page: 1,
        limit: 5
      }, function(res) {
        var rows = res && res.data && res.data.list ? res.data.list : [];
        var swiperList = [];
        rows.forEach(function(item) {
          if (item && item.value) {
            swiperList.push({
              img: http.baseurl + item.value
            });
          }
        });
        if (!swiperList.length) {
          swiperList.push({ img: '../../img/banner.jpg' });
        }
        vue.swiperList = swiperList;
        vue.$nextTick(function() {
          carousel.render({
            elem: '#hero-swiper',
            width: '100%',
            height: '312px',
            arrow: 'hover',
            anim: 'fade',
            autoplay: true,
            interval: 3200,
            indicator: 'inside'
          });
        });
      });

      function loadPage(page) {
        http.request('news/list', 'get', {
          page: page || 1,
          limit: vue.limit,
          sort: 'addtime',
          order: 'desc',
          title: '%' + (vue.keyword || '') + '%'
        }, function(res) {
          var data = res && res.data ? res.data : {};
          vue.dataList = data.list || [];
          vue.total = data.total || 0;
          laypage.render({
            elem: 'pager',
            count: vue.total,
            limit: vue.limit,
            curr: page || 1,
            groups: 5,
            layout: ['prev', 'page', 'next'],
            theme: '#BFA457',
            jump: function(obj, first) {
              if (!first) {
                loadPage(obj.curr);
              }
            }
          });
        });
      }

      jquery('#btn-search').click(function() {
        vue.keyword = jquery('#title').val() || '';
        loadPage(1);
      });

      loadPage(1);
    });
  
})();

