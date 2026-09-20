/**
* 显示消息提示框
* @param content 提示的标题
*/
export function toast(content) {
  uni.showToast({
    icon: 'none',
    title: content
  })
}

/**
* 显示模态弹窗
* @param content 提示的标题
*/
export function showConfirm(content) {
  return new Promise((resolve, reject) => {
    uni.showModal({
      title: '提示',
      content: content,
      cancelText: '取消',
      confirmText: '确定',
      success: function(res) {
        resolve(res)
      }
    })
  })
}

/**
* 参数处理
* @param params 参数
*/
export function tansParams(params) {
  let result = ''
  for (const propName of Object.keys(params)) {
    const value = params[propName]
    var part = encodeURIComponent(propName) + "="
    if (value !== null && value !== "" && typeof (value) !== "undefined") {
      if (typeof value === 'object') {
        for (const key of Object.keys(value)) {
          if (value[key] !== null && value[key] !== "" && typeof (value[key]) !== 'undefined') {
            let params = propName + '[' + key + ']'
            var subPart = encodeURIComponent(params) + "="
            result += subPart + encodeURIComponent(value[key]) + "&"
          }
        }
      } else {
        result += part + encodeURIComponent(value) + "&"
      }
    }
  }
  return result
}

/**
 * 延时函数
 * @param ms
 * @returns {Promise<unknown>}
 */
export function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

/**
 * 后端时间格式化
 * @param time
 * @param pattern
 * @returns {string}
 */
export function parseTime(time, pattern) {
  if (arguments.length === 0 || !time) {
    return null
  }
  const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}'
  let date
  if (typeof time === 'object') {
    date = time
  } else {
    if ((typeof time === 'string') && (/^[0-9]+$/.test(time))) {
      time = parseInt(time)
    } else if (typeof time === 'string') {
      time = time.replace(new RegExp(/-/gm), '/').replace('T', ' ').replace(new RegExp(/\.[\d]{3}/gm), '');
    }
    if ((typeof time === 'number') && (time.toString().length === 10)) {
      time = time * 1000
    }
    date = new Date(time)
  }
  const formatObj = {
    y: date.getFullYear(),
    m: date.getMonth() + 1,
    d: date.getDate(),
    h: date.getHours(),
    i: date.getMinutes(),
    s: date.getSeconds(),
    a: date.getDay()
  }
  const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
    let value = formatObj[key]
    // Note: getDay() returns 0 on Sunday
    if (key === 'a') { return ['日', '一', '二', '三', '四', '五', '六'][value] }
    if (result.length > 0 && value < 10) {
      value = '0' + value
    }
    return value || 0
  })
  return time_str
}

/**
 *  将js对象数组转为ts对象数组
 * @param list
 * @param classConstructor
 */
export  function convertJsonArraytoClassArray<T>(list: object[], classConstructor: new (data: any) => T): T[] {
  return list.map(item => new classConstructor(item));
}



export  function convertConditions(item: object) {
  // 剔除itemObject对象中为空或空字符串的属性
  for (const key in item) {
    if (item[key] === null || item[key] === undefined || item[key] === '') {
      delete item[key];
    }
  }
  return item;
}

/**
 * 驼峰转下划线
 * @param str
 */
export function camelToUnderline(str) {

  return str.replace(/([A-Z])/g,"_$1").toLowerCase();

}

/**
 * 下划线转驼峰
 * @param str
 */
export function underlineToCamel(str) {

  return str.replace(/\_(\w)/g, (all,letter)=>letter.toUpperCase())

}

/**
 * 下划线转驼峰
 * @param array
 */
export function underlineToCamelList(array: []) {
  // 对数组中的每个对象key进行下划线转驼峰
  for (let i = 0; i < array.length; i++) {
    let obj = array[i];
    let keys = Object.keys(obj);
    for (let j = 0; j < keys.length; j++) {
      let key = keys[j];
      let value = obj[key];
      delete obj[key];
      obj[underlineToCamel(key)] = value;
    }
  }
  return array
}

