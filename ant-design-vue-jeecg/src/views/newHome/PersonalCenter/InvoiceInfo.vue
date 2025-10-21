<template>
  <div class="DivBox">
    <div class="condition">
      <h3><span>发票信息</span></h3>
      <div class="incoiceInfo">订单金额1000元以下可开增值税普通发票；如需开增值税专用发票，需累积订单金额至1000元及以上方可申请。
      </div>
      <div>
        <span> 发票类型 : </span>
        <a-radio-group @change="changeTypeRdio" v-model="type" default-value="个人" button-style="solid">
          <a-radio-button value="个人">
            个人
          </a-radio-button>
          <a-radio-button value="公司">
            公司
          </a-radio-button>
          <a-radio-button value="增值税发票">
            增值税发票
          </a-radio-button>
        </a-radio-group>
      </div>
      <!-- 发票表单 -->
      <a-form-model v-if="type === '个人'" ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol"
        :wrapper-col="wrapperCol">
        <a-form-model-item label="发票抬头" prop="" :wrapper-col="{ span: 12 }" style="margin: 0;margin-top: 10px;">
          个人
        </a-form-model-item>
        <a-form-model-item label="发票明细" prop="" :wrapper-col="{ span: 6 }">
          明细
        </a-form-model-item>
        <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
          <a-button type="primary" @click="onSubmit" class="sutmitButton">
            保存
          </a-button>
        </a-form-model-item>
      </a-form-model>
      <!-- 公司 -->
      <GsFrom v-if="type === '公司'"></GsFrom>
      <!--  -->
      <ZzsForm v-if="type === '增值税发票'"></ZzsForm>
    </div>
  </div>
</template>

<script>
import GsFrom from './form/GsFrom.vue';
import ZzsForm from './form/ZzsForm.vue';
export default {
  name: 'InvoiceInfo',
  components: {
    GsFrom,
    ZzsForm
  },
  data () {


    return {
      type: '个人',
      labelCol: { span: 3 },
      wrapperCol: { span: 14 },
      form: {
      },
      rules: {
      },
    }
  },
  methods: {
    changeTypeRdio () {
      // this.$nextTick(() => {
      //   // 重置表单数据
      //   this.form = {
      //     fptt: '',
      //     TaxID: '',
      //     gsmz: '',
      //     nsrsb: '',
      //     zzdd: '',
      //     zcphone: '',
      //     bankDeposit: '',
      //     yhid: '',
      //   };
      //   // 清除所有字段的校验状态，然后重置表单数据
      //   this.$refs.ruleForm.clearValidate();
      //   // this.resetForm()
      // })
    },
    onSubmit (name) {
      this.$refs['ruleForm'].validate(valid => {
        if (valid) {
          console.log('通过')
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

.incoiceInfo {
  height: 23px;
  line-height: 23px;
  color: rgba(255, 0, 0, 1);
  font-size: 16px;
  font-family: PingFangSC-regular;
  margin: 30px 0;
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
