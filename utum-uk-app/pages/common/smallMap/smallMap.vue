<template>
	<view class="warp">
		<view id="map" class="map"></view>
		<view class="renderjs" id="renderjs-view" :onlymarker="onlymarker" :direction="direction"
			:change:direction="leafletMap.updateDirection" :change:onlymarker="leafletMap.updateOnlymarker"></view>
	</view>
</template>

<script>
	import '@/libs/leaflet/leaflet.css';
	import proj4 from 'proj4';
	import proj4module from '@/static/proj4.js';

	export default {
		props: {
			conrdX: {
				type: [String, Number],
				required: true,
			},
			cordY: {
				type: [String, Number],
				required: true,
			},
			code: {
				type: String,
				required: true,
			},
			epsg: {
				type: [String, Number],
				required: true,
			},
		},
		data() {
			return {
				onlymarker: [],
				selfMarker: null,
				direction: ''
			};
		},
		watch: {
			conrdX: 'translateCoordinates',
			cordY: 'translateCoordinates',
			epsg: 'translateCoordinates',
		},
		mounted() {
			this.translateCoordinates();
			this.getCurrentLocation();
		},
		methods: {
			translateCoordinates() {
				console.log('Received props:', this.conrdX, this.cordY, this.code, this.epsg);

				let fromepsg = 'EPSG:' + this.epsg;
				proj4module.proj4ext(proj4);

				if (!proj4.defs[fromepsg] || !proj4.defs["EPSG:4326"]) {
					console.error('Coordinate systems not defined in proj4:', fromepsg, "EPSG:4326");
					return;
				}

				let from = proj4.defs[fromepsg];
				let to = proj4.defs["EPSG:4326"];
				let transformPoint = proj4(from, to, [parseFloat(this.conrdX), parseFloat(this.cordY)]);

				console.log('Transformed coordinates:', transformPoint);

				if (Array.isArray(transformPoint) && transformPoint.length === 2) {
					this.onlymarker = [...transformPoint, this.code];

					console.log('Final onlymarker array:', this.onlymarker);
				} else {
					console.error('Transformation failed:', transformPoint);
				}
			},
			getCurrentLocation() {
				uni.getLocation({
					type: 'wgs84',
					success: (res) => {
						const {
							latitude,
							longitude
						} = res;
						this.selfMarker = {
							lat: latitude,
							lng: longitude
						};
						console.log('Self marker:', this.selfMarker);

						// Add self marker to onlymarker
						this.onlymarker.push(this.selfMarker);
						console.log('Updated onlymarker with self location:', this.onlymarker);
					},
					fail: (error) => {
						console.error('Error getting current location:', error);
					}
				});
			},
			getDirection() {
				uni.onCompassChange((res) => {
					this.direction = res.direction;
					console.log('Current direction:', this.direction);
				});
			},
		},
	};
</script>

<script module="leafletMap" lang="renderjs">
	import * as L from 'leaflet';

	export default {
		data() {
			return {
				map: null,
				marker: null,
				onlymarker: [],
				selfMarker: null,
				direction: '',
				iconsize: 20,
			};
		},
		mounted() {
			this.initMap();
		},
		methods: {
			initMap() {
				if (typeof window === 'undefined') {
					return;
				}

				this.map = L.map('map', {
					center: [30.152976043413357, 115.48423103228087],
					zoom: 10,
					minZoom: 1,
					maxZoom: 24,
					zoomControl: false,
					status: '',
					direction: '',
				});

				// 添加天地图矢量图层
				let tdt_vec = L.tileLayer(
					"http://t2.tianditu.gov.cn/DataServer?T=vec_w&x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98", {

					}
				);

				// 添加天地图标注图层
				let tdt_cva = L.tileLayer(
					"http://t2.tianditu.gov.cn/DataServer?T=cia_w&x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98", {}
				);

				tdt_vec.addTo(this.map);
				tdt_cva.addTo(this.map);
			},
			updateOnlymarker(onlymarker) {
				console.log('updateOnlymarker called with:', onlymarker);
				let myIcon = L.divIcon({
					html: `<svg t="1677140431221" class="locationIcon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3439"  transform: rotate(` +
						this.direction +
						`deg)"><path d="M512 691.72V285.24l-246.35 492.7L512 691.72zM137.98 849.83l344.67-689.34c8.1-16.21 27.81-22.78 44.02-14.68 6.35 3.18 11.5 8.32 14.68 14.68l344.67 689.34c8.1 16.21 1.53 35.93-14.68 44.03a32.8 32.8 0 0 1-25.51 1.62L512 778.64 178.17 895.48c-17.11 5.99-35.83-3.03-41.82-20.13a32.823 32.823 0 0 1 1.63-25.52z" fill="#1296db" p-id="3440"></path></svg>`
				});
				let divIcon = L.divIcon({
					html: `
				  <svg t="1676618670143" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="13222" "><path d="M960 480h-65.6C879.2 293.6 730.4 144.8 544 129.6V64h-64v65.6C293.6 144.8 144.8 293.6 129.6 480H64v64h65.6c15.2 186.4 164 335.2 350.4 350.4v65.6h64v-65.6c186.4-15.2 335.2-164 350.4-350.4h65.6v-64z m-448 352c-176.8 0-320-143.2-320-320s143.2-320 320-320 320 143.2 320 320-143.2 320-320 320z m128-320c0 70.4-57.6 128-128 128s-128-57.6-128-128 57.6-128 128-128 128 57.6 128 128z" p-id="13223" fill="#667dd3"></path></svg> <view>` +
						'' + `</view>`,
					className: 'icon',
					iconSize: this.iconsize,
				});
				if (onlymarker && onlymarker.length >= 3) {
					console.log('Received onlymarker in RenderJS:', onlymarker);

					const latLng = L.latLng(onlymarker[1], onlymarker[0]);

					if (this.marker) {
						this.map.removeLayer(this.marker);
					}
					this.marker = L.marker(latLng, {
          id: onlymarker[2],
          icon: divIcon,
        }).addTo(this.map).bindPopup(`<b>${onlymarker[2]}</b>`).openPopup();

					this.map.setView(latLng, 15);
				}

				if (onlymarker && onlymarker.length === 4 && onlymarker[3].lat && onlymarker[3].lng) {
					const selfLatLng = L.latLng(onlymarker[3].lat, onlymarker[3].lng);

					if (this.selfMarker) {
						this.map.removeLayer(this.selfMarker);
					}
					this.selfMarker = L.marker(selfLatLng, {
							icon: myIcon,
						}).addTo(this.map)
						.openPopup();
				}
			},
			updateDirection(direction) {
				console.log('updateDirection called with:', direction);
				this.direction = direction;
				let element = document.querySelector('.locationIcon');
				if (element) {
					element.style.transform = 'rotate(' + this.direction + 'deg)';
				}
			},
			updateIconSize() {
				const zoom = this.map.getZoom();
				this.iconsize = 300 / zoom;
			},
			// receivedirection(newValue, oldValue, ownerInstance, instance) {
			//   // console.log('receivedirection执行');
			//   this.direction = newValue
			//   let element = document.querySelector('.locationIcon')
			//   if (element) {
			//     element.style.transform = 'rotate(' + this.direction + 'deg)'
			//   }
			// },
			// callback(res) {
			//   // console.log(res.direction,'方向');
			//   this.direction = res.direction
			// },
		},
	};
</script>


<style>
	.warp {
		width: 100%;
		height: 100%;
	}

	.map {
		width: 100%;
		height: 100%;
		position: relative;
	}
</style>