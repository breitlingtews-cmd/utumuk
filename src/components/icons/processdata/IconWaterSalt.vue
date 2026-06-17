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
    <!-- 底部双层水波纹，表示溶解介质 -->
    <path d="M 2 18 Q 5 16 8 18 T 14 18 T 20 18 L 22 18" />
    <path d="M 2 21 Q 5 19 8 21 T 14 21 T 20 21 L 22 21" stroke-opacity="0.6" />
    
    <!-- 中间主盐晶体 (等轴测立方体) -->
    <path d="M 12 3 L 17 5.5 L 17 10.5 L 12 13 L 7 10.5 L 7 5.5 Z" />
    <path d="M 12 8 L 7 5.5" />
    <path d="M 12 8 L 17 5.5" />
    <path d="M 12 8 L 12 13" />
    
    <!-- 旁边两个正在溶解变小的副晶体 (菱形) -->
    <path d="M 6 12 L 9 14 L 6 16 L 3 14 Z" />
    <path d="M 18 11 L 21 13 L 18 15 L 15 13 Z" />
  </svg>
</template>
