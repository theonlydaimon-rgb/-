
;(()=>{

			var vue = new Vue({
				el: '#app',
				data: {
					// 杞挱鍥?					swiperList: [],
					xingbie: [],
					centerMenu: centerMenu
				},
                updated: function() {
					layui.form.render(null, 'myForm');
				},
				methods: {
					jump(url) {
						jump(url)
					},
					logout(){
						localStorage.removeItem('Token');
						localStorage.removeItem('role');
						localStorage.removeItem('sessionTable');
						localStorage.removeItem('adminName');
						localStorage.removeItem('userid');
						localStorage.removeItem('vip');
						localStorage.removeItem('userTable');
						localStorage.removeItem('iframeUrl');
						window.parent.location.href = '../login/login.html';
					}
				}
			})

			layui.use(['layer', 'element', 'carousel', 'http', 'jquery', 'form', 'upload', 'laydate'], function() {
				var layer = layui.layer;
				var element = layui.element;
				var carousel = layui.carousel;
				var http = layui.http;
				var jquery = layui.jquery;
				var form = layui.form;
				var upload = layui.upload;
				var laydate = layui.laydate;
				vue.baseurl = http.baseurl;

      // 鑾峰彇杞挱鍥?鏁版嵁
      http.request('config/list', 'get', {
        page: 1,
        limit: 5
      }, function(res) {
        if (res.data.list.length > 0) {
          let swiperList = [];
          res.data.list.forEach(element => {
            if (element.value != null) {
              swiperList.push({
                img: http.baseurl+element.value
              });
            }
          });
                  vue.swiperList = swiperList;
                  vue.$nextTick(() => {
                    carousel.render({
                        elem: '#test1',
                                width: '100%',
                        height: '250px',
                        arrow: 'hover',
                        anim: 'default',
                        autoplay: 'true',
                        interval: '3000',
                        indicator: 'none'
                    });
                  })
          // vue.$nextTick(()=>{
          //   window.xznSlide();
          // });
        }
      });
				// 鍏呭€?				jquery('#btn-recharge').click(function(e) {
					layer.open({
						type: 2,
						title: '鐢ㄦ埛鍏呭€?,
						area: ['900px', '600px'],
						content: '../shop-recharge/recharge.html'
					});
				});
				// 浼氬憳璐拱
				jquery('#btn-buyvip').click(function(e) {
					layer.open({
						type: 2,
						title: '浼氬憳璐拱',
						area: ['900px', '600px'],
						content: '../shop-recharge/buyvip.html'
					});
				});

				// 鑾峰彇杞挱鍥?鏁版嵁
				http.request('config/list', 'get', {
					page: 1,
					limit: 5
				}, function(res) {
					if (res.data.list.length > 0) {
						var swiperItemHtml = '';
						for (let item of res.data.list) {
							if (item.name.indexOf('picture') >= 0 && item.value && item.value != "" && item.value != null) {
								swiperItemHtml +=
									'<div>' +
									'<img style="width: 100%;height: 100%;object-fit:cover;" class="swiper-item" src="' + http.baseurl+item.value + '">' +
									'</div>';
							}
						}
						jquery('#swiper-item').html(swiperItemHtml);
						// 杞挱鍥?						vue.$nextTick(() => {
						  carousel.render({
						  	elem: '#swiper',
							width: '100%',
						  	height: '250px',
						  	arrow: 'hover',
						  	anim: 'default',
						  	autoplay: 'true',
						  	interval: '3000',
						  	indicator: 'none'
						  });

						})
						// carousel.render({
						// 	elem: '#swiper',
						// 	width: swiper.width,height:swiper.height,
						// 	arrow: swiper.arrow,
						// 	anim: swiper.anim,
						// 	interval: swiper.interval,
						// 	indicator: "none"
						// });
					}
				});

				vue.xingbie = '鐢?濂?.split(',')
				// 涓婁紶鍥剧墖
				var touxiangUpload = upload.render({
					//缁戝畾鍏冪礌
					elem: '#touxiangUpload',
					//涓婁紶鎺ュ彛
					url: http.baseurl + 'file/upload',
					// 璇锋眰澶?					headers: {
						Token: localStorage.getItem('Token')
					},
					// 鍏佽涓婁紶鏃舵牎楠岀殑鏂囦欢绫诲瀷
					accept: 'images',
					before: function() {
						//loading灞?						var index = layer.load(1, {
							shade: [0.1, '#fff'] //0.1閫忔槑搴︾殑鐧借壊鑳屾櫙
						});
					},
					// 涓婁紶鎴愬姛
					done: function(res) {
						console.log(res);
						layer.closeAll();
						if (res.code == 0) {
							layer.msg("涓婁紶鎴愬姛", {
								time: 2000,
								icon: 6
							})
							var url = 'upload/' + res.file;
							jquery('#touxiang').val(url);
							jquery('#touxiangImg').attr('src', http.baseurl+url)
						} else {
							layer.msg(res.msg, {
								time: 2000,
								icon: 5
							})
						}
					},
					//璇锋眰寮傚父鍥炶皟
					error: function() {
						layer.closeAll();
						layer.msg("璇锋眰鎺ュ彛寮傚父", {
							time: 2000,
							icon: 5
						})
					}
				});

				// 鏌ヨ鐢ㄦ埛淇℃伅
				let table = localStorage.getItem("userTable");

				if(!table){
					layer.msg('璇峰厛鐧诲綍', {
						time: 2000,
						icon: 5
					}, function() {
						window.parent.location.href = '../login/login.html';
					});
				}


				http.request(`${table}/session`, 'get', {}, function(data) {
					// 琛ㄥ崟璧嬪€?					form.val("myForm", data.data);
					// 鍥剧墖璧嬪€?					jquery("#touxiangImg").attr("src", http.baseurl+data.data.touxiang);
				});

				// 鎻愪氦琛ㄥ崟
				form.on('submit(*)', function(data) {
					data = data.field;
					if(!data.yonghuming){
						layer.msg('鐢ㄦ埛鍚嶄笉鑳戒负绌?, {
														time: 2000,
														icon: 5
												});
						return false
					}
					if(!data.mima){
						layer.msg('瀵嗙爜涓嶈兘涓虹┖', {
														time: 2000,
														icon: 5
												});
						return false
					}
					if(!data.nicheng){
						layer.msg('鏄电О涓嶈兘涓虹┖', {
														time: 2000,
														icon: 5
												});
						return false
					}
					if(!isEmail(data.youxiang)){
						layer.msg('閭搴旇緭鍏ラ偖绠辨牸寮?, {
														time: 2000,
														icon: 5
												});
						return false
					}
					if(!isMobile(data.shouji)){
						layer.msg('鎵嬫満搴旇緭鍏ユ墜鏈烘牸寮?, {
														time: 2000,
														icon: 5
												});
						return false
					}
					http.requestJson(table + '/update', 'post', data, function(res) {
						layer.msg('淇敼鎴愬姛', {
							time: 2000,
							icon: 6
						}, function() {
							window.location.reload();
						});
					});
					return false
				});

			});
		
})();

