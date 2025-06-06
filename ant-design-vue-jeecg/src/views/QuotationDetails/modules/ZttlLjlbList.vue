<template>
  <a-card :bordered="false" style="margin-top: 10px;">
    <a-spin :spinning="spinning">
      <div v-show="dataSource.length">
        <!-- 查询区域 -->
        <div class="table-page-search-wrapper">
          <a-form layout="inline" @keyup.enter.native="searchQuery">
            <a-row :gutter="24"> </a-row>
          </a-form>
        </div>
        <!-- 查询区域-END -->

        <!-- 操作按钮区域 -->
        <div class="table-operator" style="display: flex;">
          <div class="flex">
            <div class="title">零件列表</div>
            <div class="select">
              <a-select default-value="全部状态" style="width: 120px" @change="handleChange">
                <a-select-option :value="item.value" v-for="item in statusList" :key="item.value">
                  {{ item.title }}
                </a-select-option>
              </a-select>
            </div>
          </div>

          <a-button @click="Examine(selectionRows[0])" type="primary" icon="" :disabled="true">审核</a-button>
          <!-- <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
          <a-button type="primary" icon="download" @click="handleExportXls('零件列表')">导出</a-button>
          <a-upload
            name="file"
            :showUploadList="false"
            :multiple="false"
            :headers="tokenHeader"
            :action="importExcelUrl"
            @change="handleImportExcel"
          >
            <a-button type="primary" icon="import">导入</a-button>
          </a-upload> -->
          <!-- 高级查询区域 -->
          <!-- <j-super-query
            :fieldList="superFieldList"
            ref="superQueryModal"
            @handleSuperQuery="handleSuperQuery"
          ></j-super-query>
          <a-dropdown v-if="selectedRowKeys.length > 0">
            <a-menu slot="overlay">
              <a-menu-item key="1"><a-icon type="select" />批量选择采购方</a-menu-item>
              <a-menu-item key="2"><a-icon type="edit" />批量编辑数量</a-menu-item>
              <a-menu-item key="3"><a-icon type="download" />批量下载图纸</a-menu-item>
              <a-menu-item key="4"><a-icon type="export" />批量导出报价单</a-menu-item>
              <a-menu-item key="5" @click="batchDel"><a-icon type="delete" />批量删除</a-menu-item>
            </a-menu>
            <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down"/></a-button>
          </a-dropdown> -->
        </div>

        <!-- table区域-begin -->
        <div>
          <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
            <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
            <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
            >项
            <a style="margin-left: 24px" @click="onClearSelected">清空</a>
          </div>

          <a-table
            ref="table"
            size="middle"
            :scroll="{ x: true }"
            rowKey="id"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :loading="loading"
            :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
            class="j-table-force-nowrap"
            @change="handleTableChange"
          >
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>
            <!-- <template slot="imgSlot" slot-scope="text, record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img
            v-else
            :src="getImgView(text)"
            :preview="record.id"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template> -->
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>

            <template slot="file" slot-scope="text, record">
              <div style="display: flex;">
                <div class="info" style="width: 8vw;">
                  <!-- {{ text }} -->
                  <div class="info-item">
                    <span class="info-label">名称</span>
                    <j-ellipsis :value="record.mc" :length="10"></j-ellipsis>
                    <!-- <a-icon type="edit" theme="twoTone" /> -->
                  </div>
                  <div class="info-item">
                    <span class="info-label">编号</span>
                    <j-ellipsis :value="record.bh" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">
                      <!-- {{ checkFileExtension(record.threeDFile, ['.pdf', '.jpg', '.png']) ? '2D文件' : '3D文件' }} -->
                      3D文件
                    </span>
                    <!-- <span>{{ record.threeDFile }}</span> -->
                    <j-ellipsis :value="record.threeDFile" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">采购方</span>
                    <j-ellipsis :value="record.cgf" :length="10"></j-ellipsis>
                  </div>
                </div>
              </div>
            </template>
            <template slot="imgSlot" slot-scope="text, record">
              <div style="display: flex;justify-content: space-between; width: 26vw;">
                <div style="display: flex;align-items: center;">
                  <div class="file_img">
                    <span v-if="!record && !record" style="font-size: 12px;font-style: italic;">无图片</span>
                    <img
                      @click="lookPdf(record.twoDFile)"
                      class="img"
                      v-else
                      :src="getImgView(record.mc)"
                      height="100%"
                      alt=""
                      style=""
                    />
                  </div>

                  <div style="margin-left: 12px;" class="file_img">
                    <span v-if="!record && !record.threeDFileLst" style="font-size: 12px;font-style: italic;"
                      >无图片</span
                    >
                    <img
                      class="img"
                      v-else
                      @click="preview(record, true)"
                      :src="getImgView(record.threeDFileLst)"
                      alt=""
                    />
                  </div>
                </div>
                <div class="info info_file" style="width: 140px;">
                  <div class="info-item">
                    <span class="info-label">实际体积(mm³)</span>
                    <!-- <span>{{ record.tj }}</span> -->
                    <j-ellipsis :value="record.tj" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">表面积(mm²)</span>
                    <!-- <span>{{ record.bmj }}</span> -->
                    <j-ellipsis :value="record.bmj" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">毛坯尺寸(mm) </span>
                    <!-- <span>{{ record.cc }}</span> -->
                    <j-ellipsis :value="record.cc" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">毛重(kg)</span>
                    <!-- <span>{{ record.mz }}</span> -->
                    <j-ellipsis :value="record.mz" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">净重(kg)</span>
                    <!-- <span>{{ record.jz }}</span> -->
                    <j-ellipsis :value="record.jz" :length="10"></j-ellipsis>
                  </div>
                  <div class="info-item">
                    <span class="info-label">加工时长（s）</span>
                    <!-- <span>{{ record.gs }}</span> -->
                    <j-ellipsis :value="record.gs" :length="10"></j-ellipsis>
                  </div>
                </div>
              </div>
            </template>
            <template slot="jgyq" slot-scope="text, record">
              <div class="info" style="width: 9vw;">
                <div class="info-item">
                  <div class="info-icon">
                    <a-icon type="trophy" theme="twoTone" />
                  </div>
                  <span class="info-label"> 材料</span>
                  <j-ellipsis :value="record.cl" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon">
                    <a-icon type="trophy" theme="twoTone" />
                  </div>

                  <span class="info-label"> 表面处理</span>
                  <j-ellipsis :value="record.bmcl" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon">
                    <a-icon type="trophy" theme="twoTone" />
                  </div>
                  <span class="info-label"> 热处理</span>
                  <j-ellipsis :value="record.rcl" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon">
                    <a-icon type="trophy" theme="twoTone" />
                  </div>
                  <span class="info-label"> 机床</span>
                  <j-ellipsis :value="record.jc" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 精度</span>
                  <!-- <j-ellipsis :value="record.jdu" :length="10"></j-ellipsis> -->
                  <!-- <j-ellipsis :value="duixiang" :length="10"></j-ellipsis> -->
                  <tooltip-ellipsis :value="arrayifiedData(record.jdu)" :length="10"></tooltip-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 表面粗糙度</span>
                  <j-ellipsis :value="record.bmccd" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 备注要求</span>
                  <!-- <tooltip-ellipsis :value="record.bzyq" :length="10"></tooltip-ellipsis> -->
                  <!-- <j-ellipsis :value="record.bzyq" :length="10"></j-ellipsis> -->
                  <tooltip-ellipsis :value="beizhuFilter(record.bzyq)" :length="10"></tooltip-ellipsis>
                  <!-- <tooltip-ellipsis :value="beizhu" :length="10"></tooltip-ellipsis> -->
                </div>
              </div>
            </template>

            <template slot="bjxx" slot-scope="text, record">
              <div class="info" style="width: 5vw;">
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 数量(件)</span>
                  <j-ellipsis :value="record.sl" :length="10"></j-ellipsis>
                  <!-- <a-icon type="edit" theme="twoTone" /> -->
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 单价(元)</span>
                  <j-ellipsis :value="record.dj" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 总价(元)</span>
                  <j-ellipsis :value="record.zj" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 时间 </span>
                  <j-ellipsis :value="record.createTime" :length="10"></j-ellipsis>
                </div>
                <div class="info-item"></div>
                <div class="info-item"></div>
                <div class="info-item"></div>
              </div>
            </template>
            <template slot="fy" slot-scope="text, record">
              <div class="info" @click="openExpense" style="width: 8vw;">
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 材料费(元)</span>
                  <!-- <span>{{ record.clf }}</span> -->
                  <j-ellipsis :value="record.clf" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 表处费(元)</span>
                  <!-- <span>{{ record.bcf }}</span> -->
                  <j-ellipsis :value="record.bcf" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 热处费(元)</span>
                  <!-- <span>{{ record.rcf }}</span> -->
                  <j-ellipsis :value="record.rcf" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 机加费(元)</span>
                  <!-- <span>{{ record.jjf }}</span> -->
                  <j-ellipsis :value="record.jjf" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 人工费(元)</span>
                  <span>{{ record.rgf }}</span>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 其他费(元)</span>
                  <!-- <span>{{ record.qtf }}</span> -->
                  <j-ellipsis :value="record.qtf" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 折扣&调价费用(元)</span>
                  <!-- <span>{{ record.zk }}</span> -->
                  <j-ellipsis :value="record.zk" :length="10"></j-ellipsis>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span class="info-label"> 管理&利润(元)</span>
                  <!-- <span>{{ record.glf }}</span> -->
                  <j-ellipsis :value="record.glf" :length="10"></j-ellipsis>
                </div>
              </div>
            </template>
            <!-- 占比 -->
            <template slot="zb" slot-scope="text, record">
              <div style="height: 166px;">
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span style="height: 22px;">
                    <!-- {{ `(${floor(divide(record.clf, record.dj), 3) * 100 || 0}%)` }} -->
                    {{ calculatePercentage(record.clf, record.dj) || 0 }}%
                  </span>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <!-- <span style="height: 22px;">{{ `(${record.bcf / record.dj || 0}%)` }}</span> -->
                  <span style="height: 22px;">
                    <!-- {{ `(${floor(divide(record.bcf, record.dj), 3) * 100 || 0}%)` }} -->
                    {{ calculatePercentage(record.bcf, record.dj) || 0 }}%
                  </span>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span style="height: 22px;">
                    <!-- {{ `(${floor(divide(record.rcf, record.dj), 3) * 100 || 0}%)` }} -->
                    {{ calculatePercentage(record.rcf, record.dj) || 0 }}%
                  </span>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span style="height: 22px;">
                    <!-- {{ `(${floor(divide(record.jjf, record.dj), 3) * 100 || 0}%)` }} -->
                    {{ calculatePercentage(record.jjf, record.dj) || 0 }}%
                  </span>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span style="height: 22px;">
                    <!-- {{ `(${floor(divide(record.rgf, record.dj), 3) * 100 || 0}%)` }} -->
                    {{ calculatePercentage(record.rgf, record.dj) || 0 }}%
                  </span>
                </div>
                <div class="info-item">
                  <div class="info-icon"></div>
                  <span style="height: 22px;">
                    <!-- {{ `(${floor(divide(record.qtf, record.dj), 3) * 100 || 0}%)` }} -->
                    {{ calculatePercentage(record.qtf, record.dj) || 0 }}%
                  </span>
                </div>
              </div>
            </template>
            <template slot="status" slot-scope="text, record">
              <!-- <a-tag color="#87d068" v-if="Number(record.jd) >= 100">
              已报价
            </a-tag> -->
              <a-tag :color="bjztColor[record.zt]">
                {{ statusText(record.zt) }}
              </a-tag>
              <!-- <a-tag color="#87d068" v-if="Number(record.jd) >= 100">
                自动报价完成
              </a-tag>
              <a-tag color="#87d068" v-else-if="Number(record.jd) >= 50">
                人工审核完成
              </a-tag>
              <a-tag color="#f50" v-else>
                未解析
              </a-tag> -->
            </template>
            <template slot="progress" slot-scope="text, record">
              <a-progress type="circle" :width="50" :percent="Number(record.jd)" />
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
              <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
                下载
              </a-button>
            </template>

            <span slot="action" slot-scope="text, record">
              <!-- <a @click="handleModelEdit(record)">编辑</a> -->
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical" />
              <a-dropdown>
                <a class="ant-dropdown-link">更多 <a-icon type="down"/></a>

                <a-menu slot="overlay">
                  <a-menu-item>
                    <a-upload
                      style="height: 100px;"
                      name="file"
                      :multiple="true"
                      accept=".pdf,.jpg,.png,.stp,.step,.sldprt,.prt,.ipt,.par,.catpart,.igs,.x_t"
                      :showUploadList="false"
                      :headers="tokenHeader"
                      :action="uploadAction"
                      @change="e => handleUploadChange(e, record)"
                    >
                      <!-- <a-icon :type="'plus'" /> -->
                      <div class="">
                        添加2D/3D图纸
                      </div>
                    </a-upload>
                  </a-menu-item>
                  <!-- <a-menu-item v-if="record.threeDFile">
                    <a @click="preview(record)">预览3D</a>
                  </a-menu-item> -->
                  <!-- <a-menu-item>
                    <a @click="handleEdit(record)">编辑参数</a>
                  </a-menu-item> -->
                  <a-menu-item>
                    <a @click="handleDetail(record)">详情</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                      <a>删除</a>
                    </a-popconfirm>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
            </span>
          </a-table>
        </div>

        <zttl-ljlb-modal ref="modalForm" @ok="modalFormOk"></zttl-ljlb-modal>
      </div>
    </a-spin>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZttlLjlbModal from './ZttlLjlbModal'
