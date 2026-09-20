class BluetoothManager {
	constructor() {
		this.deviceListXianXY = [];
		// 服务id
		this.serviceId = '0000ffe0-0000-1000-8000-00805f9b34fb';
		this.characteristicIdNotify = '0000ffe1-0000-1000-8000-00805f9b34fb';
		this.characteristicId2 = '0000ffe2-0000-1000-8000-00805f9b34fb';
		this.messageBuffer = '';
		// 设备状态
		this.isConnected = false;
		this.isTransmitting = false;
		this.isPositioning = false;
		this.positionStatus = 'No Data'; // 初始状态：无数据
		this.name = ""
		this.retryCount = 0

		// 数据对象，用于存储解析后的NMEA 0183消息
		this.data = {
			GNRMC: {
				type: 'GNRMC',
				time: '', // UTC时间
				status: '', // 状态：A = 有效，V = 无效
				latitude: '', // 纬度
				longitude: '', // 经度
				speed: '', // 地面速度，单位为节
				date: '', // 日期，格式为ddmmyy
			},
			GNVTG: {
				type: 'GNVTG',
				trackTrue: '', // 真实航向
				speedKnots: '', // 地面速度，单位为节
				speedKmh: '', // 地面速度，单位为公里/小时
			},
			GNGGA: {
				type: 'GNGGA',
				time: '', // UTC时间
				latitude: '', // 纬度
				longitude: '', // 经度
				fixQuality: '', // 定位质量指示
				satellites: '', // 使用的卫星数量
				hdop: '', // 水平精度因子
				altitude: '', // 天线高度
				differentialAge: '', // 差分龄期
				differentialStation: '', // 差分站ID
			},
			GNZDA: {
				type: 'GNZDA',
				time: '', // UTC时间
				day: '', // 日
				month: '', // 月
				year: '', // 年
			},
			GNGST: {
				type: 'GNGST',
				time: '', // UTC时间
				rms: '', // 伪距误差估计
			},
			GPGSA: {
				type: 'GPGSA',
				mode: '', // 模式：自动选择2D/3D
				fixType: '', // 定位类型：1 = 无效，2 = 2D定位，3 = 3D定位
				satellitesUsed: [], // 使用中的卫星PRN号
				pdop: '', // 位置精度因子
				hdop: '', // 水平精度因子
				vdop: '', // 垂直精度因子
			},
			BDGSA: {
				type: 'BDGSA',
				mode: '', // 模式：自动选择2D/3D
				fixType: '', // 定位类型：1 = 无效，2 = 2D定位，3 = 3D定位
				satellitesUsed: [], // 使用中的卫星PRN号
				pdop: '', // 位置精度因子
				hdop: '', // 水平精度因子
				vdop: '', // 垂直精度因子
			},
			GAGSA: {
				type: 'GAGSA',
				mode: '', // 模式：自动选择2D/3D
				fixType: '', // 定位类型：1 = 无效，2 = 2D定位，3 = 3D定位
				satellitesUsed: [], // 使用中的卫星PRN号
				pdop: '', // 位置精度因子
				hdop: '', // 水平精度因子
				vdop: '', // 垂直精度因子
			},
			GLGSA: {
				type: 'GLGSA',
				mode: '', // 模式：自动选择2D/3D
				fixType: '', // 定位类型：1 = 无效，2 = 2D定位，3 = 3D定位
				satellitesUsed: [], // 使用中的卫星PRN号
				pdop: '', // 位置精度因子
				hdop: '', // 水平精度因子
				vdop: '', // 垂直精度因子
			},
			GPGSV: {
				type: 'GPGSV',
				messageCount: '', // 消息总数
				messageNumber: '', // 本条消息编号
				satellitesInView: '', // 可见卫星总数
				satelliteInfo: '', // 卫星信息
			},
			BDGSV: {
				type: 'BDGSV',
				messageCount: '', // 消息总数
				messageNumber: '', // 本条消息编号
				satellitesInView: '', // 可见卫星总数
				satelliteInfo: '', // 卫星信息
			},
			GAGSV: {
				type: 'GAGSV',
				messageCount: '', // 消息总数
				messageNumber: '', // 本条消息编号
				satellitesInView: '', // 可见卫星总数
				satelliteInfo: '', // 卫星信息
			},
			GLGSV: {
				type: 'GLGSV',
				messageCount: '', // 消息总数
				messageNumber: '', // 本条消息编号
				satellitesInView: '', // 可见卫星总数
				satelliteInfo: '', // 卫星信息
			},
		};
	}

	// 初始化蓝牙模块并开始扫描设备
	discoveryDevices(pushDevice) {
		console.log('enter search ble bluetooth func');
		uni.openBluetoothAdapter({
			success: (res) => {
				if (res && res.errMsg && res.errMsg === 'openBluetoothAdapter:ok') {
					this.startScanDevice();
					this.startListenDeviceFound(pushDevice);
				}
			},
			fail: (res) => {
				console.log("uni.openBluetoothAdapter fail:", res);
				switch (res.errCode) {
					case 10001:
						console.log("uni.openBluetoothAdapter fail: 当前蓝牙适配器不可用");
						break;
					default:
				}
			}
		});
	}

	// 开始扫描蓝牙设备
	startScanDevice() {
		uni.startBluetoothDevicesDiscovery({
			success: (res) => {
				// console.log("uni.startBluetoothDevicesDiscovery success:", res);
			},
			fail: (res) => {
				console.log("uni.startBluetoothDevicesDiscovery fail:", res);
			}
		});

		uni.onBLEConnectionStateChange((res) => {
			// 该方法回调中可以用于处理连接意外断开等异常情况
			console.log(`设备ID ${res.deviceId} 状态改变, connected: ${res.connected}`)

			this.isConnected = res.connected;

			if (!res.connected) {

				this.positionStatus = "No Data"
				this.isTransmitting = res.connected
				this.isPositioning = res.connected

				if (this.retryCount < 10) {
					this.connDevice(res.deviceId, this.name)
				}

				this.retryCount += 1

			}

		})
	}

	// 开始监听发现的蓝牙设备
	startListenDeviceFound(pushDevice) {
		uni.onBluetoothDeviceFound((res) => {
			let devices = res.devices.map(item => {
				return {
					name: item.localName || item.name,
					value: item.deviceId
				};
			}).filter(item => item.name);

			devices.forEach(item => {
				pushDevice(item);
			});
		});
	}

	// 连接到指定的蓝牙设备
	connDevice(deviceId, name) {
		console.log("choosed deviceId: ", deviceId);
		uni.createBLEConnection({
			deviceId,
			success: (res) => {
				this.isConnected = true;
				this.name = name
				uni.setBLEMTU({
					deviceId: deviceId,
					mtu: 22512
				})
				setTimeout(() => {
					this.getDeviceService(deviceId, () => {
						this.startNotify(deviceId);
					});
				}, 1000); // 延时以确保连接完成后能获取到服务信息
				this.stopScanDevice();
			},
			fail: (res) => {
				console.log("uni.createBLEConnection fail:", res);
				this.isConnected = false;
			}
		});
	}

	// 停止扫描蓝牙设备
	stopScanDevice() {
		uni.stopBluetoothDevicesDiscovery({
			success: (res) => {
				console.log("uni.stopBluetoothDevicesDiscovery success:", res);
			}
		});
	}

	// 获取设备服务
	getDeviceService(deviceId, callback) {
		uni.getBLEDeviceServices({
			deviceId,
			success: (res) => {
				setTimeout(() => {
					this.getDeviceServiceCharacteristics(deviceId, callback);
				}, 20);
			},
			fail: (res) => {
				console.log("uni.getBLEDeviceServices fail:", res);
			}
		});
	}

	// 获取设备特征值
	getDeviceServiceCharacteristics(deviceId, callback) {
		uni.getBLEDeviceCharacteristics({
			deviceId,
			serviceId: this.serviceId,
			success: (res) => {
				console.log("getBLEDeviceCharacteristics", res);
				if (callback) {
					callback();
				}
			},
			fail: (res) => {
				console.log("uni.getDeviceServiceCharacteristics fail:", res);
			}
		});
	}

	// 启用通知功能
	startNotify(deviceId) {
		console.log("enter startNotify");
		console.log("deviceId", deviceId);
		console.log("this.serviceId", this.serviceId);
		console.log("this.characteristicIdNotify", this.characteristicIdNotify);
		uni.notifyBLECharacteristicValueChange({
			state: true,
			deviceId,
			serviceId: this.serviceId,
			characteristicId: this.characteristicIdNotify,
			success: (res) => {
				console.log("uni.notifyBLECharacteristicValueChange success:", res);
				this.isTransmitting = true;
			},
			fail: (res) => {
				console.log("uni.notifyBLECharacteristicValueChange fail:", res);
				this.isTransmitting = false;
			}
		});
	}

	// 写入命令到蓝牙设备
	writeCommand(deviceId, command, ck, failfun) {
		this.startListenble((buf) => {
			ck(buf);
		});
		const subCommandArray = this.splitArr(command, 20);
		this.sendCommand(deviceId, this.serviceId, this.characteristicId2, subCommandArray, 0);
	}

	// 发送命令到蓝牙设备
	sendCommand(deviceId, serviceId, characteristicId2, commands, index, callback) {
		uni.writeBLECharacteristicValue({
			deviceId,
			serviceId,
			characteristicId: characteristicId2,
			value: commands[index],
			success: (res) => {
				if (index >= commands.length - 1) {
					if (callback) {
						callback();
					}
				} else {
					this.sendCommand(deviceId, serviceId, characteristicId2, commands, ++index,
						callback);
				}
			},
			fail: (res) => {
				console.log('uni.writeBLECharacteristicValue fail', res.errMsg);
			}
		});
	}

	startListenble() {
		this.messageBuffer = ""; // 初始化消息缓存
		uni.onBLECharacteristicValueChange((res) => {
			const hexString = this.ab2hex(res.value);
			const asciiString = this.parseNMEA0183(hexString);

			// 将数据添加到缓存中
			this.messageBuffer += asciiString;
			console.log(this.messageBuffer)
			// 处理缓存中的完整消息
			let startIndex, endIndex;
			while ((startIndex = this.messageBuffer.indexOf('$')) !== -1 && (endIndex = this.messageBuffer
					.indexOf('\r\n', startIndex)) !== -1) {
				const nmeaMessage = this.messageBuffer.substring(startIndex, endIndex + 2);
				this.messageBuffer = this.messageBuffer.substring(endIndex + 2);

				const parsedMessage = this.parseNMEAMessage(nmeaMessage);
				if (parsedMessage && parsedMessage.type) {
					this.data[parsedMessage.type] = parsedMessage;
					if (parsedMessage.type === 'GNRMC' || parsedMessage.type === 'GNGGA') {
						this.isPositioning = true
					}
				}
			}
			console.log(this.data)
			const latitude = this.data.GNRMC.latitude || this.data.GNGGA.latitude;
			const longitude = this.data.GNRMC.longitude || this.data.GNGGA.longitude;

			if (latitude && longitude) {
				this.positionStatus = 'Complete Data';
				this.isPositioning = true
			} else if (latitude || longitude) {
				this.positionStatus = 'Partial Data';
				this.isPositioning = false
			} else {
				this.positionStatus = 'No Data';
				this.isPositioning = false
			}
		});
	}

	// 将ArrayBuffer转换为十六进制字符串
	ab2hex(buffer) {
		return Array.prototype.map.call(new Uint8Array(buffer), x => ('00' + x.toString(16)).slice(-2)).join('');
	}

	// 将十六进制字符串转换为ASCII字符串
	parseNMEA0183(hexString) {
		return hexString.match(/.{1,2}/g).map(byte => String.fromCharCode(parseInt(byte, 16))).join('');
	}

	// 解析NMEA消息
	parseNMEAMessage(nmeaMessage) {
		const fields = nmeaMessage.split(',');

		if (!fields.length) {
			return {
				type: 'Error',
				message: 'Empty NMEA message'
			};
		}

		const type = fields[0];
		switch (type) {
			case '$GNRMC':
				return this.parseGNRMC(fields);
			case '$GNVTG':
				return this.parseGNVTG(fields);
			case '$GNGGA':
				return this.parseGNGGA(fields);
			case '$GNZDA':
				return this.parseGNZDA(fields);
			case '$GNGST':
				return this.parseGNGST(fields);
			case '$GPGSA':
			case '$BDGSA':
			case '$GAGSA':
			case '$GLGSA':
				return this.parseGSA(fields);
			case '$GPGSV':
			case '$BDGSV':
			case '$GAGSV':
			case '$GLGSV':
				return this.parseGSV(fields);
			default:
				return {
					type: 'Unknown', message: nmeaMessage
				};
		}
	}

	// 各类NMEA消息的解析方法
	parseGNRMC(fields) {
		if (fields.length < 12) {
			return {
				type: 'Error',
				message: 'Invalid $GNRMC message'
			};
		}
		return {
			type: 'GNRMC',
			time: fields[1],
			status: fields[2],
			latitude: this.convertToDecimal(fields[3], fields[4]) * 0.01,
			longitude: this.convertToDecimal(fields[5], fields[6]) * 0.01,
			speed: parseFloat(fields[7]),
			date: fields[9],
		};
	}

	parseGNVTG(fields) {
		if (fields.length < 9) {
			return {
				type: 'Error',
				message: 'Invalid $GNVTG message'
			};
		}
		return {
			type: 'GNVTG',
			trackTrue: parseFloat(fields[1]),
			speedKnots: parseFloat(fields[5]),
			speedKmh: parseFloat(fields[7]),
		};
	}

	parseGNGGA(fields) {
		if (fields.length < 15) {
			return {
				type: 'Error',
				message: 'Invalid $GNGGA message'
			};
		}
		return {
			type: 'GNGGA',
			time: fields[1],
			latitude: this.convertToDecimal(fields[2], fields[3]) * 0.01,
			longitude: this.convertToDecimal(fields[4], fields[5]) * 0.01,
			fixQuality: parseInt(fields[6], 10),
			satellites: parseInt(fields[7], 10),
			hdop: parseFloat(fields[8]),
			altitude: parseFloat(fields[9]),
			altitudeUnit: fields[10],
			differentialAge: fields[13] || null,
			differentialStation: fields[14] || null,
		};
	}

	parseGNZDA(fields) {
		if (fields.length < 6) {
			return {
				type: 'Error',
				message: 'Invalid $GNZDA message'
			};
		}
		return {
			type: 'GNZDA',
			time: fields[1],
			day: parseInt(fields[2], 10),
			month: parseInt(fields[3], 10),
			year: parseInt(fields[4], 10),
		};
	}

	parseGNGST(fields) {
		if (fields.length < 3) {
			return {
				type: 'Error',
				message: 'Invalid $GNGST message'
			};
		}
		return {
			type: 'GNGST',
			time: fields[1],
			rms: parseFloat(fields[2]),
		};
	}

	parseGSA(fields) {
		if (fields.length < 18) {
			return {
				type: 'Error',
				message: `Invalid ${fields[0]} message`
			};
		}
		return {
			type: fields[0].substring(1),
			mode: fields[1],
			fixType: parseInt(fields[2], 10),
			satellitesUsed: fields.slice(3, 15).filter(sat => sat !== ''),
			pdop: parseFloat(fields[15]),
			hdop: parseFloat(fields[16]),
			vdop: parseFloat(fields[17]),
		};
	}

	parseGSV(fields) {
		if (fields.length < 8) {
			return {
				type: 'Error',
				message: `Invalid ${fields[0]} message`
			};
		}
		return {
			type: fields[0].substring(1),
			messageCount: parseInt(fields[1], 10),
			messageNumber: parseInt(fields[2], 10),
			satellitesInView: parseInt(fields[3], 10),
			satelliteInfo: fields.slice(4, -1).join(','),
		};
	}

	// 将经纬度转换为十进制格式
	convertToDecimal(coordinate, direction) {
		if (!coordinate || !direction) return null;
		const degrees = parseInt(coordinate.slice(0, -7), 10);
		const minutes = parseFloat(coordinate.slice(-7));
		let decimal = degrees + minutes / 60;
		if (direction === 'S' || direction === 'W') {
			decimal *= -1;
		}
		return decimal;
	}


	// 每5秒返回一次提取的数据
	getDataReturn(store) {

		const latitude = this.data.GNRMC.latitude || this.data.GNGGA.latitude;
		const longitude = this.data.GNRMC.longitude || this.data.GNGGA.longitude;


		const result = {
			position: {
				latitude,
				longitude,
			},
			altitude: this.data.GNGGA.altitude,
			satellites: this.data.GNGGA.satellites,
			fixQuality: this.data.GNGGA.fixQuality,
			accuracy: this.data.GNGGA.hdop,
			pdop: this.data.GPGSA.pdop,
			altitudeAccuracy: this.data.GPGSA.vdop,
			time: this.data.GNRMC.time || this.data.GNGGA.time,
			isConnected: this.isConnected,
			isTransmitting: this.isTransmitting,
			isPositioning: this.isPositioning,
			positionStatus: this.positionStatus,
		};


		store.commit('SET_LOCATION_INFO', {
			type: 'BDTZ',
			source: 'BDTZ',
			...result.position,
			...result
		});

	}


	// 关闭蓝牙设备连接
	closeConn(deviceId) {
		uni.closeBLEConnection({
			deviceId,
			success: (res) => {
				console.log('uni.closeBLEConnection success', res);
				this.isConnected = false;
				this.isTransmitting = false;
				this.isPositioning = false;
				this.positionStatus = 'No Data';
			},
			fail: (res) => {
				console.log('uni.closeBLEConnection fail', res);
			}
		});
	}
}

// 导出类
export default BluetoothManager;