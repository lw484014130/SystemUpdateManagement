<template>
  <div class="gashapon-switcher">
    <div class="gashapon-machine" @click="turn" :class="{ turning: isTurning }">
      <div class="gashapon-dome">
        <div class="gashapon-ball" v-for="i in 3" :key="i"
             :class="{ drop: isTurning && i === 1 }"
             :style="{ background: ballColors[i-1] }"></div>
      </div>
      <div class="gashapon-body">
        <div class="gashapon-knob-wrap">
          <div class="gashapon-knob" :class="{ rotating: isTurning }">
            <span class="gashapon-knob-dot"></span>
          </div>
        </div>
        <div class="gashapon-slot">
          <div class="gashapon-capsule" v-if="capsuleOut" :style="{ background: capsuleColor }">
            <span class="gashapon-capsule-line"></span>
          </div>
        </div>
      </div>
    </div>

    <div class="gashapon-overlay" v-if="showResult">
      <canvas ref="confettiCanvas" class="confetti-canvas"></canvas>
      <div class="card-3d-wrap" :class="{ 'card-enter': cardEnter }">
        <div class="card-3d" :class="{ 'card-flip': cardFlipped }">
          <div class="card-face card-front" :style="{ background: resultSwatch }">
            <div class="card-sparkle"></div>
          </div>
          <div class="card-face card-back" :style="cardBackStyle">
            <div class="card-congrats">🎉 恭喜你抽到</div>
            <div class="card-theme-name">{{ resultName }}主题</div>
            <div class="card-stars">
              <span v-for="s in 5" :key="s">✦</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="flashing" class="gashapon-flash" :class="{ flashout: flashout }"></div>
  </div>
</template>

<script>
import { ref, nextTick, computed } from 'vue'

