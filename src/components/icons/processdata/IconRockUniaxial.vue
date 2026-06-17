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
    <!-- 顶部压缩施力箭头 -->
    <path d="M 12 2 L 12 11" />
    <path d="M 9 8 L 12 11 L 15 8" />
    
    <!-- 岩芯圆柱体 -->
    <ellipse cx="12" cy="12" rx="6" ry="2" />
    <path d="M 6 12 L 6 20" />
    <path d="M 18 12 L 18 20" />
    <path d="M 6 20 A 6 2 0 0 0 18 20" />
    
    <!-- 受压应变示意线 (两侧微小的向外微凸弧线或者断裂纹) -->
    <path d="M 12 14 L 12 18" stroke-dasharray="1 2" />
  </svg>
</template>
