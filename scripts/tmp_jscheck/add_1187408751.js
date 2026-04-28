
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
				        username : false,
				        password : false,
				        role : false,
              				},
                    detail: {
                        username: '',
                        password: '',
                        role: '',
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

				

                // 璺ㄨ〃
                if(http.getParam('corss')){
					var obj = JSON.parse(localStorage.getItem('crossObj'));
					for (var o in obj){
					if(o=='username'){
          	                                vue.detail[o] = obj[o];
						vue.ro.username = true;
						continue;
                                        }
					if(o=='password'){
          	                                vue.detail[o] = obj[o];
						vue.ro.password = true;
						continue;
                                        }
					if(o=='role'){
          	                                vue.detail[o] = obj[o];
						vue.ro.role = true;
						continue;
                                        }
                                        }
				}
				

		// 鎻愪氦
		form.on('submit(*)', function(data) {
			data = data.field;
                    // 鏁版嵁鏍￠獙
                    if(!data.username){
                        layer.msg('鐢ㄦ埛鍚嶄笉鑳戒负绌?, {
				time: 2000,
				icon: 5
			});
                        return false
                    }
                    if(!data.password){
                        layer.msg('瀵嗙爜涓嶈兘涓虹┖', {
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
				http.request('users/list', 'get', {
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
						http.requestJson('users' + '/add', 'post', data, function(res) {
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
				http.requestJson('users' + '/add', 'post', data, function(res) {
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

