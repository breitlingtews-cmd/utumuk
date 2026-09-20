// 应用全局配置
const config = {
    //baseUrl: 'https://vue.ruoyi.vip/prod-api',

    // baseUrl: 'http://www.utumsurvey.cn:2462/prod-api',
    // fileUrl: 'http://www.utumsurvey.cn:2462',
    //cloud后台网关地址
    // baseUrl: 'http://192.168.1.91/prod-api',
    // fileUrl: 'http://192.168.1.91',
    // baseUrl: 'http://192.168.1.3:8080',
    // fileUrl: 'http://192.168.1.3:80',
    // baseUrl: 'http://192.168.1.15:8080',
    // fileUrl: 'http://192.168.1.15:82',
    baseUrl: 'http://127.0.0.1:8080/prod-api',
    fileUrl: 'http://127.0.0.1:8080',
    // 应用信息
    appInfo: {
        // 应用名称
        name: "优勘",
        // 应用版本
        version: "1.1.0",
        // 应用logo
        logo: "/static/logo.png",
        company: "武汉优土优木科技有限公司",
        // 官方网站
        site_url: "http://www.utum.cn",
        // 政策协议
        agreements: [{
            title: "隐私政策",
            url: "https://ruoyi.vip/protocol.html"
        },
        {
            title: "用户服务协议",
            url: "https://ruoyi.vip/protocol.html"
        }
        ]
    }
}

export default config
