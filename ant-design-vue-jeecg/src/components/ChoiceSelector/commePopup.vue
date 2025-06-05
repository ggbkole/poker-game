
<!-- SysTreeTag 参数动态弹框组件  组件规则参数 :parameter="parameter"  v-model="value" -->
<template>
  <div>
<!--    <a-input-search-->
<!--      v-model="value"-->
<!--      placeholder="请选择"-->
<!--      @search="show">-->
<!--      <a-button slot="enterButton">选择</a-button>-->
<!--    </a-input-search>-->



    <a-row style='margin-bottom: 10px'>
      <a-col :span="24" style="margin-right: 10px">
        <a-textarea placeholder="请选择" :autosize="{ minRows: 1}" v-model="ObjValue" />
      </a-col>
    </a-row>

    <a-row style='display: flex;justify-content: flex-end'>

        <a-button @click="show" size="small" type="primary" style='margin-right: 5px'>选择</a-button>
        <a-button @click="clean"  size="small" type="danger">清除</a-button>

    </a-row>
    <a-modal
      :title="title"
      :visible="visible"
      @ok="handleOk"
      @cancel="handleCancel"
      :maskClosable="false"
      :closable="false"
      width="70%"
    >
      <component ref="com"    v-if="visible" :is="getComponent()" :parameter="parameterData"  v-model="ObjValue"/>
    </a-modal>
  </div>
</template>

<script>
import { isJSONToBoole } from '@/utils/util'

import { commePopupMappings} from '@/utils/sysTreeTagUtil';

// const componentMappings = {
//   resultMenuList: () => import('@views/resultMenu/resultMenuList'),
//   listJsonEdit:() => import('@comp/ChoiceSelector/listJsonEdit'),
//   ObjJsonEdit:() => import('@comp/ChoiceSelector/objJsonEdit'),
// };

export default {
  name: "commePopup",
  components: {
  },
  props: {
    value: {
      type: String,
      required: false,
    },
    title: {
      // 模板id  （也就是项目id）
      type: String,
      default:"",
      required: false,
    },
    componentName: {
      // 组件名
      type: String,
      default:"",
      required: true,
    },
    parameter:{
      required: false,
    },
  },
  watch: {
    parameter: {
      immediate: true, // 监听初始时的值变化
      handler(newValue, oldValue) {
        if (newValue){
          let value = null
          try {
            value=JSON.parse(newValue)
          }catch (e) {
            value = newValue;
          }
          this.parameterData=value;

        }
      }
    },
    value: {
      immediate: true, // 监听初始时的值变化
      handler(newValue, oldValue) {
        if (newValue){
          this.ObjValue=JSON.parse(JSON.stringify(newValue));
        }
      }
    }
  },
  created() {

  },
  data () {
    return {
      visible:false,
      parameterData:{},
      ObjValue: "",
    }
  },
  methods: {
    handleOk(){

      if (this.$refs.com.handleSubmit){
        let data = this.$refs.com.handleSubmit();
        this.ObjValue = data;
      }

      // ?
      if (isJSONToBoole( this.ObjValue)){
        this.$emit('input',  this.ObjValue);
      }else {
        this.$emit('input',  this.ObjValue);
      }
      this.$emit('ok',  this.ObjValue);

      console.log("-------",this.ObjValue)
      this.visible=false;
    },
    handleCancel(){
      this.visible=false;
    },
    show(){
      this.visible=true;
    },
    clean(){
      this.ObjValue="";
      this.$emit('input', this.ObjValue);
    },
    getComponent() {

      let name = this.componentName;

      console.log(commePopupMappings)
      return commePopupMappings[name];
    }
  }
}
</script>

<style scoped>

</style>