<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="人工编程费(元/小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rgbcf">
              <a-input v-model="model.rgbcf" placeholder="请输入人工编程费(元/小时)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="人工时间(小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rgsj">
              <a-input v-model="model.rgsj" placeholder="请输入人工时间(小时)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="调机价格(元/小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tjjg">
              <a-input v-model="model.tjjg" placeholder="请输入调机价格(元/小时)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="调机时间(小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tjsj">
              <a-input v-model="model.tjsj" placeholder="请输入调机时间(小时)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="设计费(元/小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sjf">
              <a-input v-model="model.sjf" placeholder="请输入设计费(元/小时)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="设计时间(小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sjsj">
              <a-input v-model="model.sjsj" placeholder="请输入设计时间(小时)"  ></a-input>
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

  export default {
    name: 'ZttlRgcbForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model:{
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
        },
        url: {
          add: "/ztbj/zttlRgcb/add",
          edit: "/ztbj/zttlRgcb/edit",
          queryById: "/ztbj/zttlRgcb/queryById"
        }
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    },
    created () {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.visible = true;
      },
      submitForm () {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success){
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }
         
        })
      },
    }
  }
</script>