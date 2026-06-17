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
    <!-- 上方压力加载锥与力箭头 -->
    <path d="M 12 1.5 L 12 4.5" />
    <path d="M 12 9.5 L 9 4.5 L 15 4.5 Z" />
    
    <!-- 下方反力加载锥与力箭头 -->
    <path d="M 12 22.5 L 12 19.5" />
    <path d="M 12 14.5 L 9 19.5 L 15 19.5 Z" />
    
    <!-- 中间不规则岩石块 -->
    <path d="M 6 10 L 11 9.5 L 16 9.5 L 18 11.5 L 17 14 L 12 14.5 L 7 14 L 5 12 Z" />
    
    <!-- 岩石受力破裂线（折线） -->
    <path d="M 12 9.5 L 11.5 11 L 13 13 L 12 14.5" stroke-width="1" />
  </svg>
</template>
