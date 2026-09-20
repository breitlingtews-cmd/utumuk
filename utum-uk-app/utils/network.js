export function getNetworkOk() {
    return new Promise((resolve, reject) => {
        uni.getNetworkType({
            success: function (res) {
                if(res.networkType === "none"){
                    console.log("当前无网络");
                    resolve(false);
                }else{
                    resolve(true);
                }
            }
        });
    });
}