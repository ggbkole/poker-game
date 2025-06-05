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
      <a-button @click="visible = true" type="primary" icon="plus">配置</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('图层')">导出</a-button>
      <!-- <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload> -->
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

      <a-table ref="table" size="middle" :scroll="{ x: true, y: 330 }" bordered rowKey="id" :columns="columns"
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



        <span slot="action" slot-scope="text, record">
          <!-- 
          <a style="color: #a12700;" @click="handleDrawer(record)">查看配置</a>
          <a-divider type="vertical" /> -->

          <!-- <a @click="handleEdit(record)">编辑</a>
          <a-divider type="vertical" /> -->
          <a-dropdown>
            <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
              <a style="color: brown;">删除</a>
            </a-popconfirm>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <a-modal title="配置图层" :visible="visible" @ok="handleOk" @cancel="visible = false" :maskClosable="false"
      :closable="false" width="80%">
      <resultMenuList v-if="visible" ref="LayerList" :parameter="parameterData" v-model="ObjValue"></resultMenuList>

    </a-modal>


    <!-- <ztFwLayerDrawer ref="DrawerForm"></ztFwLayerDrawer> -->
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
// import ZtFwLayerModal from './modules/ZtFwLayerModal'
import resultMenuList from '@views/resultMenu/resultMenuList'

import { httpAction, getAction } from '@/api/manage'


export default {
  name: 'ztFwLayerList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    resultMenuList,
    // ztFwLayerDrawer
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
      parameterData: {
        field: "id",
        isRadio: false
      },
      visible: false,
      ObjValue: '',

      // 表头
      columns: [
        {
          title: '名称',
          align: "center",
          dataIndex: 'name',
          width:300,
          ellipsis: true,

        },
        {
          title: 'Url地址',
          align: "center",
          dataIndex: 'resourceUrl',
          width:800,
          ellipsis: true,
          customRender: (text) => {
            return <a-tooltip style='width: 900;text-overflow:ellipsis;overflow:hidden;display:block'>
              <template slot="title">{text}</template>
              <span style='color:#55aaff'>{text}</span>
            </a-tooltip>
          }
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: "center",
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: "/layerManage/ztFwLayer/list",
        add: "/layerManage/ztFwLayer/add",
        delete: "/layerManage/ztFwLayer/delete",
        deleteBatch: "/layerManage/ztFwLayer/deleteBatch",
        exportXlsUrl: "/layerManage/ztFwLayer/exportXls",
        importExcelUrl: "layerManage/ztFwLayer/importExcel",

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
    // dataSource:{
    //   handler(newVal, oldVal) {
    //     let ids=[]
    //     if(newVal.length>0){
    //       newVal.forEach(item=>{
    //         ids.push(item.layerId)
    //       })
    //       this.ObjValue=ids.join(',')
    //     }else{
    //       this.ObjValue=''
    //     }
    //   },
    //   deep: true
    // },
    UseItem: {
      handler(newVal, oldVal) {
        if (!newVal.username) {
          this.dataSource = [];
          return;
        }
        this.queryParam = { userName: newVal.username };
        this.loadData(1);
      },
      deep: true
    }
  },
  methods: {
    handleOk() {
      httpAction(this.url.add, { userName: this.UseItem.username, layerId: this.ObjValue }, 'post')
        .then(res => {
          if (res.success == false) {
            this.$message.error(res.message);
            return;
          }
          this.$message.success('添加成功！');
          this.visible = false;
          this.ObjValue = ''
          this.loadData(1);
        })
    },
    handleDrawer() {
      this.$refs.DrawerForm.UseItem = this.UseItem;
      this.$refs.DrawerForm.visible = true
    },
    getSuperFieldList() {
      let fieldList = [];
      fieldList.push({ type: 'string', value: 'name', text: '名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'resourceUrl', text: '图层地址', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'userName', text: '用户账号', dictCode: '' })

      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>