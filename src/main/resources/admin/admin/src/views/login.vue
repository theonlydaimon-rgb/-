<template>
  <div>
        <div class="container loginIn">

      <div :class="1 == 1 ? 'left' : 1 == 2 ? 'left center' : 'left right'">
        <el-form class="login-form" label-position="left" :label-width="2 == 3 || 2 == 2 ? '30px': '0px'">
          <div class="title-container">
            <h3 class="title">游戏分享网站登录</h3>
            <p class="subtitle">管理员后台管理系统</p>
          </div>
          <el-form-item :style='{"padding":"0","boxShadow":"0 0 6px rgba(0,0,0,0)","margin":"0 0 12px 0","borderColor":"rgba(0,0,0,0)","backgroundColor":"rgba(0,0,0,0)","borderRadius":"0","borderWidth":"0","width":"100%","borderStyle":"solid","height":"auto"}' :label="2 == 3 ? '用户名' : ''" :class="'style'+2">
            <span v-if="2 != 3" class="svg-container"><svg-icon icon-class="user" /></span>
            <el-input placeholder="请输入用户名" name="username" type="text" v-model="rulesForm.username" />
          </el-form-item>
          <el-form-item :style='{"padding":"0","boxShadow":"0 0 6px rgba(0,0,0,0)","margin":"0 0 12px 0","borderColor":"rgba(0,0,0,0)","backgroundColor":"rgba(0,0,0,0)","borderRadius":"0","borderWidth":"0","width":"100%","borderStyle":"solid","height":"auto"}' :label="2 == 3 ? '密码' : ''" :class="'style'+2">
            <span v-if="2 != 3" class="svg-container"><svg-icon icon-class="password" /></span>
            <el-input placeholder="请输入密码" name="password" type="password" v-model="rulesForm.password" />
          </el-form-item>
          <el-form-item v-if="roles.length>1" label="角色" prop="loginInRole" class="role" style="display: flex;align-items: center;">
            <el-radio
              v-for="item in roles"
              v-bind:key="item.roleName"
              v-model="rulesForm.role"
              :label="item.roleName"
            >{{item.roleName}}</el-radio>
          </el-form-item>
          <el-form-item v-if="roles.length==1" label=" " prop="loginInRole" class="role" style="display: flex;align-items: center;">
          </el-form-item>
          <el-button type="primary" @click="login()" class="loginInBt">{{'1' == '1' ? '登录' : 'login'}}</el-button>
          <el-form-item class="setting">
            <!-- <div style="color:${template2.back.login.loginInSettingFontColor}" class="reset">修改密码</div> -->
          </el-form-item>
        </el-form>
      </div>

    </div>
  </div>
</template>
<script>

import menu from "@/utils/menu";

