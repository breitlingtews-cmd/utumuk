<template>
	<view class="uni-file-picker__container">
		<view class="file-picker__box" v-for="(item,index) in imageOrVideoPathList" :key="index"
			style="border:1px #eee solid">
			<view class="file-picker__box-content" v-if="item.type == 'IMAGE'" style="border:1px #eee solid">
				<view class="file-info" :style="{color:item.remote ? 'darkgreen' : 'black'}">
					{{ item.fileSize ? strUtils.renderSize(item.fileSize) : item.remote ? '已上传' : '未知大小' }}
				</view>
				<image class="file-image" :src="item.remote? config.fileUrl+item.url : item.url" mode="aspectFill"
					@click.stop="openPopup(index)">
				</image>

			</view>
			<view class="file-picker__box-content" v-if="item.type == 'VIDEO'" style="border:1px #eee solid">
				<view class="file-info" :style="{color:item.remote ? 'darkgreen' : 'black'}">
					{{ item.fileSize ? strUtils.renderSize(item.fileSize) : item.remote ? '已上传' : '未知大小' }}
				</view>
				<image class="file-image" src="@/static/images/video.png" mode="aspectFill"
					@click.stop="openPopup(index)">
				</image>
			</view>

		</view>
		<!-- 如果只读 那么就没有添加按钮-->
		<view class="file-picker__box" v-if="!readOnly">
			<view class="file-picker__box-content is-add" @click="openPopup(null)">
				<slot>
					<view class="icon-add"></view>
					<view class="icon-add rotate"></view>
				</slot>
			</view>
		</view>

		<view class="content d-flex flex-column justify-content-end" v-if="popShow">
			<!-- 页面遮罩层  type=='OPERATION'-->
			<view class="modal" @click="popShow=false"></view>

			<!-- 页面内容 -->
			<view class="page-content">


        <view class="popupItem">
          <view v-if="choseType==='ADD'">
            <view class="d-flex justify-content-center" v-if=" cameraType.indexOf('file')!=-1">
              <button type="primary" @click="handle('file')" class=" m-2 fs-5 mb-0"
                      :style="requiresVideo?'width:40%; background-color: #F23F58':'width:100%; background-color:#F23F58'">选择图片
              </button>
              <button type="primary" style="background-color:#F23F58" v-if="requiresVideo" @click="handle('fileVideo')"
                      class="m-2 fs-5 w-40 mb-0 ">选择视频
              </button>
            </view>

            <button type="primary" style="background-color:#F23F58" @click="handle('camera')" v-if="cameraType.indexOf('camera')!=-1"
                    class="m-2 fs-5">拍照
            </button>

            <button type="primary" style="background-color:#F23F58" @click="handle('watermark')" v-if="cameraType.indexOf('watermark')!=-1"
                    class="m-2 fs-5">水印照片
            </button>
            <button type="primary" style="background-color:#F23F58" @click="handle('coreOnly')" v-if=" cameraType.indexOf('coreOnly')!=-1"
                    class="m-2 fs-5">岩芯拍照
            </button>
            <button type="primary" style="background-color:#F23F58" @click="handle('coreNormal')" v-if=" cameraType.indexOf('coreNormal')!=-1"
                    class="m-2 fs-5">岩芯拍照
            </button>

            <button @click="handle('video')" type="primary" style="background-color:#F23F58" v-if="requiresVideo" class="m-2 fs-5">拍摄视频</button>
          </view>

          <view v-else-if="choseType==='ITEM'">
            <button type="primary" style="background-color:#F23F58" @click="handle('preview')" class="m-2 fs-5">预览影像</button>
            <button type="primary" style="background-color:#F23F58" @click="handle('del')" v-if="!readOnly" class="m-2 fs-5">删除影像</button>
          </view>

          <button type="default" style="background-color:#F23F58;color:white" class="m-2 fs-5 mb-4" @click="popShow=false">取消</button>
        </view>

			</view>
		</view>

		<canvas will-read-frequently="true" id="canvas-clipper" canvas-id="canvas-clipper" type="2d"
			:style="{width: canvasSiz.width+'px',height: canvasSiz.height+'px',position: 'absolute',left:'-500000px',top: '-500000px'}" />
		<canvas will-read-frequently="true" id="canvas-clipper" canvas-id="canvas-rotate" type="2d"
			:style="{width: rotatecanvasSiz.width+'px',height: rotatecanvasSiz.height+'px',position: 'absolute',left:'-500000px',top: '-500000px'}" />

	</view>
