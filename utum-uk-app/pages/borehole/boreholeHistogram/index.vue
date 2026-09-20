<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle">
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y" :scroll-with-animation="false">
    <view class="content-wrapper">
      <!-- 模板选择卡片 -->
      <view class="list-card">
        <view class="card-section-title">选择模板</view>
        <view class="list-view">
          <view 
            v-for="(item, index) in templateList" 
            :key="index"
            class="template-item"
            :class="{ 'template-item-active': selectedTemplate === item.type }"
            @click="selectTemplate(item)">
            <view class="template-name">{{ item.templateName }}</view>
            <view class="template-check" v-if="selectedTemplate === item.type">
              <text class="check-icon">✓</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 选项设置卡片 -->
      <view class="list-card">
        <view class="card-section-title">选项设置</view>
        <view class="list-view">
          <view class="option-item">
            <text class="option-label">数据类型</text>
            <radio-group class="radio-group" @change="onAdjustmentChange">
              <label class="radio-label">
                <radio value="false" :checked="!adjustment" color="#F23F58" />
                <text>内业</text>
              </label>
              <label class="radio-label">
                <radio value="true" :checked="adjustment" color="#F23F58" />
                <text>外业</text>
              </label>
            </radio-group>
          </view>
          <view class="option-item">
            <text class="option-label">坐标设置</text>
            <view class="option-right">
              <switch :checked="isCoordinateReversed" @change="onCoordinateChange" color="#F23F58" />
              <text class="option-text">{{ isCoordinateReversed ? '坐标已反转' : '正常坐标' }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="button-wrapper">
        <button
          class="primary-button" 
          @click="previewHistogram"
          :disabled="!selectedTemplate || loading">
          <text v-if="!loading">预览</text>
          <text v-else>生成中...</text>
        </button>
        <button 
          class="cancel-button" 
          @click="downloadHistogram"
          :disabled="!selectedTemplate || loading">
          <text v-if="!loading">下载</text>
          <text v-else>下载中...</text>
        </button>
      </view>
    </view>
  </scroll-view>
</template>

<script setup lang="ts">
import { onLoad, onShow } from "@dcloudio/uni-app";
import { ref, computed } from "vue";
import { useNavBar } from '@/public/hook/useNavBar';
import { decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
import { useDictSync } from '@/utils/dict';
import { exportBoreholeHistogram } from '@/api/borehole/histogram';
import store from '@/store/index.js';
import config from '@/config';
import { getToken } from '@/utils/auth';

// 钻孔信息
const boreholeId = ref('');
const boreholeCode = ref('');
const navTitle = computed(() => formatBoreholeTitle('钻孔柱状图', boreholeCode.value));
const projectId = computed(() => store.state.project.projectId);
const platform = ref(uni.getSystemInfoSync().platform);

// 模板列表
const templateList = ref([]);
const selectedTemplate = ref('');

// 选项设置
const adjustment = ref(false); // false: 内业, true: 外业
const isCoordinateReversed = ref(false); // 坐标是否反转

// 加载状态
const loading = ref(false);

onLoad(async (option) => {
  console.log('钻孔柱状图预览页面参数:', option);
  boreholeId.value = option.boreholeId || '';
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode);
  
  // 获取模板列表
  await fetchTemplateList();
});

/**
 * 获取模板列表
 */
const fetchTemplateList = async () => {
  try {
    // 使用 useDictSync 同步获取字典数据
    const dicts = await useDictSync('borehole_log_template');
    console.log('模板字典数据:', dicts);
    
    if (dicts && dicts.borehole_log_template) {
      // 解析模板数据
      templateList.value = dicts.borehole_log_template
        .filter(item => item.value)
        .map(item => {
          try {
            return JSON.parse(item.value);
          } catch (e) {
            console.error('模板数据解析失败:', e, '原始数据:', item.value);
            return null;
          }
        })
        .filter(item => item !== null);
      
      console.log('解析后的模板列表:', templateList.value);
      
      // 默认选择第一个模板
      if (templateList.value.length > 0) {
        selectedTemplate.value = templateList.value[0].type;
      }
    }
  } catch (error) {
    console.error('获取模板列表失败:', error);
    uni.showToast({
      title: '获取模板列表失败',
      icon: 'none'
    });
  }
};

/**
 * 选择模板
 */
const selectTemplate = (template: any) => {
  selectedTemplate.value = template.type;
  console.log('选择模板:', template);
};

/**
 * 数据类型切换
 */
const onAdjustmentChange = (e: any) => {
  adjustment.value = e.detail.value === 'true';
  console.log('数据类型:', adjustment.value ? '外业' : '内业');
};

/**
 * 坐标反转切换
 */
const onCoordinateChange = (e: any) => {
  isCoordinateReversed.value = e.detail.value;
  console.log('坐标反转:', isCoordinateReversed.value);
};

/**
 * 预览柱状图
 */
const previewHistogram = async () => {
  if (!selectedTemplate.value) {
    uni.showToast({
      title: '请选择模板',
      icon: 'none'
    });
    return;
  }

  loading.value = true;
  
  try {
    // 构建请求参数
    const params = {
      projectId: projectId.value,
      boreholeIds: [boreholeId.value],
      type: selectedTemplate.value,
      adjustment: adjustment.value,
      isCoordinateReversed: isCoordinateReversed.value,
      returnDownloadLink: true
    };

    console.log('预览参数:', params);
    
    // 显示加载提示
    uni.showLoading({
      title: '生成中...',
      mask: true
    });

    // 调用API获取下载链接
    const result = await exportBoreholeHistogram(params);
    console.log('返回参数:', result);
    
    if (result && result.code === 200 && result.data) {
      // 构建完整的下载URL
      const downloadURL = `${config.fileUrl}${result.data}`;
      console.log('下载链接:', downloadURL);
      if(platform.value ==='android'){
        uni.downloadFile({
          //需要预览的文件地址
          url: downloadURL,
          success: (res) => {
            if (res.statusCode === 200) {
              //下载成功，得到文件临时地址
              console.log('下载成功', res.tempFilePath);

              //条件编译，若为App端，则需要将本地文件系统URL转换为平台绝对路径
              // #ifdef APP-PLUS
              let newUrl = plus.io.convertLocalFileSystemURL(res.tempFilePath)
              // #endif

              //这里新建一个vue页面，跳转并预览pdf文档
              uni.hideLoading();
              uni.navigateTo({//保留当前页面，跳转到应用内预览
                url: '/pages/common/pdfViewer/index?url='+newUrl//带参跳转
              })
            }
          }
        })
      } else{
        //这里新建一个vue页面，跳转并预览pdf文档
        uni.hideLoading();
        uni.navigateTo({//保留当前页面，跳转到应用内预览
          url: '/pages/common/pdfViewer/index?url='+downloadURL//带参跳转
        })

      }
    } else {
      uni.hideLoading();
      uni.showToast({
        title: result.msg || '获取下载链接失败',
        icon: 'none'
      });
    }

  } catch (error) {
    console.log('预览失败:', error);
    uni.hideLoading();
    // uni.showToast({
    //   title: error.msg || '预览失败',
    //   icon: 'none'
    // });
  } finally {
    loading.value = false;
  }
};

/**
 * 下载柱状图
 */
const downloadHistogram = async () => {
  if (!selectedTemplate.value) {
    uni.showToast({
      title: '请选择模板',
      icon: 'none'
    });
    return;
  }

  loading.value = true;

  try {
    // 构建请求参数
    const params = {
      projectId: projectId.value,
      boreholeIds: [boreholeId.value],
      type: selectedTemplate.value,
      adjustment: adjustment.value,
      isCoordinateReversed: isCoordinateReversed.value,
      returnDownloadLink: true
    };

    console.log('下载参数:', params);

    // 显示加载提示
    uni.showLoading({
      title: '生成中...',
      mask: true
    });

    // 调用API获取下载链接
    const result = await exportBoreholeHistogram(params);
    console.log('返回参数:', result);

    if (result && result.code === 200 && result.data) {
      // 构建完整的下载URL
      const downloadURL = `${config.fileUrl}${result.data}`;
      console.log('下载链接:', downloadURL);

      // 更新加载提示
      uni.showLoading({
        title: '下载中...',
        mask: true
      });

      // 使用uni.downloadFile下载文件
      uni.downloadFile({
        url: downloadURL,
        header: {
          'Authorization': 'Bearer ' + getToken()
        },
        success: (downloadRes) => {
          console.log('下载成功:', downloadRes);

          if (downloadRes.statusCode === 200) {
            // 保存文件
            uni.saveFile({
              tempFilePath: downloadRes.tempFilePath,
              success: (saveRes) => {
                console.log('保存成功:', saveRes);
                uni.hideLoading();
                
                // 获取绝对路径
                let absolutePath = saveRes.savedFilePath;
                
                // #ifdef APP-PLUS
                // App 环境：将相对路径转换为绝对路径
                if (absolutePath && !absolutePath.startsWith('/')) {
                  // 使用 plus.io 获取绝对路径
                  absolutePath = plus.io.convertLocalFileSystemURL(absolutePath);
                }
                // #endif
                
                // #ifdef H5
                // H5 环境：路径已经是完整的
                // #endif
                
                // #ifdef MP-WEIXIN || MP-ALIPAY || MP-BAIDU || MP-TOUTIAO || MP-QQ
                // 小程序环境：使用 savedFilePath
                absolutePath = saveRes.savedFilePath;
                // #endif
                
                console.log('文件绝对路径:', absolutePath);
                
                // 显示保存成功提示和路径
                uni.showModal({
                  title: '下载成功',
                  content: `文件已保存至:\n${absolutePath}`,
                  confirmText: '立即查看',
                  cancelText: '关闭',
                  success: (modalRes) => {
                    if (modalRes.confirm) {
                      uni.openDocument({
                        filePath: saveRes.savedFilePath,
                        fileType: 'pdf',
                        showMenu: true,
                        fail: (err) => {
                          console.error('打开文档失败:', err);
                          uni.showToast({
                            title: '无法打开文件',
                            icon: 'none'
                          });
                        }
                      });
                    }
                  }
                });
              },
              fail: (err) => {
                console.error('保存失败:', err);
                uni.hideLoading();
                uni.showToast({
                  title: '保存失败',
                  icon: 'none'
                });
              }
            });
          } else {
            uni.hideLoading();
            uni.showToast({
              title: '下载失败，状态码：' + downloadRes.statusCode,
              icon: 'none'
            });
          }
        },
        fail: (err) => {
          console.error('下载失败:', err);
          uni.hideLoading();
          uni.showToast({
            title: '下载文件失败',
            icon: 'none'
          });
        }
      });
    } else {
      uni.hideLoading();
      uni.showToast({
        title: result.msg || '获取下载链接失败',
        icon: 'none'
      });
    }
  } catch (error) {
    console.error('下载失败:', error);
    uni.hideLoading();
    // uni.showToast({
    //   title: error.message || '下载失败',
    //   icon: 'none'
    // });
  } finally {
    loading.value = false;
  }
};

</script>

<style lang="scss" scoped>

.content-wrapper {
  min-height: 100%;
  padding-bottom: 20rpx;
}

.button-wrapper {
  display: flex;
  flex-direction: column;
  padding: 20rpx 0;
}

// 钻孔编号标题
.bore-code-title {
  font-size: 18px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #333C4F;
  text-align: center;
  padding: 10rpx 0;
}

// 卡片区域标题
.card-section-title {
  font-size: 16px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 600;
  color: #333C4F;
  padding: 10rpx 20rpx;
  border-bottom: 1px solid rgba(51, 60, 79, 0.1);
}

// 模板列表
.template-item {
  position: relative;
  width: 100%;
  padding: 25rpx 30rpx;
  border-bottom: 1px solid rgba(51, 60, 79, 0.1);
  background-color: white;
  transition: all 0.3s;
  border-radius: 5px;
}

.template-item:last-child {
  border-bottom: none;
}

.template-item-active {
  background-color: #FFF5F5;
}

.template-name {
  font-size: 15px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #333C4F;
  margin-bottom: 8rpx;
}

.template-code {
  font-size: 12px;
  font-family: PingFang SC-Regular, PingFang SC;
  color: #999;
}

.template-check {
  position: absolute;
  right: 30rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 40rpx;
  height: 40rpx;
  background-color: #F23F58;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.check-icon {
  color: white;
  font-size: 20px;
  font-weight: bold;
}

// 选项设置
.option-item {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 25rpx 30rpx;
  border-bottom: 1px solid rgba(51, 60, 79, 0.1);
  background-color: white;
}

.option-item:last-child {
  border-bottom: none;
}

.option-label {
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #333C4F;
  flex-shrink: 0;
}

.radio-group {
  display: flex;
  align-items: center;
  gap: 30rpx;
}

.radio-label {
  display: flex;
  align-items: center;
  font-size: 14px;
  font-family: PingFang SC-Regular, PingFang SC;
  color: #333C4F;
}

.radio-label text {
  margin-left: 10rpx;
}

.option-right {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.option-text {
  font-size: 14px;
  font-family: PingFang SC-Regular, PingFang SC;
  color: #666;
}

// 按钮禁用状态
.primary-button[disabled],
.cancel-button[disabled] {
  opacity: 0.5;
}
</style>

