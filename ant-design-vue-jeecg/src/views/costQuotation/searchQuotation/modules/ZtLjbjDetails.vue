<template>
  <a-drawer
    :title="title"
    width="50vw"
    placement="right"
    :closable="false"
    @close="close"
    destroyOnClose
    :visible="visible"
  >
    <div class="drawer-content" style="">
      <!-- 基础信息 -->
      <div class="items" style="margin-top: 0" v-if="false">
        <div class="items_title">基础信息</div>
        <div class="items_content">
          <div class="left">
            <div class="items_content_item">
              <span class="label">名称：</span>
              <span class="value">
                <!-- {{ this.model.mc }} -->
                <j-ellipsis class="value" :value="String(model.name || '')" :length="24"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item">
              <span class="label">3D文件：</span>
              <span class="value" @click="preview">
                <j-ellipsis class="value" :value="String(model.threeDFileLst || '')" :length="24"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item"></div>
            <div class="items_content_item">
              <span class="label">2D文件：</span>
              <img
                @click="showPreview(model.twoDFile)"
                :src="getImgView(model.twoDFile || '')"
                style="width: 80px; height: 80px"
                alt=""
              />
              <!-- 
              <span class="value" @click="showPreview(model.twoDFile)">
                <j-ellipsis class="value" :value="String(model.twoDFile || '')" :length="24"></j-ellipsis>
              </span> -->
            </div>
          </div>
          <div class="right">
            <a-tag :color="bjztColor[model.state]">
              {{ model.state_dictText }}
            </a-tag>
          </div>
        </div>
      </div>
      <!-- 零件信息 -->
      <div class="items" style="">
        <div class="items_title">零件信息</div>
        <div class="items_content">
          <div class="left">
            <!-- <div class="items_content_item">
              <span class="label">体积：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.sjtj || '')" :length="20"></j-ellipsis>
              </span>
            </div> -->
            <div class="items_content_item">
              <span class="label">表面积：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.bmj || '')" :length="20"></j-ellipsis>
              </span>
              (dm²)
            </div>
            <div class="items_content_item">
              <span class="label">毛重：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.mz || '')" :length="20"></j-ellipsis>
              </span>
              (kg)
            </div>

            <div class="items_content_item">
              <span class="label">净重：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.jz || '')" :length="20"></j-ellipsis>
              </span>
              (kg)
            </div>
            <div class="items_content_item">
              <span class="label">毛坯尺寸：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.mpcc || '')" :length="30"></j-ellipsis>
              </span>
              (mm)
            </div>
          </div>
          <div class="right" style="width: 191px; display: flex; gap: 10px">
            <img
              @click="showPreview(model.twoDFile)"
              :src="getImgView(model.twoDFile || '')"
              style="width: 80px; height: 80px"
              alt=""
            />
            <img
              :src="getImgView(model.threeDFileLst || '')"
              @click="showPreview(model.threeDFileLst)"
              style="width: 80px; height: 80px"
              alt=""
            />
          </div>
        </div>
      </div>
      <!-- 加工要求 -->
      <div class="items" style="">
        <div class="items_title">加工要求</div>
        <div class="items_content">
          <div class="left">
            <div class="items_content_item">
              <span class="label">材料：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.cl_dictText || '')" :length="20"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item">
              <span class="label">机床：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.jc_dictText || '')" :length="20"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item">
              <span class="label">表面处理：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.bmcl_dictText || '')" :length="20"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item">
              <span class="label">精度：</span>
              ±
              <span class="value">
                <j-ellipsis class="value" :value="String(model.jd_dictText || '')" :length="20"></j-ellipsis>
              </span>
              mm
            </div>
            <div class="items_content_item">
              <span class="label">热处理：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.rcl_dictText || '')" :length="20"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item">
              <span class="label">表面粗糙度：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.bmccd_dictText || '')" :length="20"></j-ellipsis>
              </span>
            </div>
            <div class="items_content_item">
              <span class="label">备注：</span>
              <span class="value">
                <j-ellipsis class="value" :value="String(model.bz || '')" :length="20"></j-ellipsis>
              </span>
            </div>
          </div>
          <div class="right" style="width:450px;">
          <div class="charts_box" ref="charts_box" style="height: 184px; width: 450px"></div>
            <!-- <a-tag>待完善报价</a-tag> -->
          </div>
        </div>
      </div>
      <!-- 费用明细 -->
      <div class="items" style="">
        <div class="items_title">费用明细 (元)</div>
        <div class="items_content" style="position: relative">
          <div class="left" style="flex: 1">
            <a-table
              class="compact-table"
              :columns="fymxColumns"
              :dataSource="model.fymxList"
              :pagination="false"
              size="small"
            >
              <template slot="dj" slot-scope="text, record">
                <!-- <span class="money-text">¥{{ record.fy.toFixed(2) }}</span> -->
                <span class="money-text">¥{{ NumberToFixed(record.fy / model.num) }}</span>
                <!-- <template slot="fy" slot-scope="text"> {{ text }} ({{ NumberToFixed(text / model.num) }})</template> -->
              </template>
              <template slot="fy" slot-scope="text, record">
                <template v-if="record.name === '机加费'">
                  <div style="position: relative">
                    <span class="money-text">¥{{ text.toFixed(2) }}</span>
                    <div style="position: absolute; width: 100%">
                      <!-- top: -19px; left: 19vw;  -->
                      <div>
                        <div
                          class="ant-popover ant-popover-placement-right"
                          style="left: 0px; transform-origin: -4px 50%; transform: translate(26%, -53%)"
                        >
                          <div class="ant-popover-content">
                            <div class="ant-popover-arrow"></div>
                            <div role="tooltip" class="ant-popover-inner">
                              <div>
                                <div class="ant-popover-title">加工信息</div>
                                <div class="ant-popover-inner-content">
                                  <a-card class="compact-card" :bordered="false">
                                    <a-table
                                      class="compact-table"
                                      :columns="ljJcColumns"
                                      :dataSource="model.ljJgccList"
                                      :pagination="false"
                                      size="small"
                                    >
                                      <template slot="jgTime" slot-scope="text">
                                        <!-- <span class="time-text">{{ text }}</span> -->
                                        <span class="time-text">{{ (text / 60).toFixed(2) }}</span>
                                      </template>
                                      <template slot="money" slot-scope="text">
                                        <span class="money-text">¥{{ text.toFixed(2) }}</span>
                                      </template>
                                    </a-table>
                                    <div class="total-summary">
                                      总时间:
                                      <span class="total-time"
                                        >{{
                                          model.ljJgccList
                                            .reduce((sum, item) => sum + NumberToFixed(item.jgTime / 60), 0)
                                            .toFixed(2)
                                        }}min</span
                                      >
                                      | 总费用(单价*数量
                                      {{ model.ljJgccList.reduce((sum, item) => sum + item.money, 0).toFixed(2) }}*{{
                                        model.num
                                      }}):
                                      <span class="total-fee">¥{{ text }}</span>
                                    </div>
                                  </a-card>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </template>
                <span v-else class="money-text">¥{{ text.toFixed(2) }}</span>
              </template>
            </a-table>

            <!-- <div class="items_content_item" v-for="item in model.fymxList" :key="item.id">
              <span class="label">{{ item.name }}</span>
              <j-ellipsis class="value" :value="String(item.fy || 0)" :length="24"></j-ellipsis>
            </div> -->
          </div>
          <div class="right" style="width: 520px; padding-right: 10px">
            <!-- <div class="charts_box" ref="charts_box" style="height: 184px; width: 500px"></div> -->
          </div>
        </div>
      </div>
      <!-- <div class="items" style="margin-top: 0" v-if="true">
        <div class="items_title">费用构成图</div>
        <div class="items_content">
          <div class="charts_box" ref="charts_box" style="height: 184px; width: 500px"></div>
        </div>
      </div> -->
      <div class="drawer-footer">
        <div>
          <span class="cost-label">数量(件)：</span>
          <span class="cost-value highlight">{{ this.model.num || '' }}</span>
        </div>
        <div>
          <span class="cost-label">单价(元)：</span>
          <span class="cost-value highlight">{{ this.model.dj || '' }}</span>
        </div>
        <div>
          <span class="cost-label">最终成交总价(元)：</span>
          <span class="cost-value" style="color: #1890ff; font-weight: 700; font-size: 16px">
            <!-- {{ NumberToFixed(this.model.zfy) }} -->
            {{ model.zzJg ? NumberToFixed(model.zzJg * model.num) : NumberToFixed(this.model.zfy) }}
          </span>
        </div>

        <!-- <a-button @click="handleCancel" style="margin-bottom: 0;">关闭</a-button>
        <a-button v-if="!disableSubmit" @click="handleOk" type="primary" style="margin-bottom: 0;">提交</a-button> -->
      </div>
    </div>
    <!-- <zt-ljbj-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit" normal></zt-ljbj-form> -->
  </a-drawer>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import * as echarts from 'echarts'

