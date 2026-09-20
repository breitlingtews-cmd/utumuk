import store from '@/store'

import strUtils from './strUtils'
import file from './file'
import offline from './offline'
import type { TableName } from './offline'

import upload from "./upload"

import {syncTableData} from '@/api/system/sync'


/**
 * 根据id和tableName 查询本地数据库中的
 */
export type OfflineOperation = {
	projectId?:string
	id?:string
	tableName?:TableName
	operationType?:'INSERT'|'UPDATE'|'DELETE'
	state?:'NEED_HANDLE'|'HANDLING'|'HANDLED'
	data?:object

}



const generateOfflineOperation = (id:string,tableName:TableName,operationType:'INSERT'|'UPDATE'|'DELETE') => {
	let off:OfflineOperation = {};
	off.projectId = store.state.project.projectId;
	off.id = id;
	off.tableName = tableName;
	off.operationType = operationType;
	off.state = 'NEED_HANDLE';
	return off;
}



const projectOfflineOperationSuffix = "OfflineOperations"
const projectFileOperationSuffix = "FileOperations"

// autoSync 同步锁，防止网络抖动时重复执行
let isSyncing = false;


/**
 * 插入一条离线操作数据
 */
const insertOfflineOperation = (id:string,tableName:TableName,operationType:'INSERT'|'UPDATE'|'DELETE') =>{
	let offOperation =  generateOfflineOperation(id,tableName,operationType);
	
	/**
	 * 根据项目id获取存储的待处理记录
	 * 这里为空时会返回一个'' 所有后面用字符串判空的方式去进行判空
	 */
	let offlineOperations:Array<OfflineOperation> =  uni.getStorageSync(store.state.project.projectId + projectOfflineOperationSuffix);
	
	if(!offlineOperations){
		offlineOperations = []
	}
	
	console.log("offlineOperations",offlineOperations);
	
	/**
	 * 如果为空则新建一个离线操作
	 */
	if(strUtils.isEmpty(offlineOperations as any)){
		offlineOperations = [offOperation];
		
		uni.setStorageSync(store.state.project.projectId + projectOfflineOperationSuffix,offlineOperations);
	}else{
		/**
		 * 如果不为空 检查之前的是否存有此id，有则进行更新操作，无则进行插入操作
		 */
		// offlineOperations.push(offOperation);
		let index = offlineOperations.findIndex((el) => {
			return el.id == id;
		});
		
		if(index >= 0){
			offlineOperations[index] = offOperation;
		}else{
			offlineOperations.push(offOperation);
		}
		uni.setStorageSync(store.state.project.projectId + projectOfflineOperationSuffix,offlineOperations);
	}

}


/**
 * 执行离线上传操作
 */
const handleOfflineOperationList = async () => {

	let offlineOperations:Array<OfflineOperation> =  uni.getStorageSync(store.state.project.projectId + projectOfflineOperationSuffix);
	console.log('offlineOperations',offlineOperations)
	if(strUtils.isEmpty(offlineOperations as any)){
		uni.showToast({
			title: "当前项目无离线缓存数据！",
			icon: "none",
			duration: 1000
		})
	} else {
		
		/**
		 * 同步进行循环
		 */
		for(let i = 0; i < offlineOperations.length;i++){
			offlineOperations[i].state = "HANDLING";
		
			   let handleSuccessOrNot = await handleOfflineOperation(offlineOperations[i]);
			   
			   if(handleSuccessOrNot){
				   offlineOperations[i].state = "HANDLED";
				   
				   	/**
				   	 * 正常循环结束
				   	 */
				   if(offlineOperations.length == i+1){
				   		uni.removeStorageSync(store.state.project.projectId + projectOfflineOperationSuffix);
						uni.showToast({
							title: "数据上传成功！",
							icon: "success",
							duration: 2000
						})
				   	}

			   }else {
				   	/**
				   	 * 如果出错 ,则中断方法,更新 项目缓存操作对象
				   	 */
				   	offlineOperations.splice(0,i-1);
				   	uni.setStorageSync(store.state.project.projectId + projectOfflineOperationSuffix,offlineOperations);

					uni.showToast({
						title: "成功上传" + i + "条数据,还有" + offlineOperations.length + "条数据待上传！",
						icon: "none",
						duration: 2000
					})
					return;
			   }
		}
	}
}


/**
 * 处理单条OfflineOperation数据
 * 	总会返回resolve的情况，以便handleOfflineOperationList中的for循环能够同步进行
 * 
 */
