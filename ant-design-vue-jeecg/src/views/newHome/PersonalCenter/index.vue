<template>
  <div class="DivBox">
    <div class="condition">
      <h3><span>个人资料</span></h3>
      <a-form-model ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
        <a-form-model-item ref="name" label="姓名" prop="name" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.name" />
        </a-form-model-item>
        <a-form-model-item label="性别" prop="">
          <a-radio-group v-model="form.resource">
            <a-radio value="男">
              男
            </a-radio>
            <a-radio value="女">
              女
            </a-radio>
          </a-radio-group>
        </a-form-model-item>
        <a-form-model-item label="公司名称" prop="" :wrapper-col="{ span: 12 }">
          <a-input v-model="form.name1" />
        </a-form-model-item>

        <a-form-model-item label="账户余额" prop="" :wrapper-col="{ span: 12 }">
          0:00
        </a-form-model-item>

        <a-form-model-item label="职称" prop="" :wrapper-col="{ span: 12 }">
          <a-select v-model="form.region" placeholder="请选择">
            <a-select-option value="shanghai">
              Zone one
            </a-select-option>
            <a-select-option value="beijing">
              Zone two
            </a-select-option>
          </a-select>
        </a-form-model-item>

        <a-form-model-item label="区域" prop="" :wrapper-col="{ span: 12 }">
          <div class="flex gap-10" style="margin-top: 4px;">
            <a-select v-model="form.region1" placeholder="请选择">
              <a-select-option value="shanghai">
                Zone one
              </a-select-option>
              <a-select-option value="beijing">
                Zone two
              </a-select-option>
            </a-select>
            <a-select v-model="form.region2" placeholder="请选择">
              <a-select-option value="shanghai">
                Zone one
              </a-select-option>
              <a-select-option value="beijing">
                Zone two
              </a-select-option>
            </a-select>
            <a-select v-model="form.region3" placeholder="请选择">
              <a-select-option value="shanghai">
                Zone one
              </a-select-option>
              <a-select-option value="beijing">
                Zone two
              </a-select-option>
            </a-select>
          </div>

        </a-form-model-item>


        <a-form-model-item label="地址" prop="" :wrapper-col="{ span: 16 }">
          <a-input v-model="form.name1" type="textr" />
        </a-form-model-item>
        <a-form-model-item label="手机号" prop="" :wrapper-col="{ span: 12 }">
          <div>
            <span>13800138000</span>
            <a-input v-model="form.phone" style="width: 120px;"></a-input>
            <a href="javascript:;" style="margin-left: 10px;">更换</a>
          </div>
        </a-form-model-item>
        <a-form-model-item label="邮箱" prop="" :wrapper-col="{ span: 12 }">
          0:00
        </a-form-model-item>

        <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
          <a-button class="sutmitButton" type="primary" @click="onSubmit">
            保存修改
          </a-button>
        </a-form-model-item>


      </a-form-model>

    </div>

  </div>
</template>

<script>
export default {
  name: 'PersonalCenter',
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
          alert('submit!');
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
