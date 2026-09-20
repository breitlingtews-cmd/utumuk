// 应用全局配置
const config = {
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
