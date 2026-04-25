<template>
  <figure
    ref="cardRef"
    class="tilted-card-figure"
    :style="{
      height: containerHeight,
      width: containerWidth
    }"
    @mousemove="handleMouse"
    @mouseenter="handleMouseEnter"
    @mouseleave="handleMouseLeave"
  >
    <div
      v-if="showMobileWarning"
      class="tilted-card-mobile-alert"
    >
      此效果在移动端未优化，请在桌面端查看
    </div>

    <div
      ref="innerRef"
      class="tilted-card-inner"
      :style="{
        width: imageWidth,
        height: imageHeight
      }"
    >
      <img
        :src="imageSrc"
        :alt="altText"
        class="tilted-card-img"
        :style="{
          width: imageWidth,
          height: imageHeight
        }"
      />

      <div
        v-if="displayOverlayContent && overlayContent"
        class="tilted-card-overlay"
      >
        <slot name="overlay">{{ overlayContent }}</slot>
      </div>
    </div>

    <div
      v-if="showTooltip"
      ref="captionRef"
      class="tilted-card-caption"
    >
      {{ captionText }}
    </div>
  </figure>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import gsap from 'gsap'

export default {
  name: 'TiltedCard',
  props: {
    imageSrc: {
      type: String,
      required: true
    },
    altText: {
      type: String,
      default: 'Tilted card image'
    },
    captionText: {
      type: String,
      default: ''
    },
    containerHeight: {
      type: String,
      default: '300px'
    },
    containerWidth: {
      type: String,
      default: '100%'
    },
    imageHeight: {
      type: String,
      default: '300px'
    },
    imageWidth: {
      type: String,
      default: '300px'
    },
    scaleOnHover: {
      type: Number,
      default: 1.1
    },
    rotateAmplitude: {
      type: Number,
      default: 14
    },
    showMobileWarning: {
      type: Boolean,
      default: true
    },
    showTooltip: {
      type: Boolean,
      default: true
    },
    displayOverlayContent: {
      type: Boolean,
      default: false
    },
    overlayContent: {
      type: [String, Object],
      default: null
    }
  },
  setup(props) {
    const cardRef = ref(null)
    const innerRef = ref(null)
    const captionRef = ref(null)

    let lastY = 0
    let animationTimeline = null

    const handleMouse = (e) => {
      if (!cardRef.value || !innerRef.value) return

      const rect = cardRef.value.getBoundingClientRect()
      const offsetX = e.clientX - rect.left - rect.width / 2
      const offsetY = e.clientY - rect.top - rect.height / 2

      const rotationX = (offsetY / (rect.height / 2)) * -props.rotateAmplitude
      const rotationY = (offsetX / (rect.width / 2)) * props.rotateAmplitude

      gsap.to(innerRef.value, {
        rotateX: rotationX,
        rotateY: rotationY,
        duration: 0.3,
        ease: 'power2.out'
      })

      if (captionRef.value && props.showTooltip) {
        const x = e.clientX - rect.left
        const y = e.clientY - rect.top
        const velocityY = offsetY - lastY

        gsap.to(captionRef.value, {
          x: x,
          y: y,
          rotate: -velocityY * 0.6,
          duration: 0.2,
          ease: 'power2.out'
        })

        lastY = offsetY
      }
    }

    const handleMouseEnter = () => {
      if (innerRef.value) {
        gsap.to(innerRef.value, {
          scale: props.scaleOnHover,
          duration: 0.4,
          ease: 'power2.out'
        })
      }

      if (captionRef.value && props.showTooltip) {
        gsap.to(captionRef.value, {
          opacity: 1,
          duration: 0.3,
          ease: 'power2.out'
        })
      }
    }

    const handleMouseLeave = () => {
      if (innerRef.value) {
        gsap.to(innerRef.value, {
          scale: 1,
          rotateX: 0,
          rotateY: 0,
          duration: 0.5,
          ease: 'power2.out'
        })
      }

      if (captionRef.value && props.showTooltip) {
        gsap.to(captionRef.value, {
          opacity: 0,
          rotate: 0,
          duration: 0.3,
          ease: 'power2.out'
        })
      }

      lastY = 0
    }

    return {
      cardRef,
      innerRef,
      captionRef,
      handleMouse,
      handleMouseEnter,
      handleMouseLeave
    }
  }
}
</script>

<style scoped>
.tilted-card-figure {
  position: relative;
  width: 100%;
  height: 100%;
  perspective: 800px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: 0;
}

.tilted-card-mobile-alert {
  position: absolute;
  top: 1rem;
  text-align: center;
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.7);
  display: none;
}

@media (max-width: 640px) {
  .tilted-card-mobile-alert {
    display: block;
  }
  .tilted-card-caption {
    display: none;
  }
}

.tilted-card-inner {
  position: relative;
  transform-style: preserve-3d;
  transition: transform 0.1s ease-out;
}

.tilted-card-img {
  position: absolute;
  top: 0;
  left: 0;
  object-fit: cover;
  border-radius: 15px;
  will-change: transform;
  transform: translateZ(0);
}

.tilted-card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  will-change: transform;
  transform: translateZ(30px);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 15px;
  background: rgba(0, 0, 0, 0.5);
}

.tilted-card-caption {
  pointer-events: none;
  position: absolute;
  left: 0;
  top: 0;
  border-radius: 4px;
  background-color: #fff;
  padding: 4px 10px;
  font-size: 10px;
  color: #2d2d2d;
  opacity: 0;
  z-index: 3;
  white-space: nowrap;
}
</style>
