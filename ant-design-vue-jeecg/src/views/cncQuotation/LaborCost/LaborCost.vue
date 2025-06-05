<template>
  <div>
    <a-card style="border: none;">
      <div class="otherCosts">
        <a-button type="primary" @click="submit" style="margin-bottom: 10px;">
          保存
        </a-button>

        <a-descriptions title="设计费" layout="vertical" bordered style="width: 80%;">
          <a-descriptions-item label="设计费（元/小时）">
            <a-input-number id="inputNumber" v-model="formData.sjf.sjf" :min="0" />
          </a-descriptions-item>
          <a-descriptions-item label="设计时间（相对加工时长的比例系数）">
            <a-input-number id="inputNumber" v-model="formData.sjf.sjxs" :min="0" />
          </a-descriptions-item>
          <!-- <a-descriptions-item label="合计（元）">
            {{ floor(multiply(formData.sjf.sjf, formData.sjf.sjsj), 2) }}
          </a-descriptions-item> -->
        </a-descriptions>
        <a-descriptions title="编程费" layout="vertical" bordered style="margin-top: 20px;width: 80%;">
          <a-descriptions-item label="人工编程（元/小时）">
            <a-input-number id="inputNumber" v-model="formData.bcf.bcf" :min="0" />
          </a-descriptions-item>
          <a-descriptions-item label="人工时间（相对加工时长的比例系数）">
            <a-input-number id="inputNumber" v-model="formData.bcf.bcxs" :min="0" />
          </a-descriptions-item>
          <!-- <a-descriptions-item label="合计（元）">
            {{ floor(multiply(formData.bcf.rgbcf, formData.bcf.rgsj), 2) }}
          </a-descriptions-item> -->
        </a-descriptions>
        <a-descriptions title="值机费" layout="vertical" bordered style="margin-top: 20px; width: 80%;">
          <a-descriptions-item label="值机价格（元/小时）">
            <a-input-number id="inputNumber" v-model="formData.tjf.tjjg" :min="0" />
          </a-descriptions-item>
          <a-descriptions-item label="固定值机时长( 分钟）">
            <a-input-number id="inputNumber" v-model="formData.tjf.tjsj" :min="0" />
          </a-descriptions-item>
          <!-- <a-descriptions-item label="合计（元）">
            {{ floor(multiply(formData.tjf.tjjg, formData.tjf.tjsj), 2) }}
          </a-descriptions-item> -->
        </a-descriptions>
        <div
          v-if="false"
          class=""
          style="margin-top: 10px;display: flex; justify-content: space-between; width: 80%;background: #ebebeb;padding: 5px 0;"
        >
          <!-- 人工费合计 {{ multiply(15, 2) }}  -->
          <div></div>
          <div class="total">
            人工费合计 ￥

            <span style="color: #3abdc3;font-weight: 700;">{{
              floor(
                sum([
                  multiply(formData.sjf.sjf, formData.sjf.sjsj),
                  multiply(formData.bcf.rgbcf, formData.bcf.rgsj),
                  multiply(formData.tjf.tjjg, formData.tjf.tjsj)
                ]),
                2
              )
            }}</span>
            元
          </div>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script>
import { multiply, sum, floor } from 'lodash'
import { getAction, postAction, putAction, deleteAction } from '@api/manage'
import Splitpane from 'vue-splitpane'

export default {
  name: 'cncQuotation',
  components: {},
  data() {
    return {
      multiply,
      sum,
      floor,
      current: 2,
      value: undefined,
      visible: false,
      addVisible: false,
      pagination: {},
      dataSource: [],
      dataItem: {},
      formData: {
        sjf: { sjf: '', sjxs: '' },
        bcf: { bcf: '', bcxs: '' },
        tjf: { tjjg: '', tjsj: '' }
      },
      defaultForm: {}
    }
  },
  created() {
    this.searchCode()
    this.loadData()
  },

  methods: {
    loadData() {
      let getUrl = '/variableRescord/sysVariableRecord/queryByCode?code=rgcb'
      getAction(getUrl).then(res => {
        if (res.success && res.result) {
          let data = res.result
          this.dataItem.id = data.id
          let obj = JSON.parse(data.json)
          this.formData = obj
          this.dataItem.json = obj
          console.log('formData', this.formData)
        }
      })
    },
    searchCode() {
      // 携带参数查询
      let getUrl =
        '/variableRescord/sysVariableRecord/list?_t=1746756193&superQueryParams=%255B%257B%2522rule%2522:%2522eq%2522,%2522type%2522:%2522string%2522,%2522dictCode%2522:%2522%2522,%2522extendOption%2522:%255B%2522Y%2522,%2522N%2522%255D,%2522val%2522:%2522rgcb%2522,%2522field%2522:%2522code%2522%257D%255D&superQueryMatchType=and&menuId=1919952467181568001&column=createTime&order=desc&field=id,,,model,type_dictText,code,json,remarks,action&pageNo=1&pageSize=10'
      getAction(getUrl).then(res => {
        if (res.success && res.result) {
          if (res.result.records.length) {
            this.defaultForm = res.result.records[0]
          }
        }
      })
    },

    handleClickItem() {
      this.visible = true
    },
    handleClickItemAdd() {
      this.addVisible = true
    },
    handleOk() {},
    submit() {
      console.log('formData', this.formData)
      const data = {
        ...this.defaultForm,
        json: JSON.stringify(this.formData)
      }
      console.log('data------', data)
      putAction('/variableRescord/sysVariableRecord/edit', data).then(res => {
        if (res.success) {
          this.$message.success('保存成功')
          this.loadData()
        } else {
          this.$message.error('保存失败')
        }
      })
    },
    handleSubmit() {}
  }
}
</script>

<style scoped>
.otherCosts {
  height: 100%;
  width: 100%;
}
/deep/ .ant-descriptions-title {
  margin-bottom: 10px;
  position: relative;
  padding-left: 5px;
}
/deep/ .ant-descriptions-title:before {
  content: ' ';
  display: inline-block;
  height: 18px;
  width: 5px;
  background: #1890ff;
  position: absolute;
  top: 3px;
  left: -3px;
  border-radius: 5px;
}
/deep/ .ant-descriptions-bordered .ant-descriptions-item-label {
  text-align: center;
  width: 33.33%;
}
/deep/ .ant-descriptions-bordered .ant-descriptions-item-content {
  text-align: center;
  padding: 7px 12px;
}
.total {
  margin-right: 5vw;
  /* font-weight: 700; */
  font-size: 15px;
}
</style>
