
;(()=>{

		var vue = new Vue({
			el: '#app',
			data: {
				// 杞挱鍥?				swiperList: [],
				// 鏁版嵁璇︽儏
				detail: {
					id: 0
				},
				// 鍟嗗搧鏍囬
				title: '',
				// 鍊掕鏃?				count: 0,
				// 鍔犲叆璐墿杞︽暟閲?				buynumber: 1,
				// 褰撳墠璇︽儏椤佃〃
				detailTable: 'yonghu',
				baseurl: '',
				// 璇勮鍒楄〃
				dataList: [],
				// 閫夊骇搴т綅鍒楄〃
				numberList: []
			},
			// 鍊掕鏃舵晥鏋?			computed: {
				SecondToDate: function() {
					var time = this.count;
					if (null != time && "" != time) {
						if (time > 60 && time < 60 * 60) {
							time =
								parseInt(time / 60.0) +
								"鍒嗛挓" +
								parseInt((parseFloat(time / 60.0) - parseInt(time / 60.0)) * 60) +
								"绉?;
						} else if (time >= 60 * 60 && time < 60 * 60 * 24) {
							time =
								parseInt(time / 3600.0) +
								"灏忔椂" +
								parseInt(
									(parseFloat(time / 3600.0) - parseInt(time / 3600.0)) * 60
								) +
								"鍒嗛挓" +
								parseInt(
									(parseFloat(
											(parseFloat(time / 3600.0) - parseInt(time / 3600.0)) * 60
										) -
										parseInt(
											(parseFloat(time / 3600.0) - parseInt(time / 3600.0)) * 60
										)) *
									60
								) +
								"绉?;
						} else if (time >= 60 * 60 * 24) {
							time =
								parseInt(time / 3600.0 / 24) +
								"澶? +
								parseInt(
									(parseFloat(time / 3600.0 / 24) - parseInt(time / 3600.0 / 24)) *
									24
								) +
								"灏忔椂" +
								parseInt(
									(parseFloat(time / 3600.0) - parseInt(time / 3600.0)) * 60
								) +
								"鍒嗛挓" +
								parseInt(
									(parseFloat(
											(parseFloat(time / 3600.0) - parseInt(time / 3600.0)) * 60
										) -
										parseInt(
											(parseFloat(time / 3600.0) - parseInt(time / 3600.0)) * 60
										)) *
									60
								) +
								"绉?;
						} else {
							time = parseInt(time) + "绉?;
						}
					}
					return time;
				}
			},
			//  娓呴櫎瀹氭椂鍣?			destroyed: function() {
				window.clearInterval(this.inter);
			},
			methods: {
				jump(url) {
					jump(url)
				},
				isAuth(tablename, button) {
					return isFrontAuth(tablename, button)
				},
				// 鍊掕鏃跺垵濮嬪寲
				countDown() {
					let reversetime = new Date(this.detail.reversetime).getTime()
					let now = new Date().getTime();
					let count = reversetime - now;
					if (count > 0) {
						this.count = count / 1000
						var _this = this;
						this.inter = window.setInterval(function() {
							_this.count = _this.count - 1;
							if (_this.count < 0) {
								window.clearInterval(_this.inter);
								layer.msg("娲诲姩宸茬粨鏉?, {
									time: 2000,
									icon: 5
								})
							}
						}, 1000);
					}
				},
				
				// 涓嬭浇鏂囦欢
				downFile(url) {
					var download = $("#download");
					download.append(
						"<a id=\"down\" href=\"aaaa.txt\" target=\"_blank\" download=\"aaaa.txt\" style=\"display:none\">涓嬭浇璇ユ枃浠?/a>");
					console.log(download);
					$("#down")[0].click();
				},
				// 璺ㄨ〃
				onAcrossTap(acrossTable,crossOptAudit,statusColumnName,tips,statusColumnValue){
					if(crossOptAudit=='鏄?&&this.detail.sfsh!='鏄?) {
						layer.msg('璇峰鏍搁€氳繃鍚庡啀鎿嶄綔', {
							time: 2000,
							icon: 3 
						});
						return
					}
					localStorage.setItem('crossTable',`yonghu`);
					localStorage.setItem('crossObj', JSON.stringify(this.detail));
					localStorage.setItem('statusColumnName',statusColumnName);
					localStorage.setItem('statusColumnValue',statusColumnValue);
					localStorage.setItem('tips',tips);

					if(statusColumnName!=''&&!statusColumnName.startsWith("[")) {
						var obj = JSON.parse(localStorage.getItem('crossObj'));
						for (var o in obj){
							if(o==statusColumnName && obj[o]==statusColumnValue){
								layer.msg(tips, {
									time: 2000,
									icon: 5
								});
								return
							}
						}
					}

					jump(`../${acrossTable}/add.html?corss=true`);
				},






			}
		})

		layui.use(['layer', 'form', 'element', 'carousel', 'http', 'jquery', 'laypage'], function() {
			var layer = layui.layer;
			var element = layui.element;
			var form = layui.form;
			var carousel = layui.carousel;
			var http = layui.http;
			var jquery = layui.jquery;
			var laypage = layui.laypage;

			var limit = 10;

			// 鏁版嵁ID
			var id = http.getParam('id');
			vue.detail.id = id;
			vue.baseurl = http.baseurl;

			// 鍟嗗搧淇℃伅
			http.request(`${vue.detailTable}/detail/` + id, 'get', {}, function(res) {
				// 璇︽儏淇℃伅
				vue.detail = res.data
				// var swiperItemHtml = '';
				// for (let item of vue.swiperList) {
				// 	swiperItemHtml +=
				// 		'<div>' +
				// 		'<img class="swiper-item" style="width: 100%;height: 100%;object-fit:cover;" src="' + item + '">' +
				// 		'</div>';
				// }
				// jquery('#swiper-item').html(swiperItemHtml);
				// 杞挱鍥?				vue.$nextTick(() => {
				  carousel.render({
					elem: '#swiper',
					width: '400px',
					height: '400px',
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
				// 	indicator: swiper.indicator
				// });



			});



			});
		
})();

