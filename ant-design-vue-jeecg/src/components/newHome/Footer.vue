<template>
  <footer class="site-footer">
    <div class="container footer-inner">
      <div class="footer-left">
        <img src="images/qr.png" alt="qr" class="qr" />
        <div class="company">正图科技</div>
      </div>
      <div class="footer-links">
        <div>产品</div>
        <div>服务范围</div>
        <div>解决方案</div>
        <div>关于</div>
      </div>
    </div>
    <div class="copyright">Copyright © 2025 正图科技 版权所有</div>
  </footer>
</template>

<script>
export default {
  name: 'footer'
}
</script>

<style scoped>
/* Footer */
.site-footer {
  background: #17263b;
  color: #cbd8ee;
  padding: 32px 0 16px;
}
.footer-inner {
  display: flex;
  gap: 20px;
  align-items: flex-start;
  justify-content: space-between;
  /* max-width: var(--container); */
  margin: 0 auto;
  padding: 0 20px;
}
.qr {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
}
.footer-links {
  display: flex;
  gap: 24px;
  color: #9fb0d7;
}
.company {
  font-weight: 700;
  margin-top: 8px;
}
.copyright {
  display: block;
  text-align: center;
  margin-top: 12px;
  color: #8fa2cc;
  padding-bottom: 10px;
}
</style>
