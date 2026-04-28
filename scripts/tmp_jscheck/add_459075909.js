
;(()=>{

			var jquery = $;
			
			var vue = new Vue({
				el: '#app',
				data: {
					// 杞挱鍥?
					swiperList: [{
						img: '../../img/banner.jpg'
					}],
					dataList: [],
					baseurl:'',
      					ro:{
				        name : false,
				        value : false,
              				},
                    detail: {
                        name: '',
                        value: '',
                    },
					centerMenu: centerMenu
				},
				updated: function() {
					layui.form.render('select', 'myForm');
				},
                computed: {



                },
				methods: {
					jump(url) {
						jump(url)
					}
				}
			})


			layui.use(['layer', 'element', 'carousel', 'http', 'jquery', 'form', 'upload', 'laydate','tinymce'], function() {
				var layer = layui.layer;
				var element = layui.element;
				var carousel = layui.carousel;
				var http = layui.http;
				var jquery = layui.jquery;
				var form = layui.form;
				var upload = layui.upload;
				var laydate = layui.laydate;
                var tinymce = layui.tinymce;
				vue.baseurl = http.baseurl;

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
						// 杞挱鍥?
						vue.$nextTick(() => {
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

				// 涓婁紶鍥剧墖
				var valueUpload = upload.render({
					//缁戝畾鍏冪礌
					elem: '#valueUpload',
					//涓婁紶鎺ュ彛
					url: http.baseurl + 'file/upload',
					// 璇锋眰澶?
					headers: {
						Token: localStorage.getItem('Token')
					},
					// 鍏佽涓婁紶鏃舵牎楠岀殑鏂囦欢绫诲瀷
					accept: 'images',
					before: function() {
						//loading灞?
						var index = layer.load(1, {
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
							jquery('#value').val(url);
							jquery('#valueImg').attr('src', url)
                            vue.detail.value = url;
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
				

                // 璺ㄨ〃
                if(http.getParam('corss')){
					var obj = JSON.parse(localStorage.getItem('crossObj'));
					for (var o in obj){
					if(o=='name'){
          	                                vue.detail[o] = obj[o];
						vue.ro.name = true;
						continue;
                                        }
					if(o=='value'){
          	                                vue.detail[o] = obj[o];
						vue.ro.value = true;
						continue;
                                        }
                                        }
				}
				

		// 鎻愪氦
		form.on('submit(*)', function(data) {
			data = data.field;
                    // 鏁版嵁鏍￠獙
                    if(!data.name){
                        layer.msg('鍚嶇О涓嶈兘涓虹┖', {
				time: 2000,
				icon: 5
			});
                        return false
                    }

					// 璺ㄨ〃璁＄畻鍒ゆ柇
					
                    // 姣旇緝澶у皬

		//鏇存柊璺ㄨ〃灞炴€?
	       var crossuserid;
	       var crossrefid;
	       var crossoptnum;
		if(http.getParam('corss')){
			var statusColumnName = localStorage.getItem('statusColumnName');
			var statusColumnValue = localStorage.getItem('statusColumnValue');
			if(statusColumnName!='') {
				var obj = JSON.parse(localStorage.getItem('crossObj'));
				if(!statusColumnName.startsWith("[")) {
					for (var o in obj){
						if(o==statusColumnName){
							obj[o] = statusColumnValue;
						}
					}
					var table = localStorage.getItem('crossTable');
					http.requestJson(`${table}/update`,'post',obj,(res)=>{});
				} else {
				       crossuserid=Number(localStorage.getItem('userid'));
				       crossrefid=obj['id'];
				       crossoptnum=localStorage.getItem('statusColumnName');
				       crossoptnum=crossoptnum.replace(/\[/,"").replace(/\]/,"");
				}
			}
		}			
			if(crossrefid && crossuserid) {
				data.crossuserid=crossuserid;
				data.crossrefid=crossrefid;
				http.request('config/list', 'get', {
					page: 1,
					limit: 10,
					crossuserid:crossuserid,
					crossrefid:crossrefid,
				}, function(res) {
                    if(res.data.total>=crossoptnum) {
						layer.msg(localStorage.getItem('tips'), {
							time: 2000,
							icon: 6
						})
                         return false;
                    } else {
                        // 璺ㄨ〃璁＄畻


						// 鎻愪氦鏁版嵁
						http.requestJson('config' + '/add', 'post', data, function(res) {
							layer.msg('鎻愪氦鎴愬姛', {
								time: 2000,
								icon: 6
							}, function() {
								back();
							});
						 });
					}
				});
			} else {
                // 璺ㄨ〃璁＄畻
				// 鎻愪氦鏁版嵁
				http.requestJson('config' + '/add', 'post', data, function(res) {
					layer.msg('鎻愪氦鎴愬姛', {
						time: 2000,
						icon: 6
					}, function() {
						back();
					});
				 });
			}

				return false
			});

		});
		
})();

