<template>
  <div class="Rect">
      <h1>{{text}}</h1>
  </div>
</template>
<script setup>
import { ref} from 'vue'
const text=ref('软工第六小组');
</script>

<style scoped>
.Rect{
  width: 400px;
  height: 400px;
  border: solid 3px;
  border-radius: 5px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>