export default {
  name: 'ThemeSwitcher',
  setup() {
    const theme = ref(localStorage.getItem('updatepack-theme') || 'dark')
    const isTurning = ref(false)
    const capsuleOut = ref(false)
    const capsuleColor = ref('')
    const showResult = ref(false)
    const resultName = ref('')
    const resultSwatch = ref('')
    const flashing = ref(false)
    const flashout = ref(false)
    const cardEnter = ref(false)
    const cardFlipped = ref(false)
    const confettiCanvas = ref(null)
    let confettiAnim = null

    const cardBackStyle = computed(() => {
      const t = themes.find(t => t.name === resultName.value)
      if (!t) return {}
      return {
        background: t.cardBg,
        '--card-text': t.light ? '#1a1a1a' : '#fff',
        '--card-text-gold': t.light ? '#c05030' : '#ffd700',
        '--card-star': t.light ? '#e8829b' : '#ffd700'
      }
    })

    const themes = [
      { id: 'dark', name: '暗夜', color: '#302b63', swatch: 'linear-gradient(135deg, #0f0c29, #302b63)', cardBg: 'linear-gradient(160deg, #0f0c29 0%, #302b63 50%, #24243e 100%)', light: false },
      { id: 'blackgold', name: '鎏金', color: '#8a7030', swatch: 'linear-gradient(135deg, #08080c, #1a150c)', cardBg: 'linear-gradient(160deg, #08080c 0%, #1a150c 50%, #2a2010 100%)', light: false },
      { id: 'spring', name: '春日', color: '#e8829b', swatch: 'linear-gradient(135deg, #f8a4b8, #8bc48a)', cardBg: 'linear-gradient(160deg, #fdf6f0 0%, #fce4ec 50%, #c8e6c9 100%)', light: true },
      { id: 'pixel', name: '像素', color: '#5fcd4e', swatch: 'linear-gradient(135deg, #1a1c2c, #5fcd4e)', cardBg: 'linear-gradient(160deg, #1a1c2c 0%, #262b44 50%, #1a1c2c 100%)', light: false },
      { id: 'comic', name: '漫画', color: '#dc2828', swatch: 'linear-gradient(135deg, #dc2828, #f0b420)', cardBg: 'linear-gradient(160deg, #f5f0e8 0%, #ffe0d0 50%, #d0e0ff 100%)', light: true },
      { id: 'ink', name: '水墨', color: '#3a3a3a', swatch: 'linear-gradient(135deg, #f5f2ec, #1a1a1a)', cardBg: 'linear-gradient(160deg, #f5f2ec 0%, #ddd8d0 50%, #c0bab0 100%)', light: true },
      { id: 'light', name: '简约', color: '#2563eb', swatch: 'linear-gradient(135deg, #2563eb, #60a5fa)', cardBg: 'linear-gradient(160deg, #eff6ff 0%, #dbeafe 50%, #bfdbfe 100%)', light: true }
    ]

    const ballColors = ['#302b63', '#5fcd4e', '#dc2828']

    function launchConfetti() {
      nextTick(() => {
        const canvas = confettiCanvas.value
        if (!canvas) return
        const ctx = canvas.getContext('2d')
        canvas.width = window.innerWidth
        canvas.height = window.innerHeight

        const colors = ['#ff6b6b', '#ffd93d', '#6bcb77', '#4d96ff', '#ff9ff3', '#54a0ff', '#f368e0', '#ff6348', '#ffa502', '#7bed9f', '#70a1ff', '#ff4757']
        const particles = []

        for (let i = 0; i < 120; i++) {
          particles.push({
            x: canvas.width / 2 + (Math.random() - 0.5) * 200,
            y: canvas.height / 2,
            vx: (Math.random() - 0.5) * 16,
            vy: Math.random() * -18 - 4,
            w: Math.random() * 10 + 4,
            h: Math.random() * 6 + 3,
            color: colors[Math.floor(Math.random() * colors.length)],
            rotation: Math.random() * 360,
            rotSpeed: (Math.random() - 0.5) * 12,
            gravity: 0.25 + Math.random() * 0.15,
            opacity: 1,
            decay: 0.003 + Math.random() * 0.005
          })
        }

        let frame = 0
        function animate() {
          ctx.clearRect(0, 0, canvas.width, canvas.height)
          let alive = false
          for (const p of particles) {
            if (p.opacity <= 0) continue
            alive = true
            p.vy += p.gravity
            p.x += p.vx
            p.y += p.vy
            p.vx *= 0.99
            p.rotation += p.rotSpeed
            p.opacity -= p.decay

            ctx.save()
            ctx.translate(p.x, p.y)
            ctx.rotate(p.rotation * Math.PI / 180)
            ctx.globalAlpha = Math.max(0, p.opacity)
            ctx.fillStyle = p.color
            ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h)
            ctx.restore()
          }
          frame++
          if (alive && frame < 200) {
            confettiAnim = requestAnimationFrame(animate)
          } else {
            ctx.clearRect(0, 0, canvas.width, canvas.height)
          }
        }
        confettiAnim = requestAnimationFrame(animate)
      })
    }

    function turn() {
      if (isTurning.value) return
      isTurning.value = true
      capsuleOut.value = false

      setTimeout(() => {
        const others = themes.filter(t => t.id !== theme.value)
        const picked = others[Math.floor(Math.random() * others.length)]
        capsuleColor.value = picked.color
        capsuleOut.value = true
        isTurning.value = false

        theme.value = picked.id
        document.body.className = 'theme-' + picked.id
        localStorage.setItem('updatepack-theme', picked.id)

        flashing.value = true
        flashout.value = false
        setTimeout(() => { flashout.value = true }, 50)
        setTimeout(() => { flashing.value = false; flashout.value = false }, 600)

        setTimeout(() => {
          resultSwatch.value = picked.swatch
          resultName.value = picked.name
          cardEnter.value = false
          cardFlipped.value = false
          showResult.value = true

          nextTick(() => {
            setTimeout(() => { cardEnter.value = true }, 30)
            setTimeout(() => { cardFlipped.value = true; launchConfetti() }, 500)
          })

          setTimeout(() => {
            showResult.value = false
            capsuleOut.value = false
            cardEnter.value = false
            cardFlipped.value = false
            if (confettiAnim) cancelAnimationFrame(confettiAnim)
          }, 3000)
        }, 600)
      }, 800)
    }

    return { theme, isTurning, capsuleOut, capsuleColor, showResult, resultName, resultSwatch, flashing, flashout, ballColors, turn, cardEnter, cardFlipped, confettiCanvas, cardBackStyle }
  }
}
</script>

<style scoped>
.gashapon-switcher {
  position: fixed;
  bottom: 60px;
  left: 20px;
  z-index: 9999;
}

.gashapon-machine {
  width: 64px;
  cursor: pointer;
  user-select: none;
  filter: drop-shadow(0 4px 12px rgba(0,0,0,0.3));
  transition: transform 0.2s;
}
.gashapon-machine:hover {
  transform: scale(1.08);
}
.gashapon-machine:active {
  transform: scale(0.95);
}

.gashapon-dome {
  width: 64px;
  height: 48px;
  background: rgba(255,255,255,0.15);
  border: 2px solid rgba(255,255,255,0.25);
  border-radius: 32px 32px 8px 8px;
  position: relative;
  overflow: hidden;
  backdrop-filter: blur(2px);
}

.gashapon-ball {
  position: absolute;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.3);
  box-shadow: inset -2px -2px 4px rgba(0,0,0,0.2);
}
.gashapon-ball:nth-child(1) { top: 8px; left: 12px; }
.gashapon-ball:nth-child(2) { top: 14px; right: 10px; }
.gashapon-ball:nth-child(3) { bottom: 6px; left: 24px; }

