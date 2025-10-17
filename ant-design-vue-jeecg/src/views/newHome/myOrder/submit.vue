<template>
  <div class="DivBox">
    <div class="condition">
      <h3>
        <span>{{ stepArr[stepKey] }}</span>
        <!-- 步骤条 -->
        <div class="stepbox">
          <div id="step" v-for='(item, index) in stepArr' :key="index">
            <div class="step_left " :class="stepKey >= index ? 'bg_class' : ''">
              <div :class="stepKey >= index ? 'step_left_class' : ''"></div>
            </div>
            <div class="step_content" :class="stepKey >= index ? 'bg_class' : ''" :title='item'>
              {{ item }}
            </div>
            <div class="step_right" :class="stepKey >= index ? 'bg_class' : ''">
              <div :class="stepKey >= index ? 'step_right_class' : ''"></div>
            </div>
          </div>
        </div>
      </h3>
      <!-- 表格上报 -->
      <a-form v-if="stepKey != 3">
        <a-row :gutter="24">
          <a-col :span="11">
            <a-form-item label="客户订购单号">
              <a-input v-model="models.dgdh" :disabled="stepKey > 0" placeholder="请输入客户订购单号" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="24">
          <h4>发票信息</h4>
          <a-col :span="11">
            <a-form-item label="是否开发票">
              <a-radio-group v-model="models.zfzt" :disabled="stepKey > 0" :options="options.zfzt" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="24">
          <h4>订购信息</h4>
          <a-col :span="20">
            <a-form-item label="公司名称">
              <a-input v-model="models.cpxh" :disabled="stepKey > 0" placeholder="请输入公司名称" />
            </a-form-item>
          </a-col>
          <a-col :span="20">
            <a-row :gutter="24">
              <a-col :span="12">
                <a-form-item label="订购人">
                  <a-input v-model="models.dgr" :disabled="stepKey > 0" placeholder="请输入订购人" />
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item label="部门">
                  <a-input v-model="models.bm" :disabled="stepKey > 0" placeholder="请输入部门" />
                </a-form-item>
              </a-col>
            </a-row>
          </a-col>
        </a-row>
        <a-row :gutter="24">
          <h4>收货地址</h4>
          <a-col :span="20">
            <a-form-item label="地址">
              <a-input v-model="models.address" :disabled="stepKey > 0" placeholder="请输入地址" />
            </a-form-item>
          </a-col>
          <a-col :span="20">
            <a-row :gutter="24">
              <a-col :span="8">
                <a-form-item label="收件人">
                  <a-input v-model="models.sjr" :disabled="stepKey > 0" placeholder="请输入收件人" />
                </a-form-item>
              </a-col>
              <a-col :span="8">
                <a-form-item label="电话">
                  <a-input v-model="models.phone" :disabled="stepKey > 0" placeholder="请输入电话" />
                </a-form-item>
              </a-col>
              <a-col :span="8">
                <a-form-item label="部门">
                  <a-input v-model="models.bms" :disabled="stepKey > 0" placeholder="请输入部门" />
                </a-form-item>
              </a-col>
            </a-row>
          </a-col>
        </a-row>
        <a-row :gutter="24">
          <h4>订购信息</h4>
          <div style="display: flex;gap: 10px;padding-left: 10px;">
            <a-button type="primary">文件导入</a-button>
            <a-button :disabled="selectedRowKeys.length === 0" type="primary" @click="copyRow">复制</a-button>
            <a-button :disabled="selectedRowKeys.length === 0" type="danger" @click="deleteRow">删除</a-button>
          </div>
        </a-row>

        <a-table v-if="columns.length>0" style="margin: 20px 0;" row-key="id" :columns="columns" :data-source="dataSource"
          :row-selection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" :pagination="false" bordered>
          <template slot="name" slot-scope="text,row">
            <div v-if="stepKey == 0" style="display: flex;gap: 10px;flex-direction: column;">
              <a-input v-model="row.mxh" placeholder="请输入客户零件号/模号/料号" />
              <a-input v-model="row.cpxh" placeholder="请输入产品型号" />
              <a-input v-model="row.cpxm" placeholder="请输入产品名称" />
            </div>
            <div v-else>
              <p>{{ row.mxh }}</p>
              <p>{{ row.cpxh }}</p>
              <p>{{ row.cpxm }}</p>
            </div>
          </template>


          <template slot="num" slot-scope="text,row">
            <div v-if="stepKey == 0">
              <a-input-number style="width: 80%;" v-model="row.num" :min="0" placeholder="请输入数量" />
            </div>
            <div v-else>
              {{ text }}
            </div>
          </template>
          <template slot="moneys" slot-scope="text,row">
            {{ row.num * row.money}}
          </template>

        </a-table>

        <a-row :gutter="24" v-if="stepKey == 2">
          <a-col :span="11">
            <div class="totalNum">
              <p>
                订单商品
                <b>{{ total }}</b>
                件
              </p>
            </div>
          </a-col>
          <a-col :span="3">
          </a-col>

          <a-col :span="10" class="totalPrice">
            <p>
              产品未税价格(元)：<span>{{ totalPrice }}</span>
            </p>

            <p>
              运费(元)： <span>到付</span>
            </p>
            <p>
              运费折扣(元)：<span> 0.00 </span>
            </p>
            <p>
              税金(元)：<span>{{ tax }}</span>
            </p>

          </a-col>
        </a-row>
        <div class="totalPrice" v-if="stepKey == 2" style="line-height: 50px;background: #ffe9bd;">
          <p>
            含税总金额(元)：<span style="font-size: 20px;color: red">{{ totalTaxPrice }}</span>
          </p>
        </div>


        <!-- 支付方式 -->
        <a-row :gutter="24" v-if="stepKey == 2" style="margin: 20px 0;" class="payWay">
          <h4 style="margin: 0;">支付方式</h4>
          <div class="payWayA">
           <div class="dtt">支付方式</div>
           <div class="ddd">
            <p><a-checkbox >在线支付:即时到账，支持大部分第三方支付平台</a-checkbox></p>
            <p><a-checkbox >银行转账:请在提交订单后含税总金额汇款</a-checkbox></p>
           </div>
          </div>
          <p>
            <a-checkbox >
            我已阅读并同意
            <a>交易条款</a>
            。
            </a-checkbox>
          </p>
        </a-row>


        <div style="display: flex;justify-content: right;margin: 20px 0;">
          <a-button v-if="stepKey > 0 && stepKey != 3"  style="margin-right: 10px;width: 150px;"
            @click="onStep(0)">
            返回修改
          </a-button>
          <a-button  type="primary" style="margin-right: 10px;width: 150px;" @click="onStep(1)">
            {{stepKey>=2?"订购":"下一步"}}
          </a-button>
        </div>
      </a-form>

      <div v-if="stepKey == 3" style="height: 60vh;">
        <p style="line-height: 80px;font-size: 16px;color: #000;">
          此订单有效期为【2025-11-20 00:00】，过期后此单将自动取消，请在此日期之前支付。
        </p>
        <h4 style="margin: 0;">订单概要</h4>

        <a-descriptions style="margin: 20px 0;" bordered :column="1" size="small">
          <a-descriptions-item label="订单号">

            <div style="display: flex; align-items: center;gap: 10px;">
              <a>103382173</a>
            </div>

          </a-descriptions-item>
          <a-descriptions-item label="商品数量">
            {{ total }}件
          </a-descriptions-item>
          <a-descriptions-item label="含税总金额(元)">
            {{ totalTaxPrice }}
          </a-descriptions-item>

          <a-descriptions-item label="支付方式">
            现金
          </a-descriptions-item>
          <a-descriptions-item label="订购日期">
            {{ moment().format('YYYY-MM-DD') }}
          </a-descriptions-item>
        </a-descriptions>

        <a-row :gutter="24" style="margin: 20px 0;">
          <h4 style="margin: 0;">支付方式</h4>
          <div class="call">
            <div v-for="(item,index) in calls" :key="index" @click="callsKey = item.name">
              <img :src="item.img" alt="">
              <span>{{ item.name }}</span>
              <a-radio :checked="callsKey == item.name" ></a-radio>
            </div>
          </div>
        </a-row>

        <div style="display: flex;justify-content: right;margin: 20px 0;">
          
          <a-button  type="primary" style="margin-right: 10px;width: 150px;">
            订购
          </a-button>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
