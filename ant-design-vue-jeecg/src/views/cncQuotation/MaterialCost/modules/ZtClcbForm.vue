<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="分类标签" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
              <sys-input-menu-tag :value.sync="model.tagId" :template-code="menuText"></sys-input-menu-tag>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="材质类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czlx">
              <j-dict-select-tag type="list" v-model="model.czlx" dictCode="clType" placeholder="请选择材质类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="材质名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czmc">
              <a-input v-model="model.czmc" placeholder="请输入材质名称"></a-input>
            </a-form-model-item>
          </a-col>
              <a-col :span="24">
            <a-form-model-item label="精准关键词" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
              <a-input v-model="model.preciseKeyWord" placeholder="请输入关键词"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="模糊关键词" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
              <a-input v-model="model.keyWord" placeholder="请输入关键词"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="密度(g/ cm³)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="md">
              <a-input-number v-model="model.md" placeholder="请输入密度(g/ cm³)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="加工难度系数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgxs">
              <a-input-number v-model="model.jgxs" placeholder="请输入加工难度系数" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="含税单价 (元/kg)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hsdj">
              <a-input-number v-model="model.hsdj" placeholder="请输入含税单价 (元/kg)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="废料回收单价(元/kg)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flhsDj">
              <a-input-number v-model="model.flhsDj" placeholder="请输入废料回收单价(元/kg)" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="真实加工时长系数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zsjgccXs">
              <a-input-number v-model="model.zsjgccXs" placeholder="请输入真实加工时长系数" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="材料明细" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <div class="add-detail-btn">
                <a-button type="primary" @click="addClJgmxItem">新增明细</a-button>
                <!-- <a-button @click="sortByMinThickness" style="margin-left: 8px;">按最小厚度排序</a-button> -->
                <!-- <a-button @click="sortByMaxThickness" style="margin-left: 8px;">按最大厚度排序</a-button> -->
                <!-- <a-button @click="sortByPrice" style="margin-left: 8px;">按价格排序</a-button> -->
              </div>
              <a-table
                :columns="clJgmxColumns"
                :data-source="model.clJgmxList"
                :pagination="false"
                size="small"
                bordered
                :row-key="(record, index) => index"
                class="material-detail-table"
                @change="handleTableChange"
              >
                <template slot="zxHd" slot-scope="text, record, index">
                  <a-input-number v-model="record.zxHd" :min="0" style="width: 100%" placeholder="最小厚度" />
                </template>
                <template slot="zdHd" slot-scope="text, record, index">
                  <a-input-number
                    v-model="record.zdHd"
                    :min="0"
                    style="width: 100%"
                    placeholder="最大厚度"
                    @blur="validateHdRange(record, index)"
                  />
                </template>
                <template slot="hsdj" slot-scope="text, record, index">
                  <a-input-number
                    v-model="record.hsdj"
                    :min="0"
                    :step="0.01"
                    :precision="2"
                    style="width: 100%"
                    placeholder="税后价格"
                    :formatter="(value) => `¥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')"
                    :parser="(value) => value.replace(/¥\s?|(,*)/g, '')"
                  />
                </template>
                <template slot="action" slot-scope="text, record, index">
                  <!-- <a-button
                    type="link"
                    size="small"
                    @click="editClJgmxItem(record, index)"
                    style="padding: 0; margin-right: 8px;"
                  >
                    编辑
                  </a-button> -->
                  <a-popconfirm
                    title="确定要删除这条记录吗？"
                    @confirm="deleteClJgmxItem(index)"
                    ok-text="确定"
                    cancel-text="取消"
                  >
                    <a-button type="link" size="small" danger style="padding: 0"> 删除 </a-button>
                  </a-popconfirm>
                </template>
              </a-table>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import { cloneObject } from '@/utils/util'
import sysInputMenuTag from '@comp/common/SysInputMenuTag'

export default {
  name: 'ZtClcbForm',
  components: {
    sysInputMenuTag,
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
    menuText: {
      type: String,
      required: true,
    },
  },
  data() {
    return {
      model: {
        clJgmxList: [],
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      confirmLoading: false,
      validatorRules: {
        czlx: [{ required: true, message: '请选择材质类型!', trigger: 'change' }],
        czmc: [{ required: true, message: '请输入材质名称!', trigger: 'blur' }],
        md: [{ required: true, message: '请输入密度(g/ cm³)!', trigger: 'blur' }],
        hsdj: [{ required: true, message: '请输入含税单价 (元/kg)!', trigger: 'blur' }],
        zsjgccXs: [{ required: true, message: '请输入真实加工时长系数!', trigger: 'blur' }],
      },
      url: {
        add: '/ZtClcb/ztClcb/add',
        // edit: '/ZtClcb/ztClcb/edit',
        edit: '/ZtClcb/ztClcb/infoEdit',
        queryById: '/ZtClcb/ztClcb/queryById',
      },
      clJgmxColumns: [
        {
          title: '最小厚度(mm)',
          dataIndex: 'zxHd',
          key: 'zxHd',
          align: 'center',
          sorter: true,
          scopedSlots: { customRender: 'zxHd' },
        },
        {
          title: '最大厚度(mm)',
          dataIndex: 'zdHd',
          key: 'zdHd',
          align: 'center',
          sorter: true,
          scopedSlots: { customRender: 'zdHd' },
        },
        {
          title: '税后价格(元/kg)',
          dataIndex: 'hsdj',
          key: 'hsdj',
          align: 'center',
          sorter: true,
          scopedSlots: { customRender: 'hsdj' },
        },
        {
          title: '操作',
          key: 'action',
          align: 'center',
          width: 80,
          scopedSlots: { customRender: 'action' },
        },
      ],
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    // 处理表格排序变化
    handleTableChange(pagination, filters, sorter) {
      console.log('排序变化:', sorter)
      if (sorter && sorter.field && sorter.order) {
        this.sortArrayByField(sorter.field, sorter.order)
      }
    },
    // 根据字段和排序方向对数组进行排序
    sortArrayByField(field, order) {
      const isAscend = order === 'ascend'
      this.model.clJgmxList.sort((a, b) => {
        const valueA = a[field] || 0
        const valueB = b[field] || 0
        return isAscend ? valueA - valueB : valueB - valueA
      })
      // console.log('数组排序后:', this.model.clJgmxList)
      // this.$message.success(`已按${field === 'zxHd' ? '最小厚度' : field === 'zdHd' ? '最大厚度' : '税后价格'}${isAscend ? '从小到大' : '从大到小'}重新排序`)
    },
    // 按最小厚度从小到大排序
    sortByMinThickness() {
      this.model.clJgmxList.sort((a, b) => (a.zxHd || 0) - (b.zxHd || 0))
      // this.$message.success('已按最小厚度从小到大排序')
    },
    // 按最大厚度从小到大排序
    sortByMaxThickness() {
      this.model.clJgmxList.sort((a, b) => (a.zdHd || 0) - (b.zdHd || 0))
      // this.$message.success('已按最大厚度从小到大排序')
    },
    // 按价格从小到大排序
    sortByPrice() {
      this.model.clJgmxList.sort((a, b) => (a.hsdj || 0) - (b.hsdj || 0))
      // this.$message.success('已按价格从小到大排序')
    },
    // 新增材料明细
    addClJgmxItem() {
      const newItem = {
        hsdj: 0,
        id: '',
        mainId: this.model.id || '',
        zdHd: 0,
        zxHd: 0,
      }
      this.model.clJgmxList.push(newItem)
      // this.$message.success('新增明细成功')
    },
    // 删除材料明细
    deleteClJgmxItem(index) {
      this.model.clJgmxList.splice(index, 1)
      // this.$message.success('删除成功')
    },
    // 验证厚度范围
    validateHdRange(record, index) {
      console.log('record.zdHd', record.zdHd)
      console.log('record.zxHd', record.zxHd)
      if (record.zxHd && record.zdHd && record.zdHd < record.zxHd) {
        this.$message.warning(`第 ${index + 1} 条记录最大厚度不能小于最小厚度`)
      }
    },
    // 验证所有材明细记录
    validateAllClJgmxItems() {
      if (!this.model.clJgmxList || this.model.clJgmxList.length === 0) {
        return true
      }

      for (let i = 0; i < this.model.clJgmxList.length; i++) {
        const record = this.model.clJgmxList[i]

        // 检查必填字段
        if (!record.zxHd && record.zxHd !== 0) {
          this.$message.warning(`第 ${i + 1} 条记录的最小厚度不能为空`)
          return false
        }

        if (!record.zdHd && record.zdHd !== 0) {
          this.$message.warning(`第 ${i + 1} 条记录的最大厚度不能为空`)
          return false
        }

        if (!record.hsdj && record.hsdj !== 0) {
          this.$message.warning(`第 ${i + 1} 条记录的税后价格不能为空`)
          return false
        }

        // 检查厚度范围
        if (record.zxHd && record.zdHd && record.zdHd < record.zxHd) {
          this.$message.warning(`第 ${i + 1} 条记录：最大厚度不能小于最小厚度`)
          return false
        }

        // 检查数值有效性
        if (record.zxHd < 0 || record.zdHd < 0) {
          this.$message.warning(`第 ${i + 1} 条记录：厚度值不能为负数`)
          return false
        }

        if (record.hsdj < 0) {
          this.$message.warning(`第 ${i + 1} 条记录：税后价格不能为负数`)
          return false
        }
      }

      return true
    },
    add() {
      this.edit(this.modelDefault)
    },
    edit(item) {
      const record = cloneObject(item)
      if (!record.clJgmxList) {
        record.clJgmxList = []
      }
      this.model = Object.assign({}, record)
      // this.clJgmxList = this.model.clJgmxList
      this.visible = true
    },
    submitForm() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate((valid) => {
        if (valid) {
          // 验证材料明细数据
          const isClJgmxValid = this.validateAllClJgmxItems()
          console.log('isClJgmxValid', isClJgmxValid)
          if (!isClJgmxValid) {
            return // 如果验证不通过，直接返回，不提交
          }

          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },
  },
}
</script>

<style scoped>
.ant-table-tbody > tr > td {
  padding: 8px !important;
}

.ant-input-number {
  border-radius: 4px;
}

.ant-btn-link {
  height: auto;
  line-height: 1.2;
}

.ant-table-small > .ant-table-content > .ant-table-body {
  margin: 0;
}

.ant-form-item-label {
  font-weight: 500;
}

.material-detail-table {
  margin-top: 8px;
}

.material-detail-table .ant-table-thead > tr > th {
  background-color: #fafafa;
  font-weight: 600;
  text-align: center;
}

.material-detail-table .ant-table-tbody > tr > td {
  text-align: center;
}

.add-detail-btn {
  margin-bottom: 12px;
}
</style>
