<template>
	<view class="w-100 ">

		<view class="w-100" v-if="bluetoothManager.isConnected">
			<uni-card :title="bluetoothManager.name"
				:extra="bluetoothManager.isPositioning?'正在定位....':bluetoothManager.isTransmitting?'数据传输中....':bluetoothManager.isConnected?'已连接':'连接中'"
				thumbnail="/static/images/bdProbe/bdProbe.png">
				<view v-if="bluetoothManager.isPositioning">
					<view v-for="(value, key) in displayData" :key="key" class="data-row">
						<text class="title">{{ key }}</text>
						<text class="value">{{ value }}</text>
					</view>
				</view>
			</uni-card>
		</view>
		<uni-list-item clickable v-for="item in bluetoothList" @click="connetBlue(item.value , item.name)"
			:title="item.name"></uni-list-item>


	</view>

</template>
<!-- 北斗探针设备蓝牙连接 -->
<script>
	import BluetoothManager from '@/public/common/bluetooth.js';
	import store from '@/store'
	export default {
		data() {

			return {
				bluetoothList: [],
			}

		},
		computed: {
			// 计算属性的 getter
			bluetoothManager: function() {
				// `this` 指向 vm 实例
				return store.state.location.bluetoothManager
			},
			displayData() {
				return {
					
						"纬度":	store.state.location.bluetoothManager.data.GNRMC.latitude || store.state.location.bluetoothManager.data.GNGGA.latitude,
						"经度":	store.state.location.bluetoothManager.data.GNRMC.longitude || store.state.location.bluetoothManager.data.GNGGA.longitude,
						"高程(米)": store.state.location.bluetoothManager.data.GNGGA.altitude,
						"卫星数量": store.state.location.bluetoothManager.data.GNGGA.satellites,
						"定位模型": store.state.location.bluetoothManager.data.GNGGA.fixQuality,
						"水平精度(米)": store.state.location.bluetoothManager.data.GNGGA.hdop,
						"位置精度(米)": store.state.location.bluetoothManager.data.GPGSA.pdop,
						"垂直精度(米)": store.state.location.bluetoothManager.data.GPGSA.vdop,
						"时间": store.state.location.bluetoothManager.data.GNRMC.time || store.state.location.bluetoothManager.data.GNGGA.time,
						"连接状态": store.state.location.bluetoothManager.isConnected?'连接':'未连接',
						"数据传输状态": store.state.location.bluetoothManager.isTransmitting?'传输中':'未传输',
						"定位状态": store.state.location.bluetoothManager.isPositioning?'定位中':'正在获取定位信息....',
						"定位数据": store.state.location.bluetoothManager.positionStatus?'解析成功':'解析数据中.....',
				};
			}
		},
		methods: {

			connetBlue(id, name) {

				if (!store.state.location.bluetoothManager.isConnected) {
					store.state.location.bluetoothManager.connDevice(id, name);
					store.state.location.bluetoothManager.connDevice(id, name);
					store.state.location.bluetoothManager.startListenble()
				}


				// 设置每5秒返回一次数据的回调
				// store.state.location.bluetoothManager.startDataReturnInterval((data) => {
				// 	console.log('返回的数据:', data);
				// 	// reviceData.value = data
				// });
			}

		},
		mounted() {

			console.log(store.state.location.bluetoothManager);

			if (!store.state.location.bluetoothManager) {
				store.state.location.bluetoothManager = new BluetoothManager()

			}



			// store.state.location.bluetoothManager = new BluetoothManager();


			if (!store.state.location.bluetoothManager.isConnected) {

				store.state.location.bluetoothManager.discoveryDevices((device) => {
					console.log('发现设备:----------', device);
					// 检查设备是否已经在列表中
					this.bluetoothList.push(device);
				});
			} else {
				uni.getConnectedBluetoothDevices({
					services: ['00002902-0000-1000-8000-00805f9b34fb'],
					success: (res) => {
						console.log(res)
						if (res.devices.length > 1) {
							console.log(res.devices[0])
						} else {
							store.state.location.bluetoothManager.isConnected = false;
							store.state.location.bluetoothManager.discoveryDevices((device) => {
								console.log('发现设备:----------', device);
								// 检查设备是否已经在列表中
								this.bluetoothList.push(device);
							});
						}

					}
				})
			}
			store.state.location.bluetoothManager.retryCount = 0

		},
		onHide() {
			uni.stopBluetoothDevicesDiscovery({
				success: (res) => {
					console.log("uni.stopBluetoothDevicesDiscovery success:", res);
				}
			});
		},
		destroyed() {
			uni.stopBluetoothDevicesDiscovery({
				success: (res) => {
					console.log("uni.stopBluetoothDevicesDiscovery success:", res);
				}
			});
		},
		beforeDestroy() {
			uni.stopBluetoothDevicesDiscovery({
				success: (res) => {
					console.log("uni.stopBluetoothDevicesDiscovery success:", res);
				}
			});
		},
		onBackPress() {
			uni.stopBluetoothDevicesDiscovery({
				success: (res) => {
					console.log("uni.stopBluetoothDevicesDiscovery success:", res);
				}
			});
		}


	}
</script>

<style scoped>
	.data-row {
	  display: flex;
	  justify-content: space-between;
	  padding: 10px;
	  border-bottom: 1px solid #ccc;
	}
	
	.title {
	  font-weight: bold;
	}
	
	.value {
	  text-align: right;
	}
</style>