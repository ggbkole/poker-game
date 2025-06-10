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
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.flyl.length"
              :min="0"
            />
          </div>
        </div>
        <div class="item">
          <div>宽</div>
          <div>
            <a-input-number size="large" style="width: 80px;" id="inputNumber" v-model="FormData.flyl.width" :min="0" />
          </div>
        </div>
        <div class="item">
          <div>高</div>
          <div>
            <a-input-number
              size="large"
              style="width: 80px;"
              id="inputNumber"
              v-model="FormData.flyl.height"
              :min="0"
            />
          </div>
        </div>
        <div class="label">棒料余量(mm)</div>

        <div class="item">
          <div>直径</div>
          <div>
            <a-input-number size="large" style="width: 80px;" id="inputNumber" v-model="FormData.blyl.zj" :min="0" />
          </div>
        </div>
        <div class="item">
          <div>长度</div>
          <div>
            <a-input-number size="large" style="width: 80px;" id="inputNumber" v-model="FormData.blyl.cd" :min="1" />
          </div>
        </div>
      </div>
      <a-button style="margin-top: 17px;" type="primary" @click="submit">
        保存
      </a-button>
    </div>
  </div>
</template>

<script>
import { getAction, postAction, putAction } from '@/api/manage'
import { getVariableByCode } from '@/utils/util'
export default {
  name: 'MaterialCost',
  components: {},
  data() {
    return {
      FormData: {
        blyl: {
          cd: '',
          zj: ''
        },
        flyl: {
          height: '',
          length: '',
          width: ''
        }
      },
      defaultForm: {},
      dataList: []
    }
  },
  created() {
    this.loadData()
    this.searchCode()
  },

  methods: {
    loadData() {
      // const data = getVariableByCode('mpyl')
      // this.FormData = {
      //   ...this.FormData,
      //   ...data
      // }
      // console.log('data', data)
      // let getUrl = '/ztbj/zttlYl/list'
      // getAction(getUrl).then(res => {
      //   if (res.success && res.result) {
      //     const { records } = res.result
      //     console.log(records)
      //     if (records.length) {
      //       this.dataList = records
      //       this.FormData = records[0]
      //     }
      //   }
      // })
    },
    loadData() {
      let getUrl = '/variableRescord/sysVariableRecord/queryByCode?code=mpyl'
      getAction(getUrl).then(res => {
        if (res.success && res.result) {
          let data = res.result
          this.FormData = JSON.parse(data.json)
          console.log('this.formData', this.FormData)
        }
      })
    },
    searchCode() {
      console.log('222222222')

      // 携带参数查询
      let getUrl =
        '/variableRescord/sysVariableRecord/list?_t=1749541304&superQueryParams=%255B%257B%2522rule%2522:%2522eq%2522,%2522type%2522:%2522string%2522,%2522dictCode%2522:%2522%2522,%2522extendOption%2522:%255B%2522Y%2522,%2522N%2522%255D,%2522val%2522:%2522mpyl%2522,%2522field%2522:%2522code%2522%257D%255D&superQueryMatchType=and&column=createTime&order=desc&field=id,,,model,type_dictText,code,json,remarks,action&pageNo=1&pageSize=10'
      getAction(getUrl).then(res => {
        console.log('111111111', res)
        if (res.success && res.result) {
          if (res.result.records.length) {
            this.defaultForm = res.result.records[0]
          }
        }
      })
    },
    submit() {
      console.log('formData', this.FormData)
      const data = {
        ...this.defaultForm,
        json: JSON.stringify(this.FormData)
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
    }
    // handleClickSave() {
    //   if (!this.dataList.length) {
    //     // 新增
    //     console.log('新增')
    //     const data = { ...this.FormData }
    //     postAction('/ztbj/zttlYl/add', data).then(res => {
    //       console.log(res)
    //       if (res.success) {
    //         this.$message.success('保存成功')
    //         this.loadData()
    //       } else {
    //         this.$message.error('保存失败')
    //       }
    //     })
    //   } else {
    //     // 编辑
    //     console.log('编辑')
    //     putAction('/ztbj/zttlYl/edit', { ...this.FormData }).then(res => {
    //       console.log(res)
    //       if (res.success) {
    //         this.$message.success('保存成功')
    //         this.loadData()
    //       } else {
    //         this.$message.error('保存失败')
    //       }
    //     })
    //   }
    // }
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
