<template>
  <div class="addEdit-block">
    <el-form
      ref="ruleForm"
      class="detail-form-content"
      :model="ruleForm"
      :rules="rules"
      label-width="90px"
    >
      <el-form-item label="标题" prop="title">
        <el-input v-model="ruleForm.title" :readonly="isInfo" clearable />
      </el-form-item>

      <el-form-item v-if="!isInfo" label="图片" prop="picture">
        <file-upload
          tip="点击上传图片"
          action="file/upload"
          :limit="3"
          :multiple="true"
          :fileUrls="ruleForm.picture || ''"
          @change="pictureUploadChange"
        />
      </el-form-item>
      <el-form-item v-else-if="ruleForm.picture" label="图片">
        <img
          v-for="(item,index) in ruleForm.picture.split(',')"
          :key="index"
          :src="$base.url + item"
          width="100"
          height="100"
          style="margin-right: 10px;"
        >
      </el-form-item>

      <el-form-item label="简介" prop="introduction">
        <el-input
          v-model="ruleForm.introduction"
          type="textarea"
          :rows="6"
          :readonly="isInfo"
          placeholder="请输入简介"
        />
      </el-form-item>

      <el-form-item v-if="!isInfo" label="内容" prop="content">
        <editor
          v-model="ruleForm.content"
          class="editor"
          action="file/upload"
        />
      </el-form-item>
      <el-form-item v-else-if="ruleForm.content" label="内容">
        <span v-html="ruleForm.content"></span>
      </el-form-item>

      <el-form-item class="btn-row">
        <el-button v-if="!isInfo" type="primary" @click="onSubmit">提交</el-button>
        <el-button @click="back(false)">{{ isInfo ? '返回' : '取消' }}</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
export default {
  data() {
    return {
      id: '',
      type: '',
      ruleForm: {
        id: '',
        title: '',
        introduction: '',
        picture: '',
        content: '',
      },
      rules: {
        title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
        picture: [{ required: true, message: '图片不能为空', trigger: 'blur' }],
        content: [{ required: true, message: '内容不能为空', trigger: 'blur' }],
      }
    };
  },
  computed: {
    isInfo() {
      return this.type === 'info';
    }
  },
  methods: {
    normalizeId(val) {
      if (val === undefined || val === null || val === '') {
        return '';
      }
      if (typeof val === 'object') {
        if (val.id !== undefined && val.id !== null && val.id !== '') {
          return String(val.id);
        }
        return '';
      }
      return String(val);
    },
    init(id, type) {
      this.id = this.normalizeId(id);
      this.type = type || 'else';
      this.ruleForm = {
        id: '',
        title: '',
        introduction: '',
        picture: '',
        content: '',
      };
      if (this.id) {
        this.info(this.id);
      }
    },
    info(id) {
      const currentId = this.normalizeId(id);
      if (!currentId) {
        this.$message.error('记录ID无效，无法获取详情');
        return;
      }
      this.$http({
        url: `news/info/${encodeURIComponent(currentId)}`,
        method: 'get'
      }).then(({ data }) => {
        if (data && data.code === 0 && data.data) {
          this.ruleForm = Object.assign({}, this.ruleForm, data.data);
        } else {
          this.$message.error((data && data.msg) || '获取详情失败');
          this.back(false);
        }
      }).catch(() => {
        this.$message.error('获取详情失败');
        this.back(false);
      });
    },
    pictureUploadChange(fileUrls) {
      this.ruleForm.picture = fileUrls;
    },
    onSubmit() {
      const payload = Object.assign({}, this.ruleForm);
      if (typeof payload.picture === 'string' && payload.picture) {
        payload.picture = payload.picture.replace(new RegExp(this.$base.url, 'g'), '');
      }
      this.$refs.ruleForm.validate(valid => {
        if (!valid) {
          return;
        }
        this.$http({
          url: `news/${!payload.id ? 'save' : 'update'}`,
          method: 'post',
          data: payload
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1200,
              onClose: () => {
                this.back(true);
              }
            });
          } else {
            this.$message.error((data && data.msg) || '操作失败');
          }
        }).catch(() => {
          this.$message.error('操作失败');
        });
      });
    },
    back(refresh) {
      this.$emit('close', { refresh: !!refresh });
    }
  }
};
</script>

<style lang="scss" scoped>
.addEdit-block {
  margin: -10px;
}

.detail-form-content {
  padding: 12px;
}

.editor {
  min-width: 200px;
  max-width: 700px;
  :deep(.ql-container) {
    min-height: 260px;
  }
}

.btn-row :deep(.el-button) {
  min-width: 88px;
}
</style>