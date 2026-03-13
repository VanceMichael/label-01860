<template>
  <div id="craft-app">
    <Navbar />
    <main>
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    <Footer />
    <Toast />
  </div>
</template>

<script setup>
import Navbar from './components/Navbar.vue'
import Footer from './components/Footer.vue'
import Toast from './components/Toast.vue'
</script>

<style lang="scss">
#craft-app { min-height:100vh; display:flex; flex-direction:column; main { flex:1; } }
</style>
