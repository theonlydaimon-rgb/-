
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
				        youximingcheng : false,
				        youxileixing : false,
				        youxifengmian : false,
				        biaoqian : false,
				        faxingshang : false,
				        youxishipin : false,
				        fabushijian : false,
				        youxigonglve : false,
				        yonghuming : false,
				        nicheng : false,
				        sfsh : false,
				        shhf : false,
				        thumbsupnum : false,
				        crazilynum : false,
				        clicktime : false,
              				},
                    detail: {
                        youximingcheng: '',
                        youxileixing: '',
                        youxifengmian: '',
                        biaoqian: '',
                        faxingshang: '',
                        youxishipin: '',
                        fabushijian: '',
                        youxigonglve: '',
                        yonghuming: '',
                        nicheng: '',
                        sfsh: '',
                        shhf: '',
                        thumbsupnum: '',
                        crazilynum: '',
                        clicktime: '',
                    },
					youxileixing: [],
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

				http.request(`option/youxileixing/youxileixing`,'get',{},(res)=>{
					vue.youxileixing = res.data
				});
				// 涓婁紶鍥剧墖
				var youxifengmianUpload = upload.render({
					//缁戝畾鍏冪礌
					elem: '#youxifengmianUpload',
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
							jquery('#youxifengmian').val(url);
							jquery('#youxifengmianImg').attr('src', url)
                            vue.detail.youxifengmian = url;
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
                var youxishipinUpload = upload.render({
					//缁戝畾鍏冪礌
					elem: '#youxishipinUpload',
					//涓婁紶鎺ュ彛
					url: http.baseurl + 'file/upload',
					// 璇锋眰澶?
					headers: {
						Token: localStorage.getItem('Token')
					},
					// 鍏佽涓婁紶鏃舵牎楠岀殑鏂囦欢绫诲瀷
					accept: 'video',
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
							jquery('#youxishipin').val(url);
                            vue.detail.youxishipin = url;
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
				jquery('#fabushijian').val(getCurDateTime());
				laydate.render({
					elem: '#fabushijian',
					type: 'datetime'
				});
                var edit = tinymce.render({
                    elem: "#youxigonglve",
                    height: 600,
                    images_upload_handler: function(blobInfo, succFun, failFun) {
                        var xhr, formData;
                        var file = blobInfo.blob(); //杞寲涓烘槗浜庣悊瑙ｇ殑file瀵硅薄
                        xhr = new XMLHttpRequest();
                        xhr.withCredentials = false;
                        xhr.open('POST', http.baseurl + 'file/upload');
                        xhr.setRequestHeader("Token", localStorage.getItem('Token')); //璁剧疆璇锋眰澶?
                        xhr.onload = function() {
                            var json;
                            if (xhr.status != 200) {
                                failFun('HTTP Error: ' + xhr.status);
                                return;
                            }
                            json = JSON.parse(xhr.responseText);
                            if (!json || typeof json.file != 'string') {
                                failFun('Invalid JSON: ' + xhr.responseText);
                                return;
                            }
                            succFun(http.baseurl + 'upload/' + json.file);
                        };
                        formData = new FormData();
                        formData.append('file', file, file.name); //姝ゅ涓庢簮鏂囨。涓嶄竴鏍?
                        xhr.send(formData);
                    }
                }, (opt) => {

                });
				laydate.render({
					elem: '#clicktime',
					type: 'datetime'
				});
				
                // session鐙彇
				let table = localStorage.getItem("userTable");
				http.request(`${table}/session`, 'get', {}, function(data) {
					// 琛ㄥ崟璧嬪€?
					//form.val("myForm", data.data);
					data = data.data
					for (var key in data){
					vue.ro.fabushijian = true;
					if(key=='yonghuming'){
						vue.detail[`yonghuming`] = data[`${key}`]
						vue.ro.yonghuming = true;
						continue;
                    }
					if(key=='nicheng'){
						vue.detail[`nicheng`] = data[`${key}`]
						vue.ro.nicheng = true;
						continue;
                    }
                                        }
				});

                // 璺ㄨ〃
                if(http.getParam('corss')){
					var obj = JSON.parse(localStorage.getItem('crossObj'));
					for (var o in obj){
					if(o=='youximingcheng'){
          	                                vue.detail[o] = obj[o];
						vue.ro.youximingcheng = true;
						continue;
                                        }
					if(o=='youxileixing'){
          	                                vue.detail[o] = obj[o];
						vue.ro.youxileixing = true;
						continue;
                                        }
					if(o=='youxifengmian'){
          	                                vue.detail[o] = obj[o];
						vue.ro.youxifengmian = true;
						continue;
                                        }
					if(o=='biaoqian'){
          	                                vue.detail[o] = obj[o];
						vue.ro.biaoqian = true;
						continue;
                                        }
					if(o=='faxingshang'){
          	                                vue.detail[o] = obj[o];
						vue.ro.faxingshang = true;
						continue;
                                        }
					if(o=='youxishipin'){
          	                                vue.detail[o] = obj[o];
						vue.ro.youxishipin = true;
						continue;
                                        }
					if(o=='fabushijian'){
          	                                vue.detail[o] = obj[o];
						vue.ro.fabushijian = true;
						jquery('#fabushijian').val(obj[o]);						
						continue;
                                        }
					if(o=='youxigonglve'){
          	                                vue.detail[o] = obj[o];
						vue.ro.youxigonglve = true;
						continue;
                                        }
					if(o=='yonghuming'){
          	                                vue.detail[o] = obj[o];
						vue.ro.yonghuming = true;
						continue;
                                        }
					if(o=='nicheng'){
          	                                vue.detail[o] = obj[o];
						vue.ro.nicheng = true;
						continue;
                                        }
					if(o=='thumbsupnum'){
          	                                vue.detail[o] = obj[o];
						vue.ro.thumbsupnum = true;
						continue;
                                        }
					if(o=='crazilynum'){
          	                                vue.detail[o] = obj[o];
						vue.ro.crazilynum = true;
						continue;
                                        }
					if(o=='clicktime'){
          	                                vue.detail[o] = obj[o];
						vue.ro.clicktime = true;
						jquery('#clicktime').val(obj[o]);						
						continue;
                                        }
                                        }
				}
				

		// 鎻愪氦
		form.on('submit(*)', function(data) {
			data = data.field;
                    // 鏁版嵁鏍￠獙
                    if(!data.youximingcheng){
                        layer.msg('娓告垙鍚嶇О涓嶈兘涓虹┖', {
				time: 2000,
				icon: 5
			});
                        return false
                    }
                    if(!data.youxileixing){
                        layer.msg('娓告垙绫诲瀷涓嶈兘涓虹┖', {
				time: 2000,
				icon: 5
			});
                        return false
                    }
                    if(!data.youxifengmian){
                        layer.msg('娓告垙灏侀潰涓嶈兘涓虹┖', {
				time: 2000,
				icon: 5
			});
                        return false
                    }
                    if(!data.biaoqian){
                        layer.msg('鏍囩涓嶈兘涓虹┖', {
				time: 2000,
				icon: 5
			});
                        return false
                    }
			var youxigonglve = tinymce.get('#youxigonglve').getContent()
			data.youxigonglve = youxigonglve;
                    if(!isIntNumer(data.thumbsupnum)){
                        layer.msg('璧炲簲杈撳叆鏁存暟', {
				time: 2000,
				icon: 5
			});
                        return false
                    }
                    if(!isIntNumer(data.crazilynum)){
                        layer.msg('韪╁簲杈撳叆鏁存暟', {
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
				http.request('youxiwenzhang/list', 'get', {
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
						http.requestJson('youxiwenzhang' + '/add', 'post', data, function(res) {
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
				http.requestJson('youxiwenzhang' + '/add', 'post', data, function(res) {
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