</template>

<script setup lang="ts">
	import { getCurrentInstance, onMounted, reactive, ref, watch, computed } from 'vue';
	import fileUtil from '@/utils/file.ts'
	import strUtils from '@/utils/strUtils.ts'
	import synchronization from '@/utils/synchronization'
	import type { FileOperation } from '@/utils/synchronization'
	import store from '@/store'
	import config from '@/config'
	/**
	 *  组件说明
	 *  modelValue  传入的是图片地址 字符串形式的图片数组  例如 “['imageUrl1,imageUrl2']”
	 *  fileds   为传入值的对象 如是否需要水印，图片的类型，当前用户  作用：使用传过来的值进行水印照片的制作
	 *          （为什么设计成对象 为了避免以后有更多的水印内容加入时 ,不需要改props里面的参数 ）
	 *       包含字段 及 字段值为{
	 *      workType： 工作类型：开孔照片  地层描述 取样照片。。。。。。
	 *        drillHoleCode:  钻孔编号 如果图片不是钻孔内部信息可以不需要
	 *      projectName：项目名称
	 *      userName：操作人
	 }
	 *  readOnly  只读参数 设置为 true之后  只能查看
	 *
	 *  cameraType  类型选择 默认为['watermark']  可选  watermark(普通水印相机) ， coreOnly(岩芯照片) ,file(选择文件)
	 *
	 *  requiresVideo  是否需要拍摄视频  默认为false  true后有可选
	 *
	 *  limit    数量限制 默认为3
	 *
	 */

	const emit = defineEmits(['update:modelValue']);
	const props = defineProps({
		modelValue: {
			type: String,
			default: ""
		},
		fileds: {
			type: Object,
			default: undefined
		},

		readOnly: {
			type: Boolean,
			default: false
		},

		cameraType: {
			// type: Array<string>,
			type: Array as () => string[],
			default: ['watermark']
		},
		requiresVideo: {
			type: Boolean,
			default: false
		},

		limit: {
			type: Number,
			default: 3
		},


	})

	const ctx = getCurrentInstance()

  //离线模式
  const offline = computed(() => {
    // if (!store.state.settings.offline && store.state.settings.imageAutoUpload) {
    // 	return false
    // }
    // if (store.state.settings.offline || !store.state.settings.imageAutoUpload) {
    // 	return true
    // }
    return store.state.settings.offline
  });

	// 视频压缩
  const videoCompress = computed(() => {
    return store.state.settings.videoCompress
  })

  //视频时间
  const videoMaxDuration = computed(() => {
    return store.state.settings.videoTimeLimit
  })

	const choseType = ref("ADD")
	const choseIndex = ref(null)

	// 点击出现底部弹窗
	const popShow = ref(false)
	const openPopup = (index : number) => {
		console.log("当前选择的资源索引是:" + index)
		if (index != null) {
			choseType.value = "ITEM"
			choseIndex.value = index
			popShow.value = true
		} else {
			if (imageOrVideoPathList.value.length < props.limit) {
				choseType.value = "ADD"
				popShow.value = true
			} else {
				uni.showToast({
					title: `最多拍摄${props.limit}组影像`,
					icon: 'none',
					duration: 2000
				});
			}
		}
	}

	type ImageOrVideoPath = {
		type ?: "IMAGE" | "VIDEO";
		url ?: string;
		remote ?: Boolean;
		remoteUrl ?: string;
		fileSize ?: number;
	}

	const imageExtensions = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'heic', 'heif'];
	const isImageExtension = (extension : string) => imageExtensions.includes(extension.toLowerCase());
	/**
	 * 定义回显相关的视频和图片
	 */
	const imageOrVideoPathList = ref([] as Array<ImageOrVideoPath>)

	//操作选择栏统一方法
	const handle = (type : string) => {
		switch (type) {
			case "watermark":
				console.log("-------------进入水印页面-----------")
				uni.navigateTo({
					url: navigateToWatermarkPage(),
					events: {
						clickEnvent: createdWatermark
					}
				})
				break;
			case "coreOnly":
				console.log("-------------进入岩芯拍照页面-----------")
				uni.navigateTo({
					url: "/pages/common/watermarkCamera/corePhotos",
					events: {
						clickEnvent: createdCorePhotos
					}
				})
				break;
      case "coreNormal":
        console.log("-------------进入岩芯拍照页面(无辅助线)-----------")
        uni.navigateTo({
          url: "/pages/common/watermarkCamera/normal",
          events: {
            clickEnvent: createdCorePhotos
          }
        })
        break;
			case "file":
				console.log("-------------进入选择图片页面-----------")
				uni.chooseImage({
					count: props.limit - imageOrVideoPathList.value.length, //默认9
					sizeType: ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
					sourceType: ['album'], //从相册选择
					success: function (res) {
						console.log('选择的图片', JSON.stringify(res.tempFilePaths));
						for (var i = 0; i < res.tempFilePaths.length; i++) {
							let url = res.tempFilePaths[i]
							handleImgeOrVideo(url)
						}
					}
				});
				break;
      case "camera":
        console.log("-------------进入选择图片页面-----------")
        uni.chooseImage({
          count: props.limit - imageOrVideoPathList.value.length, //默认9
          sizeType: ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
          sourceType: ['camera'], //从相册选择
          success: function (res) {
            console.log('选择的图片', JSON.stringify(res.tempFilePaths));
            for (var i = 0; i < res.tempFilePaths.length; i++) {
              let url = res.tempFilePaths[i]
              handleImgeOrVideo(url)
            }
          }
        });
        break;
			case "fileVideo":
				console.log("------------进入视频选择---------")
				uni.chooseVideo({
					sourceType: ['album'],
					compressed: videoCompress.value,
          maxDuration: videoMaxDuration.value,
					success: function (res) {
					  console.log("-----------选择视频信息----------", res)
            if(res.duration <= videoMaxDuration.value){
              handleImgeOrVideo(res.tempFilePath)
            }  else {
              popShow.value = false;
              uni.showToast({
                title: `视频时长超过设置`,
                icon: 'none',
                duration: 2000
              });
            }
					}
				});
				break;
			case "video":
				console.log("------------进入视频拍摄---------")
				uni.chooseVideo({
					sourceType: ['camera'],
					compressed: videoCompress.value,
          maxDuration: videoMaxDuration.value,
					success: function (res) {
					  console.log("-----------拍摄视频信息----------", res)
            // maxDuration对应 IOS端支持 但对于 Android端不一定支持，增加以下判断
            let sysInfo = uni.getSystemInfoSync()
            if(sysInfo.platform === 'android'){
              if(res.duration <= videoMaxDuration.value){
                handleImgeOrVideo(res.tempFilePath)
              }  else {
                popShow.value = false;
                uni.showToast({
                  title: `视频时长超过设置`,
                  icon: 'none',
                  duration: 2000
                });
              }
            } else if(sysInfo.platform === 'ios'){
              handleImgeOrVideo(res.tempFilePath)
            }
					}
				});
				break;
			case "preview":
				console.log("---------进入预览页面------------")
				let item = imageOrVideoPathList.value[choseIndex.value]
				let url = item.url;
				let extension = strUtils.fileExtension(url);
				if (isImageExtension(extension)) {
					let urls = []
					urls.push(item.remote ? config.fileUrl + item.url : item.url)
					console.log("---------预览图片----------", urls)
					uni.previewImage({
						urls: urls,
						current: 0
					});
				} else if (extension === "mp4") {
					console.log("-----------预览视频----------")
          let  videourl = item.remote ? config.fileUrl + item.url : item.url
					uni.navigateTo({
						url: "/pages/common/videoPlay/videoPlay?src=" + videourl
					})
				}
				popShow.value = false;
				break;

			case "del":
				console.log("----------删除当前图片或视频-------------")
				// 离线删除(--------------补充-------)
				let delItem = imageOrVideoPathList.value[choseIndex.value]
				if (!delItem.remote) {
					synchronization.deleteOneFileOperation(delItem.remoteUrl)
				}

				//组件内删除
				imageOrVideoPathList.value.splice(choseIndex.value, 1)

				let urls = []
				// 网络
				for (let i = 0; i < imageOrVideoPathList.value.length; i++) {
					urls.push(imageOrVideoPathList.value[i].remote ? imageOrVideoPathList.value[i].url : imageOrVideoPathList.value[i].remoteUrl)
				}
				console.log("---------删除---modelValue----------:" + JSON.stringify(urls))
				emit('update:modelValue', JSON.stringify(urls));

				popShow.value = false;
				break;
			default:
				break;
		}

	}
	//制作水印照片  导入照片
	let canvasSiz = reactive({
		width: 188,
		height: 273
	});

	let rotatecanvasSiz = reactive({
		width: 188,
		height: 273
	});
	const _this = ctx
	const createdWatermark = (data : string) => {
    uni.showLoading({
      title: '水印处理中',
      mask: true
    })
		uni.getImageInfo({
			src: data,
			success: (image) => {
				console.log("-------------------获取到数据---------------" + JSON.stringify(image))
				canvasSiz.width = image.width;
				canvasSiz.height = image.height;
				let ctx = uni.createCanvasContext('canvas-clipper', _this)
				ctx.drawImage(
					data,
					0,
					0,
					image.width,
					image.height
				);
				// let offsetY = 50; // 文本之间的垂直偏移量
				// let currentY = canvasSiz.height - 100 - offsetY;


				// 动态计算字体大小和位置
				const fontSize = Math.floor(image.height * 0.035); // 字体大小为图片高度的2.5%
				const offsetY = fontSize * 1.1; // 文本行间距为字体大小的120%
				let currentY = image.height - fontSize * 2; // 开始位置为底部向上四个字体大小的位置


				const fieldsToDraw = [
					{ key: 'deviceTime', label: '拍摄时间' },
					{ key: 'coordinateX', label: '经度' },
					{ key: 'coordinateY', label: '纬度' },
					{ key: 'userName', label: '操作人' },
					{ key: 'workType', label: '工作类型' },
					{ key: 'drillHoleCode', label: '钻孔编号' },
					{ key: 'projectName', label: '项目名称' }
				];
				let info = {
					deviceTime: strUtils.getTimeStr(),
					coordinateX: 0,
					coordinateY: 0
				}
				//这里添加北斗探针定位插件   判断使用设备类型及北斗探针定位状态  苹果使用本机定位 （下面是直接使用了本机的定位------------------------------------------------------------------------- 需要补充修改-------------------------------------）
				uni.getLocation({
					type: 'wgs84',
					success: (res) => {
						console.log('当前位置的经度：' + res.longitude);
						console.log('当前位置的纬度：' + res.latitude);
						info.coordinateX = res.longitude
						info.coordinateY = res.latitude
						let fileds = { ...info, ...props.fileds }

						fieldsToDraw.forEach(field => {
							if (fileds.hasOwnProperty(field.key)) {
								ctx.setFillStyle('white');
								ctx.setFontSize(40);
								ctx.fillText(`${field.label}:${fileds[field.key]}`, 30, currentY);
								currentY -= offsetY; // 更新Y坐标，为下一个文本元素预留空间
							}
						});
						console.log("-------------------创建水印---------------")

						ctx.draw(false, () => {
							uni.canvasToTempFilePath(
								{
									destWidth: image.width,
									destHeight: image.height,
									canvasId: 'canvas-clipper',
									fileType: 'jpg',
									success: (res) => {
										console.log("-------------------制作完成---------------" + JSON.stringify(res))
										uni.compressImage({
											src: res.tempFilePath,
											quality: 90,
											success: (comRes) => {
												console.log("-------------------压缩完成---------------" + JSON.stringify(res))
                        uni.hideLoading();
												handleImgeOrVideo(comRes.tempFilePath)
											}
										})


									}
								}
							)
						})
					},
          fail: (err) => {
            uni.hideLoading();
            console.log("获取位置失败：" + JSON.stringify(err));
          }
				});


			}
		})

	}


	// 创建岩芯照片
	const createdCorePhotos = (data : string) => {

		console.log("岩芯照片的地址:" + data);
		canvasSiz.width = 188;
		canvasSiz.height = 273;
    uni.showLoading({
      title: '图片处理中',
      mask: true
    })
		uni.getImageInfo({
			src: data,
			success: (image) => {
				canvasSiz.width = 188;
				canvasSiz.height = 273;
				let ctx = uni.createCanvasContext('canvas-clipper', _this)
				ctx.drawImage(
					data,
					0.129 * image.width,
					0.023 * image.height,
					0.74 * image.width,
					0.952 * image.height,
					0,
					0,
					188,
					273
				)


				ctx.draw(false, () => {
					uni.canvasToTempFilePath(
						{
							destWidth: image.width,
							destHeight: image.height,
							canvasId: 'canvas-clipper',
							fileType: 'jpg',
							success: (res) => {
								console.log("-------------------制作完成---------------" + JSON.stringify(res))
								
									// handleImgeOrVideo(res.tempFilePath);
									// 使用uni.createCanvasContext创建一个新的canvas
									// 获取压缩后图片的尺寸，这里假设图片信息还能通过image对象获取
									// 获取压缩后图片的尺寸
									uni.getImageInfo({
										src: res.tempFilePath,
										success: (info) => {
											const width = 273;
											const height = 188;
								
											// 创建新的canvas context用于旋转
											let rotateCtx = uni.createCanvasContext('canvas-rotate', _this);
								
											// 设置canvas尺寸，宽高互换
											canvasSiz.width = 273;
											canvasSiz.height = 188;
								
											// 保存当前画布状态
											rotateCtx.save();
								
											// 移动画布原点到图像中心
											rotateCtx.translate(height / 2, width / 2);
								
											// 逆时针旋转90度
											rotateCtx.rotate(-90 * Math.PI / 180);
								
											// 绘制图片，坐标调整回原点
											rotateCtx.drawImage(res.tempFilePath, -width / 2, -height / 2, width, height);
								
											// 恢复画布状态
											rotateCtx.restore();
								
											// 绘制完成后输出新的图片
											rotateCtx.draw(false, () => {
												uni.canvasToTempFilePath({
													canvasId: 'canvas-rotate',
													destWidth: info.height,
													destHeight: info.width,
													fileType: 'jpg',
													success: (rotatedRes) => {
														console.log("-------------------旋转完成---------------" + JSON.stringify(rotatedRes));
                            uni.hideLoading();
														handleImgeOrVideo(rotatedRes.tempFilePath); // 处理或显示旋转后的图片
													}
												});
											});
										}
									});
								


							}
						}
					)
				})

			}
		})

	}


	//将图片或者视频资源添加到数组值中
	const handleImgeOrVideo = async (dataTemp) => {
		uni.saveFile({
			tempFilePath: dataTemp,
			success: async function (res) {
				const data = res.savedFilePath;
				console.log('临时文件保存成功，新的保存路径为：', data)
				if (data) {
          console.log('-----路径存在-----',data)
					let extension = strUtils.fileExtension(data);
          console.log('-----后缀存在-----',extension)
					let fileSize = await fileUtil.getFileSize(data);
          console.log('-----大小存在-----',fileSize)
					let imageOrVideoPath : ImageOrVideoPath
					if (isImageExtension(extension)) {
            console.log('选择图片类型')
						imageOrVideoPath = {
							type: 'IMAGE',
							url: data,
							remote: false,
							fileSize: (fileSize as number)
						}
					} else if (extension === "mp4") {
            console.log('选择视频mp4类型')
						imageOrVideoPath = {
							type: 'VIDEO',
							url: data,
							remote: false,
							fileSize: (fileSize as number)
						}
					} else {
            console.log('默认图片类型')
						imageOrVideoPath = {
							type: 'IMAGE',
							url: data,
							remote: false,
							fileSize: (fileSize as number)
						}
					}

					//网络上传(------------补充----------------)
					if (!offline.value) {
            console.log('网络上传')
            uni.showLoading({
              title: '网络上传中',
              mask: true
            })
            try {
              let res = await synchronization.uploadAutoOnlineFile({
                name: 'file',
                filePath: imageOrVideoPath.url,
                fileSize: imageOrVideoPath.fileSize,
                timeout: 60000 // 60秒超时
              })
              console.log('网络上传返回结果', res)
              imageOrVideoPath.remote = true
              imageOrVideoPath.url = res.fileName
              imageOrVideoPath.remoteUrl = res.fileName
              uni.hideLoading()
              uni.showToast({
                title: '上传成功',
                icon: 'success',
                duration: 1500
              })
            } catch (error) {
              uni.hideLoading()
              console.log('网络上传失败或超时', error)

              // 检查是否已保存到本地
              if (error.isLocalSaved) {
                // 超时或失败时已经自动保存到本地
                imageOrVideoPath.remote = false
                imageOrVideoPath.remoteUrl = error.fileName
                uni.showToast({
                  title: error.message || '上传超时，已保存到本地',
                  icon: 'none',
                  duration: 2000
                })
              } else {
                // 未保存到本地，手动保存
                let virtualKey = '/profile/upload/images/' + strUtils.uuid() + "." + strUtils.fileExtension(imageOrVideoPath.url);
                imageOrVideoPath.remoteUrl = virtualKey;
                imageOrVideoPath.remote = false;
                synchronization.insertFileOperation(imageOrVideoPath);
                uni.showToast({
                  title: '上传失败，已保存到本地',
                  icon: 'none',
                  duration: 2000
                })
              }
            }
          }

					//离线上传(------------补充----------------)注意：离线这里需要将文件保存 保存到本地文件夹中  不然退出程序再进来就没有了（程序自动清理缓存的图片和视频）
					//本地  uuid.jpg   + 离线图片视频List uuid，图片地址    /uuid + file
					//  /images/uuid.png
					// 离线模式或者是设置为非自动上传
					if (offline.value) {
						console.log('图片离线')
						// 生成虚拟key用于上传
						let virtualKey = '/profile/upload/images/' + strUtils.uuid() + "." + strUtils.fileExtension(imageOrVideoPath.url);
						imageOrVideoPath.remoteUrl = virtualKey;
						imageOrVideoPath.remote = false;
						synchronization.insertFileOperation(imageOrVideoPath);

					}
					//添加到
					if (imageOrVideoPath) {
						imageOrVideoPathList.value.push(imageOrVideoPath)
					}

					let urls = []
					// 网络或离线
					for (let i = 0; i < imageOrVideoPathList.value.length; i++) {
						urls.push(imageOrVideoPathList.value[i].remote ? imageOrVideoPathList.value[i].url : imageOrVideoPathList.value[i].remoteUrl)
					}

					// "[uuid1.png , uuid.png2 ]"
					console.log("---------modelValue----------:" + JSON.stringify(urls))
					// watchOnce4modelValue.value = false
					emit('update:modelValue', JSON.stringify(urls));

				}
				popShow.value = false;
			},
			fail: function (err) {
				popShow.value = false;
				uni.showToast({
					title: `文件保存失败`,
					icon: 'none',
					duration: 2000
				});
				console.log(err);
			}
		});
	}


	//处理传入水印照片中参数
	const navigateToWatermarkPage = () => {
		// 定义一个包含默认字段的对象
		const defaultFields = {
			workType: '',
			drillHoleCode: '',
			projectName: '',
			userName: ''
		};

		// 使用扩展运算符将用户传入的字段对象和默认字段对象合并
		// 如果用户传入了相同的字段，那么默认字段将被覆盖
		const fields = { ...defaultFields, ...props.fileds };

		// 创建一个查询字符串
		const queryString = Object.keys(fields)
			.filter(key => fields[key] !== '') // 过滤掉值为空的字段
			.map(key => `${key}=${fields[key]}`)
			.join('&');

		// 添加查询字符串到URL中
		let urlWithQueryString = `/pages/common/watermarkCamera/watermark?${queryString}`;

		return urlWithQueryString;
	}

	// const offline = () => {
	//   if(!store.state.settings.offline && store.state.settings.imageAutoUpload){
	//     return false
	//   }
	//   if(store.state.settings.offline||!store.state.settings.imageAutoUpload){
	//     return true
	//   }
	// }


	/**
	 * 规避 modelValue 延迟传值的问题
	 */
	const watchOnce4modelValue = ref(false);

	onMounted(() => {

		/**
		 * 如果初始化的时候有值 直接进行解析
		 */
		// if (!strUtils.isEmpty(props.modelValue)) {
		// 	handleExistingImagesAndVideo(props.modelValue);
		// 	watchOnce4modelValue.value = true
		// }
		/*else {
		  watchOnce4modelValue.value = true
		}*/
		if (!strUtils.isEmpty(props.modelValue)) {
			handleExistingImagesAndVideo(props.modelValue);
		}

	})

	/**
	 * 祖父 onLoad页面formData 值 会有延迟 ，此watch 只执行一次，辅助获取值
	 * 四种情况：
	 * 1.初始化onMounted时有值 设置watchOnce4modelValue.value为true
	 * 2.初始化无值，延迟获取值，执行watch的内部方法，之后设置watchOnce4modelValue.value为true
	 * 3.初始化无值，在无延迟问题的情况下，modelValue的确无值，需要在添加照片或者视频的时候，设置watchOnce4modelValue.value为true，规避重复添加的问题
	 *
	 */
	watch(() => props.modelValue, (newval) => {
		// if (!watchOnce4modelValue.value) {
		console.log('url属性传入变化', newval)
		handleExistingImagesAndVideo(newval);
		// watchOnce4modelValue.value = true
		// }
	})

	// const videoShow = ref(false)

	// watch(() => props.requiresVideo, (newVal) => {
	// 	console.log('视频选择显示', newVal)
	// 	videoShow.value = newVal
	// })


	/**
	 * 前置处理 已有的图片和视频，
	 */
	const handleExistingImagesAndVideo = async (modelValueStr : string) => {
		imageOrVideoPathList.value = []
		console.log("modelValueStr", modelValueStr)
		if (!strUtils.isEmpty(modelValueStr)) {
			let modelObj : Array<string> = JSON.parse(modelValueStr);
			console.log('-----------图片回显张数----------', modelObj.length)
			for (let i = 0; i < modelObj.length; i++) {
				let str = modelObj[i];
				console.log('图片回显路径', str)
				if (strUtils.isEmpty(str)) {
					continue;
				}
				let temp : ImageOrVideoPath
				let fileExtension = strUtils.fileExtension(str);
				if (isImageExtension(fileExtension)) {
					temp = {
						url: str,//这里的路径需要补充-----添加访问的基础路径
						type: "IMAGE",
						remote: true,
						remoteUrl: str
					}
				} else if (fileExtension == "mp4") {
					temp = {
						url: str,//这里的路径需要补充-----添加访问的基础路径,
						type: "VIDEO",
						remote: true,
						remoteUrl: str
					}
				} else {
					temp = {
						url: str,//这里的路径需要补充-----添加访问的基础路径,
						type: "IMAGE",
						remote: true,
						remoteUrl: str
					}
				}
				//  ---------------------  这里需要补充离线逻辑 ----------------------
				//  -----如果传过来的 prop值里面  有离线的数据（在离线中查找到了） 那么将添加的数据修改成离线状态，路径也修改成本地的路径
				let fileOperation : FileOperation = await synchronization.findLocalFile(str)
				console.log('是否本地地图', fileOperation)
				if (fileOperation) {
					temp.remote = fileOperation.remote
					if (temp.remote) {
						temp.url = fileOperation.key
					} else {
						temp.url = fileOperation.localPath as string
					}
					temp.fileSize = fileOperation.fileSize

					console.log('存在于本地的图片', temp)
				}
				imageOrVideoPathList.value.push(temp)
			}
		}
		console.log('最后渲染的列表:', imageOrVideoPathList.value)
	}
