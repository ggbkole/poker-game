<template>
  <a-card :bordered="false" style="min-height: 100%; position: relative">
    <a-tooltip v-if="false">
      <template slot="title"> 切换布局 </template>
      <a-icon
        style="position: absolute; left: 20px; top: 10px; z-index: 999"
        type="retweet"
        @click="pageType = !pageType"
      />
    </a-tooltip>
    <!-- 新版布局 -->
    <both-sides-solt boxWidth="27%" v-if="pageType">
      <template #left> </template>
      <template #right>
        <div>
          <!-- <div
          class="ant-alert ant-alert-info"
          style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
        >
          <div class="info-left" style="display: flex; flex: 1">
            <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
            <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
            >项
            <a style="margin-left: 24px" @click="onClearSelected">清空</a>
          </div>
          <div class="info-right">
            <a-radio-group default="" button-style="solid" @change="searchQuery" v-model="queryParam.isSb">
              <a-radio-button value="" key="1">全部</a-radio-button>
              <a-radio-button value="true" key="2">识别中</a-radio-button>
            </a-radio-group>
          </div>
        </div> -->
          <a-table
            ref="table"
            size="middle"
            :scroll="{ x: true }"
            bordered
            rowKey="id"
            :columns="columns"
            :dataSource="dataSource"
            :pagination="ipagination"
            :loading="loading"
            :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
            class="j-table-force-nowrap"
            :customRow="customRow"
            @change="handleTableChange"
          >
            <template slot="htmlSlot" slot-scope="text">
              <div v-html="text"></div>
            </template>
            <template slot="imgSlot" slot-scope="text, record">
              <span v-if="!text" style="font-size: 12px; font-style: italic">无图片</span>
              <img
                v-else
                :src="getImgView(text)"
                :preview="record.id"
                height="25px"
                alt=""
                style="max-width: 80px; font-size: 12px; font-style: italic"
              />
            </template>
            <template slot="fileSlot" slot-scope="text">
              <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
              <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
                下载
              </a-button>
            </template>
            <template slot="sbProgress" slot-scope="text, record">
              <a-progress type="circle" :percent="filterProgress(text)" :width="40" />
              <!-- :format="customFormat" -->
              <!-- <a-progress
            style="width: 110px"
            :percent="calculatePercentage(record.totalNum, record.zdbjNum)"
            size="small"
          /> -->
            </template>
            <template slot="progress" slot-scope="text, record">
              <!-- 审核 {{ record.ybjNum }}
          <br />
          总 {{ record.totalNum }}
          <br />
          自动报价{{ record.zdbjNum }}
          <br />
          自动报价{{ record.zdbjNum * 0.5 }}
          <br />
          进度 {{ record.zdbjNum * 0.5 + record.ybjNum }} -->
              <a-progress
                style="width: 110px"
                :percent="calculatePercentage(record.totalNum, record.zdbjNum * 0.5 + record.ybjNum)"
                size="small"
              />
            </template>
            <span slot="action" slot-scope="text, record">
              <template v-if="!disableUpdateUser">
                <a @click="handleEdit(record)">编辑</a>
                <a-divider type="vertical" />
                <a-dropdown>
                  <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
                  <a-menu slot="overlay">
                    <a-menu-item>
                      <a @click="fileUploadList(record)">文件上传记录</a>
                    </a-menu-item>
                    <a-menu-item>
                      <a @click="handleDetail(record)">详情</a>
                    </a-menu-item>
                    <template v-if="record.state === '0'">
                      <a-menu-item>
                        <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                          <a>删除</a>
                        </a-popconfirm>
                      </a-menu-item>
                    </template>
                    <!-- kfadmin -->
                    <template v-else-if="record.state === '1' && username === whiteName">
                      <a-menu-item>
                        <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                          <a>删除</a>
                        </a-popconfirm>
                      </a-menu-item>
                    </template>
                    <!-- <a-menu-item v-if="record.state === '1' && username === whiteName">
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item> -->
                  </a-menu>
                </a-dropdown>
              </template>
              <!-- PM账号开放权限 -->
              <template v-else>
                <template v-if="record.state === '0'">
                  <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                    <a>删除</a>
                  </a-popconfirm>
                </template>
              </template>
            </span>
          </a-table>
        </div>
      </template>
    </both-sides-solt>
    <!-- 旧版布局 -->
    <template v-else>
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline" @keyup.enter.native="searchQuery">
          <a-row :gutter="24" style="display: flex; gap: 10px; flex-wrap: wrap">
            <a-form-item label="创建时间">
              <j-date
                :show-time="true"
                date-format="YYYY-MM-DD"
                placeholder="请选择创建时间"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
                @change="onChangeDate"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :show-time="true"
                date-format="YYYY-MM-DD"
                placeholder="请选择结束时间"
                class="query-group-cust"
                v-model="queryParam.createTime_end"
                @change="onChangeDate2"
              ></j-date>
            </a-form-item>
            <a-form-item label="单号">
              <a-input style="width: 200px" allow-clear v-model.trim="queryParam.id" placeholder="单号" />
            </a-form-item>
            <a-form-item label="强瑞编码">
              <a-input
                style="width: 200px; margin: 0 10px"
                allow-clear
                v-model.trim="queryParam.qrbm"
                placeholder="强瑞编码"
              />
            </a-form-item>
            <a-form-item label="客户信息" style="width: 200px">
              <a-select v-model="queryParam.kh" default-value="" allowClear placeholder="请选择">
                <a-select-option :value="item.id" v-for="item in khList" :key="item.id">{{
                  item.name
                }}</a-select-option>
              </a-select>
            </a-form-item>
            <!-- <a-col :span="4">
            <a-form-item label="试制号">
              <a-input style="width: 200px" allow-clear v-model="queryParam.szh" placeholder="试制号" />
            </a-form-item>
          </a-col>
          <a-col :span="5">
            <a-form-item label="零件名称">
              <a-input
                style="width: 200px; margin: 0 10px"
                allow-clear
                v-model="queryParam.title"
                placeholder="零件名称"
              />
            </a-form-item>
          </a-col> -->
            <!-- <a-col :span="5">
            <a-form-item label="识别状态">
              <a-select v-model="queryParam.isSb" style="width: 120px" @change="searchQuery">
                <a-select-option value=""> 全部 </a-select-option>
                <a-select-option value="true"> 识别中 </a-select-option>
                <a-select-option value="false"> 未识别 </a-select-option>
              </a-select>
            </a-form-item>
          </a-col> -->
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a> -->
            </span>
          </a-row>
        </a-form>
      </div>
      <!-- 查询区域-END -->

      <!-- 操作按钮区域 -->
      <div class="table-operator">
        <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
        <template v-if="!disableUpdateUser">
          <a-button type="primary" icon="download" @click="handleExportXls('客户报价主表', 'get')">导出</a-button>
          <a-upload
            v-if="username === whiteName"
            name="file"
            :showUploadList="false"
            :multiple="false"
            :headers="tokenHeader"
            :action="importExcelUrl"
            @change="handleImportExcel"
          >
            <a-button type="primary" icon="import">导入</a-button>
          </a-upload>
          <!-- 高级查询区域 -->
          <j-super-query
            :fieldList="superFieldList"
            ref="superQueryModal"
            @handleSuperQuery="handleSuperQuery"
          ></j-super-query>
          <!-- <a-date-picker
          v-model="queryDate"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          placeholder="选择日期"
          style="width: 200px"
        /> -->
          <!-- <a-button style="margin: 0 8px" type="primary" icon="search" @click="init">查询</a-button> -->
          <a-button type="primary" icon="switcher" :disabled="!filterDisabled" @click="handleArchiving(2)"
            >归档</a-button
          >
          <a-button type="primary" icon="switcher" :disabled="!filterDisabled" @click="handleArchiving(1)"
            >提交派单</a-button
          >
          <!-- <a-button type="primary" icon="switcher" @click="IdentifyProgress()">查看识别进度</a-button> -->
          <a-dropdown v-if="selectedRowKeys.length > 0">
            <a-menu slot="overlay">
              <a-menu-item :disabled="disabledDelete" key="1" @click="batchDel"
                ><a-icon type="delete" />删除</a-menu-item
              >
            </a-menu>
            <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
          </a-dropdown>
        </template>
      </div>

      <!-- table区域-begin -->
      <div>
        <div
          class="ant-alert ant-alert-info"
          style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
        >
          <div class="info-left" style="display: flex; flex: 1">
            <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
            <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
            >项
            <a style="margin-left: 24px" @click="onClearSelected">清空</a>
          </div>
          <div class="info-right">
            <a-radio-group default="" button-style="solid" @change="changeRadio" v-model="queryParam.isSb">
              <a-radio-button value="" key="1">全部</a-radio-button>
              <a-radio-button value="true" key="2">识别中</a-radio-button>
              <a-badge :count="errTotalNum">
                <a-radio-button value="3" key="3">错误</a-radio-button>
              </a-badge>
            </a-radio-group>
          </div>
        </div>
        <a-table
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
          class="j-table-force-nowrap"
          :customRow="customRow"
          @change="handleTableChange"
        >
          <template slot="htmlSlot" slot-scope="text">
            <div v-html="text"></div>
          </template>
          <template slot="imgSlot" slot-scope="text, record">
            <span v-if="!text" style="font-size: 12px; font-style: italic">无图片</span>
            <img
              v-else
              :src="getImgView(text)"
              :preview="record.id"
              height="25px"
              alt=""
              style="max-width: 80px; font-size: 12px; font-style: italic"
            />
          </template>
          <template slot="fileSlot" slot-scope="text">
            <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
            <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
              下载
            </a-button>
          </template>
          <template slot="sbProgress" slot-scope="text, record">
            <a-progress type="circle" :percent="filterProgress(text)" :width="40" />
            <!-- :format="customFormat" -->
            <!-- <a-progress
            style="width: 110px"
            :percent="calculatePercentage(record.totalNum, record.zdbjNum)"
            size="small"
          /> -->
          </template>
          <template slot="progress" slot-scope="text, record">
            <!-- 审核 {{ record.ybjNum }}
          <br />
          总 {{ record.totalNum }}
          <br />
          自动报价{{ record.zdbjNum }}
          <br />
          自动报价{{ record.zdbjNum * 0.5 }}
          <br />
          进度 {{ record.zdbjNum * 0.5 + record.ybjNum }} -->
            <a-progress
              style="width: 110px"
              :percent="calculatePercentage(record.totalNum, record.zdbjNum * 0.5 + record.ybjNum)"
              size="small"
            />
          </template>
          <span slot="action" slot-scope="text, record">
            <template v-if="!disableUpdateUser">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical" />
              <a-dropdown>
                <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
                <a-menu slot="overlay">
                  <a-menu-item>
                    <a @click="fileUploadList(record)">文件上传记录</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a @click="handleDetail(record)">详情</a>
                  </a-menu-item>
                  <template v-if="record.state === '0'">
                    <a-menu-item>
                      <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                        <a>删除</a>
                      </a-popconfirm>
                    </a-menu-item>
                  </template>
                  <template v-else-if="record.state === '1' && username === whiteName">
                    <a-menu-item>
                      <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                        <a>删除</a>
                      </a-popconfirm>
                    </a-menu-item>
                  </template>
                  <!-- <a-menu-item v-if="record.state === '1' && username === whiteName">
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item> -->
                </a-menu>
              </a-dropdown>
            </template>
            <!-- PM账号开放权限 -->
            <template v-else>
              <template v-if="record.state === '0'">
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </template>
            </template>
          </span>
        </a-table>
      </div>

      <zt-kh-bj-modal ref="modalForm" @ok="modalFormOk"></zt-kh-bj-modal>

      <!-- 文件列表模态框 -->
      <j-modal
        title="文件上传记录"
        :visible="fileListModalVisible"
        :width="800"
        @cancel="closeFileListModal"
        :footer="null"
      >
        <div style="height: 50vh; overflow: auto">
          <a-table
            :columns="fileListColumns"
            :dataSource="fileListData"
            :pagination="false"
            size="small"
            bordered
            rowKey="id"
          >
          </a-table>
        </div>
      </j-modal>
    </template>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { SuperQuery } from '@/utils/superQueryUtil'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtKhBjModal from './modules/ZtKhBjModal'
