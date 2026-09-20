
const isEmpty = (str: string) => {

	if (str == null || str == "") {
		return true
	} else {
		return false
	}
}

/**
 * 返回一个文件名的后缀
 */
const fileExtension = (fileName: string) => { 
	return fileName.substring(fileName.lastIndexOf('.') + 1) 
	};

/**
 * 驼峰转下划线
 */
const change2Underline = (str:string):string => {
    let tuo = '';
    let arr = str.split('');
    let newArr = arr.map((ite,idx)=>{
		if(ite >= '0' && ite <='9'){
			return ite
		}
		
        return ite.toUpperCase()===ite?ite='_'+ite.toLowerCase():ite
    })
    tuo = newArr.join('');
    return tuo;
}


/**
 * 下划线转驼峰
 */
const formatToHump = (value:string):string => {
  return value.replace(/\_(\w)/g, (_, letter) => letter.toUpperCase())
}


	
const uuid = ():string => {
	
	let str1 = randomWord(false,8,8);
	let str2 = randomWord(false,4,4);
	let str3 = randomWord(false,4,4);
	let str4 = randomWord(false,4,4);
	let str5 = randomWord(false,12,12);
	
	return str1 + "-" + str2 + "-" + str3 + "-" + str4 + "-" + str5;
} 

const uuid32 = ():string => {
	return randomWord(false,32,32)
}


function randomWord(randomFlag:boolean, min:number, max:number){
    var str = "",
        range = min,
        arr = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'];
 
    // 随机产生
    if(randomFlag){
        range = Math.round(Math.random() * (max-min)) + min;
    }
    for(var i=0; i<range; i++){
        let pos = Math.round(Math.random() * (arr.length-1));
        str += arr[pos];
    }
    return str;
}


const  getTimeStr = ()=> {
		let date = new Date();
	
		let year = date.getFullYear(); //年 ,从 Date 对象以四位数字返回年份
		let month = date.getMonth() + 1; //月 ,从 Date 对象返回月份 (0 ~ 11) ,date.getMonth()比实际月份少 1 个月
		let day = date.getDate(); //日 ,从 Date 对象返回一个月中的某一天 (1 ~ 31)
	
		let hours = date.getHours(); //小时 ,返回 Date 对象的小时 (0 ~ 23)
		let minutes = date.getMinutes(); //分钟 ,返回 Date 对象的分钟 (0 ~ 59)
		let seconds = date.getSeconds(); //秒 ,返回 Date 对象的秒数 (0 ~ 59)   
	
		//获取当前系统时间  
		let currentDate = year + "-" + month + "-" + day + " " + hours + ":" + minutes + ":" + seconds;
		// alert(currentDate);
	
		//修改月份格式
		if (month >= 1 && month <= 9) {
			(month as any) = "0" + month;
		}
	
		//修改日期格式
		if (day >= 0 && day <= 9) {
			(day as any) = "0" + day;
		}
	
		//修改小时格式
		if (hours >= 0 && hours <= 9) {
			(hours as any) = "0" + hours;
		}
	
		//修改分钟格式
		if (minutes >= 0 && minutes <= 9) {
			(minutes as any) = "0" + minutes;
		}
	
		//修改秒格式
		if (seconds >= 0 && seconds <= 9) {
			(seconds as any) = "0" + seconds;
		}
	
		//获取当前系统时间  格式(yyyy-mm-dd hh:mm:ss)
		let currentFormatDate = year + "-" + month + "-" + day + " " + hours + ":" + minutes + ":" + seconds;
	
	
		// console.log(currentFormatDate)
		return currentFormatDate;
	
	}
const renderSize = (value) =>{
    if(null==value||value==''){
        return "0KB";
    }
    var unitArr = new Array("Bytes","KB","MB","GB","TB","PB","EB","ZB","YB");
    var index=0;
    var srcsize = parseFloat(value);
    index=Math.floor(Math.log(srcsize)/Math.log(1024));
    var size =srcsize/Math.pow(1024,index);
    let sizeStr=size.toFixed(2);//保留的小数位数
    return sizeStr+unitArr[index];
}

interface Item{
	label:string,
	name:string
}


	const num_add = (num1, num2) => {
		var r1, r2, m;
		try {
			r1 = num1.toString().split('.')[1].length;
		} catch (e) {
			r1 = 0;
		}
		try {
			r2 = num2.toString().split(".")[1].length;
		} catch (e) {
			r2 = 0;
		}
		m = Math.pow(10, Math.max(r1, r2));
		return Math.round(num1 * m + num2 * m) / m;
	}
	const num_subtract = (num1, num2) => {
		var r1, r2, m, n;
		try {
			r1 = num1.toString().split('.')[1].length;
		} catch (e) {
			r1 = 0;
		}
		try {
			r2 = num2.toString().split(".")[1].length;
		} catch (e) {
			r2 = 0;
		}
		m = Math.pow(10, Math.max(r1, r2));
		n = (r1 >= r2) ? r1 : r2;
		return Number((Math.round(num1 * m - num2 * m) / m).toFixed(n));
	}

// 验证数字 
const verifyNumber = (formData:any,fieldList:Array<Item>)=>{
	
	// fieldList.forEach((item:Item) =>{
	// 	console.log(isNaN(formData[item.name]));
	// 	if(isNaN(formData[item.name])){
	// 		return item.label+"必须为数字"
	// 	}else{
	// 			console.log(Number(formData[item.name])<0);
	// 		if(Number(formData[item.name])<0){
	// 			return item.label+"必须为正数"
	// 		}
	// 	}	
	// })
	
	for (var i = 0; i < fieldList.length; i++) {
		let item = fieldList[i]
		console.log(isNaN(formData[item.name]));
		if(isNaN(formData[item.name])){
			return item.label+"必须为数字"
		}else{
				console.log(Number(formData[item.name])<0);
			if(Number(formData[item.name])<0){
				return item.label+"必须为正数"
			}
		}	
	}
	
	
	return "-1";
	
}


export default {num_add,num_subtract,uuid32, isEmpty ,fileExtension,change2Underline,formatToHump,uuid,getTimeStr,renderSize,verifyNumber}