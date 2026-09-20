import strUtils from "./strUtils"
import file from "./file"
import {convertConditions, convertJsonArraytoClassArray,toast} from './common'
import {ListRVO,ProjectListQuery, useRvo} from '@/public/hook/useRvo'
import {listProject as listProjectOnline} from "@/api/home/project"
import { getProjectMemberList as getProjectMemberListOnline } from "@/api/home/member";
import {listType} from "@/api/system/dict/type"
import {listData} from "@/api/system/dict/data"
import {ref} from "vue";
import {listAllLikeBoreholeCode} from "@/api/borehole/design"
import {v4 as uuidv4} from 'uuid';
import synchronization from "./synchronization";
import {getZkMeasure} from "@/api/borehole/measure"
import {getOpenHole} from "@/api/borehole/openhole.js";
import {getEndingInfo} from "@/api/borehole/endinghole.js";
import {getWaterLevelInfo} from "@/api/borehole/waterlevel.js";
import {selectImageByOptionsData} from "@/api/home/imagemanage.js";
import config from '@/config'

import {
    getDrillingRigGroupList,
    deleteDrillingRigGroupByIds,
    getDrillingRigListLikeDrillCode
} from "@/api/home/drillingrig"
import {
    getStandardStratumList,
    listAllLikeLayerCode
} from "@/api/home/standardstratum"
import {
    getInsituTestList,
} from "@/api/borehole/insitutest"
import {
    getRoundTripList,
    getRoundTripImageList
} from "@/api/borehole/roundtrip"
import {
    getSamplingList,
} from "@/api/borehole/sampling"
import {
    getStratumDescriptionList,
} from "@/api/borehole/stratumdescription"

import { listPhoto } from "@/api/borehole/corephoto"

import store from '@/store'
import {
    UkProject,
    UkProjectMember,
    UkProjectUser,
    DrillDesign,
    DrillWaterLevel,
    DrillingRig,
    DrillingRigGroup,
    DrillStandardStratum,
    DrillInsituTest,
    ZkEnding,
    DrillMeasure,
    OpenHole,
    DrillRoundTrip,
    DrillRoundTripImage,
    DrillSampling,
    DrillStratumDescription,
    SysDictData,
    SysDictType,
    ZkCorePhoto
} from '@/public/common/objectType'

import {db} from '../public/sqlite/sqlHelper'

export type TableName =
    'uk_project'
    | 'uk_project_user'
    | 'sys_dict_data'
    | 'sys_dict_type'
    | 'uk_standard_stratum'
    | 'zk_design'
    | 'zk_ending_info'
    | 'zk_evaluations'
    | 'zk_examine'
    | 'zk_insitu_test'
    | 'zk_measure'
    | 'zk_open_hole'
    | 'zk_round_trip'
    | 'zk_round_trip_image'
    | 'zk_sampling'
    | 'zk_stratum_description'
    | 'zk_water_level'
    | 'uk_drilling_rig_group'
    | 'uk_drilling_rig'
    | 'zk_core_photo'

// 需要项目成员权限检查的表名
const TABLES_REQUIRE_PROJECT_MEMBER_AUTH: TableName[] = [
    'uk_standard_stratum',
    'zk_design',
    'zk_ending_info',
    'zk_insitu_test',
    'zk_measure',
    'zk_open_hole',
    'zk_round_trip',
    'zk_round_trip_image',
    'zk_sampling',
    'zk_stratum_description',
    'zk_water_level',
    'uk_drilling_rig_group',
    'uk_drilling_rig',
    'zk_core_photo'
]

/**
 * 检查当前用户是否为项目成员
 * @returns Promise<{code: number, msg: string, success: boolean}>
 */
async function checkProjectMemberPermission(): Promise<{code: number, msg: string, success: boolean}> {

    if(!store.state.settings.offline){
        return {
            code: 200,
            msg: '权限验证通过(在线模式不验证)',
            success: true
        };
    }

    try {
        const projectId = store.state.project.projectId;
        const userId = store.state.user.userId;
        //管理员
        const roles = store.getters.roles || [];
        if(roles.includes('admin')){
            return {
                code: 200,
                msg: '权限验证通过(管理员)',
                success: true
            };
        }
        
        if (!projectId || !userId) {
            toast('项目ID或用户ID不存在')
            return {
                code: 500,
                msg: '项目ID或用户ID不存在',
                success: false
            };
        }
        
        // 查询项目成员表
        const res = await db.queryDataList('uk_project_member', {
            projectId: projectId,
            userId: userId
        }, 1, 1, 'createTime', 'desc');
        
        console.log('权限检查结果:', res);
        
        if (!res || !res.rows || res.rows.length === 0) {
            toast('无操作权限')
            return {
                code: 500,
                msg: '无操作权限',
                success: false
            };
        }
        
        return {
            code: 200,
            msg: '权限验证通过',
            success: true
        };
    } catch (error) {
        console.error('权限检查失败', error);
        toast('权限检查失败')
        return {
            code: 500,
            msg: '权限验证失败',
            success: false
        };
    }
}

/**
 * 更新权限 此权限需要打开
 * <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
 */

/**
 * 原始db文件路径
 */
const originalDbPath = '_www/static/db/ukdata.db'

/**
 * db目标路径
 */
const desDbParentPath = '_doc'
//表名列表
const ukProjectTableName = 'uk_project'
const ukProjectMember = 'uk_project_member'
const zkDesignTableName = 'zk_design'
const zkMeasureTableName = 'zk_measure'
const ukDrillingRigTableName = 'uk_drilling_rig'
const ukDrillingRigGroupTableName = 'uk_drilling_rig_group'
const ukStandardStratumTableName = 'uk_standard_stratum'
const zkRoundTripTableName = 'zk_round_trip'
const zkRoundTripImageTableName = 'zk_round_trip_image'
const zkSamplingTableName = 'zk_sampling'
const zkStratumDescriptionTableName = 'zk_stratum_description'
const zkInsituTestTableName = 'zk_insitu_test'
const zkOpenHoleTableName = 'zk_open_hole'
const zkEndingHoleTableName = 'zk_ending_info'
const zkWaterLevelTableName = 'zk_water_level'
const zkCorePhotoTableName = 'zk_core_photo'
// downloadImages.js
const imageUrlMap = {};

const initProjectDb = async (projectId: string) => {

    if (await file.isExist(`${desDbParentPath}/${projectId}.db`)) {
        console.log("db文件已经存在！")
    } else {
        file.copyTo(originalDbPath, desDbParentPath, projectId);
    }

}

// 删除所有离线数据库文件
const deleteAllProjectDb = async () => {
   let projectListQuery = useRvo().projectListQuery;
    projectListQuery.pageSize = 999
   let res =  await listProject(projectListQuery)
    console.log('所有离线项目',res)
    if(res&&res.rows){
        for (let i = 0; i < res.rows.length; i++) {
            let project  = res.rows[i];
            let e =  await file.isExist(`${desDbParentPath}/${project.id}.db`)
            if(e){
                await file.delFile( `${desDbParentPath}/${project.id}.db`);
            }
        }
    }
}


const projectDbIsExist = (projectId: string) => {

    return file.isExist(`${desDbParentPath}/${projectId}.db`)
}


/**
 * 初始化Db数据
 * 钻孔数据
 * 标准层数据
 * 钻机管理相关数据
 */
