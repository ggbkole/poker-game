<template>
  <a-drawer :title="title" :width="width" placement="right" :closable="false" @close="close" destroyOnClose
    :visible="visible">
    <div class="box">
      <div class="ListBox">
        <!-- 查询区域 -->
        <div class="table-page-search-wrapper">
          <a-form layout="inline" @keyup.enter.native="searchQuery">
            <a-row :gutter="24">
            </a-row>
          </a-form>
        </div>

        <!-- 操作按钮区域 -->
        <div class="table-operator">
          <a-button @click="" type="primary" icon="plus">添加</a-button>
          <!-- <a-button type="primary" icon="download" @click="handleExportXls('图层服务key')">导出</a-button>
          <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader"
            :action="importExcelUrl" @change="handleImportExcel">
            <a-button type="primary" icon="import">导入</a-button>
          </a-upload> -->
          <!-- 高级查询区域 -->
          <!-- <j-super-query :fieldList="superFieldList" ref="superQueryModal"
            @handleSuperQuery="handleSuperQuery"></j-super-query>
          <a-dropdown v-if="selectedRowKeys.length > 0">
            <a-menu slot="overlay">
              <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
            </a-menu>
            <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
          </a-dropdown> -->
        </div>
        <a-table ref="table" size="small" :scroll="{ x: true, y: 700 }" bordered rowKey="id" :columns="columns"
          :dataSource="dataSource" :pagination="false" :loading="loading"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap">
        </a-table>


      </div>
      <div class="flootPage">
        <a-pagination v-model="ipagination.current" :total="ipagination.total" show-less-items
          @change="handleTableChange" />
      </div>
    </div>
  </a-drawer>

</template>

<script>
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
export default {
  name: 'ZtFwKeyDrawer',
  mixins: [JeecgListMixin, mixinDevice],
  components: {

  },
  data() {
    return {
      title: "配置图层",
      width: 500,
      visible: false,
      disableSubmit: false,
      UseItem: {},
      pages: {
        current: 1,
        total: 0,
      },
      columns:[
        {
          title: '名称',
          align: "center",
          dataIndex: 'name'
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: "center",
          width: 140,
          scopedSlots: { customRender: 'action' }
        }
      ],
      disableMixinCreated: true,
      url: {
        list: "/layerManage/ztFwLayer/list",
        delete: "/layerManage/ztFwLayer/delete",
        deleteBatch: "/layerManage/ztFwLayer/deleteBatch",
        exportXlsUrl: "/layerManage/ztFwLayer/exportXls",
        importExcelUrl: "layerManage/ztFwLayer/importExcel",

      },
    }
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

    close() {
      this.$emit('close');
      this.visible = false;
    },
    submitCallback() {
      this.$emit('ok');
      this.visible = false;
    },
    handleOk() {
      this.$refs.realForm.submitForm();
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>

<style lang="less" scoped>
/deep/ .ant-drawer-body {
  padding: 0 !important;
}

.box {
  width: 100%;
  height: calc(100vh - 55px);
  position: relative;


  .ListBox {
    width: 100%;
    height: calc(100% - 53px);
    padding: 10px;

  }

  .flootPage {
    bottom: 0;
    padding: 10px;
    width: 100%;
    text-align: right;
    border-top: 1px solid #c4c4c4;
  }

}
</style>