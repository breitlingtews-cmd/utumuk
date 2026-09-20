<template>
  <div class="videoComp" >
    <video
      :id="id"
      autoplay
      controls
      muted
      style="width: 100%;height: 100%"

    ></video>
  </div>
</template>
<style scoped>
.videoComp {
  width: 100%;
  height: 100%;
}
</style>
<script>
import flvJs from "flv.js";
export default {
  data: function(){
    return{
      flvPlayer:null,
 
    }
  },
  props: {
    flvUrl: {
      type: String,
      default: "",
    },
    id: {
      type: String,
      default: "",
    }
  },
  watch:{
   flvUrl: {
      deep: true,  // 深度监听
      handler(newVal,oldVal) {
        // this.flvPlayer.destroy()
        //  this.openCamera();
      }
    }
  },
  mounted(){
    // http://192.168.1.66:9092/live?port=1935&app=live&stream=camera
     if (flvJs.isSupported()) {
          var videoElement = document.getElementById(this.id);
           videoElement.style.width = "100%";
           videoElement.style.height = "100%";
            console.log('flvUrl地址',this.flvUrl)
            this.flvPlayer = flvJs.createPlayer({
                type: 'flv',
                isLive: true,
                hasAudio: false,
                cors: true,
                url: this.flvUrl
            });
            this.flvPlayer.attachMediaElement(videoElement);
            this.flvPlayer.load();
            this.flvPlayer.play();
        }
     
  },
  beforeDestroy(){
    this.flvPlayer.destroy()
  },
  openCamera(){
   if (flvJs.isSupported()) {
            var videoElement = document.getElementById(this.flvUrl);
             videoElement.style.width = "100%";
             videoElement.style.height = "100%";
            console.log('flvUrl地址',this.flvUrl)
            this.flvPlayer = flvJs.createPlayer({
                type: 'flv',
                isLive: true,
                hasAudio: false,
                cors: true,
                url: this.flvUrl
            });
            this.flvPlayer.attachMediaElement(videoElement);
            this.flvPlayer.load();
            this.flvPlayer.play();
        }
  }
  
};
</script>