</script>

<style scoped lang="scss">
	.content {
		width: 100vw;
		height: 100vh;
		z-index: 9999;
		top: 0;
		bottom: 0;
		left: 0;
		right: 0;
		position: fixed;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.modal {
		position: fixed;
		top: 0;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: rgba(0, 0, 0, 0.25);
		z-index: 9998;
		/* 确保在内容下面 */
	}

	.page-content {
		width: 100vw;
		position: relative;
		background-color: white;
		z-index: 9999;
		/* 确保在遮罩层上面 */
		// padding: 20px;
		/* 可根据需要调整 */
		border-radius: 8px;
		/* 可根据需要调整 */
		box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
		/* 添加阴影以突出内容 */
	}

	.file-picker__box-content {
		position: absolute;
		top: 0;
		right: 0;
		bottom: 0;
		left: 0;
		margin: 1px;
		border: 1px #eee solid;
		border-radius: 5px;
		overflow: hidden;
	}


	.is-add {
		/* #ifndef APP-NVUE */
		display: flex;
		/* #endif */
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
		/* #ifndef APP-NVUE */
		width: 100%;
		display: flex;
		box-sizing: border-box;
		/* #endif */
		flex-wrap: wrap;
		margin: -5px;
	}

	.file-picker__box {
		position: relative;
		width: 33.3%;
		height: 0;
		padding-top: 33.3%;
		/* #ifndef APP-NVUE */
		box-sizing: border-box;
		/* #endif */
	}

	.file-image {
		width: 100%;
		height: 100%;
	}

	.file-info {
		top: 75%;
		width: 100%;
		height: 25%;
		background: rgba(238, 238, 238, 0.9);
		/* opacity: 0.3; */
		position: absolute;
		z-index: 35;
		font-size: 12px;
		/* color: darkgreen; */
		text-align: center;
	}
</style>
