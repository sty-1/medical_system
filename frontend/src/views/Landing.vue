<template>
  <div class="landing-page" ref="landingRef">
    <section class="hero-section" ref="section1">
      <div class="hero-bg">
        <FloatingLines
          :linesGradient="['#2e8b57', '#3cb371', '#90EE90', '#98FB98']"
          :enabledWaves="['top', 'middle', 'bottom']"
          :lineCount="[8, 12, 16]"
          :lineDistance="[6, 5, 4]"
          :animationSpeed="0.8"
          :interactive="true"
          :bendRadius="4.0"
          :bendStrength="-0.3"
          :parallax="true"
          :parallaxStrength="0.15"
          mixBlendMode="screen"
        />
      </div>
      <div class="hero-login">
        <el-button type="default" size="default" round class="login-btn" @click="goToLogin">
          登录
        </el-button>
      </div>
      <div class="hero-content">
        <h1 class="hero-title">
          <TextType
            :text="['数字医疗系统', 'Digital Medical System']"
            as="span"
            class="title-line"
            :typingSpeed="100"
            :deletingSpeed="50"
            :pauseDuration="2000"
            :textColors="['#ffffff', '#90EE90']"
            :showCursor="true"
            cursorCharacter="|"
            :cursorBlinkDuration="0.6"
          />
        </h1>
        <div class="hero-description">
          <TextType
            :text="['智慧医疗，健康未来', '我们致力于为您提供全方位的数字化医疗服务体验', '专业团队，用心守护您的健康']"
            as="p"
            class="description-text"
            :typingSpeed="60"
            :deletingSpeed="40"
            :pauseDuration="2500"
            :textColors="['rgba(255,255,255,0.9)', 'rgba(144,238,144,0.9)', 'rgba(255,255,255,0.8)']"
            :showCursor="true"
            cursorCharacter="_"
            :cursorBlinkDuration="0.5"
          />
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="large" round class="start-btn" @click="scrollToSection('section2')">
            开始探索
            <el-icon class="btn-icon"><ArrowDown /></el-icon>
          </el-button>
        </div>
      </div>
      <div class="scroll-indicator" @click="scrollToSection('section2')">
        <div class="mouse">
          <div class="wheel"></div>
        </div>
        <span>向下滚动</span>
      </div>
    </section>

    <section class="features-section" ref="section2">
      <div class="section-header">
        <h2 class="section-title">
          <TextType
            text="功能模块"
            as="span"
            :typingSpeed="80"
            :loop="false"
            :showCursor="false"
            :startOnVisible="true"
          />
        </h2>
        <p class="section-subtitle">全方位医疗服务，守护您的健康</p>
      </div>
      <div class="gallery-container">
        <CircularGallery
          :items="galleryItems"
          :bend="3"
          textColor="#ffffff"
          :borderRadius="0.08"
          :scrollSpeed="2"
          :scrollEase="0.03"
        />
      </div>
      <div class="features-grid">
        <div 
          v-for="(feature, index) in features" 
          :key="index"
          class="feature-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @mouseenter="handleFeatureHover(index, true)"
          @mouseleave="handleFeatureHover(index, false)"
        >
          <div class="feature-icon">
            <el-icon :size="32"><component :is="feature.icon" /></el-icon>
          </div>
          <h3 class="feature-title">{{ feature.title }}</h3>
          <p class="feature-desc">{{ feature.description }}</p>
        </div>
      </div>
    </section>

    <section class="team-section" ref="section3">
      <div class="section-header">
        <h2 class="section-title">
          <TextType
            text="团队成员"
            as="span"
            :typingSpeed="80"
            :loop="false"
            :showCursor="false"
            :startOnVisible="true"
          />
        </h2>
        <p class="section-subtitle">专业团队，用心服务</p>
      </div>
      <div class="team-grid">
        <div 
          v-for="(member, index) in teamMembers" 
          :key="index"
          class="team-card"
          :style="{ animationDelay: `${index * 0.15}s` }"
        >
          <TiltedCard
            :imageSrc="member.avatar"
            :altText="member.name"
            :captionText="member.name"
            containerHeight="350px"
            containerWidth="100%"
            imageHeight="280px"
            imageWidth="280px"
            :rotateAmplitude="12"
            :scaleOnHover="1.15"
            :showMobileWarning="false"
            :showTooltip="true"
            :displayOverlayContent="true"
          >
            <template #overlay>
              <p class="tilted-card-demo-text">{{ member.name }}</p>
            </template>
          </TiltedCard>
          <div class="member-info">
            <h4 class="member-name">{{ member.name }}</h4>
          </div>
        </div>
      </div>
    </section>

    <footer class="landing-footer">
      <div class="footer-content">
        <div class="footer-logo">
          <span>数字医疗系统</span>
        </div>
        <p class="footer-text">© 2026 Digital Medical System. All rights reserved.</p>
      </div>
    </footer>

    <div class="scroll-progress" :style="{ height: scrollProgress + '%' }"></div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ArrowDown, 
  User, 
  Calendar, 
  ChatDotRound, 
  Document, 
  User as MedicineBox,
  DataAnalysis,
  Monitor,
  Setting
} from '@element-plus/icons-vue'
import FloatingLines from '@/components/landing/FloatingLines.vue'
import CircularGallery from '@/components/landing/CircularGallery.vue'
import PixelTransition from '@/components/landing/PixelTransition.vue'
import TextType from '@/components/landing/TextType.vue'
import TiltedCard from '@/components/landing/TiltedCard.vue'

