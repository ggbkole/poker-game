<template>
  <div class="page-header-index-wide">
    <a-row class="header_box">
      <a-col :sm="24" :md="12" :xl="6" :style="{ marginBottom: '24px' }">
        <chart-card :loading="loading" title="总上传图纸" :total="total_num | NumberFormat">
          <a-tooltip title="总上传图纸" slot="action">
            <a-icon type="info-circle-o" />
          </a-tooltip>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="4" :style="{ marginBottom: '24px' }">
        <chart-card
          :loading="loading"
          :title="titleUnit ? titleUnit + '上传图纸' : '上传图纸'"
          :total="litjCode.num | NumberFormat"
        >
          <a-tooltip :title="titleUnit ? titleUnit + '上传图纸' : '上传图纸'" slot="action">
            <a-icon type="info-circle-o" />
          </a-tooltip>
          <div></div>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="4" :style="{ marginBottom: '24px' }">
        <chart-card
          :loading="loading"
          :title="titleUnit ? titleUnit + '报价数量' : '报价数量'"
          :total="bjTotal | NumberFormat"
        >
          <a-tooltip title="AI报价+人工审核数量" slot="action">
            <a-icon type="info-circle-o" />
          </a-tooltip>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="4" :style="{ marginBottom: '24px' }">
        <chart-card
          :loading="loading"
          :title="titleUnit ? titleUnit + '未报价数量' : '未报价数量'"
          :total="wbjTotal | NumberFormat"
        >
          <a-tooltip :title="titleUnit ? titleUnit + '未报价数量' : '未报价数量'" slot="action">
            <a-icon type="info-circle-o" />
          </a-tooltip>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="6" :style="{ marginTop: '10px' }" v-if="false">
        <!-- <chart-card :loading="loading" title="当天未报价数量" :total="total4 | NumberFormat">
          <a-tooltip title="指标说明" slot="action">
            <a-icon type="info-circle-o" />
          </a-tooltip>
        </chart-card> -->
        <div id="chartP" ref="chartP" style="width: 90%; height: 188px"></div>
      </a-col>
      <a-col :sm="24" :md="12" :xl="4" :style="{ marginBottom: '24px' }">
        <chart-card
          :loading="loading"
          :title="titleUnit ? titleUnit + '人工审核完成数量' : '人工审核完成数量'"
          :total="rgTotal | NumberFormat"
        >
          <a-tooltip :title="titleUnit ? titleUnit + '人工审核完成数量' : '人工审核完成数量'" slot="action">
            <a-icon type="info-circle-o" />
          </a-tooltip>
        </chart-card>
      </a-col>
    </a-row>
    <!-- box-shadow: 2px -2px 4px rgba(0, 0, 0, 0.2) -->
    <div style="">
      <div class="extra-wrapper" slot="tabBarExtraContent">
        <div class="extra-item">
          <a :class="{ active: activeTimeFilter === 'today' }" @click="handleTimeFilter('today')">今日</a>
          <a :class="{ active: activeTimeFilter === 'yesterday' }" @click="handleTimeFilter('yesterday')">昨天</a>
          <a :class="{ active: activeTimeFilter === 'week' }" @click="handleTimeFilter('week')">本周</a>
          <a :class="{ active: activeTimeFilter === 'month' }" @click="handleTimeFilter('month')">本月</a>
          <a :class="{ active: activeTimeFilter === 'year' }" @click="handleTimeFilter('year')">本年</a>
        </div>
        <a-range-picker
          :style="{ width: '256px' }"
          v-model="pickerText"
          value-format="YYYY-MM-DD"
          @change="handleDateRangeChange"
        />
      </div>
      <div
        style="
          display: flex;
          justify-content: center;
          border-top: 1px solid #e8e8e8;
          padding-top: 10px;
          flex-direction: column;
        "
      >
        <div class="flex">
          <div style="flex: 1">
            <h3 align="center" v-if="titleUnit">{{ titleUnit }}汇总</h3>
            <div id="chartPie1" style="height: 300px"></div>
          </div>
          <div style="flex: 1">
            <!-- <h3 align="center">{{ currentChartText }} 汇总</h3> -->
            <h3 align="center" style="min-height: 24.5px">
              {{ chartText ? chartText + '汇总' : '' }}
            </h3>
            <div id="chartPie2" style="height: 300px"></div>
          </div>
        </div>
        <div id="chartP2" style="height: 300px; width: 98%"></div>
      </div>
    </div>
  </div>
