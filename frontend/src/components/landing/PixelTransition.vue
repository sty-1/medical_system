<template>
  <div
    ref="containerRef"
    class="pixelated-image-card"
    :class="className"
    :style="mergedStyle"
    @mouseenter="!isTouchDevice ? handleEnter : undefined"
    @mouseleave="!isTouchDevice ? handleLeave : undefined"
    @click="isTouchDevice ? handleClick : undefined"
    @focus="!isTouchDevice ? handleEnter : undefined"
    @blur="!isTouchDevice ? handleLeave : undefined"
    tabindex="0"
  >
    <div class="pixelated-image-card__aspect" :style="{ paddingTop: aspectRatio }" />
    <div class="pixelated-image-card__default" :aria-hidden="isActive">
      <slot name="firstContent">
        <img
          v-if="firstImage"
          :src="firstImage"
          :alt="alt"
          style="width: 100%; height: 100%; object-fit: cover"
        />
      </slot>
    </div>
    <div class="pixelated-image-card__active" ref="activeRef" :aria-hidden="!isActive">
      <slot name="secondContent">
        <div class="default-second-content">
          <p class="second-text">{{ secondText }}</p>
        </div>
      </slot>
    </div>
    <div class="pixelated-image-card__pixels" ref="pixelGridRef" />
  </div>
</template>

<script>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { gsap } from 'gsap'

export default {
  name: 'PixelTransition',
  props: {
    firstImage: {
      type: String,
      default: ''
    },
    secondText: {
      type: String,
      default: 'Hello!'
    },
    alt: {
      type: String,
      default: 'pixel transition content'
    },
    gridSize: {
      type: Number,
      default: 7
    },
    pixelColor: {
      type: String,
      default: '#ffffff'
    },
    animationStepDuration: {
      type: Number,
      default: 0.3
    },
    aspectRatio: {
      type: String,
      default: '100%'
    },
    once: {
      type: Boolean,
      default: false
    },
    className: {
      type: String,
      default: ''
    },
    style: {
      type: Object,
      default: () => ({})
    }
  },
  setup(props) {
    const containerRef = ref(null)
    const pixelGridRef = ref(null)
    const activeRef = ref(null)
    const isActive = ref(false)
    let delayedCallRef = null

    const isTouchDevice =
      'ontouchstart' in window || navigator.maxTouchPoints > 0 || window.matchMedia('(pointer: coarse)').matches

    const mergedStyle = computed(() => ({
      ...props.style
    }))

    const createPixelGrid = () => {
      const pixelGridEl = pixelGridRef.value
      if (!pixelGridEl) return

      pixelGridEl.innerHTML = ''

      for (let row = 0; row < props.gridSize; row++) {
        for (let col = 0; col < props.gridSize; col++) {
          const pixel = document.createElement('div')
          pixel.classList.add('pixelated-image-card__pixel')
          pixel.style.backgroundColor = props.pixelColor

          const size = 100 / props.gridSize
          pixel.style.width = `${size}%`
          pixel.style.height = `${size}%`
          pixel.style.left = `${col * size}%`
          pixel.style.top = `${row * size}%`
          pixelGridEl.appendChild(pixel)
        }
      }
    }

    const animatePixels = (activate) => {
      isActive.value = activate

      const pixelGridEl = pixelGridRef.value
      const activeEl = activeRef.value
      if (!pixelGridEl || !activeEl) return

      const pixels = pixelGridEl.querySelectorAll('.pixelated-image-card__pixel')
      if (!pixels.length) return

      gsap.killTweensOf(pixels)
      if (delayedCallRef) {
        delayedCallRef.kill()
      }

      gsap.set(pixels, { display: 'none' })

      const totalPixels = pixels.length
      const staggerDuration = props.animationStepDuration / totalPixels

      gsap.to(pixels, {
        display: 'block',
        duration: 0,
        stagger: {
          each: staggerDuration,
          from: 'random'
        }
      })

      delayedCallRef = gsap.delayedCall(props.animationStepDuration, () => {
        activeEl.style.display = activate ? 'block' : 'none'
        activeEl.style.pointerEvents = activate ? 'none' : ''
      })

      gsap.to(pixels, {
        display: 'none',
        duration: 0,
        delay: props.animationStepDuration,
        stagger: {
          each: staggerDuration,
          from: 'random'
        }
      })
    }

    const handleEnter = () => {
      if (!isActive.value) animatePixels(true)
    }
    const handleLeave = () => {
      if (isActive.value && !props.once) animatePixels(false)
    }
    const handleClick = () => {
      if (!isActive.value) animatePixels(true)
      else if (isActive.value && !props.once) animatePixels(false)
    }

    onMounted(() => {
      createPixelGrid()
    })

    watch(() => [props.gridSize, props.pixelColor], () => {
      createPixelGrid()
    })

    onUnmounted(() => {
      if (delayedCallRef) {
        delayedCallRef.kill()
      }
    })

    return {
      containerRef,
      pixelGridRef,
      activeRef,
      isActive,
      isTouchDevice,
      mergedStyle,
      handleEnter,
      handleLeave,
      handleClick
    }
  }
}
</script>

<style scoped>
.pixelated-image-card {
  background-color: #222;
  color: var(--color-primary, #fff);
  border-radius: 15px;
  border: 2px solid #fff;
  width: 300px;
  max-width: 100%;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.pixelated-image-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.3);
}

.pixelated-image-card__aspect {
  width: 100%;
}

.pixelated-image-card__default,
.pixelated-image-card__active,
.pixelated-image-card__pixels {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
}

.pixelated-image-card__default {
  z-index: 1;
}

.pixelated-image-card__active {
  z-index: 2;
  display: none;
}

.pixelated-image-card__pixels {
  pointer-events: none;
  position: absolute;
  z-index: 3;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.pixelated-image-card__pixel {
  display: none;
  position: absolute;
}

.default-second-content {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.second-text {
  font-weight: 900;
  font-size: 1.5rem;
  color: #ffffff;
  text-align: center;
  padding: 10px;
}
</style>
