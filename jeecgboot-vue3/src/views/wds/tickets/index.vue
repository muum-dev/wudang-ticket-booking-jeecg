<template>
  <div class="wds-tickets-redirect">
    <a-spin />
  </div>
</template>

<script setup lang="ts">
  import { onMounted } from 'vue';
  import { useRoute, useRouter } from 'vue-router';

  defineOptions({ name: 'WdsTickets' });

  /**
   * 票务预订页已统一到 /wds/booking（无 typeId 时展示分类 + 套餐卡片）。
   * 兼容旧的 /wds/tickets 入口（含 ?cat=分类），保留 query 重定向。
   */
  const route = useRoute();
  const router = useRouter();

  onMounted(() => {
    router.replace({ path: '/wds/booking', query: { ...route.query } });
  });
</script>

<style scoped>
  .wds-tickets-redirect {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 100vh;
    background: #e9f1ec;
  }
</style>
