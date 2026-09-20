# PCropWeChat优勘企业微信登录使用文档

插件类型：原生语言插件


支持平台:  IOS

集成方法：将*PCropWeChat*文件夹置于项目根目录*nativeplugins*文件夹下，并在清单文件*app-plus*节点中配置原生语言插件：

```json
        "nativePlugins" : {
            "PCropWeChat" : {
                "__plugin_info__" : {
                    "name" : "企业微信",
                    "description" : "企业微信SDK",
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
const pCropWeChatModule = uni.requireNativePlugin('PCropWeChat-PCropWeChatModule');
```

### 2.方法说明：


#### pCropWeChatModule.registerCropWeChat(Object)：string

注册企业微信SDK。

> 使用方法：
>
> ```js
> let res =  pCropWeChatModule.registerCropWeChat({
>   appid : 'wx20e548e69d0f4575',
>   agentid: '1000347',
>   schema: 'wwauth20e548e69d0f4575000347'}
> ); 
> //成功返回'注册成功' 失败返回 '注册失败'
> ```


#### pCropWeChatModule.loginCropWeChat()

企业微信登录

> 使用方法：
>
> 前置条件 ：先调用注册企业微信SDK方法。
>
> ```js
> let res2 =  pCropWeChatModule.loginCropWeChat();
> //成功返回 登录授权code 未注册SDK返回'未注册sdk'
> ```
