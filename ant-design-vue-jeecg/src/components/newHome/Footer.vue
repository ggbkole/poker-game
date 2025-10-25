<template>
  <footer class="site-footer">
    <div class="container footer-inner flex justify-between">
      <div class="footer-left">
        <div class="footer-text">
          诚信铸造品质，创新引领未来 <br />
          成为行业中的领军企业
        </div>
        <div class="flex gap-10 footer-link">
          <div class="cursor" @click="$router.push({ path: '/newHomes/index' })">官网主页</div>
          <div class="cursor" @click="$router.push({ path: '/newHomes/supplier' })">供应商合作</div>
          <div class="cursor" @click="$router.push({ path: '/newHomes/myOrder/submitList' })">我的订单</div>
          <div class="cursor" @click="$router.push({ path: '/newHomes/PersonalCenter/index' })">用户中心</div>
        </div>
        <div class="footer-link-tips">法律声明 · 网站地图 · 流量统计 · 友情链接</div>
      </div>
      <div class="footer-right">
        <div class="footer-phone flex flex-justify-end">
          <div class="footer_phone_text">
            <div style="margin-bottom: 3px">联系电话</div>
            <div>0755-85263900</div>
          </div>
          <div class="phone_icon">
            <img style="width: 77px; height: 77px" src="../../assets/newHome/phone.png" alt="" />
          </div>
        </div>
        <div class="qr-box flex">
          <div class="qr_item flex flex-col justify-center items-center" style="margin-right: 46px">
            <img width="140" height="140" src="../../assets/newHome/qr_wx.png" alt="" />
            <div class="qr_text">手机版网站</div>
          </div>
          <div class="qr_item flex flex-col justify-center items-center">
            <img width="140" height="140" src="../../assets/newHome/qr-site.png" alt="" />
            <div class="qr_text">官方微信公众号</div>
          </div>
        </div>
      </div>
    </div>
    <div class="copyright">Copyright © 2025深圳市强瑞精密技术股份有限公司</div>
  </footer>
</template>

<script>
export default {
  name: 'ztFooter',
}
</script>

<style scoped>
/* Footer */
.footer-text {
  width: 465px;
  height: 109px;
  line-height: 47px;
  color: rgba(255, 255, 255, 1);
  font-size: 32px;
}
.footer-link {
  height: 32px;
  line-height: 33px;
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  gap: 54px;
  margin: 55px 0;
}
.site-footer {
  background: #17263b;
  color: #cbd8ee;
  /* padding: 32px 0 16px; */
  /* padding: 0 0 16px; */
}
.footer_phone_text {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  line-height: 39px;
  color: rgba(255, 255, 255, 1);
  font-size: 28px;
  text-align: right;
  /* padding: 10px 0; */
}
.footer-link-tips {
  line-height: 33px;
  color: rgba(190, 190, 190, 1);
  font-size: 14px;
}

.phone_icon {
  margin-left: 20px;
}
.qr-box {
  margin-top: 50px;
}
.qr_text {
  line-height: 33px;
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
}
.footer-inner {
  display: flex;
  gap: 20px;
  align-items: center;
  justify-content: space-between;
  /* max-width: var(--container); */
  margin: 0 auto;
  padding: 55px;
}

.copyright {
  border-top: 1px solid rgba(201, 201, 201, 1);
  display: block;
  text-align: center;
  padding-top: 10px;
  padding: 7px;
  line-height: 20px;
  color: rgba(201, 201, 201, 1);
}
@media screen and (max-width: 1080px) {
 
  .footer-inner {
    display: flex;
    flex-direction: column;
  }
  .footer-link-tips{
    text-align: center;
  }
  .footer-link {
    height: 32px;
    line-height: 33px;
    color: rgba(255, 255, 255, 1);
    font-size: 18px;
    gap: 1vw;
    margin: 55px 0;
    flex-wrap: wrap;
    margin-top: 10px;
  }
  .footer-link > div {
    width: 41%;
    text-align: center;
  }
  .footer-text {
    width: 100%;
    height: 109px;
    line-height: 47px;
    color: rgba(255, 255, 255, 1);
    font-size: 24px;
    font-size: 5vw;
  }
}
</style>
