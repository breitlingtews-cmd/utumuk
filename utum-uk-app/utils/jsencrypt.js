import JSEncrypt from 'jsencrypt/bin/jsencrypt.min'

// 密钥对生成 http://web.chacuo.net/netrsakeypair

const publicKey = 'MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAMYNcs7XSuXiu2GY0SbVborJw/sfmmT6\n' +
    '7/wvU5ci2q5Tz7oF6X9p0RinTFlNyk9Q2kkyGZG1I4Q33Uq0FCkvrL0CAwEAAQ=='

const privateKey = 'MIIBVQIBADANBgkqhkiG9w0BAQEFAASCAT8wggE7AgEAAkEAxg1yztdK5eK7YZjR\n' +
    'JtVuisnD+x+aZPrv/C9TlyLarlPPugXpf2nRGKdMWU3KT1DaSTIZkbUjhDfdSrQU\n' +
    'KS+svQIDAQABAkBwQ51JjBZDmzM2TmZ4SdGAUICL780X4np4i+cpK7OjzpT5GRyo\n' +
    'KrWRkIllArJBLfiBOfz3MZo/MTe38mVCKY6BAiEA53qWIg5fg6kmatAef4g1RaVF\n' +
    'CGrMcw1vHxAFDz4ZL10CIQDbCGHsMLOnnk66NEcs0Nms+MC/opZ0N0dh+Bm09Mx8\n' +
    '4QIhALsbHavdjlswKPuByoUvpk/rbUeGfEgrfbzQCCbv/Q+JAiB+1IrHVqghDlUu\n' +
    'E2mHdOQm+d+61+3hG8VU4HIaS4pBYQIhAK9kdyRvT6mlfUPe2uKHnESHye1HTRZM\n' +
    'zECzPBmVxcT/'

// 加密
export function encrypt(txt) {
    const encryptor = new JSEncrypt()
    encryptor.setPublicKey(publicKey) // 设置公钥
    return encryptor.encrypt(txt) // 对数据进行加密
}

// 解密
export function decrypt(txt) {
    const encryptor = new JSEncrypt()
    encryptor.setPrivateKey(privateKey) // 设置私钥
    return encryptor.decrypt(txt) // 对数据进行解密
}