import { columns } from './config'
import { statusList } from '../setting'
import { downFile } from '@/api/manage'
import TooltipEllipsis from './JEllipsis.vue'
import { getLongAction } from '@api/manage'
import { floor, divide } from 'lodash'
import { ajaxGetDictItems } from '@api/api'

export default {
  name: 'ZttlLjlbList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZttlLjlbModal,
    TooltipEllipsis
  },
  watch: {
    dataSource: {
      handler(val) {
        this.$emit('dataSource', val)
      },
      deep: true
    }
  },
  props: {
    // id: {
    //   type: String,
    //   default: ''
    // }
  },
  data() {
    return {
      floor,
      divide,
      description: '零件列表管理页面',
      uploadAction: window._CONFIG['domianURL'] + '/sys/common/upload',
      // 表头
      columns,
      statusList,
      disableMixinCreated: true,
      spinning: false,
      zttlBjdId: '',
      bjztColor: {
        '0': '', //未开始报价
        '1': '#f50', //未解析
        '2': '#87d068b0', //自动报价完成
        '3': '#87d068' //人工审核完成
      },
      url: {
        // list: '/ztbj/zttlLjlb/list',
        // delete: '/ztbj/zttlLjlb/delete',
        // deleteBatch: '/ztbj/zttlLjlb/deleteBatch',
        // exportXlsUrl: '/ztbj/zttlLjlb/exportXls',
        // importExcelUrl: 'ztbj/zttlLjlb/importExcel'
          list: "/ZtKhBj/ztLjbj/list",
          delete: "/ZtKhBj/ztLjbj/delete",
          deleteBatch: "/ZtKhBj/ztLjbj/deleteBatch",
          exportXlsUrl: "/ZtKhBj/ztLjbj/exportXls",
          importExcelUrl: "ZtKhBj/ztLjbj/importExcel",
      },
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t'],
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    const ztbjId = window.localStorage.getItem('zttlBjdId')
    if (ztbjId) {
      this.zttlBjdId = ztbjId
    }
    this.getDictList()
    // this.loadData(0)
    // this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    filterDisabled: function() {
      if (!this.selectionRows.length) return true
      return this.selectionRows.some(item => item.bjzt === '1')
      // return this.selectionRows.some(item => item.bjzt !== '3')
    }
  },
  methods: {
    Examine(record) {
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = '详情'
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.examine = true
    },
    getDictList() {
      ajaxGetDictItems('bjzt').then(res => {
        if (res.success) {
          this.statusList = res.result
          console.log(res.result)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    statusText(value) {
      const status = this.statusList.find(item => item.value === value)
      console.log('status', status)
      return status ? status.text : ''
    },
    arrayifiedData(value) {
      if (!value) return ['']
      const data = JSON.parse(value)
      return Object.entries(data).map(([key, value]) => {
        return key + ':' + value
      })
    },
    beizhuFilter(value) {
      if (!value) return ['']
      return JSON.parse(value)
    },
    init() {
      const ztbjId = window.localStorage.getItem('zttlBjdId')
      if (ztbjId) {
        this.zttlBjdId = ztbjId
      }
      this.queryParam.zttlBjdId = this.zttlBjdId
      this.loadData(0)
      this.getSuperFieldList()
    },
    calculatePercentage(fy, dj) {
      // 单价
      // return floor(floor(divide(fy, dj), 3) * 100, 2)
      // return (floor(divide(fy, dj), 3) * 100).toFixed(2)
      const value = (divide(fy, dj).toFixed(4) * 100).toFixed(2)
      if (value === 'NaN') {
        return 0
      } else {
        return value
      }
    },
    handleChange() {},
    preview(item) {
      this.$emit('preview', item, true) // 预览
    },
    handleUploadChange({ file, fileList, event }, item) {
      this.spinning = true
      if (file.status === 'done') {
        this.spinning = false
        this.$message.success('上传成功，正在分析中，请稍后')
        if (file.response.code === 0) {
          this.isThreeDModelFile(file.response.message)
            ? this.getThereDIdentify(file.response.message, item.id)
            : this.getAiIdentifyTP(file.response.message, item.id)
        }
      } else if (file.status === 'error') {
        this.$message.error('上传失败')
        this.spinning = false
      }
    },
    getAiIdentifyTP(fileName, id = '') {
      const data = {
        pid: this.zttlBjdId,
        id,
        imgUrl: fileName
      }
      this.spinning = true
      getLongAction('/ztbj/zttlLjlb/aiIdentifyTP', data)
        .then(res => {
          if (res.success) {
            this.aiIdentifyTP = res.result
            this.$message.success('识别成功')
            //
            this.init()
          } else {
            this.$message.error('识别失败')
          }
        })
        .finally(() => {
          this.spinning = false
        })
    },
    getThereDIdentify(fileName, id = '') {
      const data = {
        pid: this.zttlBjdId,
        id,
        imgUrl: fileName
      }
      this.spinning = true
      getLongAction('/ztbj/zttlLjlb/thereDIdentify', data)
        .then(res => {
          if (res.success) {
            this.aiIdentifyTP = res.result
            this.$message.success('识别成功')
            //
            this.init()
          } else {
            this.$message.error('识别失败')
          }
        })
        .finally(() => {
          this.spinning = false
        })
    },
    isThreeDModelFile(filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some(ext => lowerName.endsWith(ext))
    },
    checkFileExtension(filename, extensions) {
      if (typeof filename !== 'string') return false
      const lowerCaseFilename = filename.toLowerCase()
      return extensions.some(ext => lowerCaseFilename.endsWith(ext))
    },
    handleExportXls(fileName) {
      if (!fileName || typeof fileName != 'string') {
        fileName = '导出文件'
      }
      let param = this.getQueryParams()
      if (this.selectedRowKeys && this.selectedRowKeys.length > 0) {
        param['selections'] = this.selectedRowKeys.join(',')
      }
      downFile(this.url.exportXlsUrl, param, 'get').then(data => {
        if (!data) {
          this.$message.warning('文件下载失败')
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(
            new Blob([data], {
              type: 'application/vnd.ms-excel'
            }),
            fileName + '.xls'
          )
        } else {
          let url = window.URL.createObjectURL(
            new Blob([data], {
              type: 'application/vnd.ms-excel'
            })
          )
          let link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', fileName + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) //下载完成移除元素
          window.URL.revokeObjectURL(url) //释放掉blob对象
          delete this.queryParam['sszrq']
        }
      })
    },
    openExpense() {},
    initDictConfig() {},
    handleModelEdit(item) {
      this.$emit('handleModelEdit', item)
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'zttlBjdId', text: '报价单id', dictCode: '' })
      fieldList.push({ type: 'string', value: 'mc', text: '名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bh', text: '编号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'threeDFile', text: '3D文件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cgf', text: '采购方', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tj', text: '体积（cm³）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bmj', text: '表面积（cm²）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cc', text: '尺寸（mm）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'mz', text: '毛重（kg）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jz', text: '净重（kg）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cl', text: '材料', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bmcl', text: '表面处理', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rcl', text: '热处理', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jc', text: '机床', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jdu', text: '精度', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bmccd', text: '表面粗糙度', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bzyq', text: '备注要求', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sl', text: '数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'dj', text: '单价', dictCode: '' })
      fieldList.push({ type: 'string', value: 'zj', text: '总价', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sj', text: '时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'clf', text: '材料费（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bcf', text: '表处费（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rcf', text: '热处费（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jjf', text: '机加费（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rgf', text: '人工费（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'qtf', text: '其他费（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'zk', text: '折扣&调价费用（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'glf', text: '管理费&利润（元）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'clfzb', text: '材料费占比', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bcfzb', text: '表处费占比', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rcfzb', text: '热处费占比', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jjfzb', text: '机加费占比', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rgfzb', text: '人工费占比', dictCode: '' })
      fieldList.push({ type: 'string', value: 'qtfzb', text: '其他费占比', dictCode: '' })
      fieldList.push({ type: 'string', value: 'zt', text: '状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'jd', text: '进度', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
.flex {
  display: flex;
  align-items: center;
}
.title {
  padding-left: 10px;
  margin-bottom: 10px;
  margin-right: 10px;
  font-weight: 700;
  font-size: 16px;
  border-left: 4px solid #1890ff;
}
.select {
  margin-right: 10px;
  margin-bottom: 10px;
  display: flex;
  gap: 10px;
}
.status-text {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: red;
  margin: 0 5px;
}
.img {
}
.info {
  /* flex: 1; */
  padding-left: 5px;
}
.info-item {
  display: flex;
  align-items: center;
  height: 21px;
}
.info-icon {
  width: 14px;
  margin-right: 5px;
}

/* .info-item > span:nth-child(1) {
  color: rgb(124, 124, 124);
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
} */
.info-item > span {
  flex: 1;
  display: inline-block;
  color: #000;
  font-size: 13px;
  font-weight: 200;
  /* overflow: hidden; */
  /* text-overflow: ellipsis; */
  /* white-space: nowrap; */
  /* max-width: 200px; */
  text-align: left;
}
.info-item > .info-label {
  color: rgb(124, 124, 124) !important;
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
  font-size: 13px;
}
.file_img {
  width: 8vw;
  height: 8vw;
}
.file_img > img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
}
.info_file {
  display: flex;
  flex-direction: column;
  justify-content: center;
}
</style>