.gashapon-ball.drop {
  animation: ballDrop 0.5s ease forwards;
}
@keyframes ballDrop {
  0% { transform: translateY(0); opacity: 1; }
  100% { transform: translateY(60px); opacity: 0; }
}

.gashapon-body {
  background: linear-gradient(180deg, #e84050, #d03040);
  border-radius: 0 0 12px 12px;
  padding: 4px 6px 6px;
  border: 2px solid #c02030;
  border-top: none;
}

.gashapon-knob-wrap {
  display: flex;
  justify-content: center;
  margin-bottom: 4px;
}
.gashapon-knob {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ddd, #999);
  border: 2px solid #888;
  display: flex;
  align-items: center;
  justify-content: center;
}
.gashapon-knob.rotating {
  animation: knobTurn 0.8s ease;
}
@keyframes knobTurn {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(720deg); }
}
.gashapon-knob-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #666;
}

.gashapon-slot {
  width: 40px;
  height: 18px;
  margin: 0 auto;
  background: #2a0a10;
  border-radius: 0 0 10px 10px;
  border: 2px solid #1a0508;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: visible;
}

.gashapon-capsule {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.3);
  position: absolute;
  box-shadow: 0 2px 8px rgba(0,0,0,0.4);
  animation: capsulePop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) forwards;
  overflow: hidden;
}
@keyframes capsulePop {
  0% { transform: translateY(0) scale(0.5); opacity: 0; }
  100% { transform: translateY(20px) scale(1.4); opacity: 1; }
}
.gashapon-capsule-line {
  position: absolute;
  top: 50%;
  left: 0; right: 0;
  height: 1px;
  background: rgba(255,255,255,0.3);
}

.gashapon-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
  animation: fadeIn 0.2s ease;
}
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }

.confetti-canvas {
  position: fixed;
  top: 0; left: 0;
  width: 100vw;
  height: 100vh;
  pointer-events: none;
  z-index: 10002;
}

.card-3d-wrap {
  perspective: 1200px;
  z-index: 10001;
  position: relative;
}
.card-3d-wrap.card-enter .card-3d {
  transform: scale(1);
  opacity: 1;
}

.card-3d {
  width: 240px;
  height: 340px;
  transform-style: preserve-3d;
  transition: transform 0.8s cubic-bezier(0.4, 0.0, 0.2, 1);
  transform: scale(0) rotateY(0deg);
  opacity: 0;
  transition: transform 0.8s cubic-bezier(0.4, 0.0, 0.2, 1), opacity 0.4s ease;
}
.card-3d-wrap.card-enter .card-3d {
  opacity: 1;
  transform: scale(1) rotateY(0deg);
}
.card-3d.card-flip {
  transform: scale(1) rotateY(180deg) !important;
}

.card-face {
  position: absolute;
  width: 100%;
  height: 100%;
  backface-visibility: hidden;
  border-radius: 16px;
  overflow: hidden;
}

.card-front {
  border: 3px solid rgba(255,255,255,0.25);
  box-shadow: 0 20px 60px rgba(0,0,0,0.5), 0 0 40px rgba(255,255,255,0.1);
  display: flex;
  align-items: center;
  justify-content: center;
}
.card-sparkle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255,255,255,0.4) 0%, transparent 70%);
  animation: sparkle 1.5s ease-in-out infinite;
}
@keyframes sparkle {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.3); opacity: 1; }
}

.card-back {
  transform: rotateY(180deg);
  border: 3px solid rgba(255,255,255,0.2);
  box-shadow: 0 20px 60px rgba(0,0,0,0.5), 0 0 40px rgba(100,150,255,0.15);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 32px 24px;
}

.card-congrats {
  color: var(--card-text-gold, #ffd700);
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 2px;
}

.card-theme-name {
  color: var(--card-text, #fff);
  font-size: 32px;
  font-weight: 800;
  text-shadow: 0 0 20px rgba(0,0,0,0.2);
  letter-spacing: 4px;
  background: linear-gradient(135deg, #ff6b6b, #4d96ff, #ffd700, #ff6b6b);
  background-size: 300% 300%;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: gradientShift 2s ease infinite;
}
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.card-stars {
  display: flex;
  gap: 8px;
  color: var(--card-star, #ffd700);
  font-size: 16px;
  animation: starPulse 1s ease-in-out infinite;
}
@keyframes starPulse {
  0%, 100% { opacity: 0.6; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.15); }
}

.gashapon-flash {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: radial-gradient(circle, rgba(255,220,100,0.25), transparent 70%);
  z-index: 99999;
  pointer-events: none;
  animation: flashIn 0.05s ease;
}
.gashapon-flash.flashout {
  animation: flashOut 0.5s ease forwards;
}
@keyframes flashIn { from { opacity: 0; } to { opacity: 1; } }
@keyframes flashOut { from { opacity: 1; } to { opacity: 0; } }
</style>
