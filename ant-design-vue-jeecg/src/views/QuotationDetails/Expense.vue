<template>
  <div class="PreviewFile">
    <a-drawer title="费用信息" width="80vw" placement="left" :closable="true" :visible="visible" @close="close">
      <div class="container">
        <a-descriptions :column="4" title="" size="small" layout="vertical" bordered style="width: 100%;">
          <a-descriptions-item label="模型/图纸">
            <div style="display: flex;">
              <div class="img"></div>
              <div>
                <div>体积(cm³) 984.29</div>
                <div>表面积(dm²) 6.60</div>
                <div>尺寸(mm) 100.00x100.00x100.00</div>
                <div>零件类型 CNC铣削零件</div>
              </div>
            </div>
          </a-descriptions-item>
          <a-descriptions-item label="加工要求">
            <div>
              <div>材料铝合金 / 铝合金6061</div>
              <div>表面处理无</div>
              <div>热处理无</div>
              <div>机床 四轴 / T5</div>
              <div>精度 ±0.03mm</div>
              <div>表面粗糙度Ra1.6</div>
            </div>
          </a-descriptions-item>
          <a-descriptions-item label="备注">
            无
          </a-descriptions-item>
          <a-descriptions-item label="文件">
            <div>
              <div>名称_model1 (1)</div>
              <div>编号FBBJ-174924076118085</div>
              <div>用户18200765865</div>
              <div>3D文件_model1 (1).stp</div>
              <div>采购方一般采购方</div>
            </div>
          </a-descriptions-item>
        </a-descriptions>
        <!-- 费用统计 -->
        <div class="expenseTitle">
          <div class="title">费用统计</div>
          <div class="operating">
            <div class="">单件价格（元）</div>
            <div class="">小计价格（元）</div>
            <div class="">占比(%)</div>
          </div>
        </div>
        <!-- 费用区域 -->
        <div class="expense_content">
          <!-- 材料费 -->
          <div>
            <div class="expense_content_item header">
              <div class="title" style="">
                材料费
                <div>废料计入报价<a-switch default-checked @change="onChange" /></div>
              </div>
              <div class="operating boderL">
                <div>材料费</div>
              </div>
            </div>
            <div class="expense_content_item">
              <div class="content_form">
                <a-row>
                  <a-col :span="9">
                    零件 长/宽/高/(mm):
                    <a-input-number v-model="value" :min="0" />
                    <a-input-number v-model="value" :min="0" />
                    <a-input-number v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    材料密度(kg/m³):
                    <a-input-number v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    材料密度(kg/m³):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    净重(kg):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                </a-row>
                <a-row style="margin: 10px 0;">
                  <a-col :span="9">
                    坯料 长/宽/高/(mm):
                    <a-input-number v-model="value" :min="0" />
                    <a-input-number v-model="value" :min="0" />
                    <a-input-number v-model="value" :min="0" />
                    <a-icon type="swap" style="margin-left: 5px;" />
                  </a-col>
                  <a-col :span="5">
                    坯料体积(cm³):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    坯料单价(元/kg):
                    <a-input-number v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    毛重(kg):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                </a-row>
                <a-row>
                  <a-col :span="9">
                    废料体积(cm³):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    废料占比(%):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    废料回收单价(元/kg):
                    <a-input-number v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="5">
                    废料回收总计(元):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="9" style="margin-top: 10px;">
                    表处面积(dm²):
                    <a-input-number v-model="value" :min="0" />
                  </a-col>
                </a-row>
              </div>

              <div class="operating">
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
              </div>
            </div>
          </div>
          <!-- | 表处费 -->
          <div>
            <div class="expense_content_item header">
              <div class="title" style="">
                表处费
              </div>
              <div class="operating boderL">
                <div>表处费</div>
              </div>
            </div>
            <div class="expense_content_item">
              <div class="content_form">
                <a-row v-for="(item, index) in model.bmList" :key="index" class="form_item">
                  <a-col :span="9">
                    表处类型{{ index + 1 }}:
                    <a-select v-model="value" placeholder="please select your zone" style="width: 120px;">
                      <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option>
                    </a-select>
                  </a-col>
                  <a-col :span="5">
                    面积单价(元/dm²):
                    <a-input-number v-model="value" :min="0" />
                  </a-col>
                  <a-col :span="8" style="display: flex;gap: 10px;align-items:center;justify-content: flex-end;">
                    计价方式:
                    <a-select v-model="value" placeholder="please select your zone" style="width: 120px;">
                      <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option>
                    </a-select>
                    <div class="icon_box">
                      <a-icon
                        v-if="shouldShowPlus(index, 'bmList')"
                        type="plus-circle"
                        style="margin-right: 5px;"
                        @click="model.bmList.push({})"
                      />
                      <a-icon
                        v-if="model.bmList.length > 1"
                        type="minus-circle"
                        @click="model.bmList.splice(index, 1)"
                      />
                    </div>
                  </a-col>
                </a-row>
              </div>

              <div class="operating">
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
              </div>
            </div>
          </div>
          <!-- | 热处费 -->
          <div>
            <div class="expense_content_item header">
              <div class="title" style="">
                热处费
              </div>
              <div class="operating boderL">
                <div>热处费</div>
              </div>
            </div>
            <div class="expense_content_item">
              <div class="content_form">
                <a-row v-for="(item, index) in model.bmList" :key="index" class="form_item">
                  <a-col :span="9">
                    热处理方式{{ index + 1 }}:
                    <!-- <a-input-number v-model="value" :min="0" /> -->
                    <a-select v-model="value" placeholder="please select your zone" style="width: 120px;">
                      <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option>
                    </a-select>
                  </a-col>
                  <!-- <a-col :span="5">
                    面积单价(元/dm²):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col> -->
                  <a-col :span="8" style="display: flex;gap: 10px;align-items:center;justify-content: flex-end;">
                    <div style="width: 124px;">重量单价（元/kg）:</div>
                    <a-input-number v-model="value" :min="0" />
                    <div class="icon_box">
                      <a-icon
                        v-if="shouldShowPlus(index, 'bmList')"
                        type="plus-circle"
                        style="margin-right: 5px;"
                        @click="model.bmList.push({})"
                      />
                      <a-icon
                        v-if="model.bmList.length > 1"
                        type="minus-circle"
                        @click="model.bmList.splice(index, 1)"
                      />
                    </div>
                  </a-col>
                </a-row>
              </div>

              <div class="operating">
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
              </div>
            </div>
          </div>
          <!-- | 机加费 -->
          <div>
            <div class="expense_content_item header">
              <div class="title" style="">
                热处费
              </div>
              <div class="operating boderL">
                <div>热处费</div>
              </div>
            </div>
            <div class="expense_content_item">
              <div class="content_form">
                <a-row v-for="(item, index) in model.bmList" :key="index" class="form_item">
                  <a-col :span="9">
                    热处理方式{{ index + 1 }}:
                    <!-- <a-input-number v-model="value" :min="0" /> -->
                    <a-select v-model="value" placeholder="please select your zone" style="width: 120px;">
                      <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option>
                    </a-select>
                  </a-col>
                  <!-- <a-col :span="5">
                    面积单价(元/dm²):
                    <a-input-number disabled v-model="value" :min="0" />
                  </a-col> -->
                  <a-col :span="8" style="display: flex;gap: 10px;align-items:center;justify-content: flex-end;">
                    <div style="width: 124px;">重量单价（元/kg）:</div>
                    <a-input-number v-model="value" :min="0" />
                    <div class="icon_box">
                      <a-icon
                        v-if="shouldShowPlus(index, 'bmList')"
                        type="plus-circle"
                        style="margin-right: 5px;"
                        @click="model.bmList.push({})"
                      />
                      <a-icon
                        v-if="model.bmList.length > 1"
                        type="minus-circle"
                        @click="model.bmList.splice(index, 1)"
                      />
                    </div>
                  </a-col>
                </a-row>
              </div>

              <div class="operating">
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
                <a-input-number disabled v-model="value" :min="0" />
              </div>
            </div>
          </div>
          <!-- | 人工费 -->
          <!-- | 其他费 -->
        </div>
        <!-- 底部价格区域 -->
        <div class="footer">
          <div>数量：<a-input-number v-model="value" :min="0" /></div>
          <div>调价费用（元）：<a-input-number v-model="value" :min="0" /></div>
          <div>
            <div class="">对外报价（含税）</div>
            <div class="" style="display: flex;">
              <div>
                <div>单件价格（元）</div>
                <div>143.86</div>
              </div>
              <div>
                <div>单件价格（元）</div>
                <div>143.86</div>
              </div>
            </div>
          </div>
          <a-button type="primary">添加</a-button>
          <a-button @click="visible = false">取消</a-button>
        </div>
      </div>
    </a-drawer>
    <!-- 弹窗 -->
    <a-modal v-model="visible2" title="热处理AI纠错" @ok="handleOk">
      <p>热处理：淬火</p>
      <div class="search">
        <a-input v-model="searchText" placeholder="请输入关键字"> </a-input>
        <a-button type="primary">添加</a-button>
      </div>
      <div>
        <a-tag style="margin-top: 10px;" closable @close="handleClose(item)" v-for="item in 10" :key="item">
          Tag {{ item }}
        </a-tag>
      </div>
    </a-modal>
  </div>