import moment from 'moment'

export default {
  name: 'submitList',
  data() {
    return {
      callsKey: '',
      calls: [
        {
          img: require('@/assets/newHome/zfb.png'),
          name: '支付宝',
        },
        {
          img: require('@/assets/newHome/wx.png'),
          name: '微信支付',
        },
      ],

      stepArr: ['订单输入', '指定发货日', '订单确认','订单完成'],
      stepKey: 0,

      selectedRowKeys: [],
      selectionRows: [],
      dataSource: [
        {
          id: 1,
          mxh: '',
          cpxh: '',
          cpxm: '',
          num: 0,
          money: 41.33,
          Netime: moment().format('YYYY-MM-DD'),
          time: moment().format('YYYY-MM-DD'),

        },
        {
          id: 2,
          mxh: '',
          cpxh: '',
          cpxm: '',
          num: 0,
          money: 41.33,
          Netime: moment().format('YYYY-MM-DD'),
          time: moment().format('YYYY-MM-DD'),
        },
        {
          id: 3,
          mxh: '',
          cpxh: '',
          cpxm: '',
          num: 0,
          money: 41.33,
          Netime: moment().format('YYYY-MM-DD'),
          time: moment().format('YYYY-MM-DD'),
        },
      ],
      columnsC:[
        {
          title: '含税单价(元)',
          align: "center",
          dataIndex: 'money',
          
        },
        {
          title: '小计',
          align: "center",
          dataIndex: 'moneys',
          scopedSlots: {
            customRender: 'moneys'
          }
        },
        {
          title: '发货日期',
          align: "center",
          dataIndex: 'Netime',
          
        },
      ],
      columnsB:[
        {
          title: '含税单价(元)',
          align: "center",
          dataIndex: 'money',
          scopedSlots: {
            customRender: 'money'
          }
        },
        {
          title: '最早发货日',
          align: "center",
          dataIndex: 'time',
          
        },
        {
          title: '发货日期',
          align: "center",
          dataIndex: 'Netime',
          
        },
      ],
      columnsA: [
        {
          title: '序号',
          dataIndex: '',
          key: 'rowIndex',
          width: 80,
          align: "center",
          customRender: function (t, r, index) {
            return parseInt(index) + 1;
          }
        },
        {
          title: (<div>
            <span>客户零件号/模号/料号</span><br />
            <span>产品型号<span style="color: red;display: inline-block;margin-left:20px;">*产品型号或客户零件号/模号/料号至少填一项</span></span><br />
            <span> <span style="color: red;">*</span> 产品名称</span>
          </div>),
          dataIndex: 'name',
          scopedSlots: {
            customRender: 'name'
          }
        },
        {
          title: (<div>
            <span> <span style="color: red;">*</span> 数量</span>
          </div>),
          align: "center",
          dataIndex: 'num',
          scopedSlots: {
            customRender: 'num'
          }
        },

      ],
      tableTj: '1',
      models: {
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
          { label: '待订单', value: '待订单' },
          { label: '不订单', value: '不订单' },
          { label: '已订单', value: '已订单' },
          { label: '已订购', value: '已订购' },
          { label: '已失效', value: '已失效' }
        ],
        zfzt: [
          { label: '不需要', value: '不需要' },
          { label: '需要', value: '需要' }
        ],
        djlx: [
          { label: '标准件', value: '标准件' },
          { label: '非标件', value: '非标件' }
        ]
      }
    }
  },
  computed: {
    columns() {
      if(this.stepKey === 0) {
        return this.columnsA
      }
      if(this.stepKey === 1) {
        return [...this.columnsA, ...this.columnsB]
      }
      return [...this.columnsA, ...this.columnsC]
    },
    total() {
      return this.dataSource.reduce((acc, cur) => acc + cur.num, 0);
    },
    totalPrice() {
      return parseFloat((this.dataSource.reduce((acc, cur) => acc + cur.num * cur.money, 0)).toFixed(2));
    },
    tax() {
      return parseFloat((this.totalPrice * 0.13).toFixed(2));
    },
    totalTaxPrice() {
      return parseFloat((this.totalPrice + this.tax).toFixed(2));
    }
  },
  methods: {
    moment,
    onStep(num) {
      if (!num) {
        this.stepKey > 0 && this.stepKey--
      } else {
        this.stepKey < this.stepArr.length - 1 && this.stepKey++
      }
    },
    copyRow() {
      if (this.selectedRowKeys.length === 0) {
        this.$message.warning('请选择要复制的行');
        return;
      }
      const selectedRows = this.selectionRows.map(row => {
        return {
          ...row,
          id: row.id + new Date().getTime(),
        }
      });
      this.dataSource = [...this.dataSource, ...selectedRows];
      this.selectedRowKeys = [];
      this.selectionRows = [];
      this.$message.success('复制成功');
    },
    deleteRow() {
      if (this.selectedRowKeys.length === 0) {
        this.$message.warning('请选择要删除的行');
        return;
      }
      console.log(this.selectedRowKeys)
      this.dataSource = this.dataSource.filter(row => !this.selectedRowKeys.includes(row.id));
      this.selectedRowKeys = [];
      this.selectionRows = [];
      this.$message.success('删除成功');
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys;
      this.selectionRows = selectionRows;
    },
    clearQuery() {
      this.models = {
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
::v-deep .ant-descriptions-bordered .ant-descriptions-item-label {
  background-color: #e6f7ff;
  text-align: right;
  width: 150px;
}

p,
h3,
h4 {
  margin: 0;
}

.DivBox {}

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
  position: relative;
}

.condition h3 span {
  display: inline-block;
  line-height: 50px;
  font-size: 23px;

  border-bottom: 3px solid #4280ff;
}

.condition h4 {
  margin-bottom: 10px;
  line-height: 30px;
  font-size: 16px;
  padding-left: 8px;
  border-left: 10px solid #4280ff;
  color: #000;
  margin-left: 10px;
}

.stepbox {
  float: right;
  display: flex;
}

#step {
  width: 110px;
  height: 30px;
  text-align: center;
  line-height: 30px;
  font-size: 15px;
  display: flex;
  color: #262626;
  margin-bottom: 5px;
}

#step .step_right>div {
  position: absolute;
  top: 0;
  right: -25px;
  width: 0;
  border-top: 15px solid transparent;
  border-bottom: 15px solid transparent;
  border-left: 25px solid #e3e3e3;
}

