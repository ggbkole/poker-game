<template>
  <div>
    <div class="MaterialCost">
      <div class="search_box">
        <div class="label">方料余量(mm)</div>
        <div class="item">
          <div>长</div>
          <div>
            <a-input-number
              size="large"
              :step="0.1"
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.flylc"
              :min="0"
            />
          </div>
        </div>
        <div class="item">
          <div>宽</div>
          <div>
            <a-input-number
              size="large"
              :step="0.1"
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.flylk"
              :min="0"
            />
          </div>
        </div>
        <div class="item">
          <div>高</div>
          <div>
            <a-input-number
              size="large"
              :step="0.1"
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.flylg"
              :min="0"
            />
          </div>
        </div>
        <div class="label">棒料余量(mm)</div>

        <div class="item">
          <div>直径</div>
          <div>
            <a-input-number
              size="large"
              :step="0.1"
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.blylzj"
              :min="0"
            />
          </div>
        </div>
        <div class="item">
          <div>长度</div>
          <div>
            <a-input-number
              size="large"
              :step="0.1"
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.blylcd"
              :min="1"
            />
          </div>
        </div>
      </div>
      <a-button style="margin-top: 17px;" type="primary" @click="handleClickSave">
        保存
      </a-button>
    </div>
  </div>
</template>

<script>
import { getAction, postAction, putAction } from '@/api/manage'
export default {
  name: 'MaterialCost',
  components: {},
  data() {
    return {
      FormData: {
        flylc: '',
        flylk: '',
        flylg: '',
        blylzj: '',
        blylcd: ''
      },
      dataList: []
    }
  },
  created() {
    this.loadData()
  },

  methods: {
    loadData() {
      let getUrl = '/ztbj/zttlYl/list'
      getAction(getUrl).then(res => {
        if (res.success && res.result) {
          const { records } = res.result
          console.log(records)
          if (records.length) {
            this.dataList = records
            this.FormData = records[0]
          }
        }
      })
    },
    handleClickSave() {
      if (!this.dataList.length) {
        // 新增
        console.log('新增')
        const data = { ...this.FormData }
        postAction('/ztbj/zttlYl/add', data).then(res => {
          console.log(res)
          if (res.success) {
            this.$message.success('保存成功')
            this.loadData()
          } else {
            this.$message.error('保存失败')
          }
        })
      } else {
        // 编辑
        console.log('编辑')
        putAction('/ztbj/zttlYl/edit', { ...this.FormData }).then(res => {
          console.log(res)
          if (res.success) {
            this.$message.success('保存成功')
            this.loadData()
          } else {
            this.$message.error('保存失败')
          }
        })
      }
    }
  }
}
</script>

<style scoped>
.MaterialCost {
  display: flex;
  justify-content: end;
  align-items: center;
}
.search_box {
  display: flex;
  align-items: center;
}
.label {
  margin-top: 21px;
  margin-right: 21px;
  margin-left: 21px;
}
.item {
  margin: 0 5px;
}
</style>
