<template>
  <div class="rank-page">
    <el-card>
      <div slot="header" class="header-bar">
        <span>热门榜单管理</span>
        <el-button size="small" @click="reloadAll">刷新数据</el-button>
      </div>

      <div class="mode-bar">
        <el-radio-group v-model="mode" size="small">
          <el-radio-button label="hot">综合热门榜</el-radio-button>
          <el-radio-button label="editor">小编推荐榜</el-radio-button>
        </el-radio-group>

        <el-button v-if="mode==='hot'" size="small" type="success" @click="refreshHot">
          重新计算综合榜
        </el-button>
        <el-button v-if="mode==='editor'" size="small" type="primary" @click="saveEditor">
          保存小编推荐Top10
        </el-button>
      </div>

      <div v-if="mode==='hot'" class="hot-panel">
        <el-table :data="hotList" v-loading="hotLoading" size="small" border>
          <el-table-column prop="paiming" label="排名" width="70" />
          <el-table-column label="游戏" min-width="220">
            <template slot-scope="scope">
              <div class="game-cell">
                <img v-if="scope.row.youxifengmian" :src="formatImage(scope.row.youxifengmian)" class="cover" />
                <span>{{ scope.row.youximingcheng || ('游戏ID:' + scope.row.youxiid) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="youxileixing" label="类型" width="120" />
          <el-table-column prop="hotscore" label="热度" width="90" />
          <el-table-column prop="score" label="评分" width="90" />
          <el-table-column prop="recentclicknum" label="近期点击" width="100" />
          <el-table-column prop="commentnum" label="评论数" width="90" />
        </el-table>
      </div>

      <div v-else class="editor-panel">
        <el-row :gutter="16">
          <el-col :span="14">
            <el-card shadow="never">
              <div slot="header" class="inner-header">
                <span>候选游戏（来自游戏库）</span>
              </div>
              <div class="filter-bar">
                <el-input
                  v-model.trim="candidateQuery.keyword"
                  placeholder="搜索游戏名"
                  size="small"
                  clearable
                  style="width: 180px;"
                />
                <el-select
                  v-model="candidateQuery.youxileixing"
                  placeholder="全部类型"
                  size="small"
                  clearable
                  style="width: 160px;"
                >
                  <el-option
                    v-for="item in typeOptions"
                    :key="item"
                    :label="item"
                    :value="item"
                  />
                </el-select>
                <el-button size="small" type="primary" @click="searchCandidates">筛选</el-button>
                <el-button size="small" @click="resetCandidates">重置</el-button>
              </div>

              <el-table :data="candidateList" v-loading="candidateLoading" size="small" border>
                <el-table-column label="游戏" min-width="190">
                  <template slot-scope="scope">
                    <div class="game-cell">
                      <img v-if="scope.row.fengmian" :src="formatImage(scope.row.fengmian)" class="cover" />
                      <div class="game-text">
                        <div>{{ scope.row.youximingcheng }}</div>
                        <small>{{ scope.row.youxileixing || '未分类' }}</small>
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="score" label="评分" width="72" />
                <el-table-column prop="commentnum" label="评论" width="72" />
                <el-table-column prop="recentclicknum" label="点击" width="72" />
                <el-table-column label="操作" width="96">
                  <template slot-scope="scope">
                    <el-button
                      size="mini"
                      type="primary"
                      plain
                      :disabled="existsInSelected(scope.row.id) || selectedList.length >= 10"
                      @click="addToSelected(scope.row)"
                    >加入</el-button>
                  </template>
                </el-table-column>
              </el-table>

              <div class="pager">
                <el-pagination
                  layout="total, prev, pager, next"
                  :total="candidateTotal"
                  :page-size="candidateQuery.limit"
                  :current-page.sync="candidateQuery.page"
                  @current-change="loadCandidates"
                />
              </div>
            </el-card>
          </el-col>

          <el-col :span="10">
            <el-card shadow="never">
              <div slot="header" class="inner-header">
                <span>当前小编推荐Top10（{{ selectedList.length }}/10）</span>
              </div>

              <el-table :data="selectedList" size="small" border>
                <el-table-column prop="paiming" label="排名" width="62" />
                <el-table-column label="游戏" min-width="120">
                  <template slot-scope="scope">
                    <div class="game-text">
                      <div>{{ scope.row.youximingcheng }}</div>
                      <small>{{ scope.row.youxileixing || '未分类' }}</small>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="顺序" width="80">
                  <template slot-scope="scope">
                    <el-button
                      type="text"
                      size="mini"
                      :disabled="scope.$index===0"
                      @click="moveUp(scope.$index)"
                    >上移</el-button>
                    <el-button
                      type="text"
                      size="mini"
                      :disabled="scope.$index===selectedList.length-1"
                      @click="moveDown(scope.$index)"
                    >下移</el-button>
                  </template>
                </el-table-column>
                <el-table-column label="移除" width="70">
                  <template slot-scope="scope">
                    <el-button type="text" size="mini" @click="removeSelected(scope.$index)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>

              <div class="reason-list" v-if="selectedList.length">
                <div class="reason-item" v-for="(item,index) in selectedList" :key="item.youxiid + '_' + index">
                  <div class="reason-title">#{{ item.paiming }} {{ item.youximingcheng }}</div>
                  <el-input
                    v-model.trim="item.beizhu"
                    type="textarea"
                    :rows="2"
                    maxlength="200"
                    show-word-limit
                    placeholder="请输入推荐理由（前台会展示）"
                  />
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script>
import {
  fetchList,
  updateHot,
  fetchEditorCandidates,
  saveEditorTop10
} from '@/api/remenbangdan'

export default {
  data() {
    return {
      mode: 'hot',
      hotList: [],
      hotLoading: false,
      candidateLoading: false,
      candidateList: [],
      candidateTotal: 0,
      selectedList: [],
      typeOptions: [],
      candidateQuery: {
        keyword: '',
        youxileixing: '',
        page: 1,
        limit: 8
      }
    }
  },
  created() {
    this.reloadAll()
    this.loadTypeOptions()
  },
  methods: {
    reloadAll() {
      this.loadHotList()
      this.loadEditorTop10()
      this.loadCandidates()
    },
    loadHotList() {
      this.hotLoading = true
      fetchList({ leixing: '1' }).then(res => {
        this.hotList = (res.data && res.data.list) ? res.data.list : []
      }).finally(() => {
        this.hotLoading = false
      })
    },
    loadEditorTop10() {
      fetchList({ leixing: '2' }).then(res => {
        const list = (res.data && res.data.list) ? res.data.list : []
        this.selectedList = list.map((item, index) => ({
          id: item.id,
          youxiid: item.youxiid,
          paiming: item.paiming || (index + 1),
          beizhu: item.beizhu || '',
          youximingcheng: item.youximingcheng || '',
          youxileixing: item.youxileixing || '',
          youxifengmian: item.youxifengmian || ''
        }))
        this.normalizeRanking()
      })
    },
    loadCandidates() {
      this.candidateLoading = true
      fetchEditorCandidates(this.candidateQuery).then(res => {
        const data = (res.data && res.data.data) ? res.data.data : {}
        this.candidateList = data.list || []
        this.candidateTotal = data.total || 0
      }).finally(() => {
        this.candidateLoading = false
      })
    },
    loadTypeOptions() {
      this.$http({
        url: 'option/youxiku/youxileixing',
        method: 'get'
      }).then(({ data }) => {
        this.typeOptions = (data && data.data) ? data.data : []
      })
    },
    searchCandidates() {
      this.candidateQuery.page = 1
      this.loadCandidates()
    },
    resetCandidates() {
      this.candidateQuery.keyword = ''
      this.candidateQuery.youxileixing = ''
      this.candidateQuery.page = 1
      this.loadCandidates()
    },
    existsInSelected(gameId) {
      return this.selectedList.some(item => String(item.youxiid) === String(gameId))
    },
    addToSelected(game) {
      if (this.existsInSelected(game.id)) {
        this.$message.warning('该游戏已在推荐榜中')
        return
      }
      if (this.selectedList.length >= 10) {
        this.$message.warning('最多只能推荐10个游戏')
        return
      }
      this.selectedList.push({
        youxiid: game.id,
        paiming: this.selectedList.length + 1,
        beizhu: game.beizhu || '',
        youximingcheng: game.youximingcheng,
        youxileixing: game.youxileixing,
        youxifengmian: game.fengmian
      })
      this.normalizeRanking()
    },
    removeSelected(index) {
      this.selectedList.splice(index, 1)
      this.normalizeRanking()
    },
    moveUp(index) {
      if (index <= 0) return
      const temp = this.selectedList[index - 1]
      this.$set(this.selectedList, index - 1, this.selectedList[index])
      this.$set(this.selectedList, index, temp)
      this.normalizeRanking()
    },
    moveDown(index) {
      if (index >= this.selectedList.length - 1) return
      const temp = this.selectedList[index + 1]
      this.$set(this.selectedList, index + 1, this.selectedList[index])
      this.$set(this.selectedList, index, temp)
      this.normalizeRanking()
    },
    normalizeRanking() {
      this.selectedList.forEach((item, index) => {
        item.paiming = index + 1
      })
    },
    saveEditor() {
      if (!this.selectedList.length) {
        this.$message.warning('请先加入至少1个推荐游戏')
        return
      }
      const invalid = this.selectedList.find(item => !item.beizhu || !item.beizhu.trim())
      if (invalid) {
        this.$message.warning('每条推荐都需要填写推荐理由')
        return
      }
      const payload = this.selectedList.map(item => ({
        youxiid: item.youxiid,
        paiming: item.paiming,
        beizhu: item.beizhu.trim()
      }))
      saveEditorTop10(payload).then(() => {
        this.$message.success('小编推荐榜保存成功')
        this.loadEditorTop10()
        this.loadCandidates()
      })
    },
    refreshHot() {
      this.$confirm('将重新计算综合热门榜，是否继续？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateHot().then(() => {
          this.$message.success('综合热门榜已更新')
          this.loadHotList()
        })
      })
    },
    formatImage(value) {
      if (!value) return ''
      if (String(value).indexOf('http') === 0) return value
      return this.$base.url + value
    }
  }
}
</script>

<style scoped>
.rank-page {
  width: 100%;
}
.header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.mode-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.inner-header {
  font-weight: 600;
}
.filter-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.game-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cover {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.game-text {
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}
.game-text small {
  color: #888;
}
.pager {
  margin-top: 12px;
  text-align: right;
}
.reason-list {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.reason-item {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 8px;
}
.reason-title {
  margin-bottom: 6px;
  font-size: 12px;
  color: #606266;
}
</style>
