<template>
  <div class="DivBox">
    <div class="condition">
      <h3><span>修改密码</span></h3>
      <a-form-model ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
        <a-form-model-item label="当前用户" prop="" :wrapper-col="{ span: 12 }">
          13172728925
        </a-form-model-item>

        <a-form-model-item label="当前密码" prop="name" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.oldPassword" />
        </a-form-model-item>
        <a-form-model-item label="新密码" prop="name" :wrapper-col="{ span: 16 }">
          <div>
            <a-input v-model="form.newPassword" style="width: 50%;" />
            <div>新密码必须包含数字、小写字母、大写字母,长度不低于6位,且不能与账号相同
            </div>
          </div>
        </a-form-model-item>
        <a-form-model-item label="确认密码" prop="name" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.password" />
        </a-form-model-item>

        <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
          <a-button type="primary" @click="onSubmit" class="sutmitButton">
            保存
          </a-button>
        </a-form-model-item>


      </a-form-model>

    </div>

  </div>
</template>

<script>
export default {
  name: 'EditPwd',
  data () {
    return {
      labelCol: { span: 2 },
      wrapperCol: { span: 14 },
      form: {},
      rules: {
        name: [
          { required: true, message: '该项为必填', trigger: 'blur' },
        ]
      },
    }
  },
  methods: {
    onSubmit () {
      this.$refs.ruleForm.validate(valid => {
        if (valid) {
          // alert('submit!');
        } else {
          console.log('error submit!!');
          return false;
        }
      });
    },
    resetForm () {
      this.$refs.ruleForm.resetFields();
    },
    clearQuery () {
      this.queryParam = {
        DGkgsj: null,
        DGjgsj: null,
        FHkgsj: null,
        FHjgsj: null,
      }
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
  /* min-height: 100vh; */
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

.sutmitButton {
  box-sizing: border-box;
  padding: 0 35px;
  height: 44px;
  line-height: 44px;
  border-radius: 12px;
  background-color: rgba(66, 128, 255, 1);
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  text-align: center;
  font-family: PingFangSC-regular;
}

/deep/ .ant-form-item-with-help {
  margin-bottom: 0px;
}
</style>
