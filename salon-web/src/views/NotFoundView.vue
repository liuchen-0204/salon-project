<template>
  <div class="page">
    <div class="container-narrow" style="text-align: center; padding-top: 40px">
      <p class="display" style="font-size: 76px; color: var(--accent)">404</p>
      <h1 class="display" style="font-size: 26px; margin: 8px 0">这个页面走丢了</h1>
      <p class="muted small">可能是链接失效，或者发型师临时改约了。</p>
      <div class="row gap-12" style="justify-content: center; margin-top: 24px">
        <router-link to="/" class="btn btn-primary">回到首页</router-link>
        <router-link to="/stylists" class="btn btn-outline">看发型师</router-link>
      </div>
    </div>
  </div>
</template>

<script setup></script>
