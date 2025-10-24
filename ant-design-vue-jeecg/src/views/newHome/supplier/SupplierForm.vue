<template>
  <div>
    <a-form-model :layout="layout" :rules="rules" :model="form" ref="ruleFormRef">
      <a-form-model-item label="公司名称(全称)：" prop="name1">
        <a-input v-model="form.name1" placeholder="请输入公司名称" />
      </a-form-model-item>
      <a-form-model-item label="主营产品：" prop="name2">
        <a-input v-model="form.name2" placeholder="请输入" />
      </a-form-model-item>
      <a-form-model-item label="合作意向：" prop="type3">
        <a-checkbox-group v-model="form.type3">
          <a-checkbox style="min-width: 160px;" :class="{
            'ml-8': index === 0
          }" :value="item.value" name="type" v-for="(item, index) in checklist" :key="index">
            {{ item.label }}
          </a-checkbox>
        </a-checkbox-group>
      </a-form-model-item>
      <a-row :gutter="{ xs: 8, sm: 16, md: 24 }">
        <a-col :span="8">
          <a-form-model-item label="联系人：" prop="name4">
            <a-input v-model="form.name4" placeholder="请输入" />
          </a-form-model-item>
        </a-col>
        <a-col :span="8">
          <a-form-model-item label="职务" prop="name5">
            <a-input v-model="form.name5" placeholder="请输入" />
          </a-form-model-item>
        </a-col>
        <a-col :span="8">
          <a-form-model-item label="手机" prop="name6">
            <a-input v-model="form.name6" placeholder="请输入" />
          </a-form-model-item>
        </a-col>
      </a-row>
      <a-row :gutter="{ xs: 8, sm: 16, md: 24 }">
        <a-col :span="8">
          <a-form-model-item label="固定电话：" prop="name7">
            <a-input v-model="form.name7" placeholder="请输入" />
          </a-form-model-item>
        </a-col>
        <a-col :span="16">
          <a-form-model-item label="电子邮箱：" prop="name8">
            <a-input v-model="form.name8" placeholder="请输入" />
          </a-form-model-item>
        </a-col>
      </a-row>

      <a-form-model-item label="获悉强瑞报价的渠道" prop="type9">
        <!-- <div class="flex items-center gap-10"> -->
        <a-checkbox-group v-model="form.type9" style="width: 50%;" @change="handleChange">
          <a-checkbox value="1" name="type">
            微信
          </a-checkbox>
          <a-checkbox value="2" name="type">
            官网
          </a-checkbox>
          <a-checkbox value="3" name="type">
            朋友介绍
          </a-checkbox>
          <a-checkbox value="4" name="type">
            其他
          </a-checkbox>
        </a-checkbox-group>
        <a-input style="width: 50%;" v-if="form.type9.includes('4')" class="flex-1" v-model="form.name10"
          placeholder="" />
        <!-- </div> -->
      </a-form-model-item>

      <a-form-model-item label="我想进一步了解" prop="desc11">
        <a-input v-model="form.desc11" type="textarea" placeholder="请输入" />
      </a-form-model-item>

      <div class="flex flex-col gap-10">
        <div>
          <a-checkbox @change="onChange"> 阅读并同意 <a href="javascript:;">个人信息使用条款</a> </a-checkbox>
        </div>
        <div>
          <a-checkbox @change="onChange2"> 我确定所提供的全部信息真实，准确，有效。</a-checkbox>
        </div>
      </div>
      <div class="flex justify-center">
        <div class="supplier_btn" @click="handleSubmit">
          提交
        </div>
      </div>
    </a-form-model>
  </div>