export default {
  name: 'Landing',
  components: {
    FloatingLines,
    CircularGallery,
    PixelTransition,
    TextType,
    TiltedCard,
    ArrowDown,
    User,
    Calendar,
    ChatDotRound,
    Document,
    MedicineBox,
    DataAnalysis,
    Monitor,
    Setting
  },
  setup() {
    const router = useRouter()
    const landingRef = ref(null)
    const section1 = ref(null)
    const section2 = ref(null)
    const section3 = ref(null)
    const scrollProgress = ref(0)

    const galleryItems = [
      { image: 'https://picsum.photos/seed/doc1/800/600', text: '医生管理' },
      { image: 'https://picsum.photos/seed/app1/800/600', text: '预约挂号' },
      { image: 'https://picsum.photos/seed/cons1/800/600', text: '在线问诊' },
      { image: 'https://picsum.photos/seed/record1/800/600', text: '病历管理' },
      { image: 'https://picsum.photos/seed/med1/800/600', text: '药品管理' },
      { image: 'https://picsum.photos/seed/stat1/800/600', text: '数据统计' },
      { image: 'https://picsum.photos/seed/ai1/800/600', text: 'AI问诊' },
      { image: 'https://picsum.photos/seed/pres1/800/600', text: '处方管理' }
    ]

    const features = [
      {
        icon: 'User',
        title: '患者服务',
        description: '便捷的预约挂号、在线问诊服务'
      },
      {
        icon: 'Calendar',
        title: '预约管理',
        description: '智能排班，高效预约管理'
      },
      {
        icon: 'ChatDotRound',
        title: '在线问诊',
        description: '随时随地，专业医生在线解答'
      },
      {
        icon: 'Document',
        title: '病历管理',
        description: '电子病历，安全便捷存储'
      },
      {
        icon: 'MedicineBox',
        title: '药品管理',
        description: '药品库存，智能预警提醒'
      },
      {
        icon: 'DataAnalysis',
        title: '数据统计',
        description: '可视化报表，决策支持'
      }
    ]

    const teamMembers = [
      {
        name: '张三',
        avatar: 'https://picsum.photos/seed/team1/400/500'
      },
      {
        name: '李四',
        avatar: 'https://picsum.photos/seed/team2/400/500'
      },
      {
        name: '王五',
        avatar: 'https://picsum.photos/seed/team3/400/500'
      },
      {
        name: '赵六',
        avatar: 'https://picsum.photos/seed/team4/400/500'
      }
    ]

    const scrollToSection = (sectionRef) => {
      const targetSection = sectionRef === 'section2' ? section2.value : section3.value
      if (targetSection) {
        targetSection.scrollIntoView({ behavior: 'smooth' })
      }
    }

    const goToLogin = () => {
      router.push('/login')
    }

    const handleFeatureHover = (index, isHovering) => {
      const cards = document.querySelectorAll('.feature-card')
      if (cards[index]) {
        if (isHovering) {
          cards[index].style.transform = 'translateY(-10px) scale(1.02)'
        } else {
          cards[index].style.transform = ''
        }
      }
    }

    const handleScroll = () => {
      const scrollTop = window.pageYOffset || document.documentElement.scrollTop
      const scrollHeight = document.documentElement.scrollHeight - window.innerHeight
      scrollProgress.value = (scrollTop / scrollHeight) * 100
    }

    onMounted(() => {
      window.addEventListener('scroll', handleScroll)
    })

    onUnmounted(() => {
      window.removeEventListener('scroll', handleScroll)
    })

    return {
      landingRef,
      section1,
      section2,
      section3,
      scrollProgress,
      galleryItems,
      features,
      teamMembers,
      scrollToSection,
      goToLogin,
      handleFeatureHover
    }
  }
}
</script>

