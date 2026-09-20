const systemLocation = {
    getLocation(store) {
        uni.getLocation({
            type: 'wgs84',
            success: (res) => {
                console.log('系统定时获取位置成功', res);
                store.commit('SET_LOCATION_INFO', { type: 'wgs84', source: 'gps', ...res });
            },
            fail: (err) => {
                console.log('获取位置失败', err);
            }
        });
    },
    startLocationUpdates(store) {
        uni.startLocationUpdate({
            type: 'wgs84',
            success: () => console.log('开启接收位置消息成功'),
            fail: (err) => console.error('开启接收位置消息失败：', err),
            complete: (msg) => console.log('调用开启接收位置消息 API 完成')
        });
        uni.onLocationChange((result) => {
            console.log('location change', result);
            store.commit('SET_LOCATION_INFO', { type: 'wgs84', source: 'gps', ...result });
        });
    },
    stopLocationUpdates() {
      uni.offLocationChange((res)=>{
		    console.log(res);
	  });
	  uni.stopLocationUpdate()
    }
};

export default systemLocation;
