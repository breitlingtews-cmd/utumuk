import store from '@/store'

export interface ListRVO {
    pageSize?: number
    pageNum?: number
    id?: string
    status?: string
    type?: string
    keyword?: string
}

export interface UserRVO {
    id?: string
    pic?: string
    phone?: string
    password?: string
    email?: string
    fullName?: string
    sex?: number
    positionId?: string
    compId?: string
}


export interface IdRVO {
    id?: string
}


export interface ProjectInfoRVO {
    id?: string
    projectName?: string
    projectCode?: string
    projectLeader?: string
    projectLocation?: string
    projectArea?: string
    projectCoordinates?: string
    projectType?: number
    projectStage?: string
    projectDescription?: string
    importanceLevel?: string
    groundLevel?: string
    foundationLevel?: string
    surveyGrade?: string
    createTime?: string
    updateTime?: string
    projectImage?: string
    compId?: string
    coordinateSystem?: string
    projectStatus?: string
    projectStartTime?: string
    projectEndTime?: string
    surveyCompanyName?: string
    surveyCompanyId?: string
    positions?: string
    photovoltaicAreaSkew?: number
    windAreaSkew?: number
    collectorLineAreaSkew?: number
    depthSkew?: number
    videoMaxTime?: number
}


export interface CurrentProject {
    id: string;
    projectName: string;
    projectCode: string;
    projectLeader: number;
    projectPlanStartTime: string;
    projectPlanEndTime: string;
    projectType: string;
    projectStage: string;
    projectLocation: string;
    projectArea: string;
    projectCoordinates: string;
    surveyCompany: string;
    soilTestCompany: string;
    ownerCompany: string;
    subpackageCompany: string;
    projectDescription: string;
    projectImageUrl: string;
}

interface ProjectListQuery {
    userId: number;
    projectStage: string; // 项目状态
    projectName: string;  // 项目名称
    coProjectQuery: boolean; // 是否企业项目
    orderByColumn: string;
    isAsc: string;
    pageNum: number;
    pageSize: number;
}


export interface DictionaryRVO {
    id?: string
    value?: string
    label?: string
    typeCode?: string
}

export interface IdsRVO {
    ids?: Array<string>
}

export interface OptionsRVO {
    type?: string
}

export interface Option {
    label?: string,
    value?: string
}



export interface OrganizationRVO {
    id?: string
    name?: string
    type?: string
    description?: string
    compId?: string
}

export interface ProjectPositionRelationRVO {
    positionId?: string
    projectIdList?: Array<string>
}

export interface BoreInfoRVO {
    id?: string
    code?: string
    type?: string
    coordinateDesignX?: number
    coordinateDesignY?: number
    epsg?: string
    landType?: string
    locationType?: string
    designDepth?: number
    designRequirements?: string
    designExcursionDepth?: number
    designExcursionDistance?: number
    projectId?: string
    newDrillHoleReason: string,
    status?: string
}

export interface QueryBoreListRVO {
    id?: string
    boreholeId?: string
    belongProjectId?: string
    pageNum?: number
    pageSize?: number
    boreholeCode?: string
    startTime?: string
    endTime?: string
    boreStatus?: string
    boreType?: string
    explorationCompId?: string,
    orderStr?: string,
    orderBy?: string,
}

export interface QueryStandardStratumRVO {
    id?: string
    belongProjectId?: string
    layerCode?: string
    pageNum?: number
    pageSize?: number
    orderByColumn?: string
}

export interface QueryDrillingRigRVO {
    id?: string
    belongProjectId?: string
    drillingRigCode?: string
    belongDrillingGroupId?: string
    pageNum?: number
    pageSize?: number
}

export interface StandardStratumRVO {
    id?: string
    code?: string
    type?: string
    name?: string
    age?: string
    origin?: string
    color?: string
    state?: string
    humidity?: string
    weatheringDegree?: string
    completeness?: string
    hardness?: string
    description?: string
    histogramColor?: string
    imageUrl?: string
    projectId?: string
}

export interface CompRVO {
    id?: string
    name?: string
    type?: string
    creditCode?: string
    pid?: string
    description?: string
    address?: string
    principalName?: string
    principalNumber?: string
}

export interface QueryPersonParmsVo {
    isInOp?: boolean
    queryPamas?: string
}

export interface QueryMyBoreListRVO {
    id?: string
    pageNum?: number
    pageSize?: number
    boreCode?: string
}

export interface MatchStratumRVO {
    top?: number
    bottom?: number
    boreId?: string
}


