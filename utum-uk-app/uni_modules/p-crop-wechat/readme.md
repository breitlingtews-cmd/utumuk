# p-crop-wechat企业微信插件

插件类型：UTS插件

支持平台:  Android

集成方法：将*p-crop-wechat*文件夹置于项目根目录*uni_modules*文件夹下

## 使用方法：

### 1.在页面中导入插件方法：

```tsx
import { cropWeChatLoginSync } from "@/uni_modules/p-crop-wechat";
```

### 2.方法说明：


#### cropWeChatLoginSync(CropWeChatLoginParams) : AuthResult

企业微信授权登录。

> 使用方法：cropWeChatLoginSync(cropWeChatLoginParams),cropWeChatLoginParams为CropWeChatLoginParams类型 如下，返回AuthResult类型。
>
> ```js
>  // 测试企业微信
> let res =  cropWeChatLoginSync( {
>   AppId : 'wwaabc6dd143c2a826',
>   agentId: '1000011',
>   schema: 'wwauthaabc6dd143c2a826000011'
> })
> console.log('测试企业微信结果',res)
> ```
>
> ```typescript
> //请求参数类型
> export type CropWeChatLoginParams = {
>    AppId : string
>    agentId: string
>    schema: string
>    success ?: (res : AuthResult) => void
>    fail ?: (res : AuthFail) => void
>    complete ?: (res : any) => void
> }
> //同步返回参数类型 code为微信返回的授权码
> export type AuthResult = {
>   code : string,
>   success : boolean,
>   msg : string,
> }
> ```

