<template>
  <div>
    <a-card style="border: none;">
      <div class="otherCosts">
        <div class="conter">
          <div>
            <div class="title-name">其他费用设置</div>
            <div class="easyConsumptionBox">
              <div class="lableName">
                税率（%）
              </div>
              <div class="numberMYB">
                <a-input-number size="large" style="width: 200px;" id="inputNumber" v-model="formData.sl" :min="0" />
              </div>
            </div>
          </div>
          <div>
            <div class="title-name">管理费率&利润率费用设置</div>
            <div class="easyConsumptionBox">
              <div style="width: 200px;height: 38px;margin-right: 20px;margin-top: 11px;">
                <a-select
                  placeholder="请选择客户信息"
                  v-model="khxx"
                  style="width: 100%"
                  option-filter-prop="children"
                  show-search
                  :filter-option="filterOption"
                >
                  <!-- @change="handleChange" -->
                  <a-select-option
                    v-for="(item, index) in OPTIONSList"
                    :key="item.label"
                    :value="item.value"
                    @click="handleChange(index)"
                  >
                    {{ item.label }}
                  </a-select-option>
                </a-select>
              </div>
              <div class="lableName">
                管理费率&利润率(%)
              </div>
              <div class="numberMYB">
                <a-input-number size="large" style="width: 200px;" id="inputNumber" v-model="lrl" disabled :min="0" />
              </div>
              <a-button v-if="false" style="margin-left: 10px;" type="primary" @click="handleClickItem">
                配置
              </a-button>
            </div>
          </div>

          <!-- <div>3</div> -->
        </div>
        <div class="iconBoxMYB">
          <div class="title-name">
            包装费（元）
            <div class="numberMYB">
              <a-input-number size="large" style="width: 200px;" id="inputNumber" v-model="formData.bzf" :min="0" />
            </div>
          </div>
          <div class="title-name">
            运输费（元）
            <div class="numberMYB">
              <a-input-number size="large" style="width: 200px;" id="inputNumber" v-model="formData.ysf" :min="0" />
            </div>
          </div>
        </div>
        <div class="">
          <a-button type="primary" @click="submit" style="margin-bottom: 10px; margin-left: 16px;">
            保存
          </a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script>
import { getAction, postAction, putAction, deleteAction } from '@api/manage'

export default {
  name: 'cncQuotation',
  components: {},
  data() {
    return {
      current: 2,
      value: undefined,
      visible: false,
      addVisible: false,
      pagination: {},
      dataSource: [],
      OPTIONSList: [],
      dataItem: {},
      formData: {
        bzf: '',
        sl: '',
        ysf: '',
        glfl: ''
      },
      lrl: '', // 利润率
      khxx: '',
      defaultForm: {},
      form: this.$form.createForm(this, { name: '', profit: '' })
    }
  },
  created() {
    this.searchCode()
    this.loadData()
    this.getCustomerInfoList()
  },

  methods: {
    handleChange(index) {
      this.lrl = this.OPTIONSList[index].lrl
    },
    filterOption(input, option) {
      return option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
    },
    getCustomerInfoList() {
      const params = {
        pageNo: 1,
        pageSize: 999
      }
      getAction('/ZtKhxx/ztKhxx/list', params).then(res => {
        console.log('res', res)
        if (res.success && res.code === 200) {
          const { records } = res.result
          this.OPTIONSList = records.map(item => {
            return {
              ...item,
              value: item.id,
              label: item.name
            }
          })
          if (this.OPTIONSList.length > 0) {
            this.khxx = this.OPTIONSList[0].label
            this.handleChange(0)
          }
        } else {
          this.$message.warning(res.message)
        }
      })
      this.OPTIONSList = []
    },
    loadData() {
      let getUrl = '/variableRescord/sysVariableRecord/queryByCode?code=qtcb'
      getAction(getUrl).then(res => {
        if (res.success && res.result) {
          let data = res.result
          this.dataItem.id = data.id
          let obj = JSON.parse(data.json)
          console.log('obj----------------------------------', obj)
          this.formData = obj
          this.dataItem.json = obj
        }
      })
    },
    searchCode() {
      // 携带参数查询
      const getUrl =
        '/variableRescord/sysVariableRecord/list?_t=1749107396&superQueryParams=%255B%257B%2522rule%2522:%2522eq%2522,%2522type%2522:%2522string%2522,%2522dictCode%2522:%2522%2522,%2522extendOption%2522:%255B%2522Y%2522,%2522N%2522%255D,%2522val%2522:%2522qtcb%2522,%2522field%2522:%2522code%2522%257D%255D&superQueryMatchType=and&column=createTime&order=desc&field=id,,,model,type_dictText,code,json,remarks,action&pageNo=1&pageSize=10'
      getAction(getUrl).then(res => {
        console.log('defaultForm ', res)
        if (res.success && res.result) {
          if (res.result.records.length) {
            this.defaultForm = res.result.records[0]
            console.log('this.defaultForm', this.defaultForm)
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
    addHandleOk() {
      this.form.validateFields(err => {
        if (!err) {
          console.info('success')
        }
      })
    },
    handleSubmit() {},
    handleTableChange(pagination, filters, sorter) {
      console.log(pagination)
      const pager = { ...this.pagination }
      pager.current = pagination.current
      this.pagination = pager
    }
  }
}
</script>

<style scoped>
.otherCosts {
  height: 100%;
  width: 100%;
}
.conter {
  display: flex;
  justify-content: flex-start;
  border-bottom: 1px solid #ccc;
}
.conter > div {
  flex: 1;
}
.title-name {
  font-size: 16px;
  width: 100%;
  text-align: left;
  margin-bottom: 10px;
  padding-left: 16px;
  font-weight: 700;
  box-sizing: border-box;
}
.easyConsumptionBox {
  padding-bottom: 16px;
  padding-left: 16px;
  display: flex;
  justify-content: flex-start;
  align-items: center;
}
.lableName {
  width: 160px;
  text-align: left;
  /* color: #000000bd; */
  font-size: 14px;
}
.numberMYB {
  margin-top: 10px;
}
.iconBoxMYB {
  display: flex;
  padding-top: 10px;
}
.item {
  width: 50%;
  display: flex;
  margin-bottom: 10px;
  align-items: center;
}
.easyConsumptionBox {
  flex-wrap: wrap;
}
/deep/ .ant-select-selection--single {
  height: 38px;
}
/deep/ .ant-select-selection__rendered {
  line-height: 38px;
}
</style>
