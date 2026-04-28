<template>
  <div id="vue-admin-better">
    <el-config-provider :locale="zhCn">
      <router-view />
    </el-config-provider>
  </div>
</template>

<script setup>
import zhCn from "element-plus/dist/locale/zh-cn.mjs";
</script>