</template>
<script>
export default {
  data () {
    // 手机号校验
    const validatePhone = (rule, value, callback) => {
      if (!value) {
        callback(new Error('手机号不能为空'));
      } else if (!/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入正确的手机号'));
      } else {
        callback();
      }
    };

    // 固定电话校验
    const validateTelephone = (rule, value, callback) => {
      if (!value) {
        callback(new Error('固定电话不能为空'));
      } else if (!/^(\d{3,4}-)?\d{7,8}$/.test(value)) {
        callback(new Error('请输入正确的固定电话（如：010-12345678）'));
      } else {
        callback();
      }
    };

    // 电子邮箱校验
    const validateEmail = (rule, value, callback) => {
      if (!value) {
        callback(new Error('电子邮箱不能为空'));
      } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
        callback(new Error('请输入正确的电子邮箱'));
      } else {
        callback();
      }
    };

    return {
      layout: 'vertical',
      form: {
        name: '',
        region: undefined,
        date1: undefined,
        delivery: false,
        type: [],
        type9: [],
        resource: '',
        desc: ''
      },
      rules: {
        name1: [{ required: true, message: '该项为必填！', trigger: 'blur' }],
        name2: [{ required: true, message: '该项为必填！', trigger: 'blur' }],
        type3: [{ required: true, message: '该项为必填！', trigger: 'change' }],
        name4: [{ required: true, message: '该项为必填！', trigger: 'blur' }],
        name5: [{ required: true, message: '该项为必填！', trigger: 'blur' }],
        name6: [{ required: true, validator: validatePhone, trigger: 'blur' }],
        name7: [{ required: true, validator: validateTelephone, trigger: 'blur' }],
        name8: [{ required: true, validator: validateEmail, trigger: 'blur' }],
        type9: [{ required: true, message: '该项为必填！', trigger: 'change' }],
        desc11: [{ required: true, message: '该项为必填！', trigger: 'blur' }],
        name: [
          { required: true, message: '该项为必填！', trigger: 'blur' }
          //   { min: 3, max: 5, message: '该项为必填！', trigger: 'blur' }
        ],
        region: [{ required: true, message: '该项为必填！', trigger: 'change' }],
        date1: [{ required: true, message: '该项为必填！', trigger: 'change' }],
        type: [
          {
            type: 'array',
            required: true,
            message: '',
            trigger: 'change'
          }
        ],
        resource: [{ required: true, message: '该项为必填！', trigger: 'change' }]
      },
      checklist: [
        { label: '模组/电缸', value: '1' },
        { label: '机械标准零件', value: '2' },
        { label: '直线运动配件', value: '3' },
        { label: '气动元件', value: '4' },
        { label: '传动配件', value: '5' },
        { label: '输送线及功能组件', value: '6' },
        { label: '工业铝型材及配件', value: '7' },
        { label: '工业框体结构部件', value: '8' },
        { label: '紧固件', value: '9' },
        { label: '工业材料类', value: '10' },
        { label: '静电消除/除尘/降温', value: '11' },
        { label: '其他', value: '12' }
      ]
    }
  },
  computed: {},
  methods: {
    handleChange (val) {
      console.log('val', val)
      // 限制只保留最后一个选中的值
      if (val.length > 1) {
        this.form.type9 = [val[val.length - 1]]
      }
    },
    handleSubmit () {
      this.$refs.ruleFormRef.validate(valid => {
        if (valid) {
          // 保存或清除记住的手机号
          // if (this.rememberPhone) {
          //   localStorage.setItem(
          //     'rememberPhone',
          //     JSON.stringify({
          //       phone: this.form.phone
          //     })
          //   )
          // } else {
          //   localStorage.removeItem('rememberPhone')
          // }
          // // 执行登录逻辑
          // console.log('短信登录表单验证通过', this.form)
          // this.$router.push({
          //   path: '/newHomes/PersonalCenter/index'
          // })
          // 这里可以调用登录API
        }
      })
    },
    onChange () { },

    onChange2 () { }
  }
}
</script>
<style scoped>
.supplier_btn {
  margin-top: 30px;
  width: 191px;
  height: 44px;
  line-height: 44px;
  border-radius: 12px;
  background-color: rgba(66, 128, 255, 1);
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  text-align: center;
  margin-bottom: 41px;
  cursor: pointer;
  user-select: none;
}

.ml-8 {
  margin-left: 8px;
}
</style>
