package com.utum.common.core.domain;

/**
 * @author xiaoge
 * @Description 枚举这个就类似静态类,目的是指定返回的规范
 * 规定:
 * #200表示成功
 * #1001～1999 区间表示参数错误
 * #2001～2999 区间表示用户错误
 * #3001～3999 区间表示接口异常
 * #4001～4999 区间表示业务错误
 * #5001～5999 区间表示部门错误
 * #9001～9999 区间表示运行时异常
 * #后面对什么的操作自己在这里注明就行了
 */
public enum ResultCode {

    /* 成功 */
    SUCCESS(200, "成功"),

    /* 默认失败 */
    COMMON_FAIL(999, "执行异常，请检查参数后重试"),

    /* 参数错误：1000～1999 */
    PARAM_NOT_VALID(1001, "参数无效"),
    PARAM_IS_BLANK(1002, "参数为空"),
    PARAM_IS_EXIST(1005, "用户名已存在"),
    PARAM_TYPE_ERROR(1003, "参数类型错误"),
    PARAM_NOT_COMPLETE(1004, "参数缺失"),

    /* 用户错误 */
    USER_NOT_LOGIN(2001, "用户未登录"),
    USER_ACCOUNT_EXPIRED(2002, "账号已过期"),
    USER_CREDENTIALS_ERROR(2003, "密码错误"),
    USER_CREDENTIALS_EXPIRED(2004, "密码过期"),
    USER_ACCOUNT_DISABLE(2005, "账号不可用"),
    USER_ACCOUNT_LOCKED(2006, "账号被锁定"),
    USER_ACCOUNT_NOT_EXIST(2007, "账号不存在"),
    USER_ACCOUNT_ALREADY_EXIST(2008, "账号已存在"),
    USER_ACCOUNT_USE_BY_OTHERS(2009, "您的登录已经超时或者已经在另一台机器登录，您被迫下线"),



    /* 业务错误 */
    NO_PERMISSION(4001, "没有权限"),
    TOKEN_EXPIRES_IN(4002, "令牌过期"),
    TOKEN_IS_NULL(4003, "令牌为空"),

    /*钻孔错误*/
    ZK_NOT_FOUND(5001,"找不到这个钻孔"),
    UPDATE_NEED_ID(5002,"更新时需要输入id"),
    CHANGE_BORE_STATE_FAIL(5003,"改变钻孔状态失败"),



    /*Gmp处理异常*/
    BATCH_INSERT_FAIL(6001,"批量插入数据失败"),
    MEASURE_NOT_NULL(6002,"钻孔测量数据异常"),

    /*钻机管理异常*/
    RIG_MIGRATION_FAIL(7001,"钻机迁移失败"),
    DUPLICATE_TEAM_NAME(7002,"所选项目与本项目有相同的班组名，迁移失败"),

    /*运行时异常*/
    ARITHMETIC_EXCEPTION(9001,"算数异常"),
    NULL_POINTER_EXCEPTION(9002,"空指针异常"),
    ARRAY_INDEX_OUTOfBOUNDS_EXCEPTION(9003,"数组越界"),

    //QR二维码异常
    QRCODE_NOT_BELONG_PROJECT(10001,"这个样品不属于此项目！"),
    QRCODE_NOT_ENTER(10002,"这个样品尚未录入!"),

    //审核异常
    EXAMINE_NOT_EXIST(11001,"不存在的审核记录！"),
    //手机端调绘
    TASK_NOT_EXIST(12001,"任务不存在！"),
    COLLECTION_UPLOAD_SUCCESS(12002,"矢量上传成功"),
    TASK_NEW_SUCCESS(12003,"任务创建成功"),
    TASK_NEW_FAILED(12036,"任务创建失败"),
    TASK_UPDATE_SUCCESS(12054,"任务修改成功"),
    TASK_UPDATE_FAILED(12055,"任务修改失败"),
    COLLECTION_NEW_SUCCESS(12009,"文件夹创建成功"),
    COLLECTION_NEW_FAILED(12010,"文件夹创建失败"),
    GEOMETRY_NEW_SUCCESS(12032,"调查点创建成功"),
    GEOMETRY_NEW_FAILED(12033,"调查点创建失败"),
    GEOMETRY_UPDATE_SUCCESS(12034,"调查点修改成功"),
    GEOMETRY_UPDATE_FAILED(12035,"调查点修改失败"),
    FILE_TYPE_ERROR(12004,"文件类型不合法"),
    FILE_EMPTY_ERROR(12045,"文件为空"),
    EXRETNAL_LAYER_NAME_EMPTY_ERROR(12098,"外部图层名为空"),
    CRS_TYPE_EMPTY(12004,"无参考坐标系"),
    SHP_FILE_EMPTY(12004,"SHP文件不存在"),
    EXAMINE_STATUS_WRONG(11002,"审核状态出错！");




    private Integer code;

    private String message;

    ResultCode(Integer code,String message){
        this.code = code;
        this.message = message;
    }


    public Integer getCode() {
        return code;
    }


    public String getMessage() {
        return message;
    }
}