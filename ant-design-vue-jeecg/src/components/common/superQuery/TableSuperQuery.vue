<template>
  <div v-if="show">
    <Zt-super-query ref="superQueryRef" :fieldList="superFieldList" :queryParamsModels="changValue" @Highchange="myChange" operate="write"></Zt-super-query>
  </div>
</template>

<script>

import ZtSuperQuery from '@comp/common/superQuery/ZtSuperQuery'
import { getAction } from '@api/manage'

export default {
  name: 'TableSuperQuery',
  components: { ZtSuperQuery },
  props: {
    table: {
      type: String,
      required: false,
    },
    value: {
      // 自定义验证逻辑（此处不限制类型）
      validator: function(value) {
        const params = new URLSearchParams(value);
        const superQueryParams = params.get('superQueryParams');
        const superQueryMatchType = params.get('superQueryMatchType');
        const superQueryList = params.get('superQueryList');
        const superQueryListType = params.get('superQueryListType');
        if ((superQueryParams!=null && superQueryMatchType != null) || (superQueryList!=null && superQueryListType != null)){
          return false;
        }
        return true;
      }
    },
  },
  watch:{
    value: {
      immediate: true, // 监听初始时的值变化
      handler(newValue, oldValue) {
        this.changValue=newValue;
      }
    },

    table:{
      immediate: true, // 监听初始时的值变化
      handler(newValue, oldValue) {
        this.getFieldList(newValue);
      }
    }

  },
  data() {
    return {
      superFieldList:[],
      changValue:null,
      show:false,
    }
  },
  methods: {
    getFieldList(tableName) {
      if (!tableName){
        return;
      }
      getAction("/commonTj/getTableInfo?tableName="+tableName).then(res=>{
        if (res.success){
          this.superFieldList= res.result;
          this.show = true;
        }
      })
    },
    myChange(param){
      this.$emit('input',param);
      this.$refs.superQueryRef.handleCancel();
    }
  },
}
</script>

<style scoped>

</style>