const initProjectData = async () => {

    const boreHoleIds = ref([]);
    const projectId = store.state.project.projectId


    if (strUtils.isEmpty(projectId)) {
        console.log("当前缓存中的项目id为空！无法初始化项目数据");
        return;
    }


    if (await file.isExist(`${desDbParentPath}/${projectId}.db`)) {
        console.log("db文件已经存在！")

        //清空当前项目数据库
        await deleteAll()

        let sqlObj;
        /**
         * 获取钻孔数据
         * 插入本地数据库
         */
        let projectListQuery = useRvo().projectListQuery;
        projectListQuery.pageSize = 99999;
        projectListQuery.coProjectQuery = false; // 查询个人项目，而非企业项目
        let data: any = await listProjectOnline(projectListQuery)

        let projectList: UkProject[] = convertJsonArraytoClassArray(data.rows, UkProject);
        console.log('插入项目数据:', projectList)
        if (projectList != null && projectList.length > 0) {
            console.log('开始插入本地项目数据库')
            sqlObj = await db.addSaveData(ukProjectTableName, projectList);
            console.log('结果', sqlObj)
        }

        let projectMemberData = await getProjectMemberListOnline({projectId: projectId, pageSize: 99999,pageNum: 1})
        console.log('项目成员返回数据',projectMemberData)
        let projectMemberList: UkProjectMember[] = convertJsonArraytoClassArray(projectMemberData.rows, UkProjectMember);
        if(projectMemberList != null && projectMemberList.length > 0){
            console.log('离线插入项目成员数据', projectMemberList)
            sqlObj = await db.addSaveData(ukProjectMember, projectMemberList);
            console.log('结果', sqlObj)
        }

        //字典数据
        await dictionarySynchronization()

        // 插入钻孔设计数据
        let boreListQueryVo = useRvo().queryBoreListRVO
        boreListQueryVo.pageSize = 99999
        boreListQueryVo.belongProjectId = projectId
        let boreRes: any = await listAllLikeBoreholeCode(boreListQueryVo);
        let designList: DrillDesign[] = convertJsonArraytoClassArray(boreRes.rows, DrillDesign)

        if (designList != null && designList.length > 0) {
            sqlObj = await db.addSaveData(zkDesignTableName, designList);
            boreHoleIds.value = boreRes.rows.map(row => row.id);
            console.log('Borehole IDs:', boreHoleIds.value);
            console.log('钻孔设计结果', sqlObj)
        }

        for (let i = 0; i < boreHoleIds.value.length; i++) {
            let id = boreHoleIds.value[i];
            // 插入钻孔测量信息
            let zkMeasureData: any = await getZkMeasure(id)
            let zkMeasure = ref({} as DrillMeasure)
            if (zkMeasureData.data != null && zkMeasureData) {
                zkMeasure.value = zkMeasureData.data;
                sqlObj = await db.addSaveData(zkMeasureTableName, zkMeasure.value);
            }
            // 插入钻孔开孔信息
            let zkOpenHoleData: any = await getOpenHole(id)
            let zkOpenHole = ref({} as OpenHole)
            if (zkOpenHoleData.data != null && zkOpenHoleData) {
                zkOpenHole.value = zkOpenHoleData.data;
                sqlObj = await db.addSaveData(zkOpenHoleTableName, zkOpenHole.value);
            }
            // 插入钻孔终孔信息
            let zkEndingHoleData: any = await getEndingInfo({boreholeId: id})
            let zkEndingHole = ref({} as ZkEnding)
            console.log(zkEndingHoleData)
            if (zkEndingHoleData.data != null && zkEndingHoleData) {
                zkEndingHole.value = zkEndingHoleData.data;
                console.log(zkEndingHole.value)
                sqlObj = await db.addSaveData(zkEndingHoleTableName, zkEndingHole.value);
                let res = await db.queryDataList(zkEndingHoleTableName, {}, 1, 20, 'createTime', 'desc');
                console.log('项目查询终孔返回', res)
            }
            // 插入钻孔地下水信息
            let zkWaterLevelData: any = await getWaterLevelInfo({boreholeId: id})
            let zkWaterLevel = ref([] as Array<DrillWaterLevel>)
            console.log('查询id', id)
            console.log('查询地下水', zkWaterLevelData)
            if (zkWaterLevelData && zkWaterLevelData.data && zkWaterLevelData.data.length > 0) {
                zkWaterLevel.value = zkWaterLevelData.data;
                console.log(zkWaterLevel.value)
                sqlObj = await db.addSaveData(zkWaterLevelTableName, zkWaterLevel.value);
                console.log('地下水结果', sqlObj)
            }

        }


        // 插入钻机班组数据
        const drillRigVo = useRvo().queryDrillingRigRVO
        drillRigVo.pageSize = 99999
        drillRigVo.belongProjectId = projectId
        let rigGroupRes: any = await getDrillingRigGroupList(drillRigVo);
        let rigGroupList: DrillingRigGroup[] = convertJsonArraytoClassArray(rigGroupRes.rows, DrillingRigGroup)
        if (rigGroupList != null && rigGroupList.length > 0) {
            sqlObj = await db.addSaveData(ukDrillingRigGroupTableName, rigGroupList);
            console.log('班组插入结果', sqlObj)
        }

        // 插入钻机数据
        let rigRes: any = await getDrillingRigListLikeDrillCode(drillRigVo);
        let rigList: DrillingRig[] = convertJsonArraytoClassArray(rigRes.rows, DrillingRig)
        if (rigList != null && rigList.length > 0) {
            sqlObj = await db.addSaveData(ukDrillingRigTableName, rigList);
            console.log('钻机插入结果', sqlObj)
        }

        // 插入标准层数据
        const standardStratumVo = useRvo().queryStandardStratumRvo
        standardStratumVo.pageSize = 99999
        standardStratumVo.belongProjectId = projectId
        let standardRes: any = await listAllLikeLayerCode(drillRigVo);
        let standardStratumList: DrillStandardStratum[] = convertJsonArraytoClassArray(standardRes.rows, DrillStandardStratum)
        if (standardStratumList != null && standardStratumList.length > 0) {
            sqlObj = await db.addSaveData(ukStandardStratumTableName, standardStratumList);
            console.log('标准层插入结果', sqlObj)
        }

        // 插入原位试验,地层描述，回次记录，取样记录数据
        if (boreRes.rows != null && boreRes.rows.length > 0) {
            const listVo = useRvo().queryBoreListRVO
            listVo.pageSize = 99999
            for (const borehole of boreRes.rows) {
                listVo.boreholeId = borehole.id

                // 插入原位试验数据
                let insituRes: any = await getInsituTestList(listVo);
                let insituTestList: DrillInsituTest[] = convertJsonArraytoClassArray(insituRes.rows, DrillInsituTest)
                if (insituTestList != null && insituTestList.length > 0) {
                    sqlObj = await db.addSaveData(zkInsituTestTableName, insituTestList);
                    console.log('原位试验数据插入结果', sqlObj)
                }

                // 插入地层描述数据
                let descRes: any = await getStratumDescriptionList(listVo);
                let stratumDescList: DrillStratumDescription[] = convertJsonArraytoClassArray(descRes.rows, DrillStratumDescription)
                if (stratumDescList != null && stratumDescList.length > 0) {
                    sqlObj = await db.addSaveData(zkStratumDescriptionTableName, stratumDescList);
                    console.log('地层描述数据插入结果', sqlObj)
                }

                // 插入取样数据
                let sampRes: any = await getSamplingList(listVo);
                let samplingList: DrillSampling[] = convertJsonArraytoClassArray(sampRes.rows, DrillSampling)
                if (samplingList != null && samplingList.length > 0) {
                    sqlObj = await db.addSaveData(zkSamplingTableName, samplingList);
                    console.log('取样数据插入结果', sqlObj)
                }

                // 插入回次记录数据
                let roundRes: any = await getRoundTripList(listVo);
                let roundTripList: DrillRoundTrip[] = convertJsonArraytoClassArray(roundRes.rows, DrillRoundTrip)
                if (roundTripList != null && roundTripList.length > 0) {
                    sqlObj = await db.addSaveData(zkRoundTripTableName, roundTripList);
                    console.log('回次记录数据插入结果', sqlObj)
                }

                // 插入回次记录照片数据
                let roundImageRes: any = await getRoundTripImageList(listVo);
                let roundImageList: DrillRoundTripImage[] = convertJsonArraytoClassArray(roundImageRes.rows, DrillRoundTripImage)
                console.log('回次记录照片数据返回结果', roundImageList)
                if (roundImageList != null && roundImageList.length > 0) {
                    sqlObj = await db.addSaveData(zkRoundTripImageTableName, roundImageList);
                    console.log('回次记录离线照片数据插入结果', sqlObj)
                }

                // 插入岩心照片数据
                let corePhotoRes: any = await listPhoto(listVo);
                let corePhotoList: ZkCorePhoto[] = convertJsonArraytoClassArray(corePhotoRes.rows, ZkCorePhoto)
                console.log('岩心照片数据返回结果', corePhotoList)
                if (corePhotoList != null && corePhotoList.length > 0) {
                    sqlObj = await db.addSaveData(zkCorePhotoTableName, corePhotoList);
                    console.log('岩心照片数据插入结果', sqlObj)
                }
            }
        }


    } else {
        file.copyTo(originalDbPath, desDbParentPath, projectId);
    }


}