export default {
  name: 'ZtLjbjDetails',
  mixins: [JeecgListMixin],
  components: {},
  data() {
    return {
      title: '报价详情',
      disableMixinCreated: true,
      width: 800,
      visible: false,
      disableSubmit: false,
      model: {},
      previewVisible: false,
      imgUrl: '',
      bjztColor: {
        0: '', //未开始报价
        // '1': '#f50', //未解析
        1: '#87d068b0',
        // '2': '#87d068b0', //自动报价完成
        2: '#87d068', //人工审核完成
        // '2': '#87d068b0', //自动报价完成
      },
      // 费用明细表格列定义
      fymxColumns: [
        {
          title: '费用类型',
          dataIndex: 'name',
          key: 'name',
          width: 120,
          align: 'center',
        },
        {
          title: '单价',
          dataIndex: 'dj',
          key: 'dj',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'dj' },
        },
        {
          title: '总价',
          dataIndex: 'fy',
          key: 'fy',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'fy' },
        },
      ],

      // 零件加工表格列定义
      ljJcColumns: [
        {
          title: '加工面',
          dataIndex: 'name',
          key: 'name',
          width: 120,
          align: 'center',
        },
        {
          title: '加工时间(分)',
          dataIndex: 'jgTime',
          key: 'jgTime',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'jgTime' },
        },
        {
          title: '单价费用',
          dataIndex: 'money',
          key: 'money',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'money' },
        },
      ],
      myChart: null,
    }
  },
  created() {},
  mounted() {},
  methods: {
    onJgTimeChangeShow(minutes) {
      if (minutes !== null && minutes !== undefined) {
        return Math.round(minutes * 60) // 转换为秒并四舍五入
      } else {
        return 0
      }
    },
    preview() {
      this.$emit('preview', this.model, true)
    },
    NumberToFixed(value) {
      return isFinite(value) ? Number(value.toFixed(2)) : 0
    },
    showPreview(url) {
      this.$viewerApi({
        images: [this.getImgView(url)],
      })
    },
    closePreview() {
      this.imgUrl = ''
      this.previewVisible = false
    },
    calculatePercentage(totalPrice, itemPrice) {
      if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
        return 0
      }
      const percentage = (itemPrice / totalPrice) * 100
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    // 渲染柱状图
    renderBarChart() {
      this.$nextTick(() => {
        setTimeout(() => {
          const chartDom = this.$refs.charts_box
          const dom = document.querySelector('.charts_box')
          console.log('chartDom', chartDom)
          console.log('dom', dom)

          this.myChart = echarts.init(dom)
          const datas = [
            [
              ...this.model.fymxList.map((item) => {
                return {
                  name: item.name,
                  value: this.calculatePercentage(this.model.zfy, item.fy),
                }
              }),
            ],
          ]
          const option = {
            grid: {
              left: '1%',
              top: '0%',
              show: false,
              padding: 0,
            },
            tooltip: {
              trigger: 'item',
              orient: 'vertical',
              itemWidth: 20,
              formatter: '{b}: ({d}%)', // ECharts 默认格式会自动显示%
            },
            title: {
              text: '',
              left: '',
              textStyle: {
                color: '#999',
                fontWeight: 'normal',
                fontSize: 14,
              },
            },
            legend: {
              top: '20%',
              left: 'right',
              orient: 'vertical',
              padding: 0,
              itemGap: 0,
            },
            series: datas.map(function (data, idx) {
              return {
                type: 'pie',
                text: '1111',
                radius: [40, 60],
                center: ['50%', '50%'], // 中心位于容器正中
                itemStyle: {
                  borderColor: '#fff',
                  borderWidth: 1,
                },
                label: {
                  alignTo: 'edge',
                  formatter: '{time|{c} %}',
                  rich: {
                    time: {
                      color: '#999',
                    },
                  },
                },
                data: data,
              }
            }),
          }
          this.myChart.setOption(option)
        }, 500)
      })
    },
    add() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.add()
      })
    },
    edit(record) {
      this.visible = true
      this.model = record
      this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
      this.renderBarChart()
      console.log('this.model', this.model)
      console.log(
        'fymxList',
        this.model.fymxList.map((item) => item.fy)
      )
      console.log('ljJgccList', this.model.ljJgccList)
      // this.$nextTick(() => {
      //   this.$refs.realForm.edit(record)
      // })
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.$refs.realForm.submitForm()
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
    },
    handleCancel() {
      this.close()
    },
  },
}
</script>
<style scoped>
/deep/ .ant-drawer-body {
  padding: 0;
  background: rgb(245, 247, 250);
}
.drawer-content {
  height: calc(100vh - 55px);
  background: #f5f7fa;
  /* padding: 0 14px; */
  padding: 10px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.items {
  background: #fff;
  border-radius: 10px;
  padding: 3px 14px;
  padding: 10px;
  /* margin: 2.5vh 0; */
}
.items_content {
  display: flex;
}
.left {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  padding: 10px;
}
.right {
  width: 130px;
  padding: 10px;
}
.items_content_item {
  width: 50%;
  /* margin: 10px 0; */
  margin: 5px 0;
}
.items_title {
  font-size: 15px;
  font-weight: 700;
  color: #000;
  position: relative;
}
.items_title::before {
  content: ' '; /* 空内容但保留样式 */
  display: inline-block;
  position: absolute;
  top: 0;
  left: -9px;
  width: 3px;
  height: 100%; /* 确保伪元素高度与标题一致 */
  background: #1890ff;
}
.value {
  color: #000000bb;
}
.drawer-footer {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: #fff;
  padding: 10px;
  font-size: 15px;
}
.cost-label {
}
.cost-value {
  margin-left: 5px;
  color: #000000da;
}
/* 图片预览 */
.preview-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 10009;
}