</template>
<script>
// import { ModelStl } from 'vue-3d-model'
export default {
  name: 'Expense',
  //   components: { ModelStl },
  props: {
    // visible: {
    //   type: Boolean,
    //   default: false
    // },
    urlArr: {
      type: Array,
      default() {
        return []
      },
      required: false
    },
    preview: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      visible: false,
      visible2: false,
      searchText: '',
      url: '',
      value: '',
      model: {
        bmList: [{}, {}]
      }
    }
  },
  methods: {
    init() {
      this.visible = true
    },
    close() {
      // this.$emit('close')
      this.visible = false
    },
    handleClose(value) {
      console.log(value)
    },
    shouldShowPlus(index, fildName) {
      // 仅当同时满足以下条件时显示：
      // 1. 当前是最后一个元素
      // 2. 总条目数小于3
      return index === this.model[fildName].length - 1 && this.model[fildName].length < 3
    },
    onChange() {},
    handleOk() {}
  }
}
</script>
<style scoped>
.container {
  display: flex;
  flex-direction: column;
  height: 87vh;
}
/deep/ .ant-drawer-body {
  padding: 0 24px;
}
/deep/ .ant-form-item {
  margin-bottom: 10px;
}
.expenseTitle {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.expense_content_item > .title {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-right: 20px;
  /* margin-bottom: 10px; */
}
.expenseTitle .title {
  font-size: 20px;
  font-weight: 700;
  color: #1890ff;
}
.operating {
  display: flex;
  gap: 10px;
  width: 305px;
  color: #1890ff;
  margin-top: 5px;
}
.expense_content_item > .boderL {
  border-left: 1px solid #1890ff;
  padding-left: 5px;
}
.expense_content {
  height: calc(100vh - 272px);
  overflow: auto;
}
.expense_content_item {
  display: flex;
  justify-content: space-between;
}
.header {
  height: 30px;
}
.content_form {
  flex: 1;
  margin-right: 20px;
  padding: 10px 5px;
  border: 1px dashed #1890ff;
  border-radius: 5px;
}
.form_item {
  margin-bottom: 5px;
}
/deep/ .ant-col-5 {
  text-align: right;
}
.select_icon {
  width: 80px !important;
  display: flex;
  justify-content: space-between;
  gap: 10px;
}
.select_icon /deep/ .ant-select {
  flex: 1;
}
.icon_box {
  width: 120px;
}
.footer {
  width: 100%;
  height: 60px;
  background: #fff;
  border-top: 1px solid #ccc;
  box-sizing: border-box;
  display: flex;
  justify-content: flex-end;
  align-items: flex-end;
  padding-top: 6px;
  padding-right: 20px;
  box-sizing: content-box;
  gap: 20px;
  box-shadow: 5px -6px 10px rgba(0, 0, 0, 0.2);
}
</style>
