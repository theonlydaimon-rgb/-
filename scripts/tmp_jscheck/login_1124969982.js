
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
                menu: menu,
                roles: [],
                selectedRole: ''
            },
            created() {
                createParticles();
                for (var item in this.menu) {
                    if (this.menu[item].hasFrontLogin == '是') {
                        this.roles.push(this.menu[item]);
                        if (!this.selectedRole) {
                            this.selectedRole = this.menu[item].tableName;
                        }
                    }
                }
                if (this.roles.length === 1) {
                    this.selectedRole = this.roles[0].tableName;
                }
            },
            methods: {
                selectRole(tableName) {
                    this.selectedRole = tableName;
                },
                jump(url) {
                    jump(url);
                },
                registerClick(tableName) {
                    jump('../' + tableName + '/register.html');
                }
            }
        });

        layui.use(['layer', 'element', 'carousel', 'form', 'http', 'jquery'], function() {
            var layer = layui.layer;
            var element = layui.element;
            var carousel = layui.carousel;
            var form = layui.form;
            var http = layui.http;
            var jquery = layui.jquery;

            form.on('submit(login)', function(data) {
                data = data.field;
                if (vue.roles.length != 1) {
                    if (!vue.selectedRole) {
                        layer.msg('请选择登录用户类型', {
                            time: 2000,
                            icon: 5
                        });
                        return false;
                    }
                    data.role = vue.selectedRole;
                } else {
                    data.role = vue.roles[0].tableName;
                }
                http.request(data.role + '/login', 'get', data, function(res) {
                    layer.msg('登录成功', {
                        time: 2000,
                        icon: 6
                    });
                    localStorage.setItem('Token', res.token);
                    var roleName = '';
                    for (var r = 0; r < vue.roles.length; r++) {
                        if (vue.roles[r].tableName === data.role) {
                            roleName = vue.roles[r].roleName;
                            break;
                        }
                    }
                    localStorage.setItem('role', roleName);
                    localStorage.setItem('userTable', data.role);
                    localStorage.setItem('sessionTable', data.role);
                    localStorage.setItem('adminName', data.username);
                    http.request(data.role + '/session', 'get', {}, function(res) {
                        localStorage.setItem('userid', res.data.id);
                        if (res.data.vip) {
                            localStorage.setItem('vip', res.data.vip);
                        }
                        window.location.href = '../../index.html';
                    });
                });
                return false;
            });
        });
    
})();

