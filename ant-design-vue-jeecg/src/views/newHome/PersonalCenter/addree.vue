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
            XXXX
          </div>
          <div class="flex-1" style="margin-left: 7%;">
            <div class=" flex gap-10">
              <span class="addree-name">XXX</span>
              <span>XXXX 项目部
              </span>
            </div>
            <div class="">广东省 XXXXXXXXXX</div>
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
        <a-form-model-item label="手机号" prop="phone" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.phone" />
        </a-form-model-item>
        <a-form-model-item label="公司名称" prop="" :wrapper-col="{ span: 12 }">
          <a-input v-model="form.name1" />
        </a-form-model-item>
        <a-form-model-item label="部门" prop="" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.bumen" />
        </a-form-model-item>

        <a-form-model-item label="所在地址" prop="district" :wrapper-col="{ span: 12 }">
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


        <a-form-model-item label="详细地址" prop="dz" :wrapper-col="{ span: 16 }">
          <a-input v-model="form.dz" type="textr" />
        </a-form-model-item>
        <a-form-model-item label="邮政编码" prop="" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.bm" type="textr" />
        </a-form-model-item>
        <a-form-model-item label="地址别名" prop="dzbm" :wrapper-col="{ span: 20 }">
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
import { provinces } from './regionData'
export default {
  name: 'PersonalCenter',
  data () {
    //  const validateRegion = (rule, value, callback) => {
    //   console.log('value', value)
    //   if (!value) {
    //     callback(new Error('新密码不能为空'));
    //   } else if (value === this.form.username) {
    //     callback(new Error('新密码不能与账号相同'));
    //   }
    //   else if (!/^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{6,}$/.test(value)) {
    //     callback(new Error('新密码必须包含数字、小写字母、大写字母，长度不低于6位'));
    //   } else {
    //     callback();
    //   }
    // };
    return {
      labelCol: { span: 2 },
      wrapperCol: { span: 14 },
      form: {
        name: '',
        phone: '',
        name1: '',
        bumen: '',
        province: '',
        city: '',
        district: '',
        dz: '',
        bm: '',
        dzbm: ''
      },
      provinces: [],
      cities: [],
      districts: [],
      allProvinces: provinces,
      rules: {
        name: [
          { required: true, message: '收货人为必填项', trigger: 'blur' },
          { min: 2, max: 20, message: '收货人长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '手机号为必填项', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        name1: [
          { required: true, message: '公司名称为必填项', trigger: 'blur' },
          { min: 2, max: 50, message: '公司名称长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        bumen: [
          { required: true, message: '部门为必填项', trigger: 'blur' },
          { min: 2, max: 30, message: '部门长度在 2 到 30 个字符', trigger: 'blur' }
        ],
        district: [
          { required: true, message: '所在区域为必填项', trigger: 'change' },
          // { validator: validateRegion, trigger: 'change' }
        ],
        dz: [
          { required: true, message: '详细地址为必填项', trigger: 'blur' },
          { min: 5, max: 100, message: '详细地址长度在 5 到 100 个字符', trigger: 'blur' }
        ],
        bm: [
          { required: true, message: '邮政编码为必填项', trigger: 'blur' },
          { pattern: /^\d{6}$/, message: '邮政编码必须为 6 位数字', trigger: 'blur' }
        ],
        dzbm: [
          { required: true, message: '地址别名为必填项', trigger: 'blur' },
          { min: 2, max: 30, message: '地址别名长度在 2 到 30 个字符', trigger: 'blur' }
        ]
      },
      isAddView: false
    }
  },
  mounted () {
    this.provinces = this.allProvinces
  },
  methods: {
    addAddree () {
      this.isAddView = true
    },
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
  min-height: auto;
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

::v-deep .ant-form-item-with-help {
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