.preview-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}

/* 紧凑表格样式 */
.compact-table {
  font-size: 12px;
}

.compact-table .ant-table-thead > tr > th {
  background: #f5f5f5;
  font-weight: 600;
  color: #333;
  padding: 8px 12px;
  font-size: 12px;
}

.compact-table .ant-table-tbody > tr > td {
  padding: 6px 12px;
  font-size: 12px;
}

.compact-table .ant-table-tbody > tr:hover > td {
  background: #e6f7ff;
}

/* 文本样式 */
.money-text {
  color: #1890ff;
  font-weight: 600;
}

.time-text {
  color: #52c41a;
  font-weight: 600;
}

.total-amount {
  color: #cf1322;
  font-weight: bold;
}

.total-time {
  color: #52c41a;
  font-weight: bold;
}

.total-fee {
  color: #1890ff;
  font-weight: bold;
}

/* 汇总信息样式 */
.total-summary {
  margin-top: 8px;
  text-align: right;
  font-size: 12px;
  color: #666;
  padding: 4px 0;
  border-top: 1px solid #f0f0f0;
}

/* 操作按钮样式 */
.compact-actions {
  text-align: center;
  padding: 12px 0;
  margin-top: 8px;
  background: #fafafa;
  border-radius: 6px;
}

.compact-actions .ant-btn {
  margin: 0 4px;
  height: 32px;
  font-size: 12px;
  border-radius: 4px;
}

.compact-actions .ant-btn-primary {
  background: #1890ff;
  border-color: #1890ff;
}

.compact-actions .ant-btn-primary:hover {
  background: #40a9ff;
  border-color: #40a9ff;
}

/* 状态标签样式 */
.status-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
  font-weight: 600;
}

/* 空状态样式 */
.empty-state {
  padding: 40px 0;
  text-align: center;
}

.empty-state .ant-empty-description {
  color: #999;
  font-size: 14px;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .info-item {
    padding: 6px 2px;
  }

  .info-label {
    font-size: 11px;
  }

  .info-value {
    font-size: 13px;
  }
}
</style>
