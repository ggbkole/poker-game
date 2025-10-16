<template>
  <div class="DivBox">
    <div class="condition">
      <h3><span>订购记录</span></h3>
      <a-form>
        <a-row :gutter="24">
          <a-col :span="10">
            <a-form-item label="订购单号">
              <a-input v-model="queryParam.dgdh" placeholder="请输入订购单号" />
            </a-form-item>
            <a-form-item label="产品型号">
              <a-input v-model="queryParam.cpxh" placeholder="请输入产品型号" />
            </a-form-item>
            <a-form-item label="订购日期">
              <a-date-picker style="width: 35%" v-model="queryParam.DGkgsj" @panelChange="panelChangeOns" />
              <span class="query-group-split-cust"></span>
              <a-date-picker style="width: 35%" v-model="queryParam.DGjgsj" @panelChange="panelChangeOne" />
            </a-form-item>
            <a-form-item label="发货日期">
              <a-date-picker style="width: 35%" v-model="queryParam.FHkgsj" @panelChange="panelChangeOns" />
              <span class="query-group-split-cust"></span>
              <a-date-picker style="width: 35%" v-model="queryParam.FHjgsj" @panelChange="panelChangeOne" />
            </a-form-item>
          </a-col>
          <a-col :span="4"></a-col>
          <a-col :span="10">
            <a-form-model-item label="订购用户">
              <a-radio-group v-model="queryParam.dgyh" :options="options.dgyh" />
            </a-form-model-item>
            <a-form-model-item label="单据状态">
              <a-radio-group v-model="queryParam.djzt" :options="options.djzt" />
            </a-form-model-item>
            <a-form-model-item label="支付状态">
              <a-radio-group v-model="queryParam.zfzt" :options="options.zfzt" />
            </a-form-model-item>
            <a-form-model-item label="单据类型">
              <a-radio-group v-model="queryParam.djlx" :options="options.djlx" />
            </a-form-model-item>
          </a-col>
        </a-row>
        <div style="display: flex;justify-content: center;">
          <a-button type="primary" style="margin-right: 10px;width: 200px;">
            搜索
          </a-button>
          <a-button @click="clearQuery">清除条件</a-button>
        </div>
      </a-form>

    </div>
    <div class="tableBox">
      <div class="totalAll">
        <div class="totalNum">
          <p>
            共找到
            <b>{{ total }}</b>
            条订购记录
          </p>
        </div>
        <a-select v-model="tableTj" style="width: 200px" >
          <a-select-option v-for="item in options.tableTj" :key="item.value" >
            {{ item.label }}
          </a-select-option>
        </a-select>
      </div>

    </div>

  </div>
</template>

<script>
export default {
  name: 'submitList',
  data() {
    return {
      total: 0,
      tableTj: '1',
      queryParam: {
        DGkgsj: null,
        DGjgsj: null,
        FHkgsj: null,
        FHjgsj: null,
      },
      options: {
        tableTj:[
          { label: '按最新日期', value: '1' },
          { label: '按金额大小', value: '2' },
          { label: '按数量', value: '3' },
        ],
        dgyh: [
          { label: '全部用户', value: '全部用户' },
          { label: '指定用户', value: '指定用户' }
        ],
        djzt: [
          { label: '代发货', value: '代发货' },
          { label: '待生产', value: '待生产' },
          { label: '生产中', value: '生产中' },
          { label: '质检中', value: '质检中' },
          { label: '待发货', value: '待发货' },
          { label: '待收货', value: '待收货' },
          { label: '已完成', value: '已完成' },
          { label: '已取消', value: '已取消' }
        ],
        zfzt: [
          { label: '未支付', value: '未支付' },
          { label: '已支付', value: '已支付' }
        ],
        djlx: [
          { label: '标准件', value: '标准件' },
          { label: '非标件', value: '非标件' }
        ]
      }
    }
  },
  methods: {
    clearQuery() {
      this.queryParam = {
        DGkgsj: null,
        DGjgsj: null,
        FHkgsj: null,
        FHjgsj: null,
      }
    }
  }
}
</script>

<style scoped>
p,h3{
  margin: 0;
}
.DivBox {
  min-height: 100vh;
}
.condition,.tableBox{
  background: #fff;
  padding:30px 40px 10px 40px;
  border-radius: 20px;
  width: 100%;
}

.condition{
  margin-bottom: 20px;
}
.condition h3{
  margin-bottom: 10px;
}
.condition h3 span{
  display: inline-block;
  line-height: 50px;
  font-size: 23px;

  border-bottom: 3px solid #4280ff;
}

.tableBox{

}
.tableBox .totalAll{
  display: flex;
  justify-content: space-between;
}
.totalNum{
  font-size: 20px;
  color: black;
}
.totalNum b{
  font-size: 28px;
  color: orange;
}
</style>
