<template>
  <div class="DivBox">
    <div class="condition">
      <h3><span>报价信息</span></h3>

      <div class="QuotationDetails">
        <div class="quotation-info">
          <div class="quotation-left">
            <a-descriptions title="" style="margin-top: 10px">
              <a-descriptions-item label="报价单号">
                <!-- <span>{{ itemInfo.bjdh }} </span> -->
                12345678
              </a-descriptions-item>
              <a-descriptions-item label="零件数量">
                1
              </a-descriptions-item>
              <a-descriptions-item label="已审核报价数量">
                1
              </a-descriptions-item>
              <a-descriptions-item label="客户信息">
                XXXXX客户
              </a-descriptions-item>
              <a-descriptions-item label="强瑞编码">
                123456
              </a-descriptions-item>
              <a-descriptions-item label="报价进度" class="test">
                <div class="progress">
                  <div class="progtrss-text">
                    100%
                  </div>
                  <div class="progress-bar" :style="{
                    width: `${100}%`,
                  }"></div>
                </div>
              </a-descriptions-item>
            </a-descriptions>
            <div v-if="!false" class="item" style="
                  text-align: center;
                  min-width: 125px;
                  max-width: 100%; /* 允许元素宽度达到父容器宽度 */
                  width: auto; /* 保持元素宽度为自适应宽度 */
                ">
              <div class="" style="color: rgba(0, 0, 0, 0.85)">总费用(元)</div>
              <div class="total">
                999.99
              </div>
            </div>
          </div>
          <div class="quotation-right" style="padding: 0 10px;">
            <div class="upload upload_box" style="padding: 10px;">
              <a-upload-dragger style="height: 100px;" name="file" :accept="acceptFileTypes"
                :file-list="zipFileListCopy" :multiple="true" :showUploadList="false" :action="uploadAction"
                :customRequest="customRequest" :beforeUpload="beforeUpload" @change="handleChange">
                <a-icon style="font-size: 24px; color: #1890ff" type="cloud-upload" />
                <p style="font-size: 14px">将文件拖到此处，或点击上传</p>
                <p>
                  支持格式：<span style="font-size: 12px;padding: 10px;" class="upload_label">{{ acceptFileTypes }}</span>
                </p>
              </a-upload-dragger>
            </div>

          </div>
        </div>
      </div>

      <a-table ref="table" size="middle" :scroll="{ x: true }" bordered rowKey="id" :columns="columns"
        :dataSource="dataSourceType" :pagination="ipagination" :loading="false" class="j-table-force-nowrap">
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="state" slot-scope="text, record">
          <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
            {{ record.state_dictText }}
          </a-tag>
        </template>
        <template slot="file" slot-scope="text, record">
          <div style="display: flex">
            <div class="info" style="">
              <div class="info-item">
                <j-ellipsis :value="record.name" :length="7"></j-ellipsis>
              </div>
              <div class="info-item" v-if="false">
                <span class="info-label">编号</span>
                <j-ellipsis :value="record.bh" :length="10"></j-ellipsis>
              </div>
              <div class="info-item" v-if="false">
                <span class="info-label"> 3D文件 </span>
                <j-ellipsis :value="record.threeDFile" :length="10"></j-ellipsis>
              </div>
              <div class="info-item" v-if="false">
                <span class="info-label">采购方</span>
                <j-ellipsis :value="record.cgf" :length="10"></j-ellipsis>
              </div>
            </div>
          </div>
        </template>
        <template slot="imgSlot" slot-scope="text, record">
          <!-- 数据处理 更改字段 符合之前的列表显示 -->
          <div style="display: flex; justify-content: space-between; width: 26vw">
            <div style="display: flex; align-items: center">
              <div class="file_img">
                <span v-if="!record && !record" style="font-size: 12px; font-style: italic">无图片</span>
                <img @click="preview(record, true, true)" class="img" v-else
                  :src="'http://one.gdzt.net.cn:7010/zt-bjtlnew/sys/common/static/test_1761200785988.png'" height="100%"
                  alt="" style="" />
              </div>

              <div style="margin-left: 12px" class="file_img">
                <span v-if="!record && !record.threeDFileLst" style="font-size: 12px; font-style: italic">无图片</span>
                <img class="img" v-else @click="preview(record, true, false)"
                  :src="'http://one.gdzt.net.cn:7010/zt-bjtlnew/sys/common/static/test_1761200785988.png'" alt="" />
              </div>
            </div>
            <div class="info info_file" style="width: 140px">
              <div class="info-item">
                <span class="info-label">表面积(dm²)</span>
                <j-ellipsis :value="record.bmj" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">毛坯尺寸(mm) </span>
                <j-ellipsis :value="record.mpcc" :length="14"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">毛重(kg)</span>
                <j-ellipsis :value="record.mz" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">净重(kg)</span>
                <j-ellipsis :value="record.jz" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">加工时长（分钟）</span>
                <j-ellipsis :value="(record.jgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
              </div>
            </div>
          </div>
        </template>
        <template slot="jgyq" slot-scope="text, record">
          <div class="info" style="width: 9vw">
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 表面处理</span>
              <j-ellipsis style="color: #52c41a" :value="record.bmcl_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 材料</span>
              <j-ellipsis style="color: #52c41a" :value="record.cl_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 热处理</span>
              <j-ellipsis style="color: #52c41a" :value="record.rcl_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 机床</span>
              <j-ellipsis :value="record.jc_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 精度</span>
              <j-ellipsis :value="record.jd_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 表面粗糙度</span>
              <j-ellipsis :value="record.bmccd_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 备注要求</span>
              <j-ellipsis :value="record.bz" :length="10"></j-ellipsis>
            </div>
          </div>
        </template>

        <template slot="bjxx" slot-scope="text, record">
          <div class="info" style="width: 11vw">
            <div class="info-item" style="display: flex; justify-content: center; margin-bottom: 10px">
              <div style="width: 100px; margin-left: 43px">
                <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
                  {{ record.state_dictText }}
                </a-tag>
                <a-icon type="sync" spin v-if="record.cxsbState === 1" style="" />
                <a-icon type="pause-circle" v-if="record.cxsbState === 2" style="" />
                <a-icon type="check-circle" v-if="record.cxsbState === 5" style="" />
              </div>
            </div>

            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label">单号</span>
              <j-ellipsis :value="record.mainId" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 零件名称</span>
              <j-ellipsis :value="record.title" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 试制号</span>
              <j-ellipsis :value="record.szh" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 文件名</span>
              <j-ellipsis :value="record.name" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 数量(件)</span>
              <j-ellipsis :value="record.num" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 单价(元)</span>
              <j-ellipsis class="price_font" :value="NumberToFixed(record.zfy / record.num)" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 总价(元)</span>
              <j-ellipsis class="price_font" :value="record.zfy" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 最终成交单价(元)</span>
              <j-ellipsis class="price_font" :value="record.zzJg" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 创建时间 </span>
              <j-ellipsis :value="record.createTime" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 更新时间 </span>
              <j-ellipsis :value="record.updateTime" :length="20"></j-ellipsis>
            </div>

            <div class="info-item"></div>
            <div class="info-item"></div>
          </div>
        </template>
        <template slot="fy" slot-scope="text, record">
          <div class="info" style="width: 8vw">
            <div class="info-item" v-for="item in record.fymxList" :key="item.id">
              <div class="info-icon"></div>
              <span class="info-label">{{ item.name }}(元)</span>
              <!-- <j-ellipsis :value="String(item.fy)" :length="10"></j-ellipsis> -->
              <j-ellipsis style="margin-left: 3px; color: #1890ff; font-weight: 500"
                :value="'(' + NumberToFixed(item.fy / record.num) + ')'" :length="10"></j-ellipsis>
            </div>
          </div>
        </template>
        <!-- 占比 -->
        <template slot="zb" slot-scope="text, record">
          <div>
            <div class="info-item" v-for="item in record.fymxList" :key="item.id">
              <div class="info-icon"></div>
              <span style="height: 22px"> {{ calculatePercentage(record.zfy, item.fy) || 0 }}% </span>
            </div>
          </div>
        </template>

        <span slot="action" slot-scope="text, record" style="display: flex; flex-direction: column; gap: 12px">
          <a-button type="primary" size="small" @click="handleDetail(record)"> 详情 </a-button>
          <a type="primary" size="small" @click="handleEdit(record)"> 报价信息 </a>
        </span>
      </a-table>

    </div>
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="true" @close="closePreviewFile"
      @confirmClose="confirmClose">
    </PreviewFileAndEdit>
  </div>
