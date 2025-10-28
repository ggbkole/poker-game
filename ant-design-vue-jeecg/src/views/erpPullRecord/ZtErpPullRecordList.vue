<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="创建日期">
              <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择创建日期" v-model="queryParam.createTime"></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="10" :lg="11" :md="12" :sm="24">
            <a-form-item label="原数据创建时间">
              <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择开始时间" class="query-group-cust" v-model="queryParam.originalCreateTime_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择结束时间" class="query-group-cust" v-model="queryParam.originalCreateTime_end"></j-date>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="单据类别名称">
                <a-input placeholder="请输入单据类别名称" v-model="queryParam.djlbmc"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="规格">
                <a-input placeholder="请输入规格" v-model="queryParam.gg"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="料号">
                <a-input placeholder="请输入料号" v-model="queryParam.ll"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="名称">
                <a-input placeholder="请输入名称" v-model="queryParam.itemName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="材料">
                <a-input placeholder="请输入材料" v-model="queryParam.cl"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="总数量">
                <a-input placeholder="请输入总数量" v-model="queryParam.num"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="番号">
                <a-input placeholder="请输入番号" v-model="queryParam.fh"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="客户">
                <a-input placeholder="请输入客户" v-model="queryParam.kh"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="PDF存储ID">
                <a-input placeholder="请输入PDF存储ID" v-model="queryParam.pdfStorageId"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="STP存储ID">
                <a-input placeholder="请输入STP存储ID" v-model="queryParam.docStorageId"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="一码通">
                <a-input placeholder="请输入一码通" v-model="queryParam.ymt"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- 【新功能】按时间范围同步数据的表单 -->
      <a-form layout="inline" style="display: inline-block;" @submit.native.prevent="handlePullByDateRange">
        <a-form-item label="同步范围" style="margin-bottom: 0;">
          <j-date
            :show-time="true"
            date-format="YYYY-MM-DD"
            placeholder="开始时间"
            v-model="pullForm.startTime"
            style="width: 180px;"
          />
          <span style="margin: 0 8px;">至</span>
          <j-date
            :show-time="true"
            date-format="YYYY-MM-DD"
            placeholder="结束时间"
            v-model="pullForm.endTime"
            style="width: 180px;"
          />
        </a-form-item>
        <a-form-item style="margin-bottom: 0; margin-left: 10px;">
          <a-button type="primary" icon="cloud-download" :loading="pulling" html-type="submit">按范围同步</a-button>
        </a-form-item>
      </a-form>

      <a-button @click="handleAdd" type="primary" icon="plus" style="margin-left: 8px">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('ERP数据拉取记录表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text,record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" :preview="record.id" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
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

    <zt-erp-pull-record-modal ref="modalForm" @ok="modalFormOk"></zt-erp-pull-record-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import ZtErpPullRecordModal from './modules/ZtErpPullRecordModal'
  import { postAction } from '@/api/manage'

  export default {
    name: 'ZtErpPullRecordList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      ZtErpPullRecordModal
    },
    data () {
      return {
        description: 'ERP数据拉取记录表管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          },
          {
            title:'原数据创建时间',
            align:"center",
            dataIndex: 'originalCreateTime'
          },
          {
            title:'单据类别名称',
            align:"center",
            dataIndex: 'djlbmc'
          },
          {
            title:'规格',
            align:"center",
            dataIndex: 'gg'
          },
          {
            title:'料号',
            align:"center",
            dataIndex: 'll'
          },
          {
            title:'名称',
            align:"center",
            dataIndex: 'itemName'
          },
          {
            title:'材料',
            align:"center",
            dataIndex: 'cl'
          },
          {
            title:'总数量',
            align:"center",
            dataIndex: 'num'
          },
          {
            title:'番号',
            align:"center",
            dataIndex: 'fh'
          },
          {
            title:'客户',
            align:"center",
            dataIndex: 'kh'
          },
          {
            title:'PDF存储ID',
            align:"center",
            dataIndex: 'pdfStorageId'
          },
          {
            title:'STP存储ID',
            align:"center",
            dataIndex: 'docStorageId'
          },
          {
            title:'一码通',
            align:"center",
            dataIndex: 'ymt'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",
            width:147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/erpPullRecord/ztErpPullRecord/list",
          delete: "/erpPullRecord/ztErpPullRecord/delete",
          deleteBatch: "/erpPullRecord/ztErpPullRecord/deleteBatch",
          exportXlsUrl: "/erpPullRecord/ztErpPullRecord/exportXls",
          importExcelUrl: "erpPullRecord/ztErpPullRecord/importExcel",
        },
        dictOptions:{},
        superFieldList:[],
        // 【新增】按范围同步的表单数据
        pullForm: {
          startTime: '',
          endTime: ''
        },
        // 【新增】按范围同步按钮的加载状态
        pulling: false,
      }
    },
    created() {
      this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig(){
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'datetime',value:'createTime',text:'创建日期'})
        fieldList.push({type:'datetime',value:'originalCreateTime',text:'原数据创建时间'})
        fieldList.push({type:'string',value:'djlbmc',text:'单据类别名称',dictCode:''})
        fieldList.push({type:'string',value:'gg',text:'规格',dictCode:''})
        fieldList.push({type:'string',value:'ll',text:'料号',dictCode:''})
        fieldList.push({type:'string',value:'itemName',text:'名称',dictCode:''})
        fieldList.push({type:'string',value:'cl',text:'材料',dictCode:''})
        fieldList.push({type:'int',value:'num',text:'总数量',dictCode:''})
        fieldList.push({type:'string',value:'fh',text:'番号',dictCode:''})
        fieldList.push({type:'string',value:'kh',text:'客户',dictCode:''})
        fieldList.push({type:'string',value:'pdfStorageId',text:'PDF存储ID',dictCode:''})
        fieldList.push({type:'string',value:'docStorageId',text:'STP存储ID',dictCode:''})
        fieldList.push({type:'string',value:'ymt',text:'一码通',dictCode:''})
        this.superFieldList = fieldList
      },
      // 处理按时间范围同步的方法
      handlePullByDateRange() {
        
        if (!this.pullForm.startTime || !this.pullForm.endTime) {
          this.$message.warning('请选择完整的开始和结束时间！');
          return;
        }
        if (this.pullForm.startTime > this.pullForm.endTime) {
          this.$message.warning('开始时间不能晚于结束时间！');
          return;
        }

        // 2. 开启加载状态
        this.pulling = true;

        // 3. 调用API
        const params = {
          startTimeStr: this.pullForm.startTime,
          endTimeStr: this.pullForm.endTime
        };

       
       postAction('/erpPullRecord/ztErpPullRecord/pullByDateRange', params).then((res) => {

          if (res.success) {
            this.$message.success(res.message || '同步任务已成功提交，正在后台处理！');
            // 任务提交成功后，刷新列表数据
            this.loadData();
          } else {
            this.$message.error(res.message || '同步任务提交失败');
          }
        }).catch((error) => {
          console.error('同步数据请求失败:', error);
          this.$message.error('请求失败，请检查网络或联系管理员。');
        }).finally(() => {
          // 4. 无论成功失败，都关闭加载状态
          this.pulling = false;
        });
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>