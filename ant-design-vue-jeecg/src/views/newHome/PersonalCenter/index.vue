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
            <a-select-option value="初级">
              初级
            </a-select-option>
            <a-select-option value="中级">
              中级
            </a-select-option>
            <a-select-option value="高级">
              高级
            </a-select-option>
          </a-select>
        </a-form-model-item>

        <a-form-model-item label="区域" prop="" :wrapper-col="{ span: 12 }">
          <div class="flex gap-10" style="margin-top: 4px;">
            <a-select v-model="form.province" placeholder="请选择省份" @change="onProvinceChange">
              <a-select-option v-for="item in provinces" :key="item.code" :value="item.code">
                {{ item.name }}
              </a-select-option>
            </a-select>
            <a-select v-model="form.city" placeholder="请选择城市" @change="onCityChange" :disabled="!form.province">
              <a-select-option v-for="item in cities" :key="item.code" :value="item.code">
                {{ item.name }}
              </a-select-option>
            </a-select>
            <a-select v-model="form.district" placeholder="请选择区县" :disabled="!form.city">
              <a-select-option v-for="item in districts" :key="item.code" :value="item.code">
                {{ item.name }}
              </a-select-option>
            </a-select>
          </div>
        </a-form-model-item>

        <a-form-model-item label="地址" prop="" :wrapper-col="{ span: 16 }">
          <a-input v-model="form.name1" type="textr" />
        </a-form-model-item>
        <a-form-model-item label="手机号" prop="" :wrapper-col="{ span: 12 }">
          <div class="phone-container">
            <span v-if="!isPhoneEditing" class="phone-display">{{ form.phone || '13800138000' }}</span>
            <a-input v-else v-model="phoneInput" style="width: 120px;" placeholder="请输入新手机号"></a-input>
            <a v-if="!isPhoneEditing" href="javascript:;" style="margin-left: 10px; color: #4280ff;"
              @click="startPhoneEdit">更换</a>
            <div v-else style="margin-left: 10px;">
              <a-button type="primary" size="small" @click="confirmPhoneChange" style="margin-right: 8px;">确认</a-button>
              <a-button size="small" @click="cancelPhoneEdit">取消</a-button>
            </div>
          </div>
        </a-form-model-item>
        <a-form-model-item label="邮箱" prop="" :wrapper-col="{ span: 12 }">
          123456@qq.com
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
import { provinces } from './regionData'
// import pcaData from './pca-code.json'

export default {
  name: 'PersonalCenter',
  data () {
    return {
      labelCol: { span: 2 },
      wrapperCol: { span: 14 },
      form: {
        phone: '13800138000',
        district: ''
      },
      rules: {
        name: [
          { required: true, message: '该项为必填', trigger: 'blur' },
        ]
      },
      provinces: [],
      cities: [],
      districts: [],
      allProvinces: provinces,
      isPhoneEditing: false,
      phoneInput: ''
    }
  },
  mounted () {
    console.log('pcaData------', pcaData)
    this.provinces = this.allProvinces
  },
  methods: {
    onProvinceChange () {
      this.form.city = ''
      this.form.district = ''
      this.districts = []
      const province = this.allProvinces.find(p => p.code === this.form.province)
      this.cities = province ? province.children : []
    },
    onCityChange () {
      this.form.district = ''
      const province = this.allProvinces.find(p => p.code === this.form.province)
      if (province) {
        const city = province.children.find(c => c.code === this.form.city)
        this.districts = city ? city.children : []
      }
    },
    startPhoneEdit () {
      this.isPhoneEditing = true
      this.phoneInput = this.form.phone || '13800138000'
    },
    cancelPhoneEdit () {
      this.isPhoneEditing = false
      this.phoneInput = ''
    },
    confirmPhoneChange () {
      // 验证手机号格式
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(this.phoneInput)) {
        this.$message.error('请输入正确的手机号')
        return
      }

      // 发送请求更新手机号
      this.updatePhone(this.phoneInput)
    },
    updatePhone (phone) {
      // 这里调用 API 更新手机号
      // 示例：
      // this.$api.updatePhone({ phone }).then(res => {
      //   this.form.phone = phone
      //   this.isPhoneEditing = false
      //   this.$message.success('手机号更新成功')
      // }).catch(err => {
      //   this.$message.error('手机号更新失败')
      // })

      // 临时处理：直接更新
      this.form.phone = phone
      this.isPhoneEditing = false
      this.$message.success('手机号更新成功')
    },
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


::v-deep .ant-form-item-with-help {
  margin-bottom: 0px;
}

.phone-container {
  display: flex;
  align-items: center;
}

.phone-display {
  min-width: 120px;
}
</style>
