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
      <a-form v-if="stepKey != 2">
        <a-row :gutter="24">
          <a-col :span="11">
            <a-form-item label="客户订购单号">
              <a-input v-model="models.dgdh" :disabled="stepKey > 0" placeholder="请输入客户订购单号" />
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

        <a-table style="margin: 20px 0;" row-key="id" :columns="columns" :data-source="dataSource"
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
        </a-table>

        <a-row :gutter="24" v-if="stepKey == 1">
          <a-col :span="11">
            <div class="totalNum">
              <p>
                报价商品
                <b>{{ total }}</b>
                件
              </p>
            </div>
          </a-col>
          <a-col :span="3">
          </a-col>

          <a-col :span="10" class="totalPrice">
            <p>
              产品未税价格(元)：<span> — — — — </span>
            </p>

            <p>
              运费(元)： <span>到付</span>
            </p>
            <p>
              运费折扣(元)：<span> — — — — </span>
            </p>
            <p>
              税金(元)：<span> — — — — </span>
            </p>

          </a-col>
        </a-row>
        <div class="totalPrice" v-if="stepKey == 1" style="line-height: 50px;background: #ffe9bd;">
          <p>
            含税总金额(元)：<span> — — — — </span>
          </p>
        </div>

        <div style="display: flex;justify-content: right;margin: 20px 0;">
          <a-button v-if="stepKey > 0 && stepKey != 2" type="primary" style="margin-right: 10px;width: 150px;"
            @click="onStep(0)">
            上一步
          </a-button>
          <a-button v-if="stepKey != 2" type="primary" style="margin-right: 10px;width: 150px;" @click="onStep(1)">
            下一步
          </a-button>
        </div>
      </a-form>

      <div v-if="stepKey == 2" style="height: 60vh;">
        <p style="line-height: 80px;font-size: 16px;color: #000;">您的报价已完成。</p>
        <h4 style="margin: 0;">报价概要</h4>

        <a-descriptions style="margin: 20px 0;"  bordered :column="1" size="small">
          <a-descriptions-item label="报价单号">

            <div style="display: flex; align-items: center;gap: 10px;">
              <a >103382173</a>
            <p>*如有订单相关资讯时，请提供此单号。</p>
            <a-button icon="printer">打印报价单</a-button>
            </div>
            
          </a-descriptions-item>
          <a-descriptions-item label="商品数量">
            {{total}}件
          </a-descriptions-item>
          <a-descriptions-item label="含税总金额(元)">
            0.00
          </a-descriptions-item>
          <a-descriptions-item label="报价日期">
            {{moment().format('YYYY-MM-DD')}}
          </a-descriptions-item>
        </a-descriptions>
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
      stepArr: ['报价输入', '确认报价', '完成报价'],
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
        },
        {
          id: 2,
          mxh: '',
          cpxh: '',
          cpxm: '',
          num: 0,
        },
        {
          id: 3,
          mxh: '',
          cpxh: '',
          cpxm: '',
          num: 0,
        },
      ],
      columns: [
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
          width: 300,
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
          { label: '待报价', value: '待报价' },
          { label: '不报价', value: '不报价' },
          { label: '已报价', value: '已报价' },
          { label: '已订购', value: '已订购' },
          { label: '已失效', value: '已失效' }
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
  computed: {
    total() {
      return this.dataSource.reduce((acc, cur) => acc + cur.num, 0);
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

.DivBox {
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
</style>
