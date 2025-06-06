<template>
  <div>
    <a-card style="border: none;">
      <div class="QuotationDetails">
        <div class="quotation-info">
          <div class="quotation-left">
            <div class="item">
              <div><span>报价单号 </span> <span>22222 </span></div>
              <div><span>客户信息 </span> <span>22222 </span></div>
            </div>
            <div class="item">
              <div><span>零件数量 </span> <span>22222 </span></div>
              <div class="progress_box">
                <div>报价进度</div>
                <div class="progress">
                  <div class="progress-bar">0%</div>
                </div>
              </div>
            </div>

            <div class="item">
              <div><span>已报价数量 </span> <span>22222 </span></div>
            </div>
            <div class="item">
              <div class="">总费用(元)</div>
              <div class="total">1,325.80</div>
            </div>
          </div>
          <div class="quotation-right">
            <div class="upload">
              <a-upload-dragger
                style="height: 100px;"
                name="file"
                :multiple="true"
                action="https://www.mocky.io/v2/5cc8019d300000980a055e76"
                @change="handleChange"
              >
                <a-icon :type="'plus'" />
                <div class="">
                  添加图纸
                </div>
                <!-- <div class="icon-size">
                  <a-icon type="inbox" />
                </div>
                <div>
                  添加图纸
                </div> -->
              </a-upload-dragger>
            </div>
            <div class="btn">
              <div><a-icon type="edit" /></div>
              编辑
              <!-- <a-button type="primary" icon="edit">
                编辑
              </a-button> -->
            </div>
            <div
              class="btn"
              @click="lookPdf('https://minio.mymooo.com/fbprod/250507/250507095209341_53095__model1_dwg1.pdf')"
            >
              <div><a-icon type="arrow-down" /></div>
              下载全部图纸
            </div>
            <div class="btn" @click="pdfVisible = true">
              <div><a-icon type="export" /></div>
              导出全部报价单
            </div>
          </div>
        </div>
      </div>
      <a-tabs default-active-key="1">
        <a-tab-pane key="1" tab="零件列表">
          <div v-if="isShow">
            <div class="title">零件列表</div>
            <div class="select">
              <a-select default-value="全部状态" style="width: 120px" @change="handleChange">
                <a-select-option :value="item.value" v-for="item in statusList" :key="item.value">
                  {{ item.title }}
                </a-select-option>
              </a-select>
              <a-button type="primary"> 批量选择采购方</a-button>
              <a-button type="primary"> 批量编辑数量</a-button>
              <a-button type="primary"> 批量下载图纸</a-button>
              <a-button type="primary"> 批量导出报价单</a-button>
              <a-button type="primary"> 批量删除</a-button>
            </div>

            <a-table
              ref="table"
              size="middle"
              :scroll="{ x: true }"
              bordered
              rowKey="id"
              :columns="columns"
              :dataSource="dataSource"
              class="j-table-force-nowrap"
              :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
              @change="handleTableChange"
            >
              <template slot="htmlSlot" slot-scope="text">
                <div v-html="text"></div>
              </template>

              <template slot="file" slot-scope="text, record">
                <!-- {{ text }} -->
                <div class="info-item">
                  <span class="info-label">名称</span>
                  <span>{{ record.name }}</span>
                  <a-icon type="edit" theme="twoTone" />
                </div>
                <div class="info-item">
                  <span class="info-label">编号</span>
                  <span>{{ record.partCostNo }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">3D文件</span>
                  <span>{{ record.modelName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">采购方</span>
                  <span>{{ record.name }}</span>
                </div>
              </template>
              <template slot="imgSlot" slot-scope="text, record">
                <div
                  style="display: flex;"
                  @click="lookPdf('https://minio.mymooo.com/fbprod/250507/250507095209341_53095__model1_dwg1.pdf')"
                >
                  <span
                    v-if="!record.quoteDetail && !record.quoteDetail.thumbnailFileUrl"
                    style="font-size: 12px;font-style: italic;"
                    >无图片</span
                  >
                  <img
                    class="img"
                    v-else
                    :src="getImgView(record.quoteDetail && record.quoteDetail.thumbnailFileUrl)"
                    :preview="record.id"
                    height="100%"
                    alt=""
                    style="max-width:100px;font-size: 12px;font-style: italic;"
                  />
                  <div class="info">
                    <div class="info-item">
                      <span class="info-label">体积(cm³)</span>
                      <span>{{ record.quoteDetail.volume }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">表面积(dm²)</span>
                      <span>{{ record.quoteDetail.volume }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">尺寸(mm) </span>
                      <span
                        >{{ record.quoteDetail.dimensionA }} * {{ record.quoteDetail.dimensionB }} *
                        {{ record.quoteDetail.dimensionC }}</span
                      >
                    </div>
                    <div class="info-item">
                      <span class="info-label">毛重(kg)</span>
                      <span>{{ '3.126' }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">净重(kg)</span>
                      <span>{{ '2.658' }}</span>
                    </div>
                  </div>
                </div>
              </template>
              <template slot="jgyq" slot-scope="text, record">
                <div class="info">
                  <div class="info-item">
                    <div class="info-icon">
                      <a-icon type="trophy" theme="twoTone" />
                    </div>
                    <span class="info-label"> 材料</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon">
                      <a-icon type="trophy" theme="twoTone" />
                    </div>

                    <span class="info-label"> 表面处理</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon">
                      <a-icon type="trophy" theme="twoTone" />
                    </div>
                    <span class="info-label"> 热处理</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon">
                      <a-icon type="trophy" theme="twoTone" />
                    </div>
                    <span class="info-label"> 机床</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 精度</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 表面粗糙度</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 备注要求</span>
                    <span>{{ record.quoteDetail.volume }}</span>
                  </div>
                </div>
              </template>

              <template slot="bjxx" slot-scope="text, record">
                <div class="info">
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 数量(件)</span>
                    <span>{{ 1 }}</span>
                    <a-icon type="edit" theme="twoTone" />
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 单价(元)</span>
                    <span>{{ record.quoteDetail.price }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 总价(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 时间 </span>
                    <span>{{ '2025-05-07' }}</span>
                  </div>
                </div>
              </template>
              <template slot="fy" slot-scope="text, record">
                <div class="info" @click="openExpense">
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 材料费(元)</span>
                    <span>{{ 1 }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 表处费(元)</span>
                    <span>{{ record.quoteDetail.price }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 热处费(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 机加费(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 人工费(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 其他费(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 折扣&调价费用(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span class="info-label"> 管理&利润(元)</span>
                    <span>{{ record.quoteDetail.discountCost }}</span>
                  </div>
                </div>
              </template>
              <template slot="zb" slot-scope="text, record">
                <div style="height: 176px;">
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span style="height: 22px;">{{ `(${1}.0%)` }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span>{{ `(${1}.0%)` }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span style="height: 22px;">{{ `(${1}.0%)` }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span style="height: 22px;">{{ `(${1}.0%)` }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span style="height: 22px;">{{ `(${1}.0%)` }}</span>
                  </div>
                  <div class="info-item">
                    <div class="info-icon"></div>
                    <span style="height: 22px;">{{ `(${1}.0%)` }}</span>
                  </div>
                </div>
              </template>
              <template slot="status" slot-scope="text, record">
                <span class="status-text"></span><span>待完善报价</span>
              </template>
              <template slot="progress" slot-scope="text, record">
                <a-progress type="circle" :percent="100" />
              </template>
              <template slot="fileSlot" slot-scope="text">
                <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
                <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
                  下载
                </a-button>
              </template>

              <span slot="action" slot-scope="text, record">
                <a @click="handleEdit(record)">编辑</a>

                <a-divider type="vertical" />
                <a-dropdown>
                  <a class="ant-dropdown-link">更多 <a-icon type="down"/></a>
                  <a-menu slot="overlay">
                    <a-menu-item>
                      <a @click="handleDetail(record)">下载</a>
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
        </a-tab-pane>
        <a-tab-pane key="2" tab="图纸上传">
          <div>
            <div class="title">上传图纸</div>
            <div class="">
              <div class="upload upload_box">
                <a-upload-dragger
                  style="height: 100px;"
                  name="file"
                  :multiple="true"
                  action="https://www.mocky.io/v2/5cc8019d300000980a055e76"
                  @change="handleChange"
                >
                  <a-icon style="font-size: 100px;color: #1890FF;" type="cloud-upload" />
                  <p style="font-size: 22px;">将文件拖到此处，或点击上传</p>
                  <p>
                    支持3D格式：<span style="">.stp, .step, .sldprt, .prt, .ipt, .par, .catpart, .igs，.x_t </span>
                    支持2D格式：<span class="upload_label">.pdf, .dwg, .dxf, .slddrw, .png, </span>
                    支持压缩包格式：<span class="upload_label">.zip，.rar</span>
                  </p>
                  <p>
                    支持上传<em class="file_name" @click="listFile">物料管理清单</em>（.xlsx）导入零件信息。
                    具体操作见<em class="file_name" @click="listFile">《操作手册》</em>
                  </p>
                </a-upload-dragger>
                <div style="margin-top: 10px;">
                  <a-alert banner message="严禁生产违禁产品，如管制刀具、枪支弹药等。" type="warning" />
                </div>
              </div>
            </div>
          </div>
        </a-tab-pane>
        <a-tab-pane key="3" tab="组件">
          <ZttlLjlbList></ZttlLjlbList>
        </a-tab-pane>
      </a-tabs>
      <ZttlLjlbList @handleModelEdit="handleEdit"></ZttlLjlbList>
    </a-card>
    <!-- <AllPreview
      :visible="visible"
      :urlArr="['https://minio.mymooo.com/fbprod/250507/250507095223852_d5dabcf6-fce5-4fc3-a77d-3010148891e6.stl']"
    ></AllPreview> -->

    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit :visible="visible" :preview="false" @close="visible = false">
      <OperatingArea @close="visible = false"> </OperatingArea>
    </PreviewFileAndEdit>

    <!-- pdf预览 编辑操作区-->
    <AllPreview
      width="80vw"
      :urlArr="['https://minio.mymooo.com/fbprod/250507/250507095209341_53095__model1_dwg1.pdf']"
      :visible="pdfVisible"
    >
      <div style="height: 80vh;width: 30vw;margin-left: 10px;">
        <OperatingArea @close="pdfVisible = false"> </OperatingArea>
      </div>
    </AllPreview>
    <!-- 费用信息 -->
    <Expense ref="expense"></Expense>
  </div>
</template>

<script>
import { ModelStl } from 'vue-3d-model'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
// import AllPreview from './AllPreview.vue'
import PreviewFileAndEdit from './PreviewFileAndEdit.vue'
import AllPreview from '@/components/common/AllPreview.vue'
import OperatingArea from './OperatingArea.vue'
import Expense from './Expense.vue'
import ZttlLjlbList from './modules/ZttlLjlbList.vue'
import { columns, dataSource, statusList } from './setting'

export default {
  name: 'QuotationDetails',
  mixins: [JeecgListMixin, mixinDevice],
  components: { ModelStl, AllPreview, PreviewFileAndEdit, OperatingArea, Expense, ZttlLjlbList },
  data() {
    return {
      description: '报价详情',
      columns,
      dataSource,
      statusList,
      url: {
        list: '/ztbj/zttlBmclcb/test',
        delete: '/ztbj/zttlBmclcb/delete',
        deleteBatch: '/ztbj/zttlBmclcb/deleteBatch',
        exportXlsUrl: '/ztbj/zttlBmclcb/exportXls',
        importExcelUrl: 'ztbj/zttlBmclcb/importExcel'
      },
      visible: false,
      pdfVisible: false,
      isShow: true
    }
  },
  mounted() {
    // setTimeout(() => {
    //   this.visible = true
    // }, 3000)
  },

  methods: {
    handleChange() {},
    openExpense() {
      this.$refs.expense.init()
    },
    handleEdit() {
      this.visible = true
    },
    listFile(e) {
      // 阻止冒泡事件
      e.stopPropagation()
      console.log(111212121212)
    },
    onSelectChange() {
      console.log('onSelectChange')
      console.log(this.selectedRowKeys)
    },
    handleTableChange() {
      console.log('handleTableChange')
    }
  }
}
</script>

<style scoped>
.QuotationDetails {
  height: 100%;
  width: 100%;
  display: flex;
}
.quotation-info {
  width: 100%;
  padding: 6px 10px;
  background-color: #f9f9f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-sizing: border-box;
}
.item {
  flex: 1;
}
.item > div {
  margin-bottom: 10px;
}
.quotation-left {
  flex: 1;
  display: flex;
}

.progress_box {
  display: flex;
  align-items: center;
}
.progress {
  flex: 1;
  border-radius: 10px;
  height: 15px;
  background: #ebeef5;
}
.progress-bar {
  width: 80%;
  height: 15px;
  line-height: 15px;
  border-radius: 10px;
  background: #1890ff;
  padding-left: 7px;
}
.total {
  font-size: 30px;
  font-weight: 700;
  color: #1890ff;
}
.quotation-right {
  flex: 1;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  height: 100%;
}
.upload {
  width: 300px;
}
.upload_box {
  height: 300px;
  width: 100%;
  background-color: #1890ff0f;
  margin-bottom: 50px;
}
.upload_label {
  color: rgb(0, 0, 0);
}
.file_name {
  color: rgb(64, 158, 255);
  font-style: normal;
}
.icon-size {
  font-size: 26px;
}
.btn {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #1890ff;
  padding: 10px;
  border-radius: 10px;
}
.title {
  padding-left: 10px;
  margin-bottom: 10px;
  font-weight: 700;
  font-size: 16px;
  border-left: 1px solid #1890ff;
}
.select {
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
  flex: 1;
  padding-left: 5px;
}
.info-item {
  display: flex;
  align-items: center;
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
}
</style>