import bothSidesSolt from '@views/resultMenu/bothSidesSoltCopy'
// import bothSidesSolt from '@views/resultMenu/bothSidesSolt'
import { getAction, postAction, putAction } from '@/api/manage'
import { whiteName } from '@/utils/util'
import { mapState, mapActions } from 'vuex'

export default {
  name: 'ZtKhBjList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtKhBjModal,
    bothSidesSolt,
  },
  data() {
    return {
      whiteName,
      pageType: false, // 切换新旧版本
      queryDate: '',
      queryParam: {
        isSb: '',
        kh: '',
      },
      description: '客户报价主表管理页面',
      disableMixinCreated: true,
      // 文件列表模态框相关数据
      fileListModalVisible: false,
      fileListData: [],
      // 文件列表表格列定义
      fileListColumns: [
        {
          title: '序号',
          dataIndex: 'index',
          key: 'index',
          width: 50,
          customRender: (text, record, index) => `${index + 1}`,
        },
        {
          title: '创建时间',
          dataIndex: 'createTime',
          align: 'center',
          width: 180,
        },
        {
          title: '文件名',
          dataIndex: 'name',
          align: 'center',
        },
      ],
      // 表头
      columnsDefalut: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
        {
          title: '单号',
          align: 'center',
          dataIndex: 'id',
        },
        {
          title: '强瑞编码',
          align: 'center',
          dataIndex: 'qrbm',
        },
        {
          title: '状态',
          align: 'center',
          dataIndex: 'state_dictText',
        },
        {
          title: '创建时间',
          align: 'center',
          dataIndex: 'createTime',
        },
        {
          title: '客户信息',
          align: 'center',
          dataIndex: 'kh_dictText',
        },
        // {
        //   title: '已审核报价数量',
        //   align: 'center',
        //   dataIndex: 'ybjNum',
        // },
        // {
        //   title: '零件数量',
        //   align: 'center',
        //   dataIndex: 'ljNum',
        // },
        // {
        //   title: '总费用',
        //   align: 'center',
        //   dataIndex: 'fyTotal',
        // },
        {
          title: '总数量',
          align: 'center',
          dataIndex: 'totalNum',
          width: 150,
        },
        {
          title: '识别进度',
          align: 'center',
          dataIndex: 'sbProgress',
          width: 150,
          scopedSlots: { customRender: 'sbProgress' },
        },
        {
          title: '报价进度',
          align: 'center',
          dataIndex: 'progress',
          width: 150,
          scopedSlots: { customRender: 'progress' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/ZtKhBj/ztKhBj/list',
        delete: '/ZtKhBj/ztKhBj/delete',
        deleteBatch: '/ZtKhBj/ztKhBj/deleteBatch',
        exportXlsUrl: '/ZtKhBj/ztKhBj/exportXls',
        importExcelUrl: 'ZtKhBj/ztKhBj/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      khList: [],
      disableUpdateUser: false,
      errTotalNum: 0,
    }
  },
  created() {
    // 判断是否上传权限
    const buttonAuth = window.sessionStorage.getItem('LOGIN_USER_BUTTON_AUTH')
    if (buttonAuth) {
      const list = JSON.parse(buttonAuth)
      console.log('list', list)
      if (list && list.length > 0) {
        list.filter((item) => {
          if (item.action === 'upload:file') {
            this.disableUpdateUser = true
          }
        })
      }
    }

    // this.queryParam.state = '0'
    this.getSuperFieldList()
    this.init()
    this.getErrorList()
    this.getZtKhxxList()
  },
  activated() {
    console.log('activated')
    // this.queryParam.state = '0'
    // this.loadData()
    this.init()
  },

  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    username() {
      return this.$store.state.user.info.username
    },
    // 人工审核完成状态才能归档
    filterDisabled: function () {
      if (!this.selectionRows.length) return false
      return this.selectionRows.every((item) => {
        const value = isFinite(item.totalNum / item.ybjNum) ? item.totalNum / item.ybjNum === 1 : false
        console.log(value)
        return value
      })
    },
    disabledDelete() {
      if (this.username === whiteName) {
        return false
      } else {
        return !this.selectionRows.every((item) => item.state === '0')
      }
    },
    columns() {
      if (this.disableUpdateUser) {
        return this.columnsDefalut.filter((item) => item.title !== '报价进度')
      } else {
        return this.columnsDefalut
      }
    },
  },
  methods: {
    ...mapActions('uploadState', ['updateList', 'openModal']),
    changeRadio() {
      console.log('queryParam.isSb', this.queryParam.isSb)
      if (this.queryParam.isSb === '3') {
        this.url.list = '/ZtKhBj/ztKhBj/errorList'
        this.loadData(1)
      } else {
        this.url.list = '/ZtKhBj/ztKhBj/list'
        this.searchQuery()
      }
    },
    getErrorList() {
      getAction('/ZtKhBj/ztKhBj/errorList').then((res) => {
        if (res.success) {
          console.log('res', res)
          if (res.result.total) {
            this.errTotalNum = res.result.total
          }
        }
      })
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      // console.log('params', params)
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
            if (this.url.list === '/ZtKhBj/ztKhBj/errorList') {
              this.errTotalNum = res.result.total
            }
          } else {
            this.ipagination.total = 0
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    getZtKhxxList() {
      const params = {
        current: 1,
        pageSize: 99999,
      }
      getAction('ZtKhxx/ztKhxx/list', params).then((res) => {
        if (res.success) {
          this.khList = res.result.records || res.result
        }
      })
    },
    init(num) {
      this.extraQueryParam.QueryParam = []
      this.extraQueryParam.QueryParam.push(
        // SuperQuery.queryItem('state', '2', SuperQuery.FieldType.String, SuperQuery.FieldRule.不等于)
        SuperQuery.queryItem('state', '2', SuperQuery.FieldType.String, SuperQuery.FieldRule.不等于)
      )

      this.extraQueryParam.QueryParam.MatchType = SuperQuery.QueryType.and

      // 刷新的时候 默认为1页面开始
      this.handleSuperQuery(null, null, num)
      // this.loadData(0)
      // this.getSuperFieldList()
    },
    handleSuperQuery(params, matchType) {
      this.superQueryParams = ''
      //高级查询方法
      if (!params) {
        this.superQueryFlag = false
        if (this.extraQueryParam.QueryParam.length > 0) {
          let arr = [
            SuperQuery.getSuperQueryObj(
              this.extraQueryParam.MatchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
              ...this.extraQueryParam.QueryParam
            ),
          ]
          const newarr = arr.filter((item) => {
            if (item.superQueryParams) {
              const arr = JSON.parse(item.superQueryParams)
              console.log('arr-------', arr)
              if (arr.length > 0) {
                return true
              } else {
                return false
              }
            } else {
              return false
            }
          })
          this.superQueryParams = newarr.length ? JSON.stringify(newarr) : ''
        }
      } else {
        this.superQueryFlag = true
        let arr
        if (this.extraQueryParam.QueryParam.length > 0) {
          arr = [
            SuperQuery.getSuperQueryObj(
              this.extraQueryParam.MatchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
              ...this.extraQueryParam.QueryParam
            ),
            SuperQuery.getSuperQueryObj(
              matchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
              ...params
            ),
          ]
        } else {
          arr = [
            SuperQuery.getSuperQueryObj(
              matchType, //  查询类型 下发所有都满足and  下发任何一条满足 OR
              ...params
            ),
          ]
        }
        console.log('arr', arr)

        const newarr = arr.filter((item) => {
          if (item.superQueryParams) {
            console.log('item.superQueryParams', item.superQueryParams)
            const arr = JSON.parse(item.superQueryParams)
            console.log('arr-------', arr)
            console.log('arr-------', arr.length)
            if (arr.length > 0) {
              return true
            } else {
              return false
            }
          } else {
            return false
          }
        })
        console.log('newarr', newarr)
        this.superQueryParams = newarr.length ? JSON.stringify(newarr) : ''
      }
      this.loadData()
    },
    fileUploadList(item) {
      getAction(`/ZtKhBj/ztFileUpload/queryList?pid=${item.id}`).then((res) => {
        console.log('res', res)
        if (res.success) {
          const list = res.result || []
          // 显示文件列表模态框
          this.showFileListModal(list)
        }
        // this.fileUploadList = res.result
      })
    },
    // 显示文件列表模态框
    showFileListModal(list) {
      console.log('显示文件列表:', list)
      this.fileListData = list
      this.fileListModalVisible = true
    },
    // 关闭文件列表模态框
    closeFileListModal() {
      this.fileListModalVisible = false
      this.fileListData = []
    },
    handleChange(val) {
      console.log('handleChange', val)
    },
    filterProgress(percent) {
      if (percent === null || percent * 100 >= 100) return 100
      return Number((percent * 100).toFixed(0))
    },
    onChangeDate(date) {
      // console.log('date', date)
      if (!this.queryParam.createTime_end) {
        this.queryParam.createTime_end = JSON.parse(JSON.stringify(date))
      }
      console.log(' this.queryParam.createTime_end', this.queryParam.createTime_end)
      // this.queryDate = dateString
    },
    onChangeDate2(date) {
      console.log('date', date)
      this.queryParam.createTime_end = date
      this.$forceUpdate()
    },
    handleArchiving(type) {
      const ids = this.selectionRows.map((item) => item.id)
      console.log('ids', ids)
      const content = type === 1 ? '确认提交派单吗？' : '确认归档吗？'
      this.$confirm({
        content: content,
        onOk: () => {
          this.processIds(ids, type)
        },
      })
    },
    async processIds(ids, type) {
      const promises = ids.map((item) => {
        return getAction(`/ZtKhBj/ztKhBj/changeById?id=${item}&state=${type}`)
      })
      try {
        const result = await Promise.all(promises)
        console.log('Result:', result)
        if (result.every((item) => item.success)) {
          this.$message.success('操作成功')
          // this.$message.success(result[0].message)
          this.selectedRowKeys = []
          this.selectionRows = []
          // this.loadData(0)
          this.init(0)
        } else {
          this.$message.error('操作失败！')
        }
      } catch (error) {
        console.error('Error occurred:', error)
      }
    },
    calculatePercentage(totalPrice, itemPrice) {
      if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
        return 0
      }
      const percentage = (itemPrice / totalPrice) * 100
      // console.log('totalPrice', totalPrice)
      // console.log('itemPrice', itemPrice)
      // console.log('value', itemPrice / totalPrice)
      // console.log('percentage', percentage)
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    customRow(record) {
      return {
        on: {
          dblclick: (event) => {
            console.log('record', record)
            this.handleDetail(record)
            console.log('双击行:', event)
          },
        },
      }
    },
    handleDetail(item) {
      window.localStorage.setItem('itemInfo', JSON.stringify(item))
      this.$router.push({ name: 'QuotationDetails', params: { id: item.id } })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'id', text: '单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'kh', text: '客户信息', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'createTime', text: '创建时间', dictCode: '' })
      // fieldList.push({ type: 'datetime', value: 'createTime', text: '创建时间' })
      // fieldList.push({ type: 'date', value: 'createTime', text: '创建时间' })
      // fieldList.push({ type: 'state', value: 'state', text: '状态', dictCode: 'bjzbzt' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