const handleOfflineOperation =  (offlineOperation:OfflineOperation) => {
	
	let whereObj = {
		id:offlineOperation.id
	}
	
	return new Promise((resolve,reject)=> {
		offline.getOneObj(whereObj,offlineOperation.tableName).then( async (result) => {
			
			console.log("getOneObj  result",result);

			// 考虑到数据删除的情况

			let singleData = result;
			offlineOperation.operationType = result?offlineOperation.operationType:"DELETE";
			offlineOperation.data = singleData;

				/**
				 * 将数据传到远端
				 */
			let res:any =await syncTableData(offlineOperation)
			if(res.code == 200){
					resolve(true)
			}else{
					resolve(false)
			}

		}).catch(e=>{
			console.log('同步错误',e)
			resolve(false)
		})
	})
	
}

/**
 * 和 UkImageVedio
 */
export 	type ImageOrVideoPath = {
		type ? : "IMAGE" | "VIDEO"
		url ? : string//本地路径
		remote ? :Boolean//是否oss上传成功
		remoteUrl ? : string//远端路径
		fileSize ? : number
		boreCode?:string
		description?:string
	}


export type FileOperation = {
		type ? : "IMAGE" | "VIDEO"
		localPath ? : string//本地路径
		remote ? :Boolean//是否oss上传成功
		key ? : string//远端路径 也就是key  用此key 加上oss前缀就可以访问到文件
		state?:'NEED_HANDLE'|'HANDLING'|'HANDLED'|'NEED_SUBMIT'
		fileSize?:number
		process?:number//默认填进去的是0
		boreCode?:string
		description?:string
		createTime?:string
	}



/**
 * 插入一条离线文件待处理数据
 * 
 */
const insertFileOperation = (imageOrVideo:ImageOrVideoPath) =>{
	
	
	let fileOperation:FileOperation = {
		type:imageOrVideo.type,
		localPath:imageOrVideo.url,
		key:imageOrVideo.remoteUrl,
		state:imageOrVideo.remote ? 'HANDLED' : 'NEED_SUBMIT',
		fileSize:imageOrVideo.fileSize,
		boreCode:imageOrVideo.boreCode,
		description:imageOrVideo.description,
		createTime:strUtils.getTimeStr(),
		process:imageOrVideo.remote ? 100 : 0,
		remote:imageOrVideo.remote
	}
	
	/**
	 * 根据项目id获取存储的待处理记录
	 */
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	
	/**
	 * 如果为空则新建一个离线操作
	 */
	if(strUtils.isEmpty(fileOperations as any)){
		fileOperations = [fileOperation];
		
		uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,fileOperations);
	}else{
		
		
		/**
		 * 文件key不存在重复情况，直接push
		 */
		fileOperations.push(fileOperation); 
		
		uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,fileOperations);
	}

}

/**
 * 更新文件操作缓存的 状态
 */
const updateFileOperationState = (filePathList:string,state:'NEED_HANDLE'|'HANDLING'|'HANDLED'|'NEED_SUBMIT') => {
	

	
	if(strUtils.isEmpty(filePathList) || filePathList.length < 5 ){
		return;
	}
	
	let strList:Array<string> =  JSON.parse(filePathList);
	
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	
	if(strUtils.isEmpty(fileOperations as any)){
		fileOperations = [];
	}
	
	fileOperations.forEach(el => {
		let tempIndex = strList.findIndex(itemEl => el.key == itemEl);
			
		if(tempIndex >= 0){
			el.state = state;
		}
	})
	
	uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,fileOperations);
	
}

/**
 * 查询当前缓存文件 是否有NEED_SUBMIT
 */
const findFileOperationStateNeedSubmit = () => {
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	if(!fileOperations){
		fileOperations = []
	}
	 let index = fileOperations.findIndex(el => el.state == 'NEED_SUBMIT');
	 
	 return index >= 0;
	
}


/**
 * 更新文件操作缓存的 状态
 */
const removeFileOperationState = (state:'NEED_HANDLE'|'HANDLING'|'HANDLED'|'NEED_SUBMIT') => {


	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	
	let resFileOperations = fileOperations.filter(el => {
		console.log("let resFileOperations = fileOperations.filter(el => {let resFileOperations = fileOperations.filter(el => {")
		file.delFile(el.localPath);
		return el.state != state
		});
	
	uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,resFileOperations);
	
}





	
/**
 * 处理项目缓存文件
 */
