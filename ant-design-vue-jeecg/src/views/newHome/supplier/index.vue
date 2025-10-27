<template>
  <div class="supplier_page">
    <div class="supplier_content flex">
      <div class="supplier_left flex flex-col items-center justify-center">
        <div>
          <div class="supplier_img">
            <!-- <img src="@/assets/newHome/logo.png" style="height: 51.2px;" alt="" /> -->
          </div>
          <div class="supplier_title">强瑞AI智能报价</div>
        </div>
        <!-- 图片 -->
        <div class="supplier_img_box relative">
          <img src="@/assets/newHome/index.png" style="width: 100%;" alt="" />
          <!-- <div class="supplier_img_icon absolute"></div>
            <div class="supplier_img_icon2 absolute"></div>
            <div class="supplier_img_icon3 absolute"></div>
            <div class="supplier_img_icon4 absolute"></div> -->
        </div>
      </div>
      <!-- 登录表单 -->
      <div class="supplier_right flex items-center">
        <div class="supplier_main">
          <div class="supplier_weclome">供应商合作申请</div>
          <div class="supplier_line"></div>
          <div class="supplier_form_box">
            <SupplierForm></SupplierForm>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import SupplierForm from './SupplierForm.vue'
export default {
  components: {
    SupplierForm,
  },
  data () {
    return {
      activeName: '1',
      isPassing2: false,
      model: {},
    }
  },
  methods: {
    callback () { },
    handleClick () {
      console.log(121212)
    },
  },
}
</script>

<style scoped>
.supplier_page {
  /* height: 200vh; */
  width: 100%;
  background-image: url(../../../assets/newHome/img5.png);
  background-repeat: no-repeat;
  /* 禁止重复 */
  background-position: 2vw -25vh;
  background-size: 140% 140%;
}

.supplier_content {
  /* height: calc(100vh - 50px - 27px); */
}

.supplier_img {
  margin-top: 40px;
}

.supplier_title {
  margin-top: 28px;
  line-height: 66px;
  color: rgba(29, 33, 48, 1);
  font-size: 66px;
}

.supplier_left,
.supplier_right {
  margin-top: 25px;
  flex: 1;
  /* width: 963px; */
}

.supplier_left {
  /* gap: 10vh; */
  justify-content: space-evenly !important;
}

/* 表单 */
.supplier_main {
  padding-left: 41px;
  padding-right: 59px;
  padding-top: 40px;
  /* margin-right: 184px; */
  margin-right: 9vw;
  margin-bottom: 32px;
  flex: 1;
  /* width: 963px; */
  /* height: 571px; */
  border-radius: 24px;
  background-color: rgba(255, 255, 255, 1);
}

.supplier_weclome {
  /* height: 35px;
  line-height: 29px;
  color: rgba(29, 33, 48, 1);
  font-size: 30px;
  margin-top: 37px;
  margin-bottom: 13px; */

  height: 34px;
  line-height: 29px;
  color: rgba(29, 33, 48, 1);
  font-size: 24px;
}

.supplier_line {
  margin-top: 7px;
  margin-bottom: 23px;
  width: 65px;
  height: 4px;
  background-color: rgba(0, 54, 255, 1);
}

@media screen and (max-width: 1200px) {
  .supplier_title {
    font-size: 10vw;
  }

  .supplier_content {
    flex-direction: column;
  }

  .supplier_main {
    margin-right: auto;
  }
}
</style>