<style scoped>
.landing-page {
  width: 100%;
  overflow-x: hidden;
  background: linear-gradient(180deg, #0a0a0a 0%, #1a1a2e 50%, #0a0a0a 100%);
}

.hero-section {
  height: 100vh;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.hero-content {
  position: relative;
  z-index: 10;
  text-align: center;
  padding: 0 20px;
}

.hero-title {
  margin-bottom: 30px;
}

.title-line {
  display: inline-block;
  font-size: 64px;
  font-weight: 800;
  background: linear-gradient(135deg, #ffffff 0%, #90EE90 50%, #ffffff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 6px;
  text-shadow: 0 0 60px rgba(144, 238, 144, 0.4);
  min-height: 80px;
}

.hero-description {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.8);
  max-width: 700px;
  margin: 0 auto 50px;
  line-height: 1.8;
  min-height: 30px;
}

.description-text {
  font-size: 20px;
  line-height: 1.8;
}

.hero-actions {
  margin-bottom: 20px;
}

.start-btn {
  padding: 18px 56px;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  border: none;
  box-shadow: 0 10px 40px rgba(46, 139, 87, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.start-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 15px 50px rgba(46, 139, 87, 0.5);
}

.btn-icon {
  margin-left: 8px;
  animation: bounce 1.5s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(5px); }
}

.hero-login {
  position: fixed;
  top: 30px;
  right: 30px;
  z-index: 100;
}

.login-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: #2e8b57;
  color: #90EE90;
}

.scroll-indicator {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  z-index: 10;
}

.mouse {
  width: 26px;
  height: 40px;
  border: 2px solid rgba(255, 255, 255, 0.5);
  border-radius: 13px;
  position: relative;
  margin-bottom: 10px;
}

.wheel {
  width: 4px;
  height: 8px;
  background: #2e8b57;
  border-radius: 2px;
  position: absolute;
  top: 8px;
  left: 50%;
  transform: translateX(-50%);
  animation: scroll 1.5s ease-in-out infinite;
}

@keyframes scroll {
  0% { opacity: 1; top: 8px; }
  100% { opacity: 0; top: 20px; }
}

.scroll-indicator span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  letter-spacing: 2px;
}

.features-section {
  min-height: 100vh;
  padding: 100px 20px;
  position: relative;
}

.section-header {
  text-align: center;
  margin-bottom: 60px;
}

.section-title {
  font-size: 42px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 15px;
  background: linear-gradient(135deg, #ffffff 0%, #90EE90 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.section-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.6);
}

.gallery-container {
  height: 400px;
  margin-bottom: 60px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 30px;
  max-width: 1200px;
  margin: 0 auto;
}

.feature-card {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  padding: 40px 30px;
  text-align: center;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
  animation: fadeInUp 0.6s ease-out forwards;
  opacity: 0;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.feature-card:hover {
  background: rgba(46, 139, 87, 0.15);
  border-color: rgba(46, 139, 87, 0.5);
  box-shadow: 0 20px 60px rgba(46, 139, 87, 0.2);
}

.feature-icon {
  width: 70px;
  height: 70px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.feature-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.feature-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.6;
}

.team-section {
  min-height: 100vh;
  padding: 100px 20px;
  background: linear-gradient(180deg, transparent 0%, rgba(46, 139, 87, 0.05) 50%, transparent 100%);
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
  max-width: 1400px;
  margin: 0 auto;
}

.team-card {
  animation: fadeInUp 0.6s ease-out forwards;
  opacity: 0;
}

.member-info {
  text-align: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 0 0 20px 20px;
  margin-top: -5px;
}

.member-name {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.tilted-card-demo-text {
  font-size: 18px;
  font-weight: 700;
  color: #ffffff;
  text-align: center;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.5);
}

.landing-footer {
  padding: 40px 20px;
  background: rgba(0, 0, 0, 0.3);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-content {
  text-align: center;
}

.footer-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 15px;
  color: #fff;
  font-size: 20px;
  font-weight: 600;
}

.footer-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

.scroll-progress {
  position: fixed;
  top: 0;
  left: 0;
  width: 3px;
  background: linear-gradient(180deg, #2e8b57 0%, #3cb371 100%);
  z-index: 1000;
  transition: height 0.1s ease;
}

@media (max-width: 1200px) {
  .team-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 30px;
  }
}

@media (max-width: 768px) {
  .title-line {
    font-size: 36px;
    letter-spacing: 2px;
  }
  
  .hero-description {
    font-size: 16px;
    padding: 0 20px;
  }
  
  .description-text {
    font-size: 16px;
  }
  
  .hero-login {
    top: 20px;
    right: 20px;
  }
  
  .section-title {
    font-size: 32px;
  }
  
  .team-grid {
    grid-template-columns: 1fr;
    gap: 40px;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .gallery-container {
    height: 300px;
  }
}
</style>