const handleFileOperationList = async () => {
	
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	
	if(strUtils.isEmpty(fileOperations as any)){
		uni.showToast({
			title: "当前项目无离线缓存文件！",
			icon: "none",
			duration: 1000
		})
	} else {
		
		for(let i = 0; i < fileOperations.length;i++){
			fileOperations[i].state = "HANDLING";
		
			   let handleSuccessOrNot = await handleFileOperation(fileOperations[i]);
			   
			   if(handleSuccessOrNot){
				   fileOperations[i].state = "HANDLED";
				   
				   	/**
				   	 * 正常循环结束
				   	 */
				   if(fileOperations.length == i+1){
				   		uni.removeStorageSync(store.state.project.projectId + projectFileOperationSuffix);
					}
			   }else {
				   	/**
				   	 * 如果出错 ,则中断方法,更新 项目缓存操作对象
				   	 */
				   	fileOperations.splice(0,i-1);
				   	uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,fileOperations);
					uni.showToast({
						title: "成功上传" + i + "条文件,还有" + fileOperations.length + "条文件待上传！",
						icon: "none",
						duration: 2000
					})
					return;
			   }
		}
		
		
		}
		uni.removeStorageSync(store.state.project.projectId + projectFileOperationSuffix);
		
	}
	
	
/**
 * 处理单条离线文件操作
 */
const handleFileOperation = (fileOperation:FileOperation) => {
	
	console.log("fileOperation",fileOperation);
	
	return new Promise((resolve,reject) => {
		// 上传离线图片视频 todo
	})
}


const getFileOperationList = () => {
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	
	return fileOperations;
}

const setFileOperationList = (fileOperations:Array<FileOperation>) => {
	uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,fileOperations);
	
}

/**
 * 用于待上传情况下，移除单条待上传文件
 */
const deleteOneFileOperation = (key:string) => {
	/**
	 * 根据项目id获取存储的待处理记录
	 */
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
	
	
	if(strUtils.isEmpty(fileOperations as any)){
			return;
	}else{
		
		let findIndex = fileOperations.findIndex((el) => {
			return el.key == key
		})
		
		if(findIndex >= 0){
			// 异步删除删除文件
			file.delFile(fileOperations[findIndex].localPath)

			fileOperations.splice(findIndex,1);
			uni.setStorageSync(store.state.project.projectId + projectFileOperationSuffix,fileOperations);
		}
		
	}
}

/**
 * 利用远端key获取本地文件
 * 
 */
const findLocalFile = (key:string) => {
	
	
	return new Promise((resolve,reject) => {
		let fileOperations:Array<FileOperation> =  uni.getStorageSync(store.state.project.projectId + projectFileOperationSuffix);
		console.log('离线图片列表',fileOperations)
		console.log('当前传入离线key',key)
		if(strUtils.isEmpty(fileOperations as any)){
			resolve(false)
		}else{
			
			let findIndex = fileOperations.findIndex((el) => {
				return el.key == key
			})
			

			if(findIndex >= 0){
				resolve(fileOperations[findIndex])
			} else {
				resolve(false)
			}
			
		}
	})
	
	
	

}


const deleteCacheData = async () => {
	await uni.removeStorageSync(store.state.project.projectId + projectOfflineOperationSuffix);
	await uni.removeStorageSync(store.state.project.projectId + projectFileOperationSuffix);
}


// 离线文件上传
 function uploadOfflineFile(data) {
	return upload({
		url: '/common/offlineUpload',
		// url: '/common/upload',
		method: 'post',
		name: data.name,
		filePath: data.filePath,
		formData: data.formData,
		progressCallback: data.progressCallback?data.progressCallback:null,
		headers: {
			'Content-Type': 'multipart/form-data'
		}
	})
}


