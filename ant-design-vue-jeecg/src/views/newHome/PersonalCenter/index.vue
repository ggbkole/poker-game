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
              <a-date-picker style="width: 35%" v-model="queryParam.DGkgsj" />
              <span class="query-group-split-cust"></span>
              <a-date-picker style="width: 35%" v-model="queryParam.DGjgsj" />
            </a-form-item>
            <a-form-item label="发货日期">
              <a-date-picker style="width: 35%" v-model="queryParam.FHkgsj" />
              <span class="query-group-split-cust"></span>
              <a-date-picker style="width: 35%" v-model="queryParam.FHjgsj" />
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
            <b>{{ dataSource.length }}</b>
            条订购记录
          </p>
        </div>
        <a-select v-model="tableTj" style="width: 200px">
          <a-select-option v-for="item in options.tableTj" :key="item.value">
            {{ item.label }}
          </a-select-option>
        </a-select>
      </div>
      <a-table :columns="columns" :data-source="dataSource" bordered>
        <template slot="name" slot-scope="text,row">
          <div style="display: flex;align-items: center;">
            <img style="width: 60px;height: 60px;margin-right: 10px;" :src="require('@/assets/newHome/img2.png')" />
            <div>
              <span>1</span><br />
              <span>LMKLUU-20</span><br />
              <span>直线轴承 加长法兰型 圆法兰·方法兰</span>
            </div>
          </div>
        </template>


        <template slot="action" slot-scope="text">
          <a-button type="primary">
            付款
          </a-button>
        </template>
      </a-table>

    </div>

  </div>
</template>

<script>
export default {
  name: 'PersonalCenter',
  data () {
    return {
      dataSource: [
        {
          name: '',
          num: '1',
          time: '2025/10/17',
          money: '206.65',
          state: '',
          rowSpan: true,
        },
        {
          name: '',
          num: '1',
          time: '2025/10/17',
          state: '',
        },
        {
          name: '',
          num: '1',
          time: '2025/10/17',
          state: '',
        },
      ],
      columns: [
        {
          title: (<div>
            <span>客户零件号/模号/料号</span><br />
            <span>产品型号</span><br />
            <span>产品名称</span>
          </div>),
          dataIndex: 'name',
          scopedSlots: {
            customRender: 'name'
          }
        },
        {
          title: '数量',
          align: "center",

          dataIndex: 'num',
        },
        {
          title: '发货日期',
          align: "center",

          dataIndex: 'time',
        },
        {
          title: '含税总金额(元)',
          align: "center",
          dataIndex: 'money',
          customRender: (value, row, index) => {
            // 创建包含样式的 HTML 结构
            const moneyContent = (
              <div>
                <p style="color: red; font-size: 30px; margin: 0;">{value}</p>
                <p style="margin: 0;">现金</p>
              </div>);
            const obj = {
              children: '',
              attrs: {
              },
            }
            if (row.rowSpan) {
              obj.children = moneyContent
              obj.attrs.rowSpan = 3
            } else {
              obj.children = value
              obj.attrs.rowSpan = 0
            }
            return obj;
          }
        },
        {
          title: '状态',
          align: "center",
          dataIndex: 'state',
          customRender: (value, row, index) => {
            // 创建包含样式的 HTML 结构
            const moneyContent = (
              <div>
                <p style="margin:10px 0;color: orange;">待付款</p>
                <p style="margin: 0;color: blue;">订单详情</p>
              </div>
            );
            const obj = {
              children: '',
              attrs: {
              },
            }
            if (row.rowSpan) {
              obj.children = moneyContent
              obj.attrs.rowSpan = 3
            } else {
              obj.children = value
              obj.attrs.rowSpan = 0
            }
            return obj;
          }
        },
        {
          title: '操作',
          align: "center",
          dataIndex: 'action',
          customRender: (value, row, index) => {
            const moneyContent = (
              <a-button type="primary">
                付款
              </a-button>
            );
            const obj = {
              children: '',
              attrs: {
              },
            }
            if (row.rowSpan) {
              obj.children = moneyContent
              obj.attrs.rowSpan = 3
            } else {
              obj.children = value
              obj.attrs.rowSpan = 0
            }
            return obj;
          },
        },
      ],
      total: 0,
      tableTj: '1',
      queryParam: {
        DGkgsj: null,
        DGjgsj: null,
        FHkgsj: null,
        FHjgsj: null,
      },
      options: {
        tableTj: [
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
    clearQuery () {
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
p,
h3 {
  margin: 0;
}

.DivBox {
  min-height: 100vh;
}

.condition,
.tableBox {
  background: #fff;
  padding: 30px 40px 10px 40px;
  border-radius: 20px;
  width: 100%;
}

.condition {
  margin-bottom: 20px;
}

.condition h3 {
  margin-bottom: 10px;
}

.condition h3 span {
  display: inline-block;
  line-height: 50px;
  font-size: 23px;

  border-bottom: 3px solid #4280ff;
}

.tableBox {}

.tableBox .totalAll {
  display: flex;
  justify-content: space-between;
}

.totalNum {
  font-size: 20px;
  color: black;
}

.totalNum b {
  font-size: 28px;
  color: orange;
}
</style>