</template>

<script>
import { filterData, NumberToFixed, calculatePercentage } from './utils'
// import PreviewFileAndEdit from '@views/QuotationDetails/PreviewFileAndEdit.vue'
import PreviewFileAndEdit from './PreviewFileAndEdit.vue'

export default {
  name: 'liveQuotation',
  components: {
    PreviewFileAndEdit
  },
  data () {
    return {
      NumberToFixed,
      calculatePercentage,
      visible: false,
      acceptFileTypes: '.zip,.pdf,.stp,.step,.prt',
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
      zipFileListCopy: [],
      tokenHeader: 'xxxx',
      dataSourceType: [],
      bjztColor: {
        0: '', //未开始报价
        // '1': '#f50', //未解析
        1: '#87d068b0',
        // '2': '#87d068b0', //自动报价完成
        2: '#87d068', //人工审核完成
        // '2': '#87d068b0', //自动报价完成
      },
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 50,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
        {
          // width: 210,
          width: this.vwToPx(11), // vw
          title: '报价信息',
          align: 'center',
          dataIndex: 'bjxx',

          scopedSlots: { customRender: 'bjxx' },
        },
        {
          width: this.vwToPx(24), // vw
          title: '模型/图纸',
          align: 'center',
          dataIndex: 'bmclmc',
          scopedSlots: { customRender: 'imgSlot' },
        },
        {
          width: 200,
          width: this.vwToPx(8), // vw
          title: '加工要求',
          align: 'center',
          dataIndex: 'jgyq',
          scopedSlots: { customRender: 'jgyq' },
        },
        {
          width: this.vwToPx(5), // vw
          title: '费用（单价）',
          align: 'center',
          dataIndex: 'fy',
          scopedSlots: { customRender: 'fy' },
        },
        {
          width: 76,
          title: '占比（%）',
          dataIndex: 'zb',
          align: 'center',
          scopedSlots: { customRender: 'zb' },
        },
        // {
        //   title: '操作',
        //   dataIndex: 'action',
        //   align: 'center',
        //   width: 100,
        //   scopedSlots: { customRender: 'action' },
        // },
      ],
      /* 数据源 */
      dataSource: [
        {
          "id": "974937920380283",
          "createBy": "autoUpload",
          "createTime": "2025-10-18 12:39:21",
          "updateBy": "autoUpload",
          "updateTime": "2025-10-18 12:39:22",
          "sysOrgCode": null,
          "name": "02430yel-0pm-01-002_jig",
          "title": "零件名称",
          "szh": "2937923912",
          "state": "1",
          "files": "180302323/342323/12323YEL-0PM-012-231_JIG.stp,http://one.gdzt.net.cn:7010/zt-bjtlnew/sys/common/static/gear_1761200485751.stl,180302323/180302323/12323YEL-0PM-012-231_JIG.jpg",
          "tuzFile": "180302323/180302323/12323YEL-0PM-012-231_JIG.pdf,http://one.gdzt.net.cn:7010/zt-bjtlnew/sys/common/static/test_1761201298488.png",
          "cl": "121212",
          "bmcl": null,
          "rcl": null,
          "jc": "1212",
          "jd": "121212",
          "bmccd": "121212",
          "num": 1,
          "sjtj": 524.57,
          "bmj": 15.85,
          "mpcc": "252.0x243.0x24.0",
          "jgTime": 19721,
          "lastJgTime": null,
          "mainId": "12121212112",
          "clMd": 3.0,
          "mz": 4.0416,
          "jz": 1.4426,
          "zzJg": 999.99,
          "ymt": null,
          "fh": null,
          "pm": null,
          "sbJson": "{\"file2DPath\":\"/opt/zt-bjtlnew/upload\\\\20251018113410621572\\\\1979390530311036930\\\\02430YEL-0PM-01-002_JIG.pdf\",\"file3DPath\":\"/opt/zt-bjtlnew/upload\\\\20251018113410621572\\\\1979390530311036930\\\\02430YEL-0PM-01-002_JIG.stp\",\"fileImgPath\":\"/opt/zt-bjtlnew/upload\\\\20251018113410621572\\\\1979390530311036930\\\\02430YEL-0PM-01-002_JIG_1.png\",\"fileName\":\"02430yel-0pm-01-002_jig\",\"stpData\":{\"img\":\"E:\\\\opt\\\\zt-bjtlnew\\\\upload\\\\20251018113410621572\\\\1979390530311036930\\\\02430YEL-0PM-01-002_JIG.jpg\",\"jc\":[{\"name\":\"A面\",\"time\":14898},{\"name\":\"B面\",\"time\":4823}],\"mpcc\":[237.0,228.0,24.0],\"sjBmj\":1585.28,\"sjTj\":524.568,\"stl\":\"E:\\\\opt\\\\zt-bjtlnew\\\\upload\\\\20251018113410621572\\\\1979390530311036930\\\\02430YEL-0PM-01-002_JIG.stl\",\"time\":19721},\"tuZhi\":{\"idCode\":\"97H00369626\",\"mat\":\"AL6061光板\",\"pcs\":1,\"title\":\"底座\",\"tuNo\":\"02430YEL-0PM-01-002_JIG\"}}",
          "cxsbState": null,
          "fymxList": [
            {
              "id": "1",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "clf",
              "name": "材料费",
              "info": null,
              "jsgsInfo": "毛重(kg) × 含税单价(元/kg) × 数量",
              "jsgs": "4.0416*28.1*1",
              "fy": 113.57,
              "bz": "",
              "px": 0,
              "mainId": "1"
            },
            {
              "id": "2",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "rclf",
              "name": "热处理费",
              "info": null,
              "jsgsInfo": "毛重(kg) × 成本（元/kg） × 数量",
              "jsgs": "4.0416*0.0*1",
              "fy": 0.0,
              "bz": "未匹配到对应的热处理,无法计算热处理成本！",
              "px": 1,
              "mainId": "1"
            },
            {
              "id": "3",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "jjf",
              "name": "机加费",
              "info": null,
              "jsgsInfo": "机床单价(元/小时) × 加工时长（小时）× 真实加工时长系数  × (精度系数 × 粗糙度系数)  × 数量",
              "jsgs": "90.0*5.4781*1.0*(1.0*1.0)*1",
              "fy": 493.03,
              "bz": "",
              "px": 2,
              "mainId": "1"
            },
            {
              "id": "4",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "bcf",
              "name": "表处费",
              "info": null,
              "jsgsInfo": "",
              "jsgs": "",
              "fy": 0.0,
              "bz": "未匹配到对应的表面处理,无法计算【表处费】",
              "px": 3,
              "mainId": "1"
            },
            {
              "id": "5",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "rgf",
              "name": "人工费",
              "info": null,
              "jsgsInfo": "编程费 × 编程系数 × 加工时长(小时) + 值机费×固定操作人员时长(小时) × 数量",
              "jsgs": "74.0*0.5*5.4781+44.0*0.0833*1",
              "fy": 0.0,
              "bz": ";人工费组成被关闭",
              "px": 4,
              "mainId": "1"
            },
            {
              "id": "6",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "qtf",
              "name": "其他费",
              "info": null,
              "jsgsInfo": "(材料费+热处理费+机加费+表处费+人工费)×税率",
              "jsgs": "(113.5683+0.0+493.025+0.0+0.0)*0.08",
              "fy": 48.53,
              "bz": "",
              "px": 5,
              "mainId": "1"
            },
            {
              "id": "7",
              "createBy": "autoUpload",
              "createTime": "2025-10-18 12:39:22",
              "updateBy": null,
              "updateTime": null,
              "sysOrgCode": null,
              "type": "gllrf",
              "name": "管理&利润费",
              "info": null,
              "jsgsInfo": "(材料费+热处理费+机加费+表处费+人工费+其他费)×管理费系数&利润",
              "jsgs": "(113.5683+0.0+493.025+0.0+0.0+48.5275)*0.02",
              "fy": 13.1,
              "bz": "",
              "px": 6,
              "mainId": "1"
            }
          ],
          "zfy": 999.99,
          "zzZfy": 999.99,
          "hasOrder": null,
          "ljJgccList": [
            {
              "id": "121212",
              "mainId": "1212",
              "name": "A面",
              "jgTime": 14987,
              "scZb": 0.76,
              "money": 374.7
            },
            {
              "id": "121212",
              "mainId": "1212",
              "name": "B面",
              "jgTime": 4734,
              "scZb": 0.24,
              "money": 118.33
            }
          ],
          "state_dictText": "AI报价完成",
          "cl_dictText": "XXXXX板",
          "jc_dictText": "XX12",
          "jd_dictText": "0.1",
          "bmccd_dictText": "Ra3.2"
        }],
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '20', '30', '50'],
        showTotal: (total, range) => {
          return range[0] + "-" + range[1] + " 共" + total + "条"
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      EditInfo: {}
    }
  },
  created () {
    console.log('dataSourceType', this.dataSourceType)
  },
  mounted () {
  },
  methods: {
    isThreeDModelFile (filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some((ext) => lowerName.endsWith(ext))
    },
    preview (item, previewShow, twoFile) {
      console.log('preview', item, previewShow, twoFile)
      this.handleEdit(item, previewShow, twoFile)
    },
    handleEdit (item, preview, twoFile) {
      // console.log('handleEdit----------', item, preview)
      if (!item.files) {
        this.$message.warning('暂无数据')
        return
      }
      item.threeDFile = item.files.split(',').filter((item) => item.includes('.stl'))[0]
      // console.log('handleEdit----------', item, preview)
      if (!item.threeDFile || !item.files) {
        this.$message.warning('文件不存在')
        // return
      }
      this.previewType = preview // 是否预览模式
      // console.log('preview', preview)
      // console.log('twoFile,', twoFile)
      if (twoFile) {
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.handleChange() // 切换图纸
          this.$refs.previewFileAndEditRef.init(item)
        })
        return
      }

      const result = this.isThreeDModelFile(item.threeDFile)
      if (result) {
        // 没有3d图片正常显示
        // 查看模型
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      } else {
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      }
    },
    closePreviewFile (load) {
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        // this.initList(false)
      }
    },
    confirmClose () {
      this.$refs.previewFileAndEditRef.successClose()

      // this.$refs.previewFileAndEditRef.successClose()
    },
    vwToPx (vw) {
      // 示例：20   vw 转换成 px
      return (window.innerWidth * vw) / 100;
    },
    customRequest () {

    },
    uploadAction () {

    },
    beforeUpload () {

    },
    handleChange () {
      console.log(112323)
      this.dataSourceType = filterData(this.dataSource[0])

    }
  }
}
</script>