// 在线自动文件上传
function uploadAutoOnlineFile(data) {

	const maxTimeout = data.timeout || 30000; // 默认30秒超时
	return new Promise((resolve, reject) => {
		let timeoutId: any = null;
		let isTimeout = false;

		// 设置超时定时器
		timeoutId = setTimeout(() => {
			isTimeout = true;
			console.log('uploadAutoOnlineFile 超时，执行本地保存逻辑');

			// 超时后生成本地保存的 FileOperation 对象
			const fileType = getFileType(data.filePath);
			const virtualKey = '/profile/upload/images/'+ strUtils.uuid() + "." +
				strUtils.fileExtension(data.filePath);

			const imageOrVideoPath: ImageOrVideoPath = {
				type: fileType,
				url: data.filePath,
				remote: false,
				remoteUrl: virtualKey,
				fileSize: data.fileSize || 0
			};

			// 插入文件操作记录，待后续同步
			insertFileOperation(imageOrVideoPath);

			// 返回本地保存的结果
			reject({
				code: 'TIMEOUT',
				message: '上传超时，已保存到本地待同步',
				isLocalSaved: true,
				fileName: virtualKey
			});
		}, maxTimeout);

		// 执行上传操作
		upload({
			url: '/common/upload',
			method: 'post',
			name: data.name,
			filePath: data.filePath,
			timeout: maxTimeout,
			progressCallback: data.progressCallback ? data.progressCallback : null,
			headers: {
				'Content-Type': 'multipart/form-data'
			}
		}).then(result => {
			// 如果已经超时，不再处理上传成功的回调
			if (isTimeout) {
				console.log('上传已超时，忽略成功回调');
				return;
			}

			// 清除超时定时器
			if (timeoutId) {
				clearTimeout(timeoutId);
			}

			resolve(result);
		}).catch(error => {
			// 如果已经超时，不再处理上传失败的回调
			if (isTimeout) {
				console.log('上传已超时，忽略失败回调');
				return;
			}

			// 清除超时定时器
			if (timeoutId) {
				clearTimeout(timeoutId);
			}

			console.log('uploadAutoOnlineFile 上传失败，执行本地保存逻辑', error);

			// 上传失败时执行本地保存逻辑
			const fileType = getFileType(data.filePath);
			const virtualKey = '/profile/upload/images/' + strUtils.uuid() + "." +
				strUtils.fileExtension(data.filePath);

			const imageOrVideoPath: ImageOrVideoPath = {
				type: fileType,
				url: data.filePath,
				remote: false,
				remoteUrl: virtualKey,
				fileSize: data.fileSize || 0
			};

			// 插入文件操作记录，待后续同步
			insertFileOperation(imageOrVideoPath);

			// 返回本地保存的结果
			reject({
				code: 'UPLOAD_ERROR',
				message: '上传失败，已保存到本地待同步',
				isLocalSaved: true,
				fileName: virtualKey,
				originalError: error
			});
		});
	});
}

/**
 * 根据文件路径判断文件类型
 */
function getFileType(filePath: string): "IMAGE" | "VIDEO" {
	const ext = strUtils.fileExtension(filePath).toLowerCase();
	const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'heic', 'heif'];
	const videoExts = ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', '3gp'];

	if (imageExts.includes(ext)) {
		return 'IMAGE';
	} else if (videoExts.includes(ext)) {
		return 'VIDEO';
	}
	// 默认返回IMAGE
	return 'IMAGE';
}

/**
 * 检测是否有离线数据或者离线文件
 */
function hasOfflineDataOrFile(){
	let projectId = store.state.project.projectId;
	let offlineOperations:Array<OfflineOperation> =  uni.getStorageSync(projectId + projectOfflineOperationSuffix);
	if((!strUtils.isEmpty(offlineOperations as any) && offlineOperations.length > 0)){
		console.log('离线数据存在缓存')
		return true;
	}
	let fileOperations:Array<FileOperation> =  uni.getStorageSync(projectId + projectFileOperationSuffix);
	if(fileOperations&&fileOperations.length > 0){
		//遍历 fileOperations
		for(let i = 0; i < fileOperations.length;i++){
			// 只要有一个没上传
			if(fileOperations[i].remote == false){
				console.log('离线文件存在缓存')
				return true;
			}
		}
	}
	console.log('无缓存')
	return false;
}

/**
 * 网络检测自动同步
 */