#step .step_content {
  width: 100%;
  background-color: #e3e3e3;
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
  position: relative;
  font-weight: bold;
}

#step .step_content>p {
  color: #fff !important;
  width: 100%;
  line-height: 20px;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
}

#step .step_content>span {
  color: #fff !important;
  font-size: 10px;
  position: absolute;
  bottom: -25%;
  left: 0;
  margin: 0;
}

.bg_class {
  background-color: #4280ff !important;
  color: #fff !important;
}

.step_left_class {
  border-top: 15px solid #4280ff !important;
  border-bottom: 15px solid #4280ff !important;
}


.step_right_class {
  border-left: 25px solid #4280ff !important;
}

#step:last-child .step_right .step_right_class {
  border-top: 15px solid #4280ff !important;
  border-bottom: 15px solid #4280ff !important;
  border-left: 25px solid #4280ff;
}

#step>div {
  position: relative;
}

#step .step_right,
.step_left {
  width: 1px;
}

#step .step_right {
  margin-right: 30px;
  background-color: #e3e3e3;
}

#step .step_left>div {
  position: absolute;
  top: 0;
  left: -29px;
  width: 0;
  border-top: 15px solid #e3e3e3;
  border-bottom: 15px solid #e3e3e3;
  border-left: 30px solid transparent;
}