/**
 * 下划线数组转 驼峰对象
 */
function isObject(obj) {
    return Object.prototype.toString.call(obj) === '[object Object]';
}

function transfer(originObj) {
    // 函数首次调用判断
    if (!isObject(originObj)) return originObj;

    const result = {};

    const reg = /_{1,2}\w/g; // 这里正则的格式取决于自己
    const keys = Object.keys(originObj);
    for (let key of keys) {
        const value = originObj[key];
        key = key.replace(reg, (match) => match.replace(/_/g, '').toLocaleUpperCase());
        result[key] = isObject(value) ? transfer(value) : value;
    }

    return result;
}


function transferArray(originObjArray: Array<Object>) {


    let res = []

    for (let i = 0; i < originObjArray.length; i++) {
        let resItem = transfer(originObjArray[i]);
        res.push(resItem)
    }

    return res;
}


async function deleteAll() {
    console.log("-------拉取数据前先删除所有数据------")
    await db.deleteSqlData('uk_standard_stratum', {})
    await db.deleteSqlData('zk_design', {})
    await db.deleteSqlData('zk_ending_info', {})
    await db.deleteSqlData('zk_evaluations', {})
    await db.deleteSqlData('zk_examine', {})
    await db.deleteSqlData('zk_insitu_test', {})
    await db.deleteSqlData('zk_measure', {})
    await db.deleteSqlData('zk_open_hole', {})
    await db.deleteSqlData('zk_round_trip', {})
    await db.deleteSqlData('zk_round_trip_image', {})
    await db.deleteSqlData('zk_sampling', {})
    await db.deleteSqlData('zk_stratum_description', {})
    await db.deleteSqlData('zk_water_level', {})
    await db.deleteSqlData('uk_project', {})
    await db.deleteSqlData('uk_project_user', {})
    await db.deleteSqlData('uk_project_member', {})
    await db.deleteSqlData('uk_drilling_rig_group', {})
    await db.deleteSqlData('uk_drilling_rig', {})
    await db.deleteSqlData('zk_core_photo', {})
}

/**
 * 离线项目列表查询
 * @param query
 */
function listProject(query: object) {
    console.log('离线查询项目条件', query)
    let data = convertConditions(new UkProject(query))
    console.log('转换后项目条件',data)
    return new Promise((resolve, reject) => {
        db.queryDataList('uk_project', data, query.pageNum, query.pageSize, query.orderByColumn, query.isAsc).then(res => {
            console.log('离线查询项目', res)
            resolve(res)
        })
    })
}

/**
 * 离线项目
 * @param id
 */
function getProject(id: string) {
    return new Promise((resolve, reject) => {
        db.queryDataList('uk_project', {id: id}, 1, 1, null, null).then(res => {
            console.log('离线查询项目', res)
            resolve({data: res.rows[0]})
        })
    }).catch((err) => {
        console.log('项目查询错误:', err)
    })
}

/**
 * 离线标准地层列表查询
 */
async function listAllLikeLayerCodeOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillStandardStratum(params))
    console.log('data', data)
    const query = `SELECT * FROM ${ukStandardStratumTableName} WHERE layer_code LIKE '%${params.layerCode}%' AND belong_project_id='${params.belongProjectId}' ORDER BY layer_code ASC`;
    console.log('查询sql', query);

    try {
        const res = await db.selectSql(query, params.pageNum, params.pageSize);
        console.log('离线标准地层模糊查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线标准地层新增
 */
async function addStandardStratumOff(data: DrillStandardStratum) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.addSaveData(ukStandardStratumTableName, data);
        console.log('离线标准地层新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, ukStandardStratumTableName, "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}


/**
 * 离线标准地层编辑
 */
async function editStandardStratumOff(data: DrillStandardStratum) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.updateSqlData(ukStandardStratumTableName, data, 'id', data.id);
        console.log('离线标准地层编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, ukStandardStratumTableName, "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}


/**
 * 离线标准地层删除
 */
async function deleteStandardStratumOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    console.log('ids', ids[0])
    try {
        const res = await db.deleteSqlData(ukStandardStratumTableName, {id: ids[0]});
        console.log('离线标准地层删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], ukStandardStratumTableName, "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取标准地层详情
 */
async function getStandardStratumInfoOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(ukStandardStratumTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线标准地层查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}


/**
 * 离线钻机班组查询
 */
async function getDrillingRigGroupListOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillingRigGroup(params))
    console.log('data', data)

    try {
        const res = await db.queryDataList(ukDrillingRigGroupTableName, data, params.pageNum, params.pageSize, "createTime", 'asc');
        console.log('离线钻机班组查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线钻机班组新增
 */
async function addDrillingRigGroupOff(data: DrillingRigGroup) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.addSaveData(ukDrillingRigGroupTableName, data);
        console.log('离线钻机班组新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, ukDrillingRigGroupTableName, "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}


/**
 * 离线钻机班组编辑
 */
async function editDrillingRigGroupOff(data: DrillingRigGroup) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.updateSqlData(ukDrillingRigGroupTableName, data, 'id', data.id);
        console.log('离线钻机班组编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, ukDrillingRigGroupTableName, "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}


/**
 * 离线钻机班组删除
 */
async function deleteDrillingRigGroupByIdsOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(ukDrillingRigGroupTableName, {id: ids[0]});
        console.log('离线钻机班组删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], ukDrillingRigGroupTableName, "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取钻机班组详情
 */
async function getDrillingRigGroupOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(ukDrillingRigGroupTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线钻机班组查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}


/**
 * 离线钻机模糊查询
 */
async function getDrillingRigListLikeDrillCodeOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillingRig(params))
    console.log('data', data)
    let additionalCondition = '';
    if (params.belongDrillingGroupId) {
        additionalCondition = ` AND belong_drilling_group_id='${params.belongDrillingGroupId}'`;
    }

    const query = `SELECT * FROM ${ukDrillingRigTableName} WHERE drilling_rig_code LIKE '%${params.drillingRigCode}%' ${additionalCondition} ORDER BY drilling_rig_code ASC`;
    console.log('查询sql', query);

    try {
        const res = await db.selectSql(query, params.pageNum, params.pageSize);
        console.log('离线钻机模糊查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线钻机新增
 */
async function addRigOff(data: DrillingRig) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.addSaveData(ukDrillingRigTableName, data);
        console.log('离线钻机班组新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "uk_drilling_rig", "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}


/**
 * 离线钻机编辑
 */
async function editDrillingRigOff(data: DrillingRig) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.updateSqlData(ukDrillingRigTableName, data, 'id', data.id);
        console.log('离线钻机编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "uk_drilling_rig", "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}


/**
 * 离线钻机删除
 */
async function deleteDrillingRigOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(ukDrillingRigTableName, {id: ids[0]});
        console.log('离线钻机删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], "uk_drilling_rig", "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取钻机详情
 */
async function getRigInfoOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(ukDrillingRigTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线钻机查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}

/**
 * 离线钻孔设计列表查询
 */
async function listAllLikeBoreholeCodeOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillDesign(params))
    console.log('data', data)
    // 构建查询条件
    let query = `SELECT * FROM ${zkDesignTableName} WHERE belong_project_id='${params.belongProjectId}'`;

    if (params.boreholeCode) {
        query += ` AND borehole_code LIKE '%${params.boreholeCode}%'`;
    }
    if (params.boreStatus) {
        query += ` AND bore_status = ${params.boreStatus}`;
    }

    query += ` ORDER BY borehole_code ASC`;
    console.log('查询sql', query);

    try {
        const res = await db.selectSql(query, params.pageNum, params.pageSize);
        console.log('离线钻孔设计模糊查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线钻孔设计单条查询
 */
function getDesignObj(whereObj: {}) {
    return new Promise((resolve, reject) => {
        db.queryDataList(zkDesignTableName, whereObj, 1, 100000, 'createTime', 'desc').then(res => {
            let resTo = {data: res.rows[0]}
            resolve(resTo)
        })
    })
}


/**
 * 离线原位试验列表查询
 */
async function getInsituTestListOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillInsituTest(params))
    console.log('data', data)

    try {
        const res = await db.queryDataList(zkInsituTestTableName, data, params.pageNum, params.pageSize, "bottomDepth", 'asc');
        console.log('离线原位试验查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线原位试验新增
 */
async function addInsituTestOff(data: DrillInsituTest) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifyInsituTestData(data);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.addSaveData(zkInsituTestTableName, data);
        console.log('离线原位试验新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_insitu_test", "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}

/**
 * 离线原位试验数据校验
 */
async function verifyInsituTestData(data: DrillInsituTest, edit: boolean = false) {
    try {
        // 查询钻孔是否处于运行中
        const res = await getDesignObj({id: data.boreholeId});
        const zkDesign = res.data
        console.log('钻孔', zkDesign)
        if (!zkDesign) {
            return {code: 500, msg: "钻孔不存在，添加失败"};
        }
        // if (zkDesign.boreStatus !== 1) {
        //     return {code: 500, msg: "钻孔未在运行中，添加失败"};
        // }

        // 校验顶深和底深
        const topDepth = data.topDepth;
        const bottomDepth = data.bottomDepth;
        if (topDepth < 0 || bottomDepth < 0) {
            return {code: 500, msg: "起始深度或终止深度小于零，修改失败"};
        }
        if (topDepth >= bottomDepth) {
            return {code: 500, msg: "试验底深未大于实验顶深，添加失败"};
        }

        // 检查重叠范围
        const testRes = await getInsituTestListOff({boreholeId: data.boreholeId, pageNum: 1, pageSize: 999999})
        let existingTests = testRes.rows
        if (existingTests && existingTests.length > 0) {
            if (edit) {
                // 编辑时过滤掉当前修改的试验
                existingTests = existingTests.filter(t => t.id !== data.id)
            }

            for (const test of existingTests) {
                const topDepthOld = test.topDepth;
                const bottomDepthOld = test.bottomDepth;
                if ((topDepth > topDepthOld && topDepth < bottomDepthOld) ||
                    (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld)) {
                    return {code: 500, msg: "顶深或底深出错，原位实验不可重复，操作失败"};
                }
                if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                    return {code: 500, msg: "本次原位实验范围内已有其他实验，操作失败"};
                }
            }
        }

        // 所有校验通过
        return {code: 200, msg: "校验成功"};
    } catch (error) {
        console.error('校验过程中出现错误', error);
        return {code: 500, msg: "校验过程中出现错误: " + error.message};
    }
}


/**
 * 离线原位试验编辑
 */
async function editInsituTestOff(data: DrillInsituTest) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifyInsituTestData(data, true);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.updateSqlData(zkInsituTestTableName, data, 'id', data.id);
        console.log('离线原位试验编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_insitu_test", "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}


/**
 * 离线原位试验删除
 */
async function deleteInsituTestOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(zkInsituTestTableName, {id: ids[0]});
        console.log('离线原位试验删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], "zk_insitu_test", "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取原位试验详情
 */
async function getInsituInfoOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(zkInsituTestTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线原位试验查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}

/**
 * 离线地层描述列表查询
 */
async function getStratumDescriptionListOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillStratumDescription(params))
    console.log('data', data)

    try {
        const res = await db.queryDataList(zkStratumDescriptionTableName, data, params.pageNum, params.pageSize, "stratumBottomDepth", 'asc');
        console.log('离线地层描述查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}


/**
 * 离线地层描述数据校验
 */
async function verifyStratumData(data: DrillStratumDescription) {
    try {
        // 查询钻孔状态是否处于运行中
        const res = await getDesignObj({id: data.boreholeId});
        const zkDesign = res.data;
        console.log('钻孔', zkDesign);
        if (!zkDesign) {
            return {code: 500, msg: "钻孔不存在，添加失败"};
        }
        // if (zkDesign.boreStatus !== 1) {
        //     return {code: 500, msg: "钻孔未在运行中，添加失败"};
        // }

        // 校验顶深和底深
        const stratumTopDepth = data.stratumTopDepth;
        const stratumBottomDepth = data.stratumBottomDepth;
        if (stratumTopDepth >= stratumBottomDepth) {
            return {code: 500, msg: "起始深度大于等于结束深度，添加失败"};
        }
        if (stratumBottomDepth < 0) {
            return {code: 500, msg: "结束深度小于零，添加失败"};
        }

        // 所有校验通过
        return {code: 200, msg: "校验成功"};
    } catch (error) {
        console.error('校验过程中出现错误', error);
        return {code: 500, msg: "校验过程中出现错误: " + error.message};
    }
}

/**
 * 离线地层描述编辑时的校验
 */
async function verifyStratumDataEdit(data: DrillStratumDescription) {
    try {
        const res = await getStratumDescriptionInfoOff(data.id)
        const origin = res.data
        // 检查是否最后一层
        // 20250124 取消不允许修改中间层限制
        // const stratumRes = await getStratumDescriptionListOff({
        //     boreholeId: data.boreholeId,
        //     pageNum: 1,
        //     pageSize: 999999
        // })
        // let existingStratum = stratumRes.rows
        // if (existingStratum && existingStratum.length > 0) {
        //     for (const stratum of existingStratum) {
        //         if (stratum.stratumBottomDepth > origin.stratumBottomDepth) {
        //             return {code: 500, msg: "不允许修改中间地层"};
        //         }
        //     }
        // }

        // 校验终止深度是否大于起始深度
        const validation = await verifyStratumData(data);
        if (validation.code !== 200) {
            return validation;
        }

        // 所有校验通过
        return {code: 200, msg: "校验成功"};
    } catch (error) {
        console.error('校验过程中出现错误', error);
        return {code: 500, msg: "校验过程中出现错误: " + error.message};
    }
}

/**
 * 离线地层描述删除时的校验
 */
async function verifyStratumDataDelete(id: string) {
    try {
        const res = await getStratumDescriptionInfoOff(id)
        const data = res.data
        // 检查是否最后一层
        const stratumRes = await getStratumDescriptionListOff({
            boreholeId: data.boreholeId,
            pageNum: 1,
            pageSize: 999999
        })
        let existingStratum = stratumRes.rows
        if (existingStratum && existingStratum.length > 0) {
            for (const stratum of existingStratum) {
                if (stratum.stratumBottomDepth > data.stratumBottomDepth) {
                    return {code: 500, msg: "不允许删除中间地层"};
                }
            }
        }

        // 所有校验通过
        return {code: 200, msg: "校验成功"};
    } catch (error) {
        console.error('校验过程中出现错误', error);
        return {code: 500, msg: "校验过程中出现错误: " + error.message};
    }
}


/**
 * 离线地层描述新增
 */
async function addStratumDescriptionOff(data: DrillStratumDescription) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifyStratumData(data);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.addSaveData(zkStratumDescriptionTableName, data);
        console.log('离线地层描述新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_stratum_description", "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}


/**
 * 离线地层描述编辑
 */
async function editStratumDescriptionOff(data: DrillStratumDescription) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifyStratumDataEdit(data);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.updateSqlData(zkStratumDescriptionTableName, data, 'id', data.id);
        console.log('离线地层描述编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_stratum_description", "UPDATE")
            
            // 检测底深是否发生变化
             // 更新下一层的顶深
                await updateNextStratumTopDepthOff(data.boreholeId, data.id, data.stratumBottomDepth);
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}

/**
 * 更新下一层地层的顶深
 * @param boreholeId 钻孔ID
 * @param currentStratumId 当前地层ID
 * @param newBottomDepth 新底深
 */
async function updateNextStratumTopDepthOff(boreholeId: string, currentStratumId: string, newBottomDepth: number) {
    try {
        // 查询该钻孔所有地层，按底深由小到大排序
        const query = `SELECT * FROM ${zkStratumDescriptionTableName} WHERE borehole_id='${boreholeId}' ORDER BY stratum_bottom_depth ASC`;
        const stratumListRes = await db.selectSql(query, 1, 1000);
        const stratumList = stratumListRes.rows;
        
        // 查找当前地层在列表中的位置
        let currentIndex = -1;
        for (let i = 0; i < stratumList.length; i++) {
            if (stratumList[i].id === currentStratumId) {
                currentIndex = i;
                break;
            }
        }
        
        // 判断是否有下一层
        if (currentIndex !== -1 && currentIndex < stratumList.length - 1) {
            // 存在下一层，修改下一层的顶深为当前修改地层的底深
            const nextStratum = stratumList[currentIndex + 1];
            const originalTopDepth = nextStratum.stratumTopDepth;
            nextStratum.stratumTopDepth = newBottomDepth;

            const res = await db.updateSqlData(zkStratumDescriptionTableName, nextStratum, 'id', nextStratum.id);
            if(res.success&&store.state.settings.offline){
                synchronization.insertOfflineOperation(nextStratum.id, "zk_stratum_description", "UPDATE")
            }

            
            console.log(`修改下一层地层顶深，地层ID：${nextStratum.id}，原顶深：${originalTopDepth}，新顶深：${newBottomDepth}`);
        }
    } catch (error) {
        console.error('更新下一层顶深失败', error);
        throw error;
    }
}


/**
 * 离线地层描述删除
 */
async function deleteStratumDescriptionOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifyStratumDataDelete(ids[0]);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.deleteSqlData(zkStratumDescriptionTableName, {id: ids[0]});
        console.log('离线地层描述删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], "zk_stratum_description", "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取地层描述详情
 */
async function getStratumDescriptionInfoOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(zkStratumDescriptionTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线地层描述查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}


/**
 * 离线查询最后一层地层描述的底深度
 */
async function getLatestBottomDepthOff(boreholeId: string) {

    const query = `SELECT * FROM ${zkStratumDescriptionTableName} WHERE borehole_id='${boreholeId}' ORDER BY stratum_bottom_depth DESC`;
    console.log('查询sql', query);

    try {
        const res = await db.selectSql(query, 1, 1);
        if (res.rows.length === 0) {
            return {data: 0, code: 200, msg: '查询成功'}
        }
        console.log('最后一层底深', res);
        return {data: res.rows[0].stratumBottomDepth, code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线回次记录列表查询
 */
async function getRoundTripListOff(params: object) {
    console.log('条件', params)
    let data = convertConditions(new DrillRoundTrip(params))
    console.log('data', data)

    try {
        const res = await db.queryDataList(zkRoundTripTableName, data, params.pageNum, params.pageSize, "endingDepth", 'asc');
        console.log('离线回次记录查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}


/**
 * 离线回次记录数据校验
 */
async function verifyRoundTripData(data: DrillRoundTrip, edit = false) {
    try {
        // 查询钻孔是否处于运行中
        const res = await getDesignObj({id: data.boreholeId});
        const zkDesign = res.data;
        console.log('钻孔', zkDesign);
        if (!zkDesign) {
            return {code: 500, msg: "钻孔不存在，添加失败"};
        }
        // if (zkDesign.boreStatus !== 1) {
        //     return {code: 500, msg: "钻孔未在运行中，添加失败"};
        // }
        console.log('校验时的回次数据', data)
        // 校验起始深度和结束深度
        const startDepth = data.startDepth;
        const endingDepth = data.endingDepth;
        if (startDepth < 0 || endingDepth < 0) {
            return {code: 500, msg: "起始深度或结束深度小于零，添加失败"};
        }
        if (startDepth >= endingDepth) {
            return {code: 500, msg: "终止深度未大于起始深度，添加失败"};
        }

        // 检查重叠范围
        const roundTripRes = await getRoundTripListOff({boreholeId: data.boreholeId, pageNum: 1, pageSize: 999999});
        let existingRoundTrips = roundTripRes.rows;
        if (existingRoundTrips && existingRoundTrips.length > 0) {
            if (edit) {
                // 编辑时过滤掉当前修改的记录
                existingRoundTrips = existingRoundTrips.filter(rt => rt.id !== data.id);
            }

            for (const trip of existingRoundTrips) {
                const topDepthOld = trip.startDepth;
                const bottomDepthOld = trip.endingDepth;
                // 检查范围重叠
                if ((startDepth > topDepthOld && startDepth < bottomDepthOld) ||
                    (endingDepth > topDepthOld && endingDepth < bottomDepthOld)) {
                    return {code: 500, msg: "起始深度或结束深度出错，回次记录不可重复，添加失败"};
                }
                if (startDepth <= topDepthOld && endingDepth >= bottomDepthOld) {
                    return {code: 500, msg: "本次回次记录范围内已有其他回次记录，添加失败"};
                }
            }
        }

        // 所有校验通过
        return {code: 200, msg: "校验成功"};
    } catch (error) {
        console.error('校验过程中出现错误', error);
        return {code: 500, msg: "校验过程中出现错误: " + error.message};
    }
}


/**
 * 离线回次记录新增
 */
async function addRoundTripOff(data: DrillRoundTrip) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        console.log('新增前回次记录', data)
        const validation = await verifyRoundTripData(data);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.addSaveData(zkRoundTripTableName, data);
        console.log('离线回次记录新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_round_trip", "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}


/**
 * 离线回次记录编辑
 */
async function editRoundTripOff(data: DrillRoundTrip) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifyRoundTripData(data, true);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.updateSqlData(zkRoundTripTableName, data, 'id', data.id);
        console.log('离线回次记录编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_round_trip", "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}


/**
 * 离线回次记录删除
 */
async function deleteRoundTripOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(zkRoundTripTableName, {id: ids[0]});
        console.log('离线回次记录删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], "zk_round_trip", "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取回次记录详情
 */
async function getRoundTripInfoOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(zkRoundTripTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线回次记录查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}

/**
 * 离线取样记录列表查询
 */
async function getSamplingListOff(params: object) {
    console.log('执行getSamplingListOff')
    console.log('条件', params)
    let data = convertConditions(new DrillSampling(params))
    console.log('data', data)

    try {
        const res = await db.queryDataList(zkSamplingTableName, data, params.pageNum, params.pageSize, "bottomDepth", 'asc');
        console.log('离线取样记录查询', res);
        return res;
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线取样记录数据校验
 */
async function verifySamplingData(data: DrillSampling, edit: boolean = false) {
    try {
        // 查询钻孔是否处于运行中
        const res = await getDesignObj({id: data.boreholeId});
        const zkDesign = res.data;
        if (!zkDesign) {
            return {code: 500, msg: "钻孔不存在，添加失败"};
        }
        // if (zkDesign.boreStatus !== 1) {
        //     return {code: 500, msg: "钻孔未在运行中，添加失败"};
        // }

        // 校验顶深和底深
        const topDepth = data.topDepth;
        const bottomDepth = data.bottomDepth;
        if (topDepth < 0 || bottomDepth < 0) {
            return {code: 500, msg: "顶深或底深小于零，添加失败"};
        }
        if (bottomDepth <= topDepth) {
            return {code: 500, msg: "顶深大于等于底深,添加失败"};
        }

        // 检查重叠范围
        const samplingRes = await getSamplingListOff({boreholeId: data.boreholeId, pageNum: 1, pageSize: 999999});
        let existingSamplings = samplingRes.rows;
        if (existingSamplings && existingSamplings.length > 0) {
            existingSamplings = existingSamplings.filter(rt => rt.samplingType !== '水样');
            if (edit) {
                // 编辑时过滤掉当前修改的记录
                existingSamplings = existingSamplings.filter(rt => rt.id !== data.id);
            }
            for (const sampling of existingSamplings) {
                const topDepthOld = sampling.topDepth;
                const bottomDepthOld = sampling.bottomDepth;
                const topDepth = data.topDepth;
                const bottomDepth = data.bottomDepth;
                if (sampling.samplingCode === data.samplingCode) {
                    return {code: 500, msg: "取样编号重复，添加失败"};
                }
                // 当前顶深在某个已有取样记录的顶深和底深之间
                if ((topDepth > topDepthOld && topDepth < bottomDepthOld) ||
                    (bottomDepth > topDepthOld && bottomDepth < bottomDepthOld)) {
                    return {code: 500, msg: "起始深度或终止深度出错，取样记录不可重复，添加失败"};
                }
                //当前取样记录的顶深和底深完全包含某个已有取样的范围
                if (topDepth <= topDepthOld && bottomDepth >= bottomDepthOld) {
                    return {code: 500, msg: "本次取样记录范围内已有其他取样记录，添加失败"};
                }
            }
        }
        // 所有校验通过
        return {code: 200, msg: "校验成功"};
    } catch (error) {
        console.error('校验过程中出现错误', error);
        return {code: 500, msg: "校验过程中出现错误: " + error.message};
    }
}


/**
 * 离线取样记录新增
 */
async function addSamplingOff(data: DrillSampling) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifySamplingData(data);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.addSaveData(zkSamplingTableName, data);
        console.log('离线取样记录新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_sampling", "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}


/**
 * 离线取样记录编辑
 */
async function editSamplingOff(data: DrillSampling) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const validation = await verifySamplingData(data, true);
        if (validation.code !== 200) {
            return validation
        }
        const res = await db.updateSqlData(zkSamplingTableName, data, 'id', data.id);
        console.log('离线取样记录编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, "zk_sampling", "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}


/**
 * 离线取样记录删除
 */
async function deleteSamplingOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(zkSamplingTableName, {id: ids[0]});
        console.log('离线取样记录删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], "zk_sampling", "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}

/**
 * 获取取样记录详情
 */
async function getSamplingInfoOff(id: string) { // Assuming params is an object with pagination details
    try {
        const res = await db.queryDataList(zkSamplingTableName, {id}, 1, 20, 'createTime', 'desc');
        console.log('离线取样记录查询', res)
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('查询失败', error)
        throw error;
    }
}

/**
 * 取样时匹配地层
 * 匹配规则：
 * 1. 常规匹配：根据钻孔ID、深度范围、地层类型匹配
 * 2. 特殊匹配：若取样类型为土样，且未找到土层，则查找岩层中风化程度为"强风化"的地层
 */
async function matchStratumOff(data: DrillSampling) { // Assuming params is an object with pagination details
    let stratumTypeCondition = '';
    if (data.samplingType === '土样') {
        stratumTypeCondition = " AND stratum_type = '土层'";
    } else if (data.samplingType === '岩样') {
        stratumTypeCondition = " AND stratum_type = '岩层'";
    }
    const query = `SELECT * FROM ${zkStratumDescriptionTableName} WHERE borehole_id='${data.boreholeId}'  
    AND stratum_top_depth <= ${data.topDepth}
    AND stratum_bottom_depth >= ${data.bottomDepth}${stratumTypeCondition}`;
    console.log('查询sql', query);

    try {
        const res = await db.selectSql(query, 1, 1);
        
        // 若土样未匹配到土层，则尝试匹配岩层中的强风化或全风化地层
        if (res.rows.length === 0 && data.samplingType === '土样') {
            const rockQuery = `SELECT * FROM ${zkStratumDescriptionTableName} WHERE borehole_id='${data.boreholeId}'  
            AND stratum_top_depth <= ${data.topDepth}
            AND stratum_bottom_depth >= ${data.bottomDepth}
            AND stratum_type = '岩层'
            AND weathering_degree IN ('强风化', '全风化')`;
            console.log('查询强风化/全风化岩层sql', rockQuery);
            
            const rockRes = await db.selectSql(rockQuery, 1, 1);
            if (rockRes.rows.length === 0) {
                return {code: 600, msg: '未匹配到地层'}
            }
            console.log('匹配到强风化/全风化岩层', rockRes);
            return {data: rockRes.rows[0], code: 200, msg: '查询成功'}
        }
        
        if (res.rows.length === 0) {
            return {code: 600, msg: '未匹配到地层'}
        }
        console.log('地层', res);
        return {data: res.rows[0], code: 200, msg: '查询成功'}
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}

/**
 * 离线字典查询
 * @param dictType
 */
function getDicts(dictType: string) {

    let sql = `select dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark from sys_dict_data where status = '0' and dict_type = '${dictType}' order by dict_sort asc`
    return new Promise((resolve, reject) => {
        db.selectSql(sql, 1, 9999).then(res => {
            resolve({data: res.rows})
        }).catch(err => {
            console.log('离线字典', err)
            reject(err)
        })
    })
}


/**
 * 查询单个数据
 * @param whereObj
 * @param tableName
 */
function getOneObj(whereObj: {}, tableName: TableName) {
    return new Promise((resolve, reject) => {
        db.queryDataList(tableName, whereObj, 1, 1, 'createTime', 'desc').then(res => {
            console.log('单个数据res', res)
            resolve(res.rows[0])
        }).catch((err) => {
            console.log('单个数据err', err)
        })
    })
}

/**
 * 字典数据拉取
 */
async function dictionarySynchronization() {
    //删除数据
    await db.deleteSqlData('sys_dict_data', {})
    await db.deleteSqlData('sys_dict_type', {})
    let queryParams = {
        pageSize: 99999,
        pageNum: 1
    }
    let res = await listType(queryParams)
    let res2 = await listData(queryParams)
    let dictTypeList: SysDictType[] = convertJsonArraytoClassArray(res.rows, SysDictType);
    let dictDataList: SysDictData[] = convertJsonArraytoClassArray(res2.rows, SysDictData);
    if (dictTypeList != null && dictTypeList.length > 0) {
        await db.addSaveData('sys_dict_type', dictTypeList);
    }
    if (dictDataList != null && dictDataList.length > 0) {
        await db.addSaveData('sys_dict_data', dictDataList)
    }

}

function addProject(data) {
    let project: UkProject = new UkProject(data)
    project.id = uuidv4().replace(/-/g, '') // 生成 UUID 并去除所有的破折号
    console.log('离线插入项目', project)
    return new Promise((resolve, reject) => {
        db.addSaveData('uk_project', project).then(res => {
            if (res.success&&store.state.settings.offline) {
                // 插入离线操作日志
                synchronization.insertOfflineOperation(project.id, 'uk_project', "INSERT")
            }
            resolve(res)
        })
    })
}

/**
 * 离线钻孔设计新增
 */
async function addDesign(data : DrillDesign) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
	data.id = uuidv4().replace(/-/g, '')

	try {
		const validation = await verifyDesignData(data);
		if (validation.code !== 200) {
			return validation
		}
		const res=await db.addSaveData(zkDesignTableName, data)
			if (res.success&&store.state.settings.offline) {
				// 插入离线操作日志
				synchronization.insertOfflineOperation(data.id, zkDesignTableName, "INSERT")
			}
			console.log('离线钻孔设计新增', res)
			return res
	} catch (error) {
		console.error('Error in addDesign function:', error)
		return error
	}

}

/**
 * 离线钻孔设计数据校验
 */
async function verifyDesignData(data : DrillDesign) {
	try {
		// 查询钻孔是否处于运行中
		const res = await getDesignObj({ boreholeCode: data.boreholeCode,belongProjectId: store.state.project.projectId });
		const zkDesign = res.data
		console.log('钻孔', zkDesign)
		if (zkDesign) {
			return { code: 500, msg: "钻孔编号存在，添加失败" };
		}
		// 所有校验通过
		return { code: 200, msg: "校验成功" };
	} catch (error) {
		console.error('校验过程中出现错误', error);
		return { code: 500, msg: "校验过程中出现错误: " + error.message };
	}
}

/**
 * 离线钻孔设计编辑
 */
async function editDesign(data: DrillDesign) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.updateSqlData(zkDesignTableName, data, 'id', data.id).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkDesignTableName, "UPDATE")
                }
                console.log('离线钻孔设计编辑', res)
                resolve(res)
            }).catch(error => {
                console.error('Error editing design:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in editDesign function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔设计删除
 */
async function deleteDesign(id: any) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.deleteSqlData(zkDesignTableName, {id: id}).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(id, zkDesignTableName, "DELETE")
                }
                console.log('离线钻孔设计删除', res)
                resolve(res)
            }).catch(error => {
                console.error('Error deleting design:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in deleteDesign function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔测量新增
 */
async function addMeasure(data: DrillMeasure) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    data.id = uuidv4().replace(/-/g, '')
    return new Promise((resolve, reject) => {
        try {
            db.addSaveData(zkMeasureTableName, data).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkMeasureTableName, "INSERT")
                }
                console.log('离线钻孔测量新增', res)
                resolve(res)
            }).catch(error => {
                console.error('Error adding measure:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in addMeasure function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔测量编辑
 */
async function editMeasure(data: DrillMeasure) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.updateSqlData(zkMeasureTableName, data, 'id', data.id).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkMeasureTableName, "UPDATE")
                }
                console.log('离线钻孔测量编辑', res)
                resolve(res)
            }).catch(error => {
                console.error('Error editing measure:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in editMeasure function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔测量单条查询
 */
function getMeasureObj(whereObj: {}) {
    return new Promise((resolve, reject) => {
        try {
            db.queryDataList(zkMeasureTableName, whereObj, 1, 100000, 'createTime', 'desc').then(res => {
                let resTo = {data: res.rows[0]}
                resolve(resTo)
            }).catch(error => {
                console.error('Error querying measure:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in getMeasureObj function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔开孔新增
 */
async function addOpenHole(data: OpenHole) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    data.id = uuidv4().replace(/-/g, '')
    return new Promise((resolve, reject) => {
        try {
            db.addSaveData(zkOpenHoleTableName, data).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkOpenHoleTableName, "INSERT")
                }
                console.log('离线钻孔开孔新增', res)
                resolve(res)
            }).catch(error => {
                console.error('Error adding open hole:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in addOpenHole function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔开孔编辑
 */
async function editOpenHole(data: OpenHole) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.updateSqlData(zkOpenHoleTableName, data, 'id', data.id).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkOpenHoleTableName, "UPDATE")
                }
                console.log('离线钻孔开孔编辑', res)
                resolve(res)
            }).catch(error => {
                console.error('Error editing open hole:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in editOpenHole function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔开孔单条查询
 */
function getOpenHoleObj(whereObj: {}) {
    return new Promise((resolve, reject) => {
        try {
            db.queryDataList(zkOpenHoleTableName, whereObj, 1, 100000, 'createTime', 'desc').then(res => {
                console.log(res)
                let resTo = {data: res.rows[0]}
                resolve(resTo)
            }).catch(error => {
                console.error('Error querying open hole:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in getOpenHoleObj function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔终孔新增
 */
async function addZkEnding(data: ZkEnding) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    data.id = uuidv4().replace(/-/g, '')
    return new Promise((resolve, reject) => {
        try {
            db.addSaveData(zkEndingHoleTableName, data).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkEndingHoleTableName, "INSERT")
                }
                console.log('离线钻孔终孔新增', res)
                resolve(res)
            }).catch(error => {
                console.error('Error adding ending hole:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in addZkEnding function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔终孔编辑
 */
async function editZkEnding(data: ZkEnding) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.updateSqlData(zkEndingHoleTableName, data, 'id', data.id).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkEndingHoleTableName, "UPDATE")
                }
                console.log('离线钻孔终孔编辑', res)
                resolve(res)
            }).catch(error => {
                console.error('Error editing ending hole:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in editZkEnding function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔终孔单条查询
 */
function getZkEndingObj(whereObj: {}) {
    return new Promise((resolve, reject) => {
        try {
            db.queryDataList(zkEndingHoleTableName, whereObj, 1, 100000, 'id', 'desc').then(res => {
                let resTo = {data: res.rows[0]}
                resolve(resTo)
            }).catch(error => {
                console.error('Error querying ending hole:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in getZkEndingObj function:', error)
            reject(error)
        }
    })
}

/**
 * 离线地下水新增
 */
async function addWaterLevel(data: DrillWaterLevel) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    data.id = uuidv4().replace(/-/g, '')
    return new Promise((resolve, reject) => {
        try {
            db.addSaveData(zkWaterLevelTableName, data).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkWaterLevelTableName, "INSERT")
                }
                console.log('离线地下水新增', res)
                resolve(res)
            }).catch(error => {
                console.error('Error adding water level:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in addWaterLevel function:', error)
            reject(error)
        }
    })
}

/**
 * 离线地下水编辑
 */
async function editWaterLevel(data: DrillWaterLevel) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.updateSqlData(zkWaterLevelTableName, data, 'id', data.id).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkWaterLevelTableName, "UPDATE")
                }
                console.log('离线地下水编辑', res)
                resolve(res)
            }).catch(error => {
                console.error('Error editing water level:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in editWaterLevel function:', error)
            reject(error)
        }
    })
}

/**
 * 离线地下水单条查询
 */
function getWaterLevelObj(whereObj: {}) {
    return new Promise((resolve, reject) => {
        try {
            db.queryDataList(zkWaterLevelTableName, whereObj, 1, 100000, 'id', 'desc').then(res => {
                let resTo = {data: res.rows}
                resolve(resTo)
            }).catch(error => {
                console.error('Error querying water level:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in getWaterLevelObj function:', error)
            reject(error)
        }
    })
}

/**
 * 离线钻孔设计删除
 */
async function deleteWaterLevel(data: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    return new Promise((resolve, reject) => {
        try {
            db.deleteSqlData(zkWaterLevelTableName, data).then(res => {
                if (res.success&&store.state.settings.offline) {
                    // 插入离线操作日志
                    synchronization.insertOfflineOperation(data.id, zkWaterLevelTableName, "DELETE")
                }
                console.log('离线地下水删除', res)
                resolve(res)
            }).catch(error => {
                console.error('Error deleting water level:', error)
                reject(error)
            })
        } catch (error) {
            console.error('Error in deleteWaterLevel function:', error)
            reject(error)
        }
    })
}

// 包装 uni.downloadFile 以返回一个 Promise
function downloadFile(url) {
    return new Promise((resolve, reject) => {
        uni.downloadFile({
            url,
            success: (res) => resolve(res),
            fail: (err) => reject(err)
        });
    });
}

async function downloadImages(imageList) {
    // 循环遍历 imageList
    for (const image of imageList) {
        try {

            // 获取图像 URL
            const imageUrl = `${config.fileUrl}${image}`;

            // 使用包装后的 downloadFile 下载图像
            const res = await downloadFile(imageUrl);

            if (res.statusCode !== 200) {
                throw new Error(`Failed to download image: ${imageUrl}`);
            }

            // 将图像文件路径添加到映射中
            imageUrlMap[imageUrl] = res.tempFilePath;
        } catch (error) {
            console.error(`Error downloading image ${image}: `, error);
        }
    }
}

function getProjectMemberList(query:object){
    console.log('离线项目成员查询条件', query)
    let data = convertConditions(new UkProjectMember(query))
    return new Promise((resolve, reject) => {
        db.queryDataList('uk_project_member', data, query.pageNum, query.pageSize, query.orderByColumn, query.isAsc).then(res => {
            console.log('离线项目成员查询', res)
            resolve(res)
        })
    })

}


//回次记录照片列表
function getRoundTripImageListOff(query:object){
    let data = convertConditions(new DrillRoundTripImage(query))
    return new Promise((resolve, reject) => {
        db.queryDataList(zkRoundTripImageTableName, data, 1, 100000, 'createTime', 'desc').then(res => {
            console.log('离线回次记录照片查询', res)
            resolve(res)
        })
    })
}

//回次记录照片信息
function getRoundTripInfoImageOff(whereObj: {}) {
    return new Promise((resolve, reject) => {
        db.queryDataList(zkRoundTripImageTableName, whereObj, 1, 100000, 'createTime', 'desc').then(res => {
            let resTo = {data: res.rows[0]}
            resolve(resTo)
        })
    })
}

/**
 * 离线回次记录照片新增
 */
async function addRoundTripImageOff(data: DrillRoundTripImage) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.addSaveData(zkRoundTripImageTableName, data);
        console.log('离线回次记录照片新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, zkRoundTripImageTableName, "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}

/**
 * 离线回次记录照片编辑
 */
async function editRoundTripImageOff(data: DrillRoundTripImage) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.updateSqlData(zkRoundTripImageTableName, data, 'id', data.id);
        console.log('离线回次记录编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, zkRoundTripImageTableName, "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}

/**
 * 离线回次记录照片删除
 */
async function deleteRoundTripImageOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(zkRoundTripImageTableName, {id: ids[0]});
        console.log('离线回次记录照片删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], zkRoundTripImageTableName, "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}




//回次记录照片列表
function listCorePhotoOff(query:object){
    let data = convertConditions(new ZkCorePhoto(query))
    return new Promise((resolve, reject) => {
        db.queryDataList(zkCorePhotoTableName, data, 1, 100000, 'sort', 'asc').then(res => {
            console.log('离线岩心照片查询', res)
            resolve(res)
        })
    })
}

//回次记录照片信息
function getCorePhotoOff(whereObj: {}) {
    return new Promise((resolve, reject) => {
        db.queryDataList(zkCorePhotoTableName, whereObj, 1, 100000, 'createTime', 'desc').then(res => {
            let resTo = {data: res.rows[0]}
            resolve(resTo)
        })
    })
}

/**
 * 离线回次记录照片新增
 */
async function addCorePhotoOff(data: ZkCorePhoto) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.addSaveData(zkCorePhotoTableName, data);
        console.log('离线岩心照片新增', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, zkCorePhotoTableName, "INSERT")
        }
        return res;
    } catch (error) {
        console.error('新增失败', error);
        throw error;
    }
}

/**
 * 离线回次记录照片编辑
 */
async function updateCorePhotoOff(data: ZkCorePhoto) { // Assuming `data` has an `id` property
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.updateSqlData(zkCorePhotoTableName, data, 'id', data.id);
        console.log('离线岩心照片编辑', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(data.id, zkCorePhotoTableName, "UPDATE")
        }
        return res;
    } catch (error) {
        console.error('编辑失败', error);
        throw error;
    }
}

/**
 * 离线回次记录照片删除
 */
async function delCorePhotoOff(ids: object) {
    // 权限检查
    const permissionCheck = await checkProjectMemberPermission();
    if (permissionCheck.code !== 200) {
        return permissionCheck;
    }
    
    try {
        const res = await db.deleteSqlData(zkCorePhotoTableName, {id: ids[0]});
        console.log('离线岩心照片删除', res);
        if (res.success&&store.state.settings.offline) {
            synchronization.insertOfflineOperation(ids[0], zkCorePhotoTableName, "DELETE")
        }
        return res;
    } catch (error) {
        console.error('删除失败', error);
        throw error;
    }
}




async function setImageMappings(op) {
    // 调用 API 获取影像列表
    const res = await selectImageByOptionsData(op);
    const imageList = res.data.images;

    // 下载图像并获取映射
    await downloadImages(imageList);

}

function getImageMappings() {
    return imageUrlMap;
}

/**
 * 离线获取自动生成的取样编号
 */
async function getNextSamplingCodeOff(params: object) {
    console.log('执行getNextSamplingCodeOff')
    console.log('条件', params)
    let data = convertConditions(new DrillSampling(params))
    console.log('data', data)
    let query = `select * from ${zkSamplingTableName} where  borehole_id =  '${params.boreholeId}' and sampling_type  ='${params.samplingType}' order by sampling_code desc`;
    let codeSql = `select * from ${zkDesignTableName} where  id =  '${params.boreholeId}' order by id desc`;

    try {
        const  zkDesign = await db.selectSql(codeSql, 1, 1)
        console.log('离线获取钻孔设计钻孔编号', zkDesign);
        const res = await db.selectSql(query, 1, 1);
        console.log('离线获取自动生成的取样编号', res);
        let zkCode = zkDesign.rows&&zkDesign.rows.length>0 ?zkDesign.rows[0].boreholeCode: "缺省编号";
        let nextSamplingCode = "";
        if(res.rows&&res.rows.length > 0){
            let samplingCode = res.rows[0].samplingCode;
            let samplingType = res.rows[0].samplingType;
            // 检测是否为标准
            let hasFind = false;
            // 正则表达式，只匹配 -O, -S, -Y 后面的数字
            const regex = /-[0SY]\d+/;
            const match = samplingCode.match(regex);
            // 查找所有符合条件的子串
            if (match) {
                hasFind = true;
            }
            let pre = "";
            let number = "";
            if (hasFind) {
                const parts = samplingCode.split(/-[0SY]/);
                if(parts.length>2){
                    //解决钻孔编号中存在-[0SY]字符
                    pre =  zkCode;
                    number =  parts[parts.length-1];
                } else {
                    pre = parts[0];
                    number = parts[1];
                }
                if (samplingType == "水样") {
                    const next = parseInt(number) + 1;
                    nextSamplingCode = pre + "-S" + next;
                } else if (samplingType == "岩样") {
                    const next = parseInt(number) + 1;
                    nextSamplingCode = pre + "-Y" + next;
                } else if (samplingType == "土样") {
                    const next = parseInt(number) + 1;
                    if(next<=9){
                        nextSamplingCode = pre + "-0" + next;
                    } else {
                        nextSamplingCode = pre + "-" + next;
                    }
                }
            } else {
                //
                let pre = zkDesign.rows&&zkDesign.rows.length>0 ?zkDesign.rows[0].boreholeCode: "缺省编号";
                // 格式
                if ( params.samplingType == "水样") {
                    nextSamplingCode = pre + "-S1";
                } else if ( params.samplingType == "岩样") {
                    nextSamplingCode = pre + "-Y1";
                } else if ( params.samplingType == "土样") {
                    nextSamplingCode = pre + "-01";
                }
            }
        } else {
            let pre = zkDesign.rows&&zkDesign.rows.length>0 ?zkDesign.rows[0].boreholeCode: "缺省编号";
            // 格式
            if ( params.samplingType == "水样") {
                nextSamplingCode = pre + "-S1";
            } else if ( params.samplingType == "岩样") {
                nextSamplingCode = pre + "-Y1";
            } else if ( params.samplingType == "土样") {
                nextSamplingCode = pre + "-01";
            }
        }
        return {code:200,samplingCode:nextSamplingCode,success:true};
    } catch (error) {
        console.error('数据库查询失败', error);
        throw error;  // 在查询失败时抛出错误
    }
}


export default {
    initProjectDb, projectDbIsExist, initProjectData,
    deleteAll,
    listProject,
    getOneObj,
    dictionarySynchronization,
    getDicts,
    addProject,
    listAllLikeLayerCodeOff,
    addStandardStratumOff,
    editStandardStratumOff,
    deleteStandardStratumOff,
    getStandardStratumInfoOff,
    addDrillingRigGroupOff,
    editDrillingRigGroupOff,
    getDrillingRigGroupListOff,
    getDrillingRigGroupOff,
    getRigInfoOff,
    deleteDrillingRigGroupByIdsOff,
    getDrillingRigListLikeDrillCodeOff,
    addRigOff,
    editDrillingRigOff,
    deleteDrillingRigOff,
    listAllLikeBoreholeCodeOff,
    getDesignObj,
    getInsituTestListOff,
    addInsituTestOff,
    getInsituInfoOff,
    editInsituTestOff,
    deleteInsituTestOff,
    getStratumDescriptionListOff,
    getLatestBottomDepthOff,
    getStratumDescriptionInfoOff,
    addStratumDescriptionOff,
    editStratumDescriptionOff,
    deleteStratumDescriptionOff,
    getRoundTripListOff,
    getRoundTripInfoOff,
    addRoundTripOff,
    editRoundTripOff,
    deleteRoundTripOff,
    getSamplingListOff,
    addSamplingOff,
    matchStratumOff,
    getSamplingInfoOff,
    editSamplingOff,
    deleteSamplingOff,
    addDesign,
    editDesign,
    deleteDesign,
    addMeasure,
    editMeasure,
    getMeasureObj,
    addOpenHole,
    editOpenHole,
    getOpenHoleObj,
    addZkEnding,
    editZkEnding,
    getZkEndingObj,
    addWaterLevel,
    editWaterLevel,
    getWaterLevelObj,
    deleteWaterLevel,
    getImageMappings,
    getProject,
    getProjectMemberList,
    getNextSamplingCodeOff,
    getRoundTripImageListOff,
    getRoundTripInfoImageOff,
    addRoundTripImageOff,
    editRoundTripImageOff,
    deleteRoundTripImageOff,
    listCorePhotoOff,
    addCorePhotoOff,
    updateCorePhotoOff,
    getCorePhotoOff,
    delCorePhotoOff,
    deleteAllProjectDb
}
