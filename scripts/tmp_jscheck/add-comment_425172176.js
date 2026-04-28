
;(()=>{

				var vue = new Vue({
					el: '#app',
					data: {},
					methods: {
						jump(url) {
							jump(url)
						}
					}
				})

				layui.use(['layer', 'element', 'http', 'jquery', 'form'], function() {
					var layer = layui.layer;
					var element = layui.element;
					var http = layui.http;
					var form = layui.form;
					var jquery = layui.jquery;
					var pid = http.getParam('pid');
					form.on('submit(*)', function(data) {
						// 鑾峰彇瀵屾枃鏈殑鍐呭
						data = data.field;
						data.username = localStorage.getItem('adminName');
						data.userid = localStorage.getItem('userid');
						data.parentid = pid;
                        var sensitiveWords = "";
                        var sensitiveWordsArr = [];
                        if(sensitiveWords) {
                            sensitiveWordsArr = sensitiveWords.split(",");
                        }
                        for(var i=0; i<sensitiveWordsArr.length; i++){
                            //鍏ㄥ眬鏇挎崲
                            var reg = new RegExp(sensitiveWordsArr[i],"g");
                            //鍒ゆ柇鍐呭涓槸鍚﹀寘鎷晱鎰熻瘝
                            if (data.content.indexOf(sensitiveWordsArr[i]) > -1) {
                                // 灏嗘晱鎰熻瘝鏇挎崲涓?**
                                data.content = data.content.replace(reg,"**");
                            }
                        }
						http.requestJson('forum/add', 'post', data, function(res) {
							layer.msg('鍙戣〃鎴愬姛', {
								time: 2000,
								icon: 6
							}, function() {
								window.parent.location.reload();
							});
						});
						return false;
					});

				});
			
})();

