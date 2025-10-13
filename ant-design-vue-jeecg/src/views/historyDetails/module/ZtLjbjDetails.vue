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
      <div class="items" style="margin-top: 0">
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
          <div class="right" @click="showPreview(model.threeDFileLst)">
            <img :src="getImgView(model.threeDFileLst || '')" style="width: 80px; height: 80px" alt="" />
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
          <div class="right">
            <!-- <a-tag>待完善报价</a-tag> -->
          </div>
        </div>
      </div>
      <!-- 费用明细 -->
      <div class="items" style="">
        <div class="items_title">费用明细 (元)</div>
        <div class="items_content" style="position: relative">
          <div class="left" style="flex: 1">
            <div class="items_content_item" v-for="item in model.fymxList" :key="item.id">
              <span class="label">{{ item.name }}</span>
              <!-- <span class="value">_model1(1)</span> -->
              <j-ellipsis class="value" :value="String(item.fy || 0)" :length="24"></j-ellipsis>
            </div>
            <!-- <div class="items_content_item">
              <span class="label">名称：</span>
              <span class="value">_model1(1)</span>
            </div>
            <div class="items_content_item">
              <span class="label">名称：</span>
              <span class="value">_model1(1)</span>
            </div>
            <div class="items_content_item">
              <span class="label">名称：</span>
              <span class="value">_model1(1)</span>
            </div>
            <div class="items_content_item">
              <span class="label">名称：</span>
              <span class="value">_model1(1)</span>
            </div> -->
          </div>
          <div class="right" style="width: 520px; padding-right: 10px">
            <div class="charts_box" ref="charts_box" style="height: 184px; width: 500px"></div>
          </div>
        </div>
      </div>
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
import ZtLjbjForm from './ZtLjbjForm'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import * as echarts from 'echarts'

export default {
  name: 'ZtLjbjDetails',
  mixins: [JeecgListMixin],
  components: {
    ZtLjbjForm,
  },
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
      myChart: null,
    }
  },
  created() {},
  mounted() {},
  methods: {
    preview() {
      this.$emit('preview', this.model, true)
    },
    NumberToFixed(value) {
      return isFinite(value) ? value.toFixed(2) : 0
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
  padding: 14px;
    display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.items {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  /* margin: 9px 0; */
  /* margin: 2vh 0; */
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
</style>
