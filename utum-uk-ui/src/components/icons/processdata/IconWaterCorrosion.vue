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
    <!-- 下落的水滴 -->
    <path d="M 12 3 C 12 3 8 8 8 11 A 4 4 0 0 0 16 11 C 16 8 12 3 12 3 Z" />
    
    <!-- 被水滴腐蚀凹陷的底板 -->
    <path d="M 4 20 L 9 20 C 10 20 10 17 12 17 C 14 17 14 20 15 20 L 20 20" />
    
    <!-- 腐蚀产生的微小气泡 -->
    <circle cx="11" cy="15" r="0.5" fill="currentColor" stroke="none" />
    <circle cx="13.5" cy="14" r="0.5" fill="currentColor" stroke="none" />
    <circle cx="10" cy="13" r="0.4" fill="currentColor" stroke="none" />
    
    <!-- 腐蚀反应放射线 -->
    <path d="M 8 18 L 6 16" stroke-width="1.2" />
    <path d="M 16 18 L 18 16" stroke-width="1.2" />
  </svg>
</template>
