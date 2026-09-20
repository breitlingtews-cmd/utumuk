# PBeidouProbePlugin桓参北斗探针插件使用文档

插件类型：原生语言插件

适用型号：BDP-2910

支持平台:  IOS

集成方法：将*PBeidouProbePlugin*文件夹置于项目根目录*nativeplugins*文件夹下，并在清单文件*app-plus*节点中配置原生语言插件：

```json
"nativePlugins" : {
    "PBeidouProbePlugin" : {
        "__plugin_info__" : {
            "name" : "北斗探针",
            "description" : "北斗探针SDK",
            "platforms" : "iOS",
            "url" : "",
            "android_package_name" : "",
            "ios_bundle_id" : "",
            "isCloud" : false,
            "bought" : -1,
            "pid" : "",
            "parameters" : {}
        }
    }
}
```

## 使用方法：

### 1.在页面或者JS中导入插件模块：

```tsx
const beidouDeviceModule = uni.requireNativePlugin('PBeidouProbePlugin-BeidouDeviceModule')
```

### 2.方法说明：


#### beidouDeviceModule.searchProbeSync(Object)

扫描设备。

> 使用方法：searchProbeSync({'name': '搜索设备'})，返回deviceList字符串数组。


#### beidouDeviceModule.connectProbeSync(Object)

连接制定设备

> 使用方法：connectProbeSync({deviceId:deviceId})  将扫描设备searchProbeSync方法返回列表中的某个设备名称传入deviceId，从而连接设备。默认有内置差分账号的话会进行差分连接，精度可达亚米级。


#### beidouDeviceModule.getProbeDataSync()

获取设备数据。

> 使用方法： beidouDeviceModule.getProbeDataSync({'name': '获取设备数据'})
> 数据类型如下：(Object-C)
> 
	```objective-c
	@interface HCDeviceInfoBaseModel : NSObject
	
	/// GPS数量
	@property (nonatomic, copy) NSString *gpsCount;
	@property (nonatomic, assign) uint8_t nSatsInUse;
	@property (nonatomic, assign) uint8_t nSatsInView;
	/// 水平精度
	@property (nonatomic, copy) NSString *Dxy;
	/// 垂直精度
	@property (nonatomic, copy) NSString *Dz;
	/// 定位状态原始值
	@property (nonatomic, assign) NSInteger gpsLevelValue;
	/// 定位状态
	@property (nonatomic, copy) NSString *gpsLevel;
	/// 经度方位
	@property (nonatomic, copy) NSString *longitudeDiretion;
	/// 经度
	@property (nonatomic, copy) NSString *longitude;
	/// 纬度方位
	@property (nonatomic, copy) NSString *latitudeDirection;
	/// 纬度
	@property (nonatomic, copy) NSString *latitude;
	/// 海拔
	@property (nonatomic, assign) double height;
	/// 高程异常值
	@property (nonatomic, assign) double altitudeExceptionValue;
	/// 电量
	@property (nonatomic, copy) NSString *electricity;
	/// 加速度
	@property (nonatomic, copy) NSArray<NSString *> *accelerationList;
	/// 角速度
	@property (nonatomic, copy) NSArray<NSString *> *angularVelocityList;
	/// NEMA原始数据，在获取差分数据时需要用到
	@property (nonatomic, copy) NSString *nmeaSourceText;
	/// 差分延时
	@property (nonatomic, copy) NSString *diffDelayTime;
	/// HDOP水平精度因子
	@property (nonatomic, copy) NSString *hdop;
	/// VDOP垂直精度因子
	@property (nonatomic, copy) NSString *vdop;
	/// PDOP位置精度因子
	@property (nonatomic, copy) NSString *pdop;
	/// UTC时间
	@property (nonatomic, copy) NSString *UTC;
	/// 创建时间
	@property (nonatomic, strong) NSDate *createTime;
	/// 卫星数据
	@property (nonatomic, strong) NSMutableArray<HCSatelliteRecordModel *> *satelliteRecordModelList;
	@property (nonatomic, strong) HCDeviceVerInfoModel *deviceInfoModel;
	
	- (instancetype)initWithModel:(HCDeviceInfoBaseModel *)model;
	
	@end
	```


#### beidouDeviceModule.stopSearchProbeSync()

停止扫描设备。

> 使用方法：beidouDeviceModule.stopSearchProbeSync({'name': '停止搜索设备'})

#### beidouDeviceModule.disConnectProbeSync()

断开当前设备连接。

> 使用方法：beidouDeviceModule.disConnectProbeSync({'name': '断开设备连接'})