#step:first-child .step_left>div {
  border-left: 30px solid #4280ff;
}




.tableBox {}

.tableBox .totalAll {
  display: flex;
  justify-content: space-between;
}

.totalNum {
  font-size: 18px;
  color: black;
  text-align: right;
  line-height: 40px;

}

.totalNum b {
  font-size: 23px;
  color: rgb(255, 0, 0);
  margin-left: 20px;
}

.totalPrice p {
  display: flex;
  font-size: 18px;
  color: black;
  justify-content: flex-end;
  line-height: 40px;
}

.totalPrice p span {
  width: 200px;
  text-align: center;
}

/* 支付方式 */
.payWayA{
  display: flex;
  border: 1px solid #e3e3e3;
  margin: 20px 0;
}
.payWayA .dtt{
  width: 150px;
  line-height: 80px;
  text-align: center;
  background-color: #e6f7ff;
  font-size: 16px;

}
.payWayA .ddd{
  flex: 1;
}
.payWayA .ddd p{
  line-height: 30px;
  border: 1px solid #e3e3e3;
  padding: 5px;
 text-indent: 10px;
  color: #262626;
}
.payWay >p{
  text-align: right;
  font-size: 16px;
  color: #262626;

}

.call{
  display: flex;
  margin: 10px 0;
  gap: 20px;
}
.call >div{
  width: 200px;
  height: 70px;
  padding: 10px;
  display: flex;
  align-items: center;
  border-radius: 5px;
  box-shadow: 2px 2px 8px #c2c2c2;
  cursor: pointer;
}
.call img{
  width: 50px;
  height: 50px;
  margin-right: 10px;
}
.call span{
  line-height: 30px;
  font-size: 16px;
  color: #262626;
  margin-right: 20px;

}



</style>