<style scoped>
p,
h3 {
  margin: 0;
}

.DivBox {
  min-height: auto;
}

.condition,
.tableBox {
  background: #fff;
  padding: 30px 40px 10px 40px;
  border-radius: 20px;
  width: 100%;
}

.condition {
  margin-bottom: 20px;
}

.condition h3 {
  margin-bottom: 10px;
}

.condition h3 span {
  display: inline-block;
  line-height: 50px;
  font-size: 23px;

  border-bottom: 3px solid #4280ff;
}



.QuotationDetails {
  /* height: 100%; */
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
  border-radius: 5px;
}

.item {
  flex: 1;
}

.item:nth-child(1) {
  flex: none;
  width: 215px;
}

.item>div {
  margin-bottom: 10px;
}

.quotation-left {
  flex: 1;
  /* width: 54%; */
  display: flex;
  align-items: center;
}

.progress_box {
  display: flex;
  align-items: center;
}

.progress {
  position: relative;
  margin-bottom: -3px;
  flex: 1;
  border-radius: 10px;
  height: 15px;
  width: 152px;
  background: #ebeef5;
}

.progtrss-text {
  position: absolute;
  height: 100%;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.progress-bar {
  width: 80%;
  height: 15px;
  line-height: 15px;
  border-radius: 10px;
  background: #1890ff;
  /* padding-left: 7px; */
}

.orderDetails {
  height: 100%;
}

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
.info-item>span {
  flex: 1;
  display: inline-block;
  color: #000;
  font-size: 13px;
  font-weight: 200;
  /* overflow: hidden; */
  /* text-overflow: ellipsis; */
  /* white-space: nowrap; */
  /* max-width: 150px; */
  text-align: left;
}

.info-item>.info-label {
  color: rgb(124, 124, 124) !important;
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
  font-size: 12px;
}

.file_img {
  width: 8vw;
  height: 8vw;
}

.file_img>img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
  border: 1px solid #ccccccd9;
}

.info_file {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.price_font {
  font-weight: 700 !important;
  font-size: 18px !important;
  color: #1890ff !important;
}
</style>
