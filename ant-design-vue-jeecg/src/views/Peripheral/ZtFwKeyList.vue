<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="UseItem.id">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('图层服务key')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{
    selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table ref="table" size="middle" :scroll="{ x: true,y:330 }" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text,record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" :preview="record.id" height="25px" alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="outTime" slot-scope="text, record">
          {{ changOutTime(text) }}
        </span>

        <span slot="action" slot-scope="text, record">
<!-- 
          <a style="color: #a12700;" @click="handleDrawer(record)">查看配置</a>
          <a-divider type="vertical" /> -->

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

    <zt-fw-key-modal :UseItem="UseItem" ref="modalForm" @ok="modalFormOk"></zt-fw-key-modal>

    <!-- <ZtFwKeyDrawer ref="DrawerForm"></ZtFwKeyDrawer> -->
  </a-card>
</template>

<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtFwKeyModal from './modules/ZtFwKeyModal'
// import ZtFwKeyDrawer from './modules/ZtFwKeyDrawer'



export default {
  name: 'ZtFwKeyList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtFwKeyModal,
    // ZtFwKeyDrawer
  },
  props: {
    UseItem: {
      type: Object,
      default: function () {
        return {};
      }
    }
  },
  data() {
    return {
      description: '图层服务key管理页面',
      // 表头
      columns: [
        {
          title: '名称',
          align: "center",
          dataIndex: 'name',
          width:240,
          ellipsis: true,
        },
        {
          title: '密匙',
          align: "center",
          dataIndex: 'mapKey',
          width:300,
          ellipsis: true,
          customRender: (text) => {
            return <span style='color:#2196f3'>{text}</span>
          }
        },
        {
          title: '总量',
          align: "center",
          dataIndex: 'totalNum',
          width:200,
          ellipsis: true,
          customRender: (text) => {
            return <span style='color:#4caf50'>{text}</span>
          }
        },
        {
          title: '余量',
          align: "center",
          dataIndex: 'availableNum',
          width:200,
          ellipsis: true,
          customRender: (text) => {
            return <span style='color:#ffaa00'>{text}</span>
          }
        },
        {
          title: '失效时间',
          align: "center",
          dataIndex: 'sxTime',
          width:200,
          scopedSlots: { customRender: 'outTime' }

        },
        {
          title: '操作',
          dataIndex: 'action',
          align: "center",
          fixed: "right",
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: "/layerManage/ztFwKey/list",
        delete: "/layerManage/ztFwKey/delete",
        deleteBatch: "/layerManage/ztFwKey/deleteBatch",
        exportXlsUrl: "/layerManage/ztFwKey/exportXls",
        importExcelUrl: "layerManage/ztFwKey/importExcel",

      },
      dictOptions: {},
      superFieldList: [],
      disableMixinCreated: true,
      intervalId: null,
    }
  },
  created() {
    this.getSuperFieldList();
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
    },
  },
  watch: {
    UseItem: {
      handler(newVal, oldVal) {
        this.queryParam = { userName: newVal.username };
        this.loadData(1);
      },
      deep: true
    }
  },
  methods: {
    handleDrawer(){
      this.$refs.DrawerForm.UseItem=this.UseItem;
      this.$refs.DrawerForm.visible=true
    },
    /**
     * 将失效时间转换为倒计时信息，如果小于当前时间则返回已过期
     * @param {Date|string} outTime - 失效时间，可以是 Date 对象或可解析的日期字符串
     * @returns {string} 倒计时信息或已过期提示
     */
    changOutTime(outTime) {
      const updateTime = () => {
        const currentTime = new Date();
        const targetTime = new Date(outTime);

        if (targetTime < currentTime) {
          clearInterval(this.intervalId);
          return '已过期';
        }

        const timeDiff = targetTime - currentTime;
        const days = Math.floor(timeDiff / (1000 * 60 * 60 * 24));
        const hours = Math.floor((timeDiff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        const minutes = Math.floor((timeDiff % (1000 * 60 * 60)) / (1000 * 60));
        const seconds = Math.floor((timeDiff % (1000 * 60)) / 1000);

        return `${days} 天 ${hours} 小时`;
      };

      // 为避免重复调用 setInterval，在设置新的定时器前先清除旧的定时器
      // if (this.intervalId) {
      //   clearInterval(this.intervalId);
      // }
      // this.intervalId = setInterval(() => {
      //   console.log('updateTime');
      //   this.$forceUpdate(); // 强制组件更新
      // }, 1000);

      return updateTime();
    },
    getSuperFieldList() {
      let fieldList = [];
      fieldList.push({ type: 'string', value: 'name', text: '名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'mapKey', text: '密匙', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'userName', text: '用户账号', dictCode: '' })
      fieldList.push({ type: 'int', value: 'availableNum', text: '余量', dictCode: '' })
      fieldList.push({ type: 'int', value: 'totalNum', text: '总量', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'sxTime', text: '失效时间' })

      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>