export function useRvo() {
    const listRvo: ListRVO = {
        pageSize: 27,
        pageNum: 1,
        id: "",
        status: "",
        type: "",
        keyword: ""
    }

    const queryStandardStratumRvo: QueryStandardStratumRVO = {
        pageSize: 27,
        pageNum: 1,
        id: '',
        belongProjectId: '',
        layerCode: '',
        orderByColumn: ''
    }

    const queryDrillingRigRVO: QueryDrillingRigRVO = {
        pageSize: 27,
        pageNum: 1,
        id: '',
        belongProjectId: '',
        drillingRigCode: '',
        belongDrillingGroupId: ''
    }

    const idRvo = {
        id: ""
    }

    const userRVO: UserRVO = {
        pic: "",
        phone: "",
        password: "",
        email: "",
        fullName: "",
        sex: 0,
        positionId: "",
        compId: "",
        id: ""
    }


    const projectInfoRVO: ProjectInfoRVO = {
        id: undefined,
        projectName: undefined,
        projectCode: undefined,
        projectLeader: undefined,
        projectLocation: undefined,
        projectArea: undefined,
        projectCoordinates: undefined,
        projectType: undefined,
        projectStage: undefined,
        projectDescription: undefined,
        importanceLevel: undefined,
        groundLevel: undefined,
        foundationLevel: undefined,
        surveyGrade: undefined,
        createTime: undefined,
        updateTime: undefined,
        projectImage: undefined,
        compId: undefined,
        coordinateSystem: undefined,
        projectStatus: undefined,
        projectStartTime: undefined,
        projectEndTime: undefined,
        surveyCompanyName: undefined,
        surveyCompanyId: undefined,
        positions: undefined,
        photovoltaicAreaSkew: undefined,
        windAreaSkew: undefined,
        collectorLineAreaSkew: undefined,
        depthSkew: undefined,
        videoMaxTime: undefined,

    }

    const dictionaryRVO: DictionaryRVO = {
        id: "",
        value: "",
        label: "",
        typeCode: "",
    }
    const idsRVO: IdsRVO = {
        ids: [],
    }
    const optionsRVO: OptionsRVO = {
        type: "",
    }


    const organizationRVO: OrganizationRVO = {
        id: "",
        name: "",
        type: "",
        description: "",
        compId: ""
    }

    const projectPositionRelationRVO: ProjectPositionRelationRVO = {
        positionId: "",
        projectIdList: [],
    }
    const boreInfoRVO: BoreInfoRVO = {
        id: undefined,
        code: undefined,
        type: undefined,
        coordinateDesignX: undefined,
        coordinateDesignY: undefined,
        epsg: undefined,
        landType: undefined,
        locationType: undefined,
        designDepth: undefined,
        designRequirements: undefined,
        designExcursionDepth: undefined,
        designExcursionDistance: undefined,
        newDrillHoleReason: undefined,
        projectId: undefined
    }
    const queryBoreListRVO: QueryBoreListRVO = {
        id: undefined,
        boreholeId: undefined,
        belongProjectId: undefined,
        pageNum: 1,
        pageSize: 10,
        boreholeCode: undefined,
        startTime: undefined,
        endTime: undefined,
        boreStatus: undefined,
        explorationCompId: undefined,
        boreType: undefined,
        orderStr: undefined,
        orderBy: undefined,
    }
    const standardStratumRVO: StandardStratumRVO = {
        id: undefined,
        code: undefined,
        type: undefined,
        name: undefined,
        age: undefined,
        origin: undefined,
        color: undefined,
        state: undefined,
        humidity: undefined,
        weatheringDegree: undefined,
        completeness: undefined,
        hardness: undefined,
        description: undefined,
        histogramColor: undefined,
        imageUrl: undefined,
        projectId: undefined,
    }
    const compRVO: CompRVO = {
        id: undefined,
        name: undefined,
        type: undefined,
        creditCode: undefined,
        pid: undefined,
        description: undefined,
        address: undefined,
        principalName: undefined,
        principalNumber: undefined,
    }

    const queryPersonParmsVo: QueryPersonParmsVo = {
        isInOp: false,
        queryPamas: "",
    }

    const queryMyBoreListRVO: QueryMyBoreListRVO = {
        id: undefined,
        pageNum: 1,
        pageSize: 99999,
        boreCode: undefined,
    }
    const matchStratumRVO: MatchStratumRVO = {
        top: undefined,
        bottom: undefined,
        boreId: undefined,
    }

    const currentProject: CurrentProject = {
        id: '',
        projectName: '',
        projectCode: '',
        projectLeader: -1,
        projectPlanStartTime: '',
        projectPlanEndTime: '',
        projectType: '',
        projectStage: "",
        projectLocation: '',
        projectArea: '',
        projectCoordinates: '',
        surveyCompany: '',
        soilTestCompany: '',
        ownerCompany: '',
        subpackageCompany: '',
        projectDescription: '',
        projectImageUrl: '',
    }

    const projectListQuery: ProjectListQuery = {
        userId: store.getters.userId,
        projectStage: '',  // 项目状态
        projectName: '',  // 项目名称
        coProjectQuery: false, // 是否企业项目
        orderByColumn: 'createTime',
        isAsc: 'desc',
        pageNum: 1,
        pageSize: 10
    }

    return {
        listRvo,
        idRvo,
        userRVO,
        projectInfoRVO,
        currentProject,
        projectListQuery,
        dictionaryRVO,
        idsRVO,
        optionsRVO,
        organizationRVO,
        projectPositionRelationRVO,
        boreInfoRVO,
        queryBoreListRVO,
        standardStratumRVO,
        compRVO,
        queryPersonParmsVo,
        queryMyBoreListRVO,
        matchStratumRVO,
        queryStandardStratumRvo,
        queryDrillingRigRVO
    }
}
