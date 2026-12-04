<template>
  <footer class="site-footer">
    <div class="container">
      <div class="footer-grid">
        <div>
          <div class="brand" style="margin-bottom: 12px">
            <span class="brand-mark">风</span>
            <span class="stack">
              <span class="brand-name">风尚 Salon</span>
              <span class="brand-sub">hair · style · salon</span>
            </span>
          </div>
          <p class="small" style="max-width: 320px">
            十年专注发型设计与头皮养护，用作品说话。在线选师、选服务、选时段，到店即享。
          </p>
        </div>
        <div>
          <h4>快速导航</h4>
          <ul>
            <li><router-link to="/stylists">发型师团队</router-link></li>
            <li><router-link to="/works">作品库</router-link></li>
            <li><router-link to="/recommend">智能推荐</router-link></li>
            <li><router-link to="/appointments">我的预约</router-link></li>
          </ul>
        </div>
        <div>
          <h4>门店信息</h4>
          <ul>
            <li>营业时间 10:00 – 21:00</li>
            <li>预约热线 400-800-1234</li>
            <li>地址 市中心 · 风尚旗舰店</li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <span>© {{ year }} 风尚 Salon. 保留所有权利。</span>
        <span>Powered by Spring Boot + Vue 3</span>
      </div>
    </div>
  </footer>
</template>

<script setup>
const year = new Date().getFullYear()
</script>
