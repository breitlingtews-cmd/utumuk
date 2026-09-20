<template>
  <view class="uni-file-picker__container">
    <!-- 遍历 imageOrVideoPathList 数组，为每个项目创建一个文件选择框 -->
    <view class="file-picker__box" v-for="(item, index) in imageOrVideoPathList" :key="index" style="border:1px #eee solid">
      <!-- 如果项目类型是 IMAGE，显示图片 -->
      <view class="file-picker__box-content" v-if="item.type == 'IMAGE'" style="border:1px #eee solid">
        <image class="file-image" :src="item.url" mode="aspectFill" @click.stop="prviewOrDeleteImage(item, index, true)"></image>
      </view>
      <!-- 如果项目类型是 VIDEO，显示视频缩略图 -->
      <view class="file-picker__box-content" v-if="item.type == 'VIDEO'" style="border:1px #eee solid">
        <image class="file-image" src="@/static/img/video.png" mode="aspectFill" @click.stop="prviewOrDeleteImage(item, index, false)"></image>
      </view>
    </view>
  </view>
</template>


<script setup lang="ts">
import { onMounted, ref, watch, defineProps, defineExpose } from "vue";
import config from '@/config'

const ukGlobalImageUrl = ref(config.fileUrl);
// 定义图片或视频路径的类型
type ImageOrVideoPath = {
  type?: "IMAGE" | "VIDEO",  // 文件类型，可以是 IMAGE 或 VIDEO
  url?: string,             // 文件本地路径
  remote?: Boolean,         // 是否已经上传到 OSS
  remoteUrl?: string,       // 文件远程路径
}

// 定义组件的 props
const props = defineProps({
  modelValue: {
    type: Array,
    default: () => ([]),    // modelValue 的默认值为空数组
  },
  readOnly: {
    type: Boolean,
    default: false,         // readOnly 的默认值为 false
  },
});

// 定义一个响应式数组，用于存储图片和视频路径
const imageOrVideoPathList = ref([] as Array<ImageOrVideoPath>);

// 定义当前点击的图片或视频及其索引
const currentImg = ref<ImageOrVideoPath | null>(null);
const currentIndex = ref<number | null>(null);
const currentImageOrVideo = ref<boolean | null>(null);

onMounted(() => {
  // 组件挂载后执行的逻辑
});

// 监听 modelValue 的变化，并处理已有的图片和视频
watch(() => props.modelValue, (newVal) => {
  handleExistingImagesAndVideo(newVal as Array<string>);
});

// 处理已有的图片和视频
const handleExistingImagesAndVideo = async (modelValue: Array<string>) => {
  imageOrVideoPathList.value = [];
  
  const imageExtensions = ["jpg", "jpeg", "png", "gif", "bmp", "webp", "heic", "heif"];  // 定义图片文件扩展名

  for (let str of modelValue) {
    if (isEmpty(str)) continue;  // 如果字符串为空，跳过处理

    let fileExtension = getFileExtension(str).toLowerCase();  // 获取文件扩展名，并转换为小写
    let isLocalFile = str.startsWith('file://');  // 检查是否是本地文件路径
    let temp: ImageOrVideoPath = {
      url: isLocalFile ? str : getOSSURL() + str,  // 如果是本地文件则使用原始 URL，否则生成 OSS URL
      type: imageExtensions.includes(fileExtension) ? "IMAGE" : "VIDEO",  // 根据扩展名判断文件类型
      remoteUrl: str,
    };

    if (fileExtension === "mp4") {
      // let localPath = await findLocalFile(str);  // 查找本地文件路径
      // if (localPath) temp.url = localPath as string;
    }

    // 如果路径列表中没有该文件，添加到路径列表中
    if (!imageOrVideoPathList.value.some(el => el.remoteUrl === str)) {
      imageOrVideoPathList.value.push(temp);
	  
    }
  }
  console.log(imageOrVideoPathList.value)
};


// 清空图片和视频路径列表
const clearImageList = () => {
  imageOrVideoPathList.value = [];
};

// 将 clearImageList 方法暴露给外部使用
defineExpose({ clearImageList });

// 预览或删除图片的处理函数
const prviewOrDeleteImage = (img: ImageOrVideoPath, index: number, isImage: boolean) => {
  currentImg.value = img;
  currentIndex.value = index;
  currentImageOrVideo.value = isImage;
  console.log("进行打开")
  toPopupTransparent();
};

// 预览图片的处理函数
const prviewImage = () => {
  console.log("进行预览")
  if (currentImageOrVideo.value) {
      uni.previewImage({
        urls: imageOrVideoPathList.value.filter(item => item.type === 'IMAGE').map(item => item.url!),
        current: currentIndex.value!,
      });
    } else {
      console.log('视频地址:',imageOrVideoPathList.value[currentIndex.value!].url)
      uni.navigateTo({
        url: "/pages/common/videoPlay/videoPlay?src=" + imageOrVideoPathList.value[currentIndex.value!].url,
      });
    }
};

// 跳转到透明弹出层
const toPopupTransparent = () => {
  console.log("进行跳转")
  uni.navigateTo({
    url: "/pages/common/popupTransparent/popupTransparent?type=OPERATION&readOnly=true",
    events: {
      clickEnvent: (data) => {
		  console.log('事件数据',data)
        if (data === "prviewImage") {
          prviewImage();
        }
      },
    },
  });
};

// 判断字符串是否为空
const isEmpty = (str: string): boolean => !str || str.trim().length === 0;

// 获取文件扩展名
const getFileExtension = (str: string): string => {
  const parts = str.split('.');
  return parts.length > 1 ? parts.pop().toLowerCase() : '';
};

// 获取 OSS URL
const getOSSURL = (): string => {
	console.log(ukGlobalImageUrl.value)
  // 替换为实际的 OSS URL 逻辑
  return ukGlobalImageUrl.value;
};

// 查找本地文件路径
const findLocalFile = async (str: string): Promise<string | null> => {
  // 模拟查找本地文件
  // 替换为实际的查找本地文件逻辑
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve(null); // 如果没有找到本地文件，返回 null
    }, 100);
  });
};
</script>




<style scoped>
.file-picker__box-content {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  margin: 5px;
  border: 1px #eee solid;
  border-radius: 5px;
  overflow: hidden;
}

.is-add {
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-add {
  width: 50px;
  height: 5px;
  background-color: #f1f1f1;
  border-radius: 2px;
}

.rotate {
  position: absolute;
  transform: rotate(90deg);
}

.uni-file-picker__container {
  display: flex;
  box-sizing: border-box;
  flex-wrap: wrap;
  margin: -5px;
}

.file-picker__box {
  position: relative;
  width: 33.3%;
  height: 0;
  padding-top: 33.33%;
  box-sizing: border-box;
}

.file-image {
  width: 100%;
  height: 100%;
}
</style>