export default {
  data() {
    return {
      rulesForm: {
        username: "",
        password: "",
        role: "",
        code: '',
      },
      menus: [],
      roles: [],
      tableName: "",
      codes: [{
        num: 1,
        color: '#000',
        rotate: '10deg',
        size: '16px'
      },{
        num: 2,
        color: '#000',
        rotate: '10deg',
        size: '16px'
      },{
        num: 3,
        color: '#000',
        rotate: '10deg',
        size: '16px'
      },{
        num: 4,
        color: '#000',
        rotate: '10deg',
        size: '16px'
      }],
    };
  },
  mounted() {
	let menus = menu.list();
	this.menus = menus;
    for (let i = 0; i < this.menus.length; i++) {
      if (this.menus[i].hasBackLogin=='是') {
            this.roles.push(this.menus[i])
      }
    }
  },
  created() {
    this.getRandCode()
	
  },
  methods: {
    register(tableName){
      this.$storage.set("loginTable", tableName);
      this.$router.push({path:'/register'})
    },
    // 登陆
    login() {
      if (!this.rulesForm.username) {
         this.$message.error("请输入用户名");
        return;
      }
      if (!this.rulesForm.password) {
         this.$message.error("请输入密码");
        return;
      }
      if(this.roles.length>1) {
          if (!this.rulesForm.role) {
             this.$message.error("请选择角色");
            return;
          }
          let menus = this.menus;
          for (let i = 0; i < menus.length; i++) {
            if (menus[i].roleName == this.rulesForm.role) {
              this.tableName = menus[i].tableName;
            }
          }
      } else {
          this.tableName = this.roles[0].tableName;
          this.rulesForm.role = this.roles[0].roleName;
      }

      this.$http({
        url: `${this.tableName}/login?username=${this.rulesForm.username}&password=${this.rulesForm.password}`,
        method: "post"
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.$storage.set("Token", data.token);
          this.$storage.set("role", this.rulesForm.role);
          this.$storage.set("sessionTable", this.tableName);
          this.$storage.set("adminName", this.rulesForm.username);
          this.$router.replace({ path: "/index/" });
        } else {
          this.$message.error(data.msg);
        }
      });
    },
    getRandCode(len = 4){
      this.randomString(len)
    },
    randomString(len = 4) {
      let chars = [
          "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
          "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v",
          "w", "x", "y", "z", "A", "B", "C", "D", "E", "F", "G",
          "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R",
          "S", "T", "U", "V", "W", "X", "Y", "Z", "0", "1", "2",
          "3", "4", "5", "6", "7", "8", "9"
      ]
      let colors = ["0", "1", "2","3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"]
      let sizes = ['14', '15', '16', '17', '18']

      let output = [];
      for (let i = 0; i < len; i++) {
        // 随机验证码
        let key = Math.floor(Math.random()*chars.length)
        this.codes[i].num = chars[key]
        // 随机验证码颜色
        let code = '#'
        for (let j = 0; j < 6; j++) {
          let key = Math.floor(Math.random()*colors.length)
          code += colors[key]
        }
        this.codes[i].color = code
        // 随机验证码方向
        let rotate = Math.floor(Math.random()*60)
        let plus = Math.floor(Math.random()*2)
        if(plus == 1) rotate = '-'+rotate
        this.codes[i].rotate = 'rotate('+rotate+'deg)'
        // 随机验证码字体大小
        let size = Math.floor(Math.random()*sizes.length)
        this.codes[i].size = sizes[size]+'px'
      }
    },
  }
};
</script>
<style lang="scss" scoped>
.loginIn {
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle at 20% 50%, rgba(0, 255, 204, 0.1) 0%, transparent 50%),
                radial-gradient(circle at 80% 20%, rgba(0, 255, 204, 0.05) 0%, transparent 50%),
                radial-gradient(circle at 40% 80%, rgba(0, 255, 204, 0.08) 0%, transparent 50%);
    animation: animate 15s ease-in-out infinite;
    pointer-events: none;
  }
  
  @keyframes animate {
    0% {
      transform: rotate(0deg);
    }
    100% {
      transform: rotate(360deg);
    }
  }

  .loginInBt {
    width: 100%;
    height: 56px;
    line-height: 56px;
    margin: 24px 0 0 0;
    padding: 0;
    color: #0f0c29;
    font-size: 18px;
    font-weight: 700;
    border-radius: 16px;
    border-width: 0;
    border-style: solid;
    border-color: rgba(0, 255, 204, 0.3);
    background: linear-gradient(135deg, #00ffcc 0%, #00b8b0 100%);
    box-shadow: 0 10px 30px rgba(0, 255, 204, 0.3);
    letter-spacing: 3px;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;
    overflow: hidden;
  }
  
  .loginInBt:hover {
    transform: translateY(-3px);
    box-shadow: 0 15px 40px rgba(0, 255, 204, 0.5);
  }
  
  .loginInBt::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
    transition: left 0.6s ease;
  }
  
  .loginInBt:hover::before {
    left: 100%;
  }

  .register {
    width: auto;
    height: 32px;
    line-height: 32px;
    margin: 0;
    padding: 0 16px;
    color: rgba(0, 255, 204, 0.8);
    font-size: 14px;
    border-radius: 16px;
    border-width: 1px;
    border-style: solid;
    border-color: rgba(0, 255, 204, 0.3);
    background-color: rgba(0, 255, 204, 0.05);
    box-shadow: 0 0 10px rgba(0, 255, 204, 0.1);
	cursor: pointer;
    transition: all 0.3s ease;
  }
  
  .register:hover {
    color: #00ffcc;
    text-shadow: 0 0 10px rgba(0, 255, 204, 0.8);
    background-color: rgba(0, 255, 204, 0.15);
    box-shadow: 0 0 20px rgba(0, 255, 204, 0.3);
  }

  .reset {
    width: auto;
    height: 32px;
    line-height: 32px;
    margin: 24px 0 0 0;
    padding: 0 30px;
    color: rgba(255, 200, 0, 0.8);
    font-size: 14px;
    border-radius: 16px;
    border-width: 1px;
    border-style: solid;
    border-color: rgba(255, 200, 0, 0.3);
    background-color: rgba(255, 200, 0, 0.1);
    box-shadow: 0 0 10px rgba(255, 200, 0, 0.2);
    transition: all 0.3s ease;
  }
  
  .reset:hover {
    color: #ffc800;
    text-shadow: 0 0 10px rgba(255, 200, 0, 0.8);
    background-color: rgba(255, 200, 0, 0.2);
    box-shadow: 0 0 20px rgba(255, 200, 0, 0.4);
  }

  .left {
    position: relative;
    width: 480px;
    padding: 60px 48px;
    border-radius: 28px;
    border-width: 1px;
    border-style: solid;
    border-color: rgba(0, 255, 204, 0.3);
    background: rgba(15, 15, 35, 0.9);
    backdrop-filter: blur(25px);
    box-shadow: 0 25px 50px rgba(0, 0, 0, 0.5), 0 0 80px rgba(0, 255, 204, 0.1);
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    z-index: 2;

    &:hover {
      border-color: rgba(0, 255, 204, 0.5);
      box-shadow: 0 30px 60px rgba(0, 0, 0, 0.6), 0 0 100px rgba(0, 255, 204, 0.15);
      transform: translateY(-5px);
    }

    .login-form {
      background-color: transparent;
      width: 100%;
      right: inherit;
      padding: 0;
      box-sizing: border-box;
      display: flex;
	position: initial;
      justify-content: center;
      flex-direction: column;
    }

    .title-container {
      text-align: center;
      font-family: 'Orbitron', sans-serif;
      margin-bottom: 40px;

      .title {
        width: 90%;
        font-size: 32px;
        font-weight: 700;
        color: #00ffcc;
        text-shadow: 0 0 30px rgba(0, 255, 204, 0.6);
        letter-spacing: 3px;
        margin: 0 auto 20px;
        transition: all 0.3s ease;
      }
      
      .subtitle {
        font-size: 16px;
        color: rgba(255, 255, 255, 0.7);
        margin: 0;
        letter-spacing: 1px;
      }
    }
  }
  
  .svg-container {
    color: #00ffcc;
    position: absolute;
    left: 20px;
    top: 50%;
    transform: translateY(-50%);
    z-index: 1;
    font-size: 18px;
    transition: all 0.3s ease;
  }
  
  :deep(.el-input) {
    position: relative;
    
    .el-input__inner {
      background: rgba(0, 0, 0, 0.3);
      border: 2px solid rgba(0, 255, 204, 0.2);
      border-radius: 16px;
      color: #fff;
      height: 52px;
      padding-left: 50px;
      font-size: 16px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.5);
        font-size: 14px;
      }
      
      &:focus {
        border-color: #00ffcc;
        box-shadow: 0 0 30px rgba(0, 255, 204, 0.4);
        background: rgba(0, 0, 0, 0.4);
      }
    }
  }
  
  :deep(.el-form-item) {
    margin-bottom: 24px;
    position: relative;
  }
  
  :deep(.el-radio) {
    color: rgba(255, 255, 255, 0.8);
    font-size: 16px;
    margin-right: 24px;
    
    .el-radio__input.is-checked .el-radio__inner {
      background: #00ffcc;
      border-color: #00ffcc;
      box-shadow: 0 0 10px rgba(0, 255, 204, 0.5);
    }
    
    .el-radio__input.is-checked + .el-radio__label {
      color: #00ffcc;
      text-shadow: 0 0 10px rgba(0, 255, 204, 0.5);
    }
  }
  
  .role {
    margin-top: 16px;
    margin-bottom: 24px;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .loginIn {
    .left {
      width: 90%;
      max-width: 400px;
      padding: 40px 32px;
      
      .title-container {
        .title {
          font-size: 24px;
          margin-bottom: 16px;
        }
        
        .subtitle {
          font-size: 14px;
        }
      }
    }
    
    :deep(.el-input) {
      .el-input__inner {
        height: 48px;
        padding-left: 45px;
        font-size: 14px;
      }
    }
    
    .loginInBt {
      height: 52px;
      line-height: 52px;
      font-size: 16px;
    }
  }
}
</style>