<template>
  <div class="home-page">
    <el-card class="hero-card" shadow="never">
      <div class="hero-title">后台首页概览</div>
      <div class="hero-sub">展示各导航模块的部分内容，并提供快速入口</div>
      <div class="stats">
        <div class="stat">
          <div class="label">游戏文章</div>
          <div class="value">{{ stats.articleTotal || 0 }}</div>
        </div>
        <div class="stat">
          <div class="label">游戏资讯</div>
          <div class="value">{{ stats.newsTotal || 0 }}</div>
        </div>
        <div class="stat">
          <div class="label">论坛帖子</div>
          <div class="value">{{ stats.forumTotal || 0 }}</div>
        </div>
        <div class="stat">
          <div class="label">小编推荐</div>
          <div class="value">{{ stats.editorTotal || 0 }}</div>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16" class="entry-row">
      <el-col :span="6" v-for="item in entries" :key="item.route">
        <el-card shadow="hover" class="entry-card" @click.native="goRoute(item.route)">
          <div class="entry-title">{{ item.name }}</div>
          <div class="entry-desc">{{ item.description }}</div>
          <div class="entry-link">进入模块</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="preview-row">
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header" class="section-head">
            <span>游戏文章预览</span>
            <el-button type="text" @click="goRoute('/youxiwenzhang')">查看全部</el-button>
          </div>
          <div class="preview-item" v-for="item in articlePreview" :key="item.id">
            <span>{{ item.youximingcheng || '未命名文章' }}</span>
            <small>点赞 {{ item.thumbsupnum || 0 }} · 评分 {{ item.score || 0 }}</small>
          </div>
          <div v-if="!articlePreview.length" class="empty">暂无数据</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header" class="section-head">
            <span>游戏资讯预览</span>
            <el-button type="text" @click="goRoute('/news')">查看全部</el-button>
          </div>
          <div class="preview-item" v-for="item in newsPreview" :key="item.id">
            <span>{{ item.title || '未命名资讯' }}</span>
            <small>{{ item.sourceSite || '站内' }} · {{ item.addtime || '-' }}</small>
          </div>
          <div v-if="!newsPreview.length" class="empty">暂无数据</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="preview-row">
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header" class="section-head">
            <span>交流论坛预览</span>
            <el-button type="text" @click="goRoute('/forum')">查看全部</el-button>
          </div>
          <div class="preview-item" v-for="item in forumPreview" :key="item.id">
            <span>{{ item.title || '未命名帖子' }}</span>
            <small>{{ item.username || '匿名' }} · {{ item.addtime || '-' }}</small>
          </div>
          <div v-if="!forumPreview.length" class="empty">暂无数据</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header" class="section-head">
            <span>小编推荐预览</span>
            <el-button type="text" @click="goRoute('/remenbangdan')">去管理推荐榜</el-button>
          </div>
          <div class="preview-item" v-for="item in editorPreview" :key="item.id">
            <span>#{{ item.paiming }} {{ item.youximingcheng || ('游戏ID:' + item.youxiid) }}</span>
            <small>{{ item.beizhu || '暂无推荐理由' }}</small>
          </div>
          <div v-if="!editorPreview.length" class="empty">暂无数据</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import router from '@/router/router-static'

export default {
  data() {
    return {
      entries: [],
      articlePreview: [],
      newsPreview: [],
      forumPreview: [],
      editorPreview: [],
      stats: {}
    }
  },
  mounted() {
    this.init()
  },
  methods: {
    init() {
      if (!this.$storage.get('Token')) {
        router.push({ name: 'login' })
        return
      }
      this.$http({
        url: `${this.$storage.get('sessionTable')}/session`,
        method: 'get'
      }).then(({ data }) => {
        if (!data || data.code !== 0) {
          router.push({ name: 'login' })
          return
        }
        this.loadPreview()
      })
    },
    loadPreview() {
      this.$http({
        url: 'home/preview',
        method: 'get'
      }).then(({ data }) => {
        const payload = data && data.data ? data.data : {}
        this.entries = payload.entries || []
        this.articlePreview = payload.articlePreview || []
        this.newsPreview = payload.newsPreview || []
        this.forumPreview = payload.forumPreview || []
        this.editorPreview = payload.editorPreview || []
        this.stats = payload.stats || {}
      })
    },
    goRoute(path) {
      if (!path) return
      this.$router.push(path)
    }
  }
}
</script>

<style scoped>
.home-page {
  width: 100%;
}
.hero-card {
  margin-bottom: 16px;
}
.hero-title {
  font-size: 20px;
  font-weight: 700;
}
.hero-sub {
  margin-top: 6px;
  color: #909399;
}
.stats {
  margin-top: 14px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.stat {
  min-width: 120px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 10px;
}
.label {
  color: #909399;
  font-size: 12px;
}
.value {
  margin-top: 4px;
  font-size: 24px;
  font-weight: 700;
}
.entry-row {
  margin-bottom: 16px;
}
.entry-card {
  cursor: pointer;
}
.entry-title {
  font-weight: 700;
}
.entry-desc {
  margin-top: 6px;
  color: #606266;
  min-height: 36px;
}
.entry-link {
  margin-top: 8px;
  color: #409eff;
  font-size: 12px;
}
.preview-row {
  margin-bottom: 16px;
}
.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.preview-item {
  border-bottom: 1px solid #f2f6fc;
  padding: 8px 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.preview-item small {
  color: #909399;
}
.empty {
  color: #909399;
  padding: 10px 0;
}
</style>
