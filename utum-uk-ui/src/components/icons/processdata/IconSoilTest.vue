<template>
  <svg
    xmlns="http://www.w3.org/2000/svg"
    viewBox="0 0 24 24"
    width="1em"
    height="1em"
    fill="none"
    stroke="currentColor"
    stroke-width="1.5"
    stroke-linecap="round"
    stroke-linejoin="round"
  >
    <!-- 左侧土层容器 -->
    <rect x="2" y="5" width="10" height="14" rx="1" />
    <!-- 土层分界线 -->
    <line x1="2" y1="10" x2="12" y2="10" />
    <line x1="2" y1="14" x2="12" y2="14" />
    
    <!-- 土层内部斜线花纹（表示不同土质） -->
    <line x1="4" y1="7" x2="6" y2="9" />
    <line x1="8" y1="7" x2="10" y2="9" />
    <circle cx="5" cy="12" r="0.5" fill="currentColor" stroke="none" />
    <circle cx="9" cy="12" r="0.5" fill="currentColor" stroke="none" />
    <line x1="4" y1="16" x2="10" y2="16" stroke-dasharray="1 2" />
    <line x1="4" y1="18" x2="10" y2="18" stroke-dasharray="1 2" />

    <!-- 右侧试验烧瓶 -->
    <path d="M 17 5 L 21 5" />
    <path d="M 19 5 L 19 9 L 14 17 A 1 1 0 0 0 15 18.5 L 23 18.5 A 1 1 0 0 0 24 17 L 19 9" />
    <!-- 烧瓶内的液面 -->
    <line x1="15.5" y1="14.5" x2="22.5" y2="14.5" stroke-width="1" />
  </svg>
</template>
