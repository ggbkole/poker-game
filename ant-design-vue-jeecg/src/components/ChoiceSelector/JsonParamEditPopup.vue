
<template>
  <div>
    <a-row>
      <a-col :span="16" style="margin-right: 10px">
        <a-textarea placeholder="请选择" :autosize="{ minRows: 1}" v-model="ObjValue" />
      </a-col>
      <a-col :span="3">
        <a-button @click="show" size="small">选择</a-button>
      </a-col>
      <a-col :span="3">
        <a-button @click="clean" size="small">清除</a-button>
      </a-col>
    </a-row>
    <a-modal
      :title="title"
      :visible="visible"
      @ok="handleOk"
      @cancel="handleCancel"
      :maskClosable="false"
      :closable="false"
      :width="width"
    >


      <json-param-edit ref="jsonParam" v-model="ObjValue"  :is-list="isList"></json-param-edit>
    </a-modal>
  </div>
</template>

<script>
import jsonParamEdit from '@comp/ChoiceSelector/JsonParamEdit'
export default {
  name: "JsonParamEditPopup",
  components: {
    jsonParamEdit
  },
  props: {
    value: {
      type: String,
      required: false,
    },
    title: {
      // 模板id  （也就是项目id）
      type: String,
      default:"json结构参数编辑器",
      required: false,
    },
    isList:{
      type:Boolean,
      default:false,
      required:false
    },
    width:{
      type:String,
      default:"60%",
      required:false
    }
  },
  watch: {
    value: {
      immediate: true, // 监听初始时的值变化
      handler(newValue, oldValue) {
        this.ObjValue=newValue
      }
    }
  },
  created() {

  },
  data () {
    return {
      visible:false,
      ObjValue: "",
    }
  },
  methods: {
    handleOk(){
      this.$emit('input', this.ObjValue);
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
      this.$refs.jsonParam.updateDatasource("");
      this.$emit('input', this.ObjValue);
    }
  }
}
</script>

<style scoped>

</style>