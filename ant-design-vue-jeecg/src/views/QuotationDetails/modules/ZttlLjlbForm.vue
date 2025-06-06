<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="12">
            <a-form-model-item label="报价单id" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zttlBjdId">
              <a-input v-model="model.zttlBjdId" disabled placeholder="请输入报价单id"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bh">
              <a-input v-model="model.bh" disabled placeholder="请输入编号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <div style="display: flex;align-items: center;justify-content: space-around;margin-bottom: 10px;">
              <div class="file_img">
                <span v-if="!model && !model" style="font-size: 12px;font-style: italic;">无图片</span>
                <img
                  @click="lookPdf(model.twoDFile)"
                  class="img"
                  v-else
                  :src="getImgView(model.mc)"
                  height="100%"
                  alt=""
                  style=""
                />
              </div>

              <div style="" class="file_img">
                <span v-if="!model && !model.threeDFileLst" style="font-size: 12px;font-style: italic;">无图片</span>
                <img class="img" v-else @click="preview(model, true)" :src="getImgView(model.threeDFileLst)" alt="" />
              </div>
            </div>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mc">
              <a-input v-model="model.mc" disabled placeholder="请输入名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="3D文件" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="threeDFile">
              <a-input v-model="model.threeDFile" disabled placeholder="请输入3D文件"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="采购方" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cgf">
              <a-input v-model="model.cgf" placeholder="请输入采购方"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="体积（mm³）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tj">
              <a-input-number v-model="model.tj" placeholder="请输入体积（cm³）"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="表面积（mm²）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmj">
              <a-input-number v-model="model.bmj" placeholder="请输入表面积（cm²）"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="尺寸（mm）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cc">
              <a-input-number v-model="model.cc" placeholder="请输入尺寸（mm）"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="毛重（kg）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mz">
              <a-input-number v-model="model.mz" placeholder="请输入毛重（kg）"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="净重（kg）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jz">
              <a-input-number v-model="model.jz" placeholder="请输入净重（kg）"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="材料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cl">
              <a-input v-model="model.cl" placeholder="请输入材料"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="表面处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmcl">
              <a-input v-model="model.bmcl" placeholder="请输入表面处理"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="热处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcl">
              <a-input v-model="model.rcl" placeholder="请输入热处理"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="机床" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jc">
              <a-input v-model="model.jc" placeholder="请输入机床"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="表面粗糙度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmccd">
              <a-input v-model="model.bmccd" placeholder="请输入表面粗糙度"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="精度" :labelCol="{ sm: 3 }" :wrapperCol="wrapperCol" prop="jdu">
              <p>请按照示例格式填写{"":"","":""}</p>
              <a-textarea v-model="model.jdu" placeholder="请输入精度" :autosize="{ minRows: 4 }"></a-textarea>
            </a-form-model-item>
          </a-col>

          <a-col :span="24">
            <a-form-model-item label="备注要求" :labelCol="{ sm: 3 }" :wrapperCol="wrapperCol" prop="bzyq">
              <p>请按照示例格式填写["",""]</p>
              <a-textarea v-model="model.bzyq" placeholder="请输入备注要求" :autosize="{ minRows: 4 }"></a-textarea>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sl">
              <a-input v-model="model.sl" placeholder="请输入数量"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="单价" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dj">
              <a-input v-model="model.dj" placeholder="请输入单价"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="总价" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zj">
              <a-input v-model="model.zj" placeholder="请输入总价"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sj">
              <a-input v-model="model.createTime" disabled placeholder="请输入时间"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="材料费（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="clf">
              <a-input v-model="model.clf" placeholder="请输入材料费（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="表处费（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bcf">
              <a-input v-model="model.bcf" placeholder="请输入表处费（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="热处费（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcf">
              <a-input v-model="model.rcf" placeholder="请输入热处费（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="机加费（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jjf">
              <a-input v-model="model.jjf" placeholder="请输入机加费（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="人工费（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rgf">
              <a-input v-model="model.rgf" placeholder="请输入人工费（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="其他费（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="qtf">
              <a-input v-model="model.qtf" placeholder="请输入其他费（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="折扣&调价费用（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zk">
              <a-input v-model="model.zk" placeholder="请输入折扣&调价费用（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="管理费&利润（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="glf">
              <a-input v-model="model.glf" placeholder="请输入管理费&利润（元）"></a-input>
            </a-form-model-item>
          </a-col>
          <template v-if="false">
            <a-col :span="12">
              <a-form-model-item label="材料费占比" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="clfzb">
                <a-input v-model="model.clfzb" placeholder="请输入材料费占比"></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="12">
              <a-form-model-item label="表处费占比" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bcfzb">
                <a-input v-model="model.bcfzb" placeholder="请输入表处费占比"></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="12">
              <a-form-model-item label="热处费占比" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcfzb">
                <a-input v-model="model.rcfzb" placeholder="请输入热处费占比"></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="12">
              <a-form-model-item label="机加费占比" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jjfzb">
                <a-input v-model="model.jjfzb" placeholder="请输入机加费占比"></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="12">
              <a-form-model-item label="人工费占比" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rgfzb">
                <a-input v-model="model.rgfzb" placeholder="请输入人工费占比"></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="12">
              <a-form-model-item label="其他费占比" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="qtfzb">
                <a-input v-model="model.qtfzb" placeholder="请输入其他费占比"></a-input>
              </a-form-model-item>
            </a-col>
          </template>
          <a-col :span="12">
            <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zt">
              <j-dict-select-tag v-model="model.zt" placeholder="请选择报价状态" dictCode="bjzt" disabled />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="进度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jd">
              <a-input v-model="model.jd" placeholder="请输入进度" disabled></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import { getFileAccessHttpUrl } from '@/api/manage'

export default {
  name: 'ZttlLjlbForm',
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
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {},
      url: {
        add: '/ztbj/zttlLjlb/add',
        edit: '/ztbj/zttlLjlb/edit',
        queryById: '/ztbj/zttlLjlb/queryById'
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
    add() {
      this.edit(this.modelDefault)
    },
    edit(record) {
      this.model = Object.assign({}, record)
      this.visible = true
    },
    preview() {
      console.log(1111)
    },
    getImgView(text) {
      if (text && text.indexOf(',') > 0) {
        text = text.substring(0, text.indexOf(','))
      }
      return getFileAccessHttpUrl(text)
    },
    submitForm() {
      const that = this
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
    },
    // 审核
    examine() {
      const that = this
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
<style lang="less" scoped>
/deep/ .ant-input-number {
  width: 100%;
}
.file_img {
  margin-left: -1.5vw;
  width: 8vw;
  height: 8vw;
}
.file_img > img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
}
</style>
