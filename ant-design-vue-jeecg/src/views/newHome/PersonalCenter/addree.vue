<template>
  <div class="DivBox">
    <div class="condition">
      <h3 class="flex justify-between"><span>收货地址</span>
        <div class="add_btn" @click="addAddree" v-if="!isAddView">
          新建
        </div>
      </h3>
      <div class="list" v-if="!isAddView">
        <div v-for="(item, index) in 2" :key="item" class="flex justify-between items-center addree-list-item">
          <div class="">
            正图科技
          </div>
          <div class="flex-1" style="margin-left: 7%;">
            <div class=" flex gap-10">
              <span class="addree-name">王</span>
              <span>13556229917 项目部
              </span>
            </div>
            <div class="">广东省 荣鸿大厦</div>
          </div>
          <div class="operation flex gap-10">
            <a href="javascript:;" style="color: rgba(59,130,246,1);">编辑</a>
            <a href="javascript:;" style="color: rgba(255,0,0,1);">删除</a>
            <a href="javascript:;" style="color: rgba(29,33,48,0.8);" v-if="index === 1">默认地址</a>
          </div>
        </div>
      </div>
      <a-form-model v-else ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
        <a-form-model-item label="收货人" prop="name" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.name" />
        </a-form-model-item>
        <a-form-model-item label="手机号" prop="name" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.phone" />
        </a-form-model-item>
        <a-form-model-item label="公司名称" prop="" :wrapper-col="{ span: 12 }">
          <a-input v-model="form.name1" />
        </a-form-model-item>
        <a-form-model-item label="部门" prop="" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.bumen" />
        </a-form-model-item>

        <a-form-model-item label="所在区域" prop="name" :wrapper-col="{ span: 12 }">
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


        <a-form-model-item label="详细地址" prop="dz" :wrapper-col="{ span: 16 }">
          <a-input v-model="form.dz" type="textr" />
        </a-form-model-item>
        <a-form-model-item label="邮政编码" prop="" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.bm" type="textr" />
        </a-form-model-item>
        <a-form-model-item label="地址别名" prop="" :wrapper-col="{ span: 20 }">
          <div>
            <a-input v-model="form.dzbm" style="width: 50%;" /> <span style="margin-left:10px;">必填，建议填写常用名称 如：深圳公司、南京公司
            </span>
            <div>
              <a-radio> 默认地址 </a-radio>
            </div>
          </div>
        </a-form-model-item>


        <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
          <a-button type="primary" @click="onSubmit" class="sutmitButton">
            保存修改
          </a-button>
          <a-button type="" @click="isAddView = false" class="backlist">
            返回列表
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
        ],
        dz: [{ required: true, message: '该项为必填', trigger: 'blur' },],
        dzbm: [{ required: true, message: '该项为必填', trigger: 'blur' },]
      },
      isAddView: false
    }
  },
  methods: {
    addAddree () {
      this.isAddView = true
    },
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

.add_btn {
  width: 114px;
  height: 44px;
  line-height: 44px;
  border-radius: 12px;
  background-color: rgba(66, 128, 255, 1);
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  text-align: center;
  font-family: PingFangSC-regular;
  cursor: pointer;
  user-select: none;
}

.condition {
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

/deep/ .ant-form-item-with-help {
  margin-bottom: 0px;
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

.backlist {
  margin-left: 13px;
  height: 44px;
  line-height: 44px;
  border-radius: 12px;
  background-color: rgba(190, 190, 190, 1);
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  text-align: center;
  font-family: PingFangSC-regular;
}

.addree-name {
  color: rgba(29, 33, 48, 0.8);
  font-size: 16px;
}

.addree-list-item {
  padding: 12px;
  box-sizing: border-box;
  background-color: rgba(255, 255, 255, 1);
  border-bottom: 2px solid rgba(239, 239, 239, 1);
  color: rgba(29, 33, 48, 0.8);
  font-size: 16px;
}
</style>
