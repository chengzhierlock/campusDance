<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'

onLaunch(() => {
  const userStore = useUserStore()
  userStore.initUser()
  console.log('CampusDance App Launch')
})
</script>

<style>
/* ============================================
   CampusDance 设计系统 - 明亮清新校园风
   ============================================ */

/* 色彩变量 */
:root {
  /* 主色调 - 活力橙 */
  --color-primary: #FF6B35;
  --color-accent: #4A90E2;
  --color-secondary: #50C878;
  --color-warning: #FFB800;
  
  /* 背景色 - 明亮 */
  --bg-primary: #F8F9FA;
  --bg-secondary: #FFFFFF;
  --bg-tertiary: #F0F2F5;
  
  /* 文本色 - 深灰 */
  --text-primary: #333333;
  --text-secondary: #666666;
  --text-tertiary: #999999;
  --text-disabled: #CCCCCC;
  
  /* 舞种配色 - 明亮 */
  --dance-hiphop: #E85D04;
  --dance-jazz: #E83E8C;
  --dance-breaking: #0096C7;
  --dance-popping: #9D4EDD;
  --dance-locking: #FFB703;
  --dance-urban: #06D6A0;
  
  /* 间距 */
  --space-xs: 8rpx;
  --space-sm: 16rpx;
  --space-md: 24rpx;
  --space-lg: 32rpx;
  --space-xl: 48rpx;
  --space-xxl: 64rpx;
  
  /* 圆角 */
  --radius-sm: 12rpx;
  --radius-md: 16rpx;
  --radius-lg: 24rpx;
  --radius-xl: 32rpx;
}

/* 全局基础 */
page {
  font-family: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  background-color: var(--bg-primary);
  color: var(--text-primary);
  font-size: 28rpx;
  line-height: 1.6;
}

/* 页面背景 - 明亮渐变 */
page {
  background: linear-gradient(180deg, #F8F9FA 0%, #FFFFFF 100%);
}

/* 微信小程序不支持 * 选择器，使用具体元素替代 */
page, view, text, image, button, input, textarea, scroll-view {
  box-sizing: border-box;
}

/* 容器 */
.container {
  min-height: 100vh;
  background: linear-gradient(180deg, var(--bg-primary) 0%, var(--bg-secondary) 100%);
  padding: var(--space-lg);
}

/* 页面容器 - 明亮 */
.page-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8F9FA 0%, #FFFFFF 100%);
  padding: 48rpx 32rpx;
  padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}

/* ============================================
   按钮组件
   ============================================ */

/* 主按钮 - 活力橙 */
.btn-primary {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: var(--radius-md);
  padding: 28rpx 48rpx;
  font-size: 32rpx;
  font-weight: 700;
  color: #FFFFFF;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 53, 0.3);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.btn-primary:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 12rpx rgba(255, 107, 53, 0.2);
}

/* 次按钮 - 描边 */
.btn-secondary {
  background: #FFFFFF;
  border: 2rpx solid #FF6B35;
  border-radius: var(--radius-md);
  padding: 28rpx 48rpx;
  font-size: 32rpx;
  font-weight: 600;
  color: #FF6B35;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 幽灵按钮 - 浅灰 */
.btn-ghost {
  background: #F0F2F5;
  border-radius: var(--radius-md);
  border: none;
  padding: 24rpx 40rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
}

/* ============================================
   卡片组件
   ============================================ */

/* 标准卡片 - 明亮白底 */
.card {
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-md);
  border: none;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

/* 高亮卡片 - 浅色渐变 */
.card-highlight {
  background: linear-gradient(135deg, #FFF5F2 0%, #FFFFFF 100%);
  border: 2rpx solid rgba(255, 107, 53, 0.2);
  box-shadow: 0 4rpx 20rpx rgba(255, 107, 53, 0.1);
}

/* ============================================
   标签组件
   ============================================ */

.tag {
  display: inline-flex;
  align-items: center;
  padding: 12rpx 24rpx;
  border-radius: var(--radius-sm);
  font-size: 22rpx;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 2rpx;
}

.tag-primary {
  background: rgba(255, 107, 53, 0.15);
  color: #FF6B35;
}

.tag-accent {
  background: rgba(74, 144, 226, 0.15);
  color: #4A90E2;
}

/* 舞种标签 - 明亮 */
.tag-hiphop { background: rgba(232, 93, 4, 0.15); color: #E85D04; }
.tag-jazz { background: rgba(232, 62, 140, 0.15); color: #E83E8C; }
.tag-breaking { background: rgba(0, 150, 199, 0.15); color: #0096C7; }
.tag-popping { background: rgba(157, 78, 221, 0.15); color: #9D4EDD; }
.tag-locking { background: rgba(255, 183, 3, 0.15); color: #FFB703; }
.tag-urban { background: rgba(6, 214, 160, 0.15); color: #06D6A0; }

/* ============================================
   排版
   ============================================ */

/* 标题层级 */
.heading-1 {
  font-size: 48rpx;
  font-weight: 800;
  line-height: 1.2;
  color: var(--text-primary);
}

.heading-2 {
  font-size: 40rpx;
  font-weight: 700;
  line-height: 1.3;
  color: var(--text-primary);
}

.heading-3 {
  font-size: 36rpx;
  font-weight: 700;
  line-height: 1.4;
  color: var(--text-primary);
}

.heading-4 {
  font-size: 32rpx;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text-primary);
}

/* 正文 */
.text-body {
  font-size: 28rpx;
  font-weight: 400;
  line-height: 1.6;
  color: var(--text-secondary);
}

.text-caption {
  font-size: 24rpx;
  font-weight: 400;
  line-height: 1.5;
  color: var(--text-tertiary);
}

/* 渐变文字 - 橙蓝渐变 */
.text-gradient {
  background: linear-gradient(135deg, #FF6B35 0%, #4A90E2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* ============================================
   特殊效果 - 明亮风格
   ============================================ */

/* 柔和阴影 */
.soft-shadow {
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

/* 橙色边框 */
.orange-border {
  border: 2rpx solid #FF6B35;
  box-shadow: 0 0 20rpx rgba(255, 107, 53, 0.15);
}

/* 卡片悬浮效果 */
.card-hover {
  background: #FFFFFF;
  border: 1rpx solid rgba(0, 0, 0, 0.05);
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

/* ============================================
   工具类
   ============================================ */

.flex { display: flex; }
.flex-col { flex-direction: column; }
.items-center { align-items: center; }
.justify-center { justify-content: center; }
.justify-between { justify-content: space-between; }
.gap-sm { gap: var(--space-sm); }
.gap-md { gap: var(--space-md); }
.gap-lg { gap: var(--space-lg); }

.text-center { text-align: center; }
.text-left { text-align: left; }
.text-right { text-align: right; }

.w-full { width: 100%; }
.h-full { height: 100%; }

/* 安全区域 */
.safe-area-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

/* 省略号 */
.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 多行省略 */
.ellipsis-2 {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 重置按钮 */
button {
  margin: 0;
  padding: 0;
  background: none;
  border: none;
  font-size: inherit;
  line-height: inherit;
}

button::after {
  border: none;
}
</style>
