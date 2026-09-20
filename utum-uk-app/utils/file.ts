import strUtils from './strUtils'
/**
 * 初始化项目db 
 * 把原始的db 复制到 _doc下，把名称改为 {projectId}.db
 * 
 */


/**
 * 复制文件
 * @sourceFilePath 原文件路径
 * @desFileParentPath 目标文件父路径
 * @newFileName 新文件名称 （自动填充后缀）
 */
const copyTo = (sourceFilePath: string, desFileParentPath: string, newFileName: string) => {


	

	let desFileParentEntry: PlusIoDirectoryEntry;
	plus.io.resolveLocalFileSystemURL(desFileParentPath, (entry: PlusIoDirectoryEntry) => {
		desFileParentEntry = entry
	}, (errRes: any) => {
		console.log("未找到父文件!", errRes)
	})

	plus.io.resolveLocalFileSystemURL(sourceFilePath,
		(entry: PlusIoDirectoryEntry) => {

			console.log("成功找到原始文件！", entry.name)
			let fileExtension =  strUtils.fileExtension(entry.name);
			
			
			
			entry.copyTo(desFileParentEntry, newFileName + '.' + fileExtension, (result:
				PlusIoDirectoryEntry) => {
				console.log("复制成功！", result.name)
			}, (result: any) => {
				console.log("复制失败！", result)
			})

		}, (result: any) => {
			console.log("获取原始文件失败！", result)
		})
}


/**
 * 文件是否存在
 */
const isExist = (filePath:string) => {
	return new Promise((resolve, reject) => {
		plus.io.resolveLocalFileSystemURL(filePath, (entry: PlusIoDirectoryEntry) => {
			resolve(true)
		}, (errRes: any) => {
			resolve(false)
		})
	})
	
}


/**
 * 删除文件
 */
const delFile = (filePath:string) => {
	return new Promise((resolve, reject) => {
		plus.io.resolveLocalFileSystemURL(filePath, (entry: PlusIoDirectoryEntry) => {
			console.log('删除单条文件成功！',filePath)
			entry.remove(()=>{
				resolve(true)
			});
		}, (errRes: any) => {
			resolve(false)
		})
	})
}




/**
 * 获取文件大小 返回字符串 " XX M"
 */
const getFileSize = (filePath:string) => {
	return new Promise((resolve, reject) => {
		plus.io.resolveLocalFileSystemURL(filePath, (entry: PlusIoDirectoryEntry) => {
			
			entry.getMetadata((result) => {
				console.log("console.log(result.size)",result.size)
				resolve(result.size)
			},(errRes: any) => {
				console.log(errRes)
			resolve(false)
		})
			
		}, (errRes: any) => {
			console.log(errRes,filePath)
			resolve(false)
		})
	})
}






const uploadImage2Oss = (filePath:string) => {
	
} 

export default {copyTo,isExist,getFileSize,delFile}