</template>

<script>
import ChartCard from '@/components/ChartCard'
import ACol from 'ant-design-vue/es/grid/Col'
import ATooltip from 'ant-design-vue/es/tooltip/Tooltip'
import MiniArea from '@/components/chart/MiniArea'
import MiniBar from '@/components/chart/MiniBar'
import MiniProgress from '@/components/chart/MiniProgress'
import RankList from '@/components/chart/RankList'
import Bar from '@/components/chart/Bar'
import LineChartMultid from '@/components/chart/LineChartMultid'
import HeadInfo from '@/components/tools/HeadInfo.vue'

import Trend from '@/components/Trend'
import { getLoginfo, getVisitInfo } from '@/api/api'
import { getAction, postAction } from '../../api/manage'
import { formatNumberWithCommas, getCurrentDate } from '@/utils/util'
import * as echarts from 'echarts'

const rankList = []
for (let i = 0; i < 7; i++) {
  rankList.push({
    name: '白鹭岛 ' + (i + 1) + ' 号店',
    total: 1234.56 - i * 100,
  })
}
const barData = []
for (let i = 0; i < 12; i += 1) {
  barData.push({
    x: `${i + 1}月`,
    y: Math.floor(Math.random() * 1000) + 200,
  })
}
export default {
  name: 'IndexChart',
  components: {
    ATooltip,
    ACol,
    ChartCard,
    MiniArea,
    MiniBar,
    MiniProgress,
    RankList,
    Bar,
    Trend,
    LineChartMultid,
    HeadInfo,
  },
  computed: {
    titleUnit() {
      console.log('activeTimeFilter', this.activeTimeFilter)
      console.log('pickerText', this.pickerText)
      if (this.pickerText && this.pickerText.length > 0) {
        return this.pickerText.map((date) => date.substring(5)).join('至')
      }
      if (this.activeTimeFilter) {
        return this.TimeFilterMap[this.activeTimeFilter]
      }
    },
    chartText() {
      if (this.currentChartText && this.currentChartText.includes('/')) {
        return this.currentChartText.split('/')[0] + '月' + this.currentChartText.split('/')[1] + '日'
      } else if (this.currentChartText) {
        return this.currentChartText + '时段'
      } else {
        return ''
      }
    },
    // 报价数量
    bjTotal() {
      if (this.litjCode && this.litjCode.num_state && this.litjCode.num_state.length > 0) {
        const obj = this.litjCode.num_state.find((item) => item.state === 'AI报价完成')
        const obj2 = this.litjCode.num_state.find((item) => item.state === '人工审核完成')
        if (obj) {
          return obj.count + obj2.count
        } else {
          return 0
        }
      }
      return 0
    },
    // 今日未报价数量
    wbjTotal() {
      // return this.litjCode.num_state
      if (this.litjCode && this.litjCode.num_state && this.litjCode.num_state.length > 0) {
        const obj = this.litjCode.num_state.find((item) => item.state === '未报价')
        if (obj) {
          return obj.count
        } else {
          return 0
        }
      }
      return 0
    },
    rgTotal() {
      if (this.litjCode && this.litjCode.num_state && this.litjCode.num_state.length > 0) {
        const obj = this.litjCode.num_state.find((item) => item.state === '人工审核完成')
        if (obj) {
          return obj.count
        } else {
          return 0
        }
      }
      return 0
    },
    sbl() {
      if (isFinite(this.total3 / this.total2)) {
        return ((this.total3 / this.total2) * 100).toFixed(2)
      } else {
        return 0
      }
    },
  },
  data() {
    return {
      loading: true,
      formatNumberWithCommas,
      center: null,
      rankList,
      barData,
      loginfo: {},
      visitFields: ['ip', 'visit'],
      visitInfo: [],
      pickerText: [],
      activeTimeFilter: 'today', // 当前激活的时间筛选
      indicator: <a-icon type="loading" style="font-size: 24px" spin />,
      total_num: 0,
      litjCode: {
        num: 0,
        num_state: [
          {
            count: 0,
            state: 'AI报价完成',
          },
          {
            count: 0,
            state: '未报价',
          },
          {
            count: 0,
            state: '人工审核完成',
          },
        ],
      },
      total2: 0,
      total3: 0,
      total4: 0,
      myChart: null,
      myChart2: null,
      TimeFilterMap: {
        today: '今日',
        yesterday: '昨日',
        week: '本周',
        month: '本月',
        year: '本年',
      },
      source: [], // echarts数据
      PieChart2: null,
      num_state: [],
      currentChartText: '',
    }
  },
  created() {
    setTimeout(() => {
      this.loading = !this.loading
    }, 1000)
    console.log('this.barData', this.barData)
    this.initLogInfo()
    // 初始化时加载今日数据
    this.updateChartData('today')
  },
  mounted() {
    const today = new Date()
    const tomorrow = new Date(today)
    tomorrow.setDate(tomorrow.getDate() + 1)
    const todayDate = today.getFullYear() + '-' + (today.getMonth() + 1) + '-' + today.getDate()
    const tomorrowDate = tomorrow.getFullYear() + '-' + (tomorrow.getMonth() + 1) + '-' + tomorrow.getDate()

    this.getTotalNum() // 获取总数
    this.getTotalToday(todayDate, tomorrowDate) // 获取今日总数
    this.getTjListByCodeshour(todayDate, tomorrowDate) //获取时间范围`
    // 获取echarts dom
    const Piedom2 = document.querySelector('#chartPie2')
    this.PieChart2 = echarts.init(Piedom2)
    // this.getTjListByCodesTime(todayDate, tomorrowDate) //获取时间范围
    // this.renderBarChart()
    // this.renderBarChart2()
  },
  methods: {
    renderBarChart(num_state) {
      console.log('echarts', echarts)
      const dom = document.querySelector('#chartP')
      console.log('dom---', dom)
      this.myChart = echarts.init(dom)
      const option = {
        color: ['#505372', '#b6d634', '#505372', '#ff994d'],
        tooltip: {
          trigger: 'item',
          formatter: '{b} : {c} ({d}%)',
        },
        legend: {
          left: 'left',
        },
        label: {
          formatter: `{b}: ({d}%)`,
          // formatter: `{b}: {@${source[0][1]}} ({d}%)`,
        },
        series: [
          {
            type: 'pie',
            radius: '50%',
            data: [...num_state],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
      }
      this.myChart.setOption(option)
    },
    renderPieChart() {
      const Piedom1 = document.querySelector('#chartPie1')
      this.myChart = echarts.init(Piedom1)
      const option = {
        color: ['#505372', '#b6d634', '#505372', '#ff994d'],
        tooltip: {
          trigger: 'item',
          formatter: '{b} : {c} ({d}%)',
        },
        legend: {
          // left: 'right',
          orient: 'horizontal',
          left: 'left',
          // bottom: '0',
        },
        label: {
          formatter: '{b}: {c} ({d}%)', // 注意：这里的 formatter 需要调整
        },
        series: [
          {
            type: 'pie',
            radius: '50%',
            data: [...this.num_state],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
      }
      this.myChart.setOption(option)
    },
    renderPieChart2(list) {
      // const Piedom2 = document.querySelector('#chartPie2')
      // this.PieChart2 = echarts.init(Piedom2)

      const option = {
        color: ['#505372', '#b6d634', '#505372', '#ff994d'],
        tooltip: {
          trigger: 'item',
          formatter: '{b} : {c} ({d}%)',
        },
        legend: {
          left: 'left',
        },
        label: {
          formatter: '{b}: {c} ({d}%)', // 注意：这里的 formatter 需要调整
        },
        series: [
          {
            type: 'pie',
            radius: '50%',
            data: [...list],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
      }
      this.PieChart2.setOption(option)
    },
    renderBarChart2(source, flag) {
      this.$nextTick(() => {
        this.renderPieChart()
        // this.renderPieChart2()
        const list = [
          {
            count: 156,
            state: 'AI报价完成',
            itemStyle: { color: '#505372' },
            value: source[3][1],
            name: 'AI报价完成',
          },
          { count: 15, state: '未报价', itemStyle: { color: '#ff994d' }, value: source[4][1], name: '未报价' },
          {
            count: 0,
            state: '人工审核完成',
            itemStyle: { color: '#b6d634' },
            value: source[2][1],
            name: '人工审核完成',
          },
        ]
        this.currentChartText = source[0][1]
        this.renderPieChart2(list)
        const dom = document.querySelector('#chartP2')
        console.log('dom', dom)
        console.log('render', source)
        if (flag) {
        }
        this.myChart2 = echarts.init(dom)
        let that = this
        const option = {
          legend: {},
          color: ['#5070dd', '#b6d634', '#505372', '#ff994d'],
          tooltip: {
            trigger: 'axis',
            showContent: true,
          },
          dataZoom: [
            {
              type: 'inside',
            },
          ],
          dataset: {
            source: [...source],
            // source: [
            //   [
            //     'product',
            //     '9/15',
            //     '9/16',
            //     '9/17',
            //     '9/18',
            //     '9/19',
            //     '9/20',
            //     '9/21',
            //     '9/22',
            //     '9/23',
            //     '9/24',
            //     '9/25',
            //     '9/26',
            //   ],
            //   ['总上传', 120, 99.9, 88.7, 70.1, 53.4, 85.1, 56.5, 99.9, 88.7, 70.1, 53.4, 85.1],
            //   ['AI报价完成', 51.1, 88.8, 55.1, 53.3, 73.8, 68.7, 51.1, 88.8, 55.1, 53.3, 73.8, 68.7],
            //   ['未报价', 40.1, 12.2, 69.5, 36.4, 45.2, 32.5, 40.1, 12.2, 69.5, 36.4, 45.2, 32.5],
            //   ['人工审核完成', 25.2, 66.6, 41.2, 18, 33.9, 49.1, 25.2, 66.6, 41.2, 18, 33.9, 49.1],
            // ],
          },
          xAxis: { type: 'category' },
          yAxis: { gridIndex: 0 },
          grid: { top: '10%' },
          series: [
            {
              type: 'line',
              smooth: true,
              seriesLayoutBy: 'row',
              emphasis: { focus: 'series' },
            },
            {
              type: 'line',
              smooth: true,
              seriesLayoutBy: 'row',
              emphasis: { focus: 'series' },
            },
            {
              type: 'line',
              smooth: true,
              seriesLayoutBy: 'row',
              emphasis: { focus: 'series' },
            },
            {
              type: 'line',
              smooth: true,
              seriesLayoutBy: 'row',
              emphasis: { focus: 'series' },
            },
            // {
            //   tooltip: {
            //     trigger: 'item',
            //     formatter: '{b} : {c} ({d}%)',
            //   },
            //   type: 'pie',
            //   id: 'pie',
            //   radius: '30%',
            //   center: ['50%', '25%'],
            //   emphasis: {
            //     focus: 'self',
            //   },
            //   label: {
            //     formatter: `{b}: {@${source[0][1]}} ({d}%)`,
            //   },
            //   // 这里的 data 指定了饼图所需的数据
            //   // AI #505372 未报价 #ff994d 人工审核完成 #b6d634
            //   data: [
            //     {
            //       name: 'AI报价完成',
            //       value: source[3][1],
            //       itemStyle: {
            //         color: '#505372',
            //       },
            //     },
            //     {
            //       name: '未报价',
            //       value: source[4][1],
            //       itemStyle: {
            //         color: '#ff994d',
            //       },
            //     },
            //     {
            //       name: '人工审核完成',
            //       value: source[2][1],
            //       itemStyle: {
            //         color: '#b6d634',
            //       },
            //     },
            //   ],
            //   label: {
            //     formatter: '{b}: {c} ({d}%)', // 注意：这里的 formatter 需要调整
            //   },
            //   // encode: {
            //   //   itemName: 'product',
            //   //   value: '9/15',
            //   //   tooltip: '9/15',
            //   // },
            // },
          ],
        }

        this.myChart2.on('updateAxisPointer', function (event) {
          const xAxisInfo = event.axesInfo[0]
          if (xAxisInfo) {
            // console.log('xAxisInfo',xAxisInfo)
            const dimension = xAxisInfo.value + 1
            console.log('dimension', dimension)
            console.log('setOption', that.myChart2)
            console.log('source[dimension]', source[dimension])
            that.currentChartText = source[dimension]
            console.log('currentChartText', that.currentChartText)
            // source[0]
            console.log('x轴', source[0][0], source[0][dimension])
            console.log('总上传', source[1][0], source[1][dimension])
            console.log('人工审核完成', source[2][0], source[2][dimension])
            console.log('AI报价完成', source[3][0], source[3][dimension])
            console.log('未报价', source[4][0], source[4][dimension])
            that.currentChartText = source[0][dimension]

            const list = [
              {
                count: 156,
                state: 'AI报价完成',
                itemStyle: { color: '#505372' },
                value: source[3][dimension],
                name: 'AI报价完成',
              },
              {
                count: 15,
                state: '未报价',
                itemStyle: { color: '#ff994d' },
                value: source[4][dimension],
                name: '未报价',
              },
              {
                count: 0,
                state: '人工审核完成',
                itemStyle: { color: '#b6d634' },
                value: source[2][dimension],
                name: '人工审核完成',
              },
            ]

            that.renderPieChart2(list)
          }
        })
        this.myChart2.setOption(option)
      })
    },
    // 处理时间筛选按钮点击
    handleTimeFilter(type) {
      this.activeTimeFilter = type
      this.pickerText = [] // 清空日期选择器
      this.updateChartData(type)
    },

    // 处理日期范围选择器变化
    handleDateRangeChange(dates) {
      if (dates && dates.length === 2) {
        this.activeTimeFilter = 'custom'
        this.updateChartData('custom', dates)
      }
    },

    // 根据时间筛选类型获取日期范围
    getDateRange(type) {
      const now = new Date()
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())

      switch (type) {
        case 'today':
          return [today, today]
        case 'yesterday':
          const data = this.getTodayAndTomorrow()
          console.log('data---', data)
          return [...data]
        case 'week':
          const dayOfWeek = today.getDay() // 0 = Sunday, 1 = Monday...
          const weekStart = new Date(today)
          // Adjust day to be Monday (1)
          const diff = today.getDate() - dayOfWeek + (dayOfWeek === 0 ? -6 : 1)
          weekStart.setDate(diff)

          const weekEnd = new Date(weekStart)
          weekEnd.setDate(weekStart.getDate() + 6)

          return [weekStart, weekEnd]
        case 'month':
          const monthStart = new Date(now.getFullYear(), now.getMonth(), 1)
          const monthEnd = new Date(now.getFullYear(), now.getMonth() + 1, 0)
          return [monthStart, monthEnd]
        case 'year':
          const yearStart = new Date(now.getFullYear(), 0, 1)
          const yearEnd = new Date(now.getFullYear(), 11, 31)
          return [yearStart, yearEnd]
        default:
          return null
      }
    },
    getTodayAndTomorrow() {
      const today = new Date()
      const tomorrow = new Date(today)
      tomorrow.setDate(tomorrow.getDate() - 1) // 昨天

      // 格式化日期为 YYYY-MM-DD
      const formatDate = (date) => {
        const year = date.getFullYear()
        const month = String(date.getMonth() + 1).padStart(2, '0')
        const day = String(date.getDate()).padStart(2, '0')
        return `${year}-${month}-${day}`
      }
      // return `${formatDate(today)} ${formatDate(tomorrow)}`
      return [formatDate(tomorrow), formatDate(today)]
    },

    // 更新图表数据
    updateChartData(type, customDates = null) {
      let dateRange = customDates || this.getDateRange(type)

      if (!dateRange) return

      // 格式化日期为 YYYY-MM-DD
      const formatDate = (date) => {
        console.log('date', date)
        if (!(date instanceof Date)) {
          return date
        }
        const year = date.getFullYear()
        const month = String(date.getMonth() + 1).padStart(2, '0')
        const day = String(date.getDate()).padStart(2, '0')
        return `${year}-${month}-${day}`
      }

      const startDate = formatDate(dateRange[0])
      const endDate = formatDate(dateRange[1])
      console.log('type', type)
      if (type === 'today') {
        const today = new Date()
        const tomorrow = new Date(today)
        tomorrow.setDate(tomorrow.getDate() + 1)
        const todayDate = today.getFullYear() + '-' + (today.getMonth() + 1) + '-' + today.getDate()
        const tomorrowDate = tomorrow.getFullYear() + '-' + (tomorrow.getMonth() + 1) + '-' + tomorrow.getDate()
        this.getTotalNum() // 获取总数
        this.getTotalToday(todayDate, tomorrowDate) // 获取今日总数
        this.getTjListByCodeshour(todayDate, tomorrowDate)
        // this.getTjListByCodesTime(todayDate, tomorrowDate) //获取时间范围
        return
      } else if (type === 'yesterday') {
        this.getTotalNum() // 获取总数
        this.getTotalToday(startDate, endDate) // 获取昨日总数
        this.getTjListByCodeshour(startDate, endDate)
        return
      }

      console.log(`时间筛选: ${type}, 开始日期: ${startDate}, 结束日期: ${endDate}`)
      this.getTotalNum() // 获取总数
      this.getTotalToday(startDate, endDate) // 获取今日总数
      this.getTjListByCodesTime(startDate, endDate) //获取时间范围
      // 这里可以根据时间范围重新获取数据
    },

    // 加载图表数据
    loadChartData(startDate, endDate) {
      // 模拟根据时间范围生成不同的数据
      this.generateBarData(startDate, endDate)
    },

    // 生成柱状图数据
    generateBarData(startDate, endDate) {
      const start = new Date(startDate)
      const end = new Date(endDate)
      const daysDiff = Math.ceil((end - start) / (1000 * 60 * 60 * 24)) + 1
      console.log('daysDiff', daysDiff)
      this.barData = []

      if (daysDiff <= 7) {
        // 按天显示
        for (let i = 0; i < daysDiff; i++) {
          const date = new Date(start)
          date.setDate(start.getDate() + i)
          this.barData.push({
            x: `${date.getMonth() + 1}/${date.getDate()}`,
            y: Math.floor(Math.random() * 1000) + 200,
          })
        }
      } else if (daysDiff <= 31) {
        // 按周显示
        // const weeks = Math.ceil(daysDiff / 7)
        for (let i = 0; i < daysDiff; i++) {
          const date = new Date(start)
          date.setDate(start.getDate() + i)
          this.barData.push({
            x: `${date.getMonth() + 1}/${date.getDate()}`,
            y: Math.floor(Math.random() * 1000) + 200,
          })
          // this.barData.push({
          //   x: `第${i + 1}周`,
          //   y: Math.floor(Math.random() * 2000) + 500,
          // })
        }
      } else if (daysDiff <= 365) {
        // 按月显示
        const months = Math.ceil(daysDiff / 30)
        for (let i = 0; i < months; i++) {
          this.barData.push({
            x: `${i + 1}月`,
            y: Math.floor(Math.random() * 5000) + 1000,
          })
        }
      } else {
        // 按年显示
        const years = Math.ceil(daysDiff / 365)
        for (let i = 0; i < years; i++) {
          this.barData.push({
            x: `${start.getFullYear() + i}年`,
            y: Math.floor(Math.random() * 10000) + 5000,
          })
        }
      }
    },

    initLogInfo() {
      getLoginfo(null).then((res) => {
        if (res.success) {
          Object.keys(res.result).forEach((key) => {
            res.result[key] = res.result[key] + ''
          })
          this.loginfo = res.result
          console.log('this.loginfo', this.loginfo)
        }
      })
      getVisitInfo().then((res) => {
        if (res.success) {
          this.visitInfo = res.result
          console.log('this.visitInfo', this.visitInfo)
        }
      })
    },
    getTotalNum() {
      postAction('/commonTj/ztTjInfo/getTjListByCodes', { total_tj: {} }).then((res) => {
        if (res.success) {
          if (res.result) {
            const { total_tj } = res.result
            this.total_num = total_tj.total_num || 0
          }
        }
      })
    },
    //
    getTotalToday(todayDate, tomorrowDate) {
      postAction('/commonTj/ztTjInfo/getTjListByCodes', {
        litjCode: { start_date: todayDate, end_date: tomorrowDate },
      }).then((res) => {
        if (res.success) {
          const { litjCode } = res.result
          // const colors = ['#bae0ff 蓝色', '#d9d9d9 未报价', '#1890ff 深蓝色']
          const colors = ['#bae0ff', '#d9d9d9', '#1890ff']
          // const colors = ['#1890ff', '#b6d634', '#ff994d']
          // ai#505372 未报价#ff994d 人工审核#b6d634
          // 颜色处理
          console.log('litjCode.num_state', litjCode.num_state)
          litjCode.num_state = litjCode.num_state.map((item, index) => {
            console.log('item, index', item.state, index)
            item.itemStyle = {}
            if (item.state === '未报价') {
              item.itemStyle.color = '#ff994d'
            }
            if (item.state === 'AI报价完成') {
              item.itemStyle.color = '#505372'
            }
            if (item.state === '人工审核完成') {
              item.itemStyle.color = '#b6d634'
            }
            return {
              ...item,
              value: item.count,
              name: item.state,
              // itemStyle: {
              //   color: colors[index],
              // },
            }
          })
          this.litjCode = litjCode
          console.log('litjCode-------', this.litjCode)
          this.num_state = this.litjCode.num_state
        }
      })
    },
    getTjListByCodesTime(todayDate, tomorrowDate) {
      postAction('/commonTj/ztTjInfo/getTjListByCodes', {
        ljbj_time: { start_date: todayDate, end_date: tomorrowDate },
      }).then((res) => {
        if (res.success) {
          const { ljbj_time } = res.result
          const obj = this.transformData(ljbj_time)
          this.source = obj.source
          console.log('obj.source---------', obj.source)
          this.renderBarChart2(obj.source)
        }
      })
    },
    // 获取小时
    getTjListByCodeshour(todayDate, tomorrowDate) {
      postAction('/commonTj/ztTjInfo/getTjListByCodes', {
        libj_hour: { start_date: todayDate, end_date: tomorrowDate },
      }).then((res) => {
        if (res.success) {
          const { libj_hour } = res.result
          const obj = this.transformData(libj_hour, true)
          this.source = obj.source
          console.log('obj.source--------', obj.source)
          this.renderBarChart2(obj.source, true)
        }
      })
    },
    transformData(ljbj_time, huor = false) {
      const { ybj, aibj, wbj, total } = ljbj_time

      // 收集所有日期，去重
      const dateSet = new Set()
      ;[ybj, aibj, wbj, total].forEach((arr) => {
        arr.forEach((item) => {
          dateSet.add(item.create_time_date_format)
        })
      })

      // 转成数组并排序
      const dates = Array.from(dateSet).sort()

      // 转成 MM/DD 格式
      const formattedDates = dates.map((d) => {
        if (huor) {
          return d
        }
        const [year, month, day] = d.split('-')
        return `${Number(month)}/${Number(day)}`
      })

      // 生成第一行：['product', '9/15', '9/16', ...]
      const header = ['product', ...formattedDates]

      // 辅助函数：将数组转成 map 方便快速查找
      function toMap(arr) {
        const map = new Map()
        arr.forEach((item) => {
          map.set(item.create_time_date_format, item.count)
        })
        return map
      }

      const ybjMap = toMap(ybj)
      const aibjMap = toMap(aibj)
      const wbjMap = toMap(wbj)
      const totalMap = toMap(total)

      // 根据日期顺序填充数据，没有数据的用0
      function fillData(map) {
        return formattedDates.map((fd, i) => {
          // 还原回原始日期格式 YYYY-MM-DD，用于查找
          const originalDate = dates[i]
          return map.get(originalDate) || 0
        })
      }

      const source = [
        header,
        ['总上传', ...fillData(totalMap)],
        ['人工审核完成', ...fillData(ybjMap)],
        ['AI报价完成', ...fillData(aibjMap)],
        ['未报价', ...fillData(wbjMap)],
      ]

      return { source }
    },
  },
}
</script>

<style lang="less" scoped>
.header_box {
  width: 100%;
  margin-top: 1px;
  display: flex;
  justify-content: space-between;
  // box-shadow: 2px 4px 4px rgba(0, 0, 0, 0.2);
}
.circle-cust {
  position: relative;
  top: 28px;
  left: -100%;
}
.extra-wrapper {
  line-height: 55px;
  padding-right: 24px;

  .extra-item {
    display: inline-block;
    margin-right: 24px;

    a {
      margin-left: 24px;
      color: rgba(0, 0, 0, 0.45);
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        color: #1890ff;
      }

      &.active {
        color: #1890ff;
        font-weight: 600;
        border-bottom: 2px solid #1890ff;
        padding-bottom: 2px;
      }
    }
  }
}

/* 首页访问量统计 */
.head-info {
  position: relative;
  text-align: left;
  padding: 0 32px 0 0;
  min-width: 125px;

  &.center {
    text-align: center;
    padding: 0 32px;
  }

  span {
    color: rgba(0, 0, 0, 0.45);
    display: inline-block;
    font-size: 0.95rem;
    line-height: 42px;
    margin-bottom: 4px;
  }
  p {
    line-height: 42px;
    margin: 0;
    a {
      font-weight: 600;
      font-size: 1rem;
    }
  }
}
.flex {
  display: flex;
}
</style>