const autoSync = async () => {
	if(isSyncing){
		console.log('---------同步进行中，跳过本次同步--------')
		return
	}
	if(store.state.settings.offline|| !store.state.user.token){
		console.log('---------离线状态或用户未登录状态不同步--------')
		return
	}
	isSyncing = true;
	try {
	// 上传数据
	let offlineOperations:Array<OfflineOperation> =  uni.getStorageSync(store.state.project.projectId + projectOfflineOperationSuffix);
	if(strUtils.isEmpty(offlineOperations as any)){
      console.log('-------网络状态自动同步:无离线数据-----')
	} else {
		/**
		 * 同步进行循环
		 */
		for(let i = 0; i < offlineOperations.length;i++){
			offlineOperations[i].state = "HANDLING";
			let handleSuccessOrNot = await handleOfflineOperation(offlineOperations[i]);
			if(handleSuccessOrNot){
				offlineOperations[i].state = "HANDLED";
				/**
				 * 正常循环结束
				 */
				if(offlineOperations.length == i+1){
					uni.removeStorageSync(store.state.project.projectId + projectOfflineOperationSuffix);
					// uni.showToast({
					// 	title: "数据上传成功！",
					// 	icon: "success",
					// 	duration: 2000
					// })
				}
			}else {
				/**
				 * 如果出错 ,则中断方法,更新 项目缓存操作对象
				 */
				offlineOperations.splice(0,i-1);
				uni.setStorageSync(store.state.project.projectId + projectOfflineOperationSuffix,offlineOperations);
				uni.showToast({
					title: "成功上传" + i + "条数据,还有" + offlineOperations.length + "条数据待上传！",
					icon: "none",
					duration: 2000
				})
				return;
			}
		}
		console.log('-------网络状态自动同步:离线数据上传成功-----')
	}
	// 离线文件上传
	let fileOperations: Array<FileOperation> = getFileOperationList();
	if(strUtils.isEmpty(fileOperations as any)){
		console.log('-------网络状态自动同步:无离线文件-----')
	} else {
		for(let i=0;i< fileOperations.length ;i++){
			let fileOperation = fileOperations[i];
			if(fileOperation.remote){
				continue;
			}
			uploadOfflineFile(
				{
					name:'file',
					filePath:fileOperation.localPath,
					formData:{key:fileOperation.key},
					progressCallback:(res)=>{
						fileOperation.process = res.progress;
						// console.log('文件上传进度返回',res)
					}
				}).then((res)=>{
				if(res.code == 200){
					fileOperation.state ="HANDLED";
					fileOperation.process = 100;
					fileOperation.remote = true;
					setFileOperationList(fileOperations);
				}else {
					console.log(res);
				}
			})
		}
		// 删除离线文件本地记录
		let tempListData:Array<FileOperation>  = [];
		for(let i = 0; i < fileOperations.length;i++){
			if(fileOperations[i].remote){
				// 删除文件
				let res = await file.delFile(fileOperations[i].localPath);
			}else{
				tempListData.push(fileOperations[i]);
			}
		}
		setFileOperationList(tempListData);
		console.log('-------网络状态自动同步:离线附件上传成功-----')
	}
	//最后拉取最新云端数据
	let projectId = store.state.project.projectId;
	/**
	 * 先判断是否有db  如果没有db先创建db
	 */

	let lastSyncTime = Number(store.state.settings.lastUpdateTime)
	console.log('上次更新时间戳',lastSyncTime);
	let currentTime = new Date().getTime();
	console.log('当前时间戳',currentTime);
	//分钟
	let shouldUpdate = (currentTime- lastSyncTime)/1000/60;
	console.log('距离上次更新',shouldUpdate)
	//大于15分钟更新
	if(projectId&&shouldUpdate>3){
		let dbIsExist = await offline.projectDbIsExist(projectId);
		if(!dbIsExist){
			await offline.initProjectDb(projectId);
			console.log('-------网络状态自动同步:云端数据重新拉取成功-----')
			store.dispatch('setLastUpdateTime', new Date().getTime());
		} else {
			console.log('-------网络状态自动同步:云端数据已存在-----')
			store.dispatch('setLastUpdateTime', new Date().getTime());
		}
		/**
		 * 判断是否有缓存数据待上传
		 */
		// 不存在缓存数据或文件
		// if(!hasOfflineDataOrFile()){
		// 	/**
		// 	 * 加载云端数据
		// 	 */
		// 	await offline.initProjectData();
		// 	store.dispatch('setLastUpdateTime', new Date().getTime())
		// 	console.log('-------网络状态自动同步:云端数据加载成功-----')
		// }
	}
	} finally {
		isSyncing = false;
	}
}






export default ({insertOfflineOperation,handleOfflineOperationList,
insertFileOperation,handleFileOperationList,deleteOneFileOperation,
findLocalFile,projectOfflineOperationSuffix,projectFileOperationSuffix,
handleFileOperation,
deleteCacheData,getFileOperationList,
setFileOperationList,
updateFileOperationState,
findFileOperationStateNeedSubmit,
removeFileOperationState,
uploadOfflineFile,
uploadAutoOnlineFile,
hasOfflineDataOrFile,
autoSync

})






