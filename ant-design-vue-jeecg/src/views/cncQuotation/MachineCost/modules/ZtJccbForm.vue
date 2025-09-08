<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="机床类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" placeholder="请输入机床类型"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="机床型号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="xh">
              <a-input v-model="model.xh" placeholder="请输入机床型号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="最大夹次" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zdjc">
              <a-input-number v-model="model.zdjc" placeholder="请输入最大夹次" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="单次装夹费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dczjfy">
              <a-input-number v-model="model.dczjfy" placeholder="请输入单次装夹费用" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="最大行程(mm)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zdxc">
              <a-input v-model="model.zdxc" placeholder="请输入最大行程(mm)"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="优先加工材科" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="yxcl">
              <j-dict-select-tag type="list" v-model="model.yxcl" dictCode="clType" placeholder="请选择优先加工材科" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="工时单价(元/小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gsdj">
              <a-input-number v-model="model.gsdj" placeholder="请输入工时单价(元/小时)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
            <a-col :span="24">
            <a-form-model-item label="具体信息" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <div class="add-detail-btn">
                <a-button type="primary" @click="addClJgmxItem">新增明细</a-button>
              </div>
              <a-table
                :columns="clJgmxColumns"
                :data-source="model.jtList"
                :pagination="false"
                size="small"
                bordered
                :row-key="(record, index) => index"
                class="material-detail-table"
              >
                <template slot="num" slot-scope="text, record">
                  <a-input-number 
                    v-model="record.num" 
                    :min="0" 
                    style="width: 100%" 
                    placeholder="数量"
                    :class="{ 'error': !record.num || record.num <= 0 }"
                  />
                </template>
                <template slot="jg" slot-scope="text, record">
                  <a-input-number
                    v-model="record.jg"
                    :min="0"
                    :step="0.01"
                    :precision="2"
                    style="width: 100%"
                    placeholder="价格"
                    :class="{ 'error': !record.jg || record.jg <= 0 }"
                    :formatter="(value) => `¥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')"
                    :parser="(value) => value.replace(/¥\s?|(,*)/g, '')"
                  />
                </template>
                <template slot="action" slot-scope="text, record, index">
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
import { validateDuplicateValue } from '@/utils/util'
import { cloneObject } from '@/utils/util'

export default {
  name: 'ZtJccbForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  data() {
    return {
      model: {
        jtList:[],
      },
         clJgmxColumns: [
        {
          title: '数量',
          dataIndex: 'num',
          key: 'num',
          align: 'center',
          sorter: true,
          scopedSlots: { customRender: 'num' },
        },
        {
          title: '价格(元)',
          dataIndex: 'jg',
          key: 'jg',
          align: 'center',
          sorter: true,
          scopedSlots: { customRender: 'jg' },
        },
        {
          title: '操作',
          key: 'action',
          align: 'center',
          width: 80,
          scopedSlots: { customRender: 'action' },
        },
      ],
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        type: [{ required: true, message: '请输入机床类型!', trigger: 'blur' }],
        xh: [{ required: true, message: '请输入机床型号!', trigger: 'blur' }],
        // zdjc: [{ required: true, message: '请输入最大夹次!', trigger: 'blur' }],
        // dczjfy: [{ required: true, message: '请输入单次装夹费用!', trigger: 'blur' }],
        zdxc: [{ required: true, message: '请输入最大行程(mm)!', trigger: 'blur' }],
        yxcl: [{ required: true, message: '请选择优先加工材科!', trigger: 'change' }],
        gsdj: [{ required: true, message: '请输入工时单价(元/小时)!', trigger: 'blur' }]
      },
      url: {
        add: '/ZtJccb/ztJccb/add',
        edit: '/ZtJccb/ztJccb/edit',
        queryById: '/ZtJccb/ztJccb/queryById'
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    // 新增具体信息
    addClJgmxItem() {
      const newItem = {
        // hsdj: 0,
        // id: '',
        // mainId: this.model.id || '',
        num: 0,
        jg: 0,
      }
      this.model.jtList.push(newItem)
      // this.$message.success('新增明细成功')
    },
    // 删除具体信息
    deleteClJgmxItem(index) {
      this.model.jtList.splice(index, 1)
      // this.$message.success('删除成功')
    },
    add() {
      this.edit(this.modelDefault)
    },
    edit(item) {
        const record = cloneObject(item)
      if (!record.jtList) {
        record.jtList = []
      }
      this.model = Object.assign({}, record)
      this.visible = true
    },
    submitForm() {
      const that = this
      // 验证表格数据
      if (this.model.jtList && this.model.jtList.length > 0) {
        for (let i = 0; i < this.model.jtList.length; i++) {
          const item = this.model.jtList[i]
          if (!item.num || item.num <= 0) {
            this.$message.error(`第${i + 1}行数量必须大于0`)
            return
          }
          if (!item.jg || item.jg <= 0) {
            this.$message.error(`第${i + 1}行价格必须大于0`)
            return
          }
        }
      }
      
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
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
            .then(res => {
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
    }
  }
}
</script>

<style scoped>
.error {
  border-color: #ff4d4f !important;
  box-shadow: 0 0 0 2px rgba(255, 77, 79, 0.2) !important;
}
</style>
