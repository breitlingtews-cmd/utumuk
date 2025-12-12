/**
 * 获取Assets/images资源
 * @param url
 * @returns {string}
 */
export function  getAssetsFile(url) {
    return new URL(`../assets/images/${url}`, import.meta.url).href
}

/**
 *  远程图片文件获取（File对象）
 * @param url  图片URL
 * @returns {Promise<File|null>} File对象
 */
export async function fetchFileFromURL(url) {
    try {
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        const blob = await response.blob();

        // 创建一个新的 File 对象
        const fileName = 'downloadedFile'; // 可以指定文件名
        return new File([blob], fileName, {type: blob.type});
    } catch (error) {
        console.error('Error fetching the file:', error);
        return null;
    }
}





/**
 * 获取Assets/icons 资源
 * @param url
 * @returns {string}
 */
export function  getMenuIconFile(url) {
    return new URL(`../assets/icons/svg/${url}`, import.meta.url).href
}


/**
 * 时间处理
 * @param javaDateString
 * @param format
 * @returns {*}
 */
export function formatJavaDateString(javaDateString, format) {
    // 创建一个 JavaScript Date 对象
    var date = new Date(javaDateString);

    // 获取年、月和日
    var year = date.getFullYear();
    var month = (date.getMonth() + 1).toString().padStart(2, '0'); // 月份从0开始，所以要加1
    var day = date.getDate().toString().padStart(2, '0');

    // 构造所需的格式
    var formattedDate = format
        .replace('yyyy', year)
        .replace('MM', month)
        .replace('dd', day);

    return formattedDate;
}

/**
 * 根据视频URL获取视频的第一帧Base64编码图片
 * @param {string} url - 视频的URL
 * @returns {Promise} - 返回一个Promise对象，该对象在视频加载完成后解析为Base64编码的图片字符串
 */
export function getVideoBase64(url) {
    return new Promise(function (resolve, reject) {
        let dataURL = "";
        let video = document.createElement("video");
        video.setAttribute("crossOrigin", "anonymous"); //处理跨域
        video.setAttribute("src", url);
        video.setAttribute("width", 400);
        video.setAttribute("height", 240);
        video.setAttribute("preload", "auto");
        video.setAttribute('crossOrigin', 'anonymous');
        video.addEventListener("loadeddata", function () {
            let canvas = document.createElement("canvas"),
                width = video.width, //canvas的尺寸和图片一样
                height = video.height;
            canvas.width = width;
            canvas.height = height;
            canvas.getContext("2d").drawImage(video, 0, 0, width, height); //绘制canvas
            dataURL = canvas.toDataURL("image/jpeg"); //转换为base64
            resolve(dataURL);
        });
    })
}

/**
 * 判断字符串是否为JSON字符串
 * @param {string} str - 要判断的字符串
 * @returns {boolean} - 如果字符串为JSON字符串，则返回true，否则返回false
 */
export function isJSONString(str) {
    if (typeof str !== "string") {
        return false;
    }
    try {
        const parsed = JSON.parse(str);
        return typeof parsed === "object" && parsed !== null;
    } catch (error) {
        return false;
    }
}

