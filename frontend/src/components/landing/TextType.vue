<template>
  <component :is="as" ref="containerRef" :class="['text-type', className]" v-bind="$attrs">
    <span class="text-type__content" :style="{ color: currentTextColor }">
      {{ displayedText }}
    </span>
    <span
      v-if="showCursor"
      ref="cursorRef"
      :class="['text-type__cursor', cursorClassName, { 'text-type__cursor--hidden': shouldHideCursor }]"
    >
      {{ cursorCharacter }}
    </span>
  </component>
</template>

<script>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { gsap } from 'gsap'

export default {
  name: 'TextType',
  props: {
    text: {
      type: [String, Array],
      required: true
    },
    as: {
      type: String,
      default: 'div'
    },
    typingSpeed: {
      type: Number,
      default: 50
    },
    initialDelay: {
      type: Number,
      default: 0
    },
    pauseDuration: {
      type: Number,
      default: 2000
    },
    deletingSpeed: {
      type: Number,
      default: 30
    },
    loop: {
      type: Boolean,
      default: true
    },
    className: {
      type: String,
      default: ''
    },
    showCursor: {
      type: Boolean,
      default: true
    },
    hideCursorWhileTyping: {
      type: Boolean,
      default: false
    },
    cursorCharacter: {
      type: String,
      default: '|'
    },
    cursorClassName: {
      type: String,
      default: ''
    },
    cursorBlinkDuration: {
      type: Number,
      default: 0.5
    },
    textColors: {
      type: Array,
      default: () => []
    },
    variableSpeed: {
      type: Object,
      default: null
    },
    startOnVisible: {
      type: Boolean,
      default: false
    },
    reverseMode: {
      type: Boolean,
      default: false
    }
  },
  setup(props) {
    const containerRef = ref(null)
    const cursorRef = ref(null)
    const displayedText = ref('')
    const currentCharIndex = ref(0)
    const isDeleting = ref(false)
    const currentTextIndex = ref(0)
    const isVisible = ref(!props.startOnVisible)
    let timeout = null
    let cursorAnimation = null

    const textArray = computed(() => 
      Array.isArray(props.text) ? props.text : [props.text]
    )

    const getRandomSpeed = () => {
      if (!props.variableSpeed) return props.typingSpeed
      const { min, max } = props.variableSpeed
      return Math.random() * (max - min) + min
    }

    const currentTextColor = computed(() => {
      if (props.textColors.length === 0) return 'inherit'
      return props.textColors[currentTextIndex.value % props.textColors.length]
    })

    const shouldHideCursor = computed(() => {
      if (!props.hideCursorWhileTyping) return false
      const currentText = textArray.value[currentTextIndex.value] || ''
      return currentCharIndex.value < currentText.length || isDeleting.value
    })

    const setupCursorAnimation = () => {
      if (props.showCursor && cursorRef.value) {
        gsap.set(cursorRef.value, { opacity: 1 })
        cursorAnimation = gsap.to(cursorRef.value, {
          opacity: 0,
          duration: props.cursorBlinkDuration,
          repeat: -1,
          yoyo: true,
          ease: 'power2.inOut'
        })
      }
    }

    const executeTypingAnimation = () => {
      const currentText = textArray.value[currentTextIndex.value]
      if (!currentText) return

      const processedText = props.reverseMode 
        ? currentText.split('').reverse().join('') 
        : currentText

      if (isDeleting.value) {
        if (displayedText.value === '') {
          isDeleting.value = false
          if (currentTextIndex.value === textArray.value.length - 1 && !props.loop) {
            return
          }
          currentTextIndex.value = (currentTextIndex.value + 1) % textArray.value.length
          currentCharIndex.value = 0
          timeout = setTimeout(executeTypingAnimation, props.pauseDuration)
        } else {
          timeout = setTimeout(() => {
            displayedText.value = displayedText.value.slice(0, -1)
            executeTypingAnimation()
          }, props.deletingSpeed)
        }
      } else {
        if (currentCharIndex.value < processedText.length) {
          timeout = setTimeout(() => {
            displayedText.value += processedText[currentCharIndex.value]
            currentCharIndex.value++
            executeTypingAnimation()
          }, props.variableSpeed ? getRandomSpeed() : props.typingSpeed)
        } else if (textArray.value.length >= 1) {
          if (!props.loop && currentTextIndex.value === textArray.value.length - 1) return
          timeout = setTimeout(() => {
            isDeleting.value = true
            executeTypingAnimation()
          }, props.pauseDuration)
        }
      }
    }

    const startTyping = () => {
      if (currentCharIndex.value === 0 && !isDeleting.value && displayedText.value === '') {
        timeout = setTimeout(executeTypingAnimation, props.initialDelay)
      } else {
        executeTypingAnimation()
      }
    }

    onMounted(() => {
      setupCursorAnimation()

      if (props.startOnVisible && containerRef.value) {
        const observer = new IntersectionObserver(
          entries => {
            entries.forEach(entry => {
              if (entry.isIntersecting) {
                isVisible.value = true
                startTyping()
                observer.disconnect()
              }
            })
          },
          { threshold: 0.1 }
        )
        observer.observe(containerRef.value)
      } else {
        startTyping()
      }
    })

    onUnmounted(() => {
      if (timeout) clearTimeout(timeout)
      if (cursorAnimation) cursorAnimation.kill()
    })

    return {
      containerRef,
      cursorRef,
      displayedText,
      currentTextColor,
      shouldHideCursor
    }
  }
}
</script>

<style scoped>
.text-type {
  display: inline-block;
  white-space: pre-wrap;
}

.text-type__content {
  display: inline;
}

.text-type__cursor {
  margin-left: 0.25rem;
  display: inline-block;
  opacity: 1;
}

.text-type__cursor--hidden {
  display: none;
}
</style>
