
;(()=>{

				function createParticles() {
					var container = document.getElementById('particles');
					if (!container) return;
					for (var i = 0; i < 30; i++) {
						var particle = document.createElement('div');
						particle.className = 'particle';
						particle.style.left = Math.random() * 100 + '%';
						particle.style.animationDelay = Math.random() * 15 + 's';
						particle.style.animationDuration = (15 + Math.random() * 10) + 's';
						container.appendChild(particle);
					}
				}

				var vue = new Vue({
				  el: '#app',
				  data: {
				  },
				  created() {
					createParticles();
				  },
				  methods: {
				    
				  },
				});
			
			layui.use(['layer', 'element', 'carousel', 'form', 'http', 'jquery'], function() {
				var layer = layui.layer;
				var element = layui.element;
				var carousel = layui.carousel;
				var form = layui.form;
				var http = layui.http;
				var jquery = layui.jquery;

                var tablename = http.getParam('tablename') || 'yonghu';

								
                // 注册
				form.on('submit(register)', function(data) {
					data = data.field;
                    if(!data.yonghuming){
                        layer.msg('用户名不能为空', {
							time: 2000,
							icon: 5
						});
                        return false
                    }
                    if(!data.mima){
                        layer.msg('密码不能为空', {
							time: 2000,
							icon: 5
						});
                        return false
                    }
                    if(!data.nicheng){
                        layer.msg('昵称不能为空', {
							time: 2000,
							icon: 5
						});
                        return false
                    }
                    if(!isEmail(data.youxiang)){
                        layer.msg('邮箱格式不正确', {
							time: 2000,
							icon: 5
						});
                        return false
                    }
                    if(!isMobile(data.shouji)){
                        layer.msg('手机号格式不正确', {
							time: 2000,
							icon: 5
						});
                        return false
                    }

                    if(data.mima!=data.mima2) {
                        layer.msg('两次密码输入不一致', {
                                time: 2000,
                                icon: 5
                        });
                        return false
                    }

		    var url = tablename + '/register';
                    http.requestJson(url, 'post', data, function(res) {
                        layer.msg('注册成功', {
							time: 2000,
							icon: 6
						},function(){
                            // 路径访问设置
							window.location.href = '../login/login.html';
						});
					});
					return false
				});
			});
		
})();

