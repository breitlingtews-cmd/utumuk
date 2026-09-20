/**
 * 网络状态检测
 */
class NetWorkHandle {
	constructor(args) {
		return args;
	}
	/* 获取网络当前状态 */
	getNetWorkStatus(store) {
		let networkType;
		return new Promise((resolve, reject) => {
			uni.getNetworkType({
				success: (res) => {
					networkType = res.networkType;
					let preStatus = store.state.networkstatus.status
					// console.log('pre网络状态:',store.state.networkstatus.status)
					if(networkType !== preStatus){
						switch (networkType) {
							case 'unknown':
								this.showToast('未知的网络状态')
								break;
							case 'wifi':
								this.showToast('已切换至wifi网络')
								break;
							case '4g':
								this.showToast('已切换至4g网络')
								break;
							case '3g':
								this.showToast('已切换至3g网络')
								break;
							case '2g':
								this.showToast('已切换至2g网络')
								break;
							case 'none':
								this.showToast('当前无网络连接,请检查网络(已自动开启离线模式)', 'bottom', 'none', 3000)
								break;
						}
						if(networkType !== 'none'){
							// 由离线状态到在线状态
							if(preStatus === 'none'){
								this.showToast('网络已恢复(已自动关闭离线模式)', 'bottom', 'none', 3000)
								//上传离线数据，拉取最新数据,同步数据
								store.dispatch('onlineSync')
							}
						} else if (networkType === 'none') {
							store.dispatch('offline')
						}
					}
					store.commit('SET_NETWORK_INFO', networkType);
					resolve(true)
				}
			})
		})


	}

	/* 网络状态变化检测 */
	netWorkChange(store) {
		let status;
		uni.onNetworkStatusChange(res => {
			/* isConnected:当前是否有网络连接,
			 * networkType:网络类型
			 */
			status = res.isConnected;
			if (res.isConnected) {
				switch (res.networkType) {
					case 'unknown':
						this.showToast('未知的网络状态')
						break;
					case 'wifi':
						this.showToast('已切换至wifi网络')
						break;
					case '4g':
						this.showToast('已切换至4g网络')
						break;
					case '3g':
						this.showToast('已切换至3g网络')
						break;
					case '2g':
						this.showToast('已切换至2g网络')
						break;
					case 'none':
						this.showToast('当前无网络连接,请检查网络')
						break;
				}
			} else {
				this.showToast('网络连接不可用,请检查网络');
			}
			// 响应式修改网络状态

		})
	}

	/* 自定义toast提示框,分平台,如需更多扩展,请参考:https://www.html5plus.org/doc/zh_cn/nativeui.html#plus.nativeUI.toast
	 *给了三个参数,toast垂直位置和icon都有默认值,改变只需传入不同参数即可,app原生弹框太丑,故分平台进行了编写
	 */
	showToast(message, position = 'bottom', icon = 'none', duration = 2000) {
		// #ifdef APP-PLUS
		const styles = {
			verticalAlign: String(position),
			duration: duration > 2000 ? 'long' : 'short'
		}
		plus.nativeUI.toast(message, styles);
		// #endif
		// #ifdef MP || H5
		uni.showToast({
			title: String(message),
			icon: String(icon),
			position: String(position),
			duration: duration
		})
		// #endif
	}
}
export default NetWorkHandle;
