<template>
  <view>
    <web-view :src="url" :update-title="false"></web-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      url: '',//PDF路径
      viewerUrl:'/static/pdfjs/web/viewer.html',//用来渲染PDF的html
      fileUrl:'/static/pdfjs/web/compressed.tracemonkey-pldi-09.pdf'//pdfjs自带的默认PDF
    };
  },
  onLoad(option) {
    console.log('=>进入了PDF预览页面')
    console.log('获取的参数=>',option)
    if(option.url !=undefined && option.url !='undefined' && option.url !='' && option.url !=null){
      const fileUrl = this.decodeRouteParam(option.url);
      if (option.title) {
        uni.setNavigationBarTitle({ title: this.decodeRouteParam(option.title) });
      }
      const platform = uni.getSystemInfoSync().platform
      if (platform === 'android' && /^https?:\/\//i.test(fileUrl)) {
        this.downloadAndPreview(fileUrl);
      } else if (platform === 'android') {
        this.openWithPdfJs(fileUrl);
      } else {
        this.url = fileUrl
      }
      console.log('PDF预览成功=>')
    }else{//无参就不预览PDF
      uni.showModal({//弹出提示
        title:'系统提示',//提示的标题
        content: '参数无效',//提示的内容
        confirmText:'返回',//取消按钮的文字，默认为"取消"
        showCancel:false,//是否显示取消按钮，默认为 true
        success: (res) => {
          if (res.confirm) {//监听弹窗返回按钮
            uni.navigateBack();//返回上一页
          }
        }
      });
    }
  },
  methods: {
    decodeRouteParam(value) {
      try {
        return decodeURIComponent(value);
      } catch (error) {
        return value;
      }
    },

    downloadAndPreview(fileUrl) {
      uni.showLoading({ title: 'PDF加载中...', mask: true });
      uni.downloadFile({
        url: fileUrl,
        success: result => {
          if (result.statusCode !== 200 || !result.tempFilePath) {
            this.showLoadError();
            return;
          }
          let localPath = result.tempFilePath;
          // #ifdef APP-PLUS
          localPath = plus.io.convertLocalFileSystemURL(localPath);
          // #endif
          this.openWithPdfJs(localPath);
        },
        fail: () => this.showLoadError(),
        complete: () => uni.hideLoading()
      });
    },

    openWithPdfJs(fileUrl) {
      this.url = this.viewerUrl + '?file=' + encodeURIComponent(fileUrl);
    },

    showLoadError() {
      uni.showModal({
        title: '系统提示',
        content: 'PDF加载失败',
        confirmText: '返回',
        showCancel: false,
        success: result => {
          if (result.confirm) uni.navigateBack();
        }
      });
    }

  }
}
</script>

<style>

</style>
