import { createApp } from 'vue'
import App from './App.vue'
import './styles/theme-dark.css'
import './styles/theme-light.css'
import './styles/theme-blackgold.css'
import './styles/theme-spring.css'
import './styles/theme-pixel.css'
import './styles/theme-comic.css'
import './styles/theme-ink.css'
import './styles/index.css'

const theme = localStorage.getItem('updatepack-theme') || 'dark'
document.body.className = 'theme-' + theme

createApp(App).mount('#app')
