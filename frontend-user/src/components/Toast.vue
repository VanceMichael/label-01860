<template>
  <Teleport to="body">
    <transition name="toast">
      <div v-if="visible" class="toast" :class="type">
        <i :class="type==='success'?'ri-checkbox-circle-fill':'ri-error-warning-fill'"></i>
        {{message}}
      </div>
    </transition>
  </Teleport>
</template>

<script>
import { ref } from 'vue'
const visible=ref(false), message=ref(''), type=ref('success')
let timer=null
export function showToast(msg,t='success',d=3000){
  message.value=msg;type.value=t;visible.value=true
  clearTimeout(timer);timer=setTimeout(()=>{visible.value=false},d)
}
export default { setup(){return{visible,message,type}} }
</script>

<style scoped>
.toast-enter-active{animation:toastIn .4s cubic-bezier(0.34,1.56,0.64,1)}
.toast-leave-active{animation:toastIn .3s ease reverse}
</style>
