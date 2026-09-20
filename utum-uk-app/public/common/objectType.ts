export class DrillDesign {
	id?: string;
	boreholeCode?: string;
	boreType?: string;
	boreDepth?: string;
	coordinateN?: number;
	coordinateE?: number;
	offsetValue?: number;
	orificeElevation?: number;
	waterLevel?: number;
	wellDepth?: number;
	holeDiameter?: number;
	boreRequireText?: string;
	belongProjectId?: string;
	boreStatus?: number;
	isFrozen?: number;
	boreCreator?: string;
	stationName?: string;
	structureType?: string;
	createTime?: string;
	updateTime?: string;
	geom?: string;
	epsg?: number;
	boreholeProperty?: string;

	constructor(data: Partial<DrillDesign>) {

		this.id = data.id;
		this.boreholeCode = data.boreholeCode;
		this.boreType = data.boreType;
		this.boreDepth = data.boreDepth;
		this.coordinateN = data.coordinateN;
		this.coordinateE = data.coordinateE;
		this.offsetValue = data.offsetValue;
		this.orificeElevation = data.orificeElevation;
		this.waterLevel = data.waterLevel;
		this.wellDepth = data.wellDepth;
		this.holeDiameter = data.holeDiameter;
		this.boreRequireText = data.boreRequireText;
		this.belongProjectId = data.belongProjectId;
		this.boreStatus = data.boreStatus;
		this.isFrozen = data.isFrozen;
		this.boreCreator = data.boreCreator;
		this.stationName = data.stationName;
		this.structureType = data.structureType;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
		this.geom = data.geom;
		this.epsg = data.epsg;
		this.boreholeProperty = data.boreholeProperty;



	}
}

export class DrillStandardStratum {
	id?: string;
	belongProjectId?: string;
	layerCode?: string;
	layerType?: string;
	layerName?: string;
	layerAge?: string;
	layerOrigin?: string;
	layerColor?: string;
	layerState?: string;
	layerHumidity?: string;
	weatheringDegree?: string;
	layerCompleteness?: string;
	layerHardness?: string;
	layerDescription?: string;
	histogramColor?: string;
	imageUrl?: string;
	createTime?: string;
	updateTime?: string;
	layerDensity?: string;
	layerPlasticity?: string;

	constructor(data: Partial<DrillStandardStratum>) {
		this.id = data.id;
		this.belongProjectId = data.belongProjectId;
		this.layerCode = data.layerCode;
		this.layerType = data.layerType;
		this.layerName = data.layerName;
		this.layerAge = data.layerAge;
		this.layerOrigin = data.layerOrigin;
		this.layerColor = data.layerColor;
		this.layerState = data.layerState;
		this.layerHumidity = data.layerHumidity;
		this.weatheringDegree = data.weatheringDegree;
		this.layerCompleteness = data.layerCompleteness;
		this.layerHardness = data.layerHardness;
		this.layerDescription = data.layerDescription;
		this.histogramColor = data.histogramColor;
		this.imageUrl = data.imageUrl;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
		this.layerDensity = data.layerDensity;
		this.layerPlasticity = data.layerPlasticity;

	}
}

export class DrillInsituTest {
	id?: string;
	boreholeId: string;
	testType: string;
	topDepth: number;
	bottomDepth: number;
	blowCount: string;
	totalBlowCount: number;
	rodLength: number;
	imageUrl?: string;
	characteristicValue?: string;
	burstLength?: number;
	standardPenetrationCorrectionFactor?: string;
	testSegmentLength?: number;
	penetrationDepth?: string;
	burstHit?: number;
	correctedHit?: number;
	isCorrected?: number;
	isParticipated?: number;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<DrillInsituTest>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.testType = data.testType;
		this.topDepth = data.topDepth;
		this.bottomDepth = data.bottomDepth;
		this.blowCount = data.blowCount;
		this.totalBlowCount = data.totalBlowCount;
		this.rodLength = data.rodLength;
		this.imageUrl = data.imageUrl;
		this.characteristicValue = data.characteristicValue;
		this.burstLength = data.burstLength;
		this.standardPenetrationCorrectionFactor = data.standardPenetrationCorrectionFactor;
		this.testSegmentLength = data.testSegmentLength;
		this.penetrationDepth = data.penetrationDepth;
		this.burstHit = data.burstHit;
		this.correctedHit = data.correctedHit;
		this.isCorrected = data.isCorrected;
		this.isParticipated = data.isParticipated;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;

	}
}

export class DrillSampling {
	id?: string;
	boreholeId: string;
	samplingType: string;
	samplingCode: string;
	topDepth: number;
	bottomDepth: number;
	samplingTime?: string;
	soilSampleType?: string;
	waterSampleType?: string;
	stratumName?: string;
	description?: string;
	sampleRqCode?: string;
	samplingTool?: string;
	imageUrl?: string;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<DrillSampling>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.samplingType = data.samplingType;
		this.samplingCode = data.samplingCode;
		this.topDepth = data.topDepth;
		this.bottomDepth = data.bottomDepth;
		this.samplingTime = data.samplingTime;
		this.soilSampleType = data.soilSampleType;
		this.waterSampleType = data.waterSampleType;
		this.stratumName = data.stratumName;
		this.description = data.description;
		this.sampleRqCode = data.sampleRqCode;
		this.samplingTool = data.samplingTool;
		this.imageUrl = data.imageUrl;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class DrillStratumDescription {
	id?: string;
	boreholeId: string;
	standardStratumId: string;
	stratumCode: string;
	stratumType: string;
	stratumName: string;
	stratumTopDepth?: number;
	stratumBottomDepth: number;
	stratumColor?: string;
	stratumStatus?: string;
	stratumHumidity?: string;
	description?: string;
	stratumIsChange: number;
	weatheringDegree?: string;
	completeness?: string;
	hardness?: string;
	rockRqd?: string;
	recoveryRatio?: string;
	fillingStatus?: string;
	fillerDescription?: string;
	fillerName?: string;
	imageUrl?: string;
	geologicalEra?: string;
	geologicalOrigin?: string;
	density?: string;
	plasticity?: string;
	roundness?: string;
	uniformity?: string;
	layerDipDirection?: string;
	layerDipAngle?: string;
	mineralComposition?: string;
	structuralFormation?: string;
	inclusions?: string;
	odor?: string;
	degreeOfFragmentation?: string;
	jointDevelopment?: string;
	jointSpacing?: string;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<DrillStratumDescription>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.stratumCode = data.stratumCode;
		this.stratumType = data.stratumType;
		this.stratumName = data.stratumName;
		this.stratumTopDepth = data.stratumTopDepth;
		this.stratumBottomDepth = data.stratumBottomDepth;
		this.stratumColor = data.stratumColor;
		this.stratumStatus = data.stratumStatus;
		this.stratumHumidity = data.stratumHumidity;
		this.description = data.description;
		this.stratumIsChange = data.stratumIsChange;
		this.weatheringDegree = data.weatheringDegree;
		this.completeness = data.completeness;
		this.hardness = data.hardness;
		this.rockRqd = data.rockRqd;
		this.recoveryRatio = data.recoveryRatio;
		this.fillingStatus = data.fillingStatus;
		this.fillerDescription = data.fillerDescription;
		this.fillerName = data.fillerName;
		this.imageUrl = data.imageUrl;
		this.geologicalEra = data.geologicalEra;
		this.geologicalOrigin = data.geologicalOrigin;
		this.density = data.density;
		this.plasticity = data.plasticity;
		this.roundness = data.roundness;
		this.uniformity = data.uniformity;
		this.layerDipDirection = data.layerDipDirection;
		this.layerDipAngle = data.layerDipAngle;
		this.mineralComposition = data.mineralComposition;
		this.structuralFormation = data.structuralFormation;
		this.inclusions = data.inclusions;
		this.odor = data.odor;
		this.degreeOfFragmentation = data.degreeOfFragmentation;
		this.jointDevelopment = data.jointDevelopment;
		this.jointSpacing = data.jointSpacing;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class DrillRoundTrip {
	id?: string;
	boreholeId: string;
	roundTripType: string;
	startDepth: number;
	endingDepth: number;
	dadoType?: string;
	drillingType?: string;
	drillingDescription?: string;
	drillPipeLength?: number;
	drillPiperRemainLength?: string;
	drillingToolType?: string;
	drillingToolDiameter?: string;
	drillingToolLength?: number;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<DrillRoundTrip>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.roundTripType = data.roundTripType;
		this.startDepth = data.startDepth;
		this.endingDepth = data.endingDepth;
		this.dadoType = data.dadoType;
		this.drillingType = data.drillingType;
		this.drillingDescription = data.drillingDescription;
		this.drillPipeLength = data.drillPipeLength;
		this.drillPiperRemainLength = data.drillPiperRemainLength;
		this.drillingToolType = data.drillingToolType;
		this.drillingToolDiameter = data.drillingToolDiameter;
		this.drillingToolLength = data.drillingToolLength;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class DrillRoundTripImage {
	id?: string;
	boreholeId: string;
	roundTripType: string;
	imageUrl?: string;
	createTime?: string;


	constructor(data: Partial<DrillRoundTripImage>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.imageUrl = data.imageUrl;
		this.createTime = data.createTime;
	}
}

export class DrillingRig {
	id?: string;
	belongProjectId?: string;
	drillingRigCode?: string;
	drillingRigType?: string;
	drillingRigModel?: string;
	drillingRigHeight?: number;
	belongDrillingGroupId?: string;
	drillingRigCaptain?: string;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<DrillingRig>) {
		this.id = data.id;
		this.belongProjectId = data.belongProjectId;
		this.drillingRigCode = data.drillingRigCode;
		this.drillingRigType = data.drillingRigType;
		this.drillingRigModel = data.drillingRigModel;
		this.drillingRigHeight = data.drillingRigHeight;
		this.belongDrillingGroupId = data.belongDrillingGroupId;
		this.drillingRigCaptain = data.drillingRigCaptain;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class DrillingRigGroup {
	id?: string;
	belongProjectId?: string;
	teamName?: string;
	captain?: string;
	headcount?: string;
	description?: string;

	constructor(data: Partial<DrillingRigGroup>) {
		this.id = data.id;
		this.belongProjectId = data.belongProjectId;
		this.teamName = data.teamName;
		this.captain = data.captain;
		this.headcount = data.headcount;
		this.description = data.description;
	}
}

export class ProbeData {
	CODE: any;
	fixStatus: any;
	latitude: any;
	longitude: any;
	altitudeCorr: any;
	altitude: any;
	nSatsInView: any;
	nSatsInUse: any;
	speed: any;
	bearing: any;
	hDop: any;
	vDop: any;
	pDop: any;

	constructor(data: Partial<ProbeData>) {
		this.CODE = data.CODE;
		this.fixStatus = data.fixStatus;
		this.latitude = data.latitude;
		this.longitude = data.longitude;
		this.altitudeCorr = data.altitudeCorr;
		this.altitude = data.altitude;
		this.nSatsInView = data.nSatsInView;
		this.nSatsInUse = data.nSatsInUse;
		this.speed = data.speed;
		this.bearing = data.bearing;
		this.hDop = data.hDop;
		this.vDop = data.vDop;
		this.pDop = data.pDop;
	}
}

export class DrillMeasure {
	id: string;
	boreholeId: string;
	boreholeCode: string;
	altitude: number;
	coordinateE: number;
	coordinateN: number;
	geom: string;
	epsg: number;
	createTime: string;
	updateTime: string;

	constructor(data: Partial<DrillMeasure>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.boreholeCode = data.boreholeCode;
		this.altitude = data.altitude;
		this.coordinateE = data.coordinateE;
		this.coordinateN = data.coordinateN;
		this.geom = data.geom;
		this.epsg = data.epsg;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class OpenHole {
	id: string;
	boreholeId: string;
	rigId: string;
	rigCode: string;
	rigCaptain: string;
	isDeviation: number;
	deviationDistance: string;
	isHinder: number;
	imageUrl: string;
	openHoleUser: string;

	constructor(data: Partial<OpenHole>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.rigId = data.rigId;
		this.rigCode = data.rigCode;
		this.rigCaptain = data.rigCaptain;
		this.isDeviation = data.isDeviation;
		this.deviationDistance = data.deviationDistance;
		this.isHinder = data.isHinder;
		this.imageUrl = data.imageUrl;
		this.openHoleUser = data.openHoleUser;
	}
}

export class ZkEnding {
	id: string;
	boreholeId: string;
	processDescription?: string;
	imagesUrls?: string;
	endingTime: string;
	holeSealingMaterial?: string;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<ZkEnding>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.processDescription = data.processDescription;
		this.imagesUrls = data.imagesUrls;
		this.endingTime = data.endingTime;
		this.holeSealingMaterial = data.holeSealingMaterial;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class UkProject {
	id: string;
	projectName: string;
	projectCode: string;
	projectLeader: number;
	projectArea: string;
	projectLocation: string;
	projectCoordinates: string;
	projectType: string;
	projectStage?: string;
	projectPlanStartTime: string;
	projectPlanEndTime: string;
	surveyCompany?: string;
	soilTestCompany?: string;
	ownerCompany?: string;
	subpackageCompany?: string;
	projectDescription?: string;
	projectImageUrl?: string;
	belongDeptId?: number;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<UkProject>) {
		this.id = data.id;
		this.projectName = data.projectName;
		this.projectCode = data.projectCode;
		this.projectLeader = data.projectLeader;
		this.projectArea = data.projectArea;
		this.projectLocation = data.projectLocation;
		this.projectCoordinates = data.projectCoordinates;
		this.projectType = data.projectType;
		this.projectStage = data.projectStage;
		this.projectPlanStartTime = data.projectPlanStartTime;
		this.projectPlanEndTime = data.projectPlanEndTime;
		this.surveyCompany = data.surveyCompany;
		this.soilTestCompany = data.soilTestCompany;
		this.ownerCompany = data.ownerCompany;
		this.subpackageCompany = data.subpackageCompany;
		this.projectDescription = data.projectDescription;
		this.projectImageUrl = data.projectImageUrl;
		this.belongDeptId = data.belongDeptId;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class UkProjectUser {
	id: string;
	userId: number;
	projectId: string;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<UkProjectUser>) {
		this.id = data.id;
		this.userId = data.userId;
		this.projectId = data.projectId;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class DrillWaterLevel {
	id?: string;
	boreholeId?: string;
	groundwaterType?: string;
	groundwaterTemperature?: number;
	firstWaterLevel?: number;
	stableWaterLevel?: number;
	firstWaterTime?: string;
	stableWaterTime?: string;

	constructor(data: Partial<DrillWaterLevel>) {
		this.id = data.id;
		this.boreholeId = data.boreholeId;
		this.groundwaterType = data.groundwaterType;
		this.groundwaterTemperature = data.groundwaterTemperature;
		this.firstWaterLevel = data.firstWaterLevel;
		this.stableWaterLevel = data.stableWaterLevel;
		this.firstWaterTime = data.firstWaterTime;
		this.stableWaterTime = data.stableWaterTime;
	}
}

export class SysDictData {
	dictCode: number;
	dictSort?: number;
	dictLabel?: string;
	dictValue?: string;
	dictType?: string;
	cssClass?: string;
	listClass?: string;
	isDefault?: string;
	status?: string;
	createBy?: string;
	createTime?: string;
	updateBy?: string;
	updateTime?: string;
	remark?: string;

	constructor(data: Partial<SysDictData>) {
		this.dictCode = data.dictCode!;
		this.dictSort = data.dictSort;
		this.dictLabel = data.dictLabel;
		this.dictValue = data.dictValue;
		this.dictType = data.dictType;
		this.cssClass = data.cssClass;
		this.listClass = data.listClass;
		this.isDefault = data.isDefault;
		this.status = data.status;
		this.createBy = data.createBy;
		this.createTime = data.createTime;
		this.updateBy = data.updateBy;
		this.updateTime = data.updateTime;
		this.remark = data.remark;
	}
}

export class SysDictType {
	dictId: number;
	dictName?: string;
	dictType?: string;
	status?: string;
	createBy?: string;
	createTime?: string;
	updateBy?: string;
	updateTime?: string;
	remark?: string;

	constructor(data: Partial<SysDictType>) {
		this.dictId = data.dictId!;
		this.dictName = data.dictName;
		this.dictType = data.dictType;
		this.status = data.status;
		this.createBy = data.createBy;
		this.createTime = data.createTime;
		this.updateBy = data.updateBy;
		this.updateTime = data.updateTime;
		this.remark = data.remark;
	}
}

export class UkProjectMember {
	id: string;
	projectId: string;
	userId: number;
	phonenumber: string;
	nickName: string;
	createTime?: string;
	updateTime?: string;

	constructor(data: Partial<UkProjectMember>) {
		this.id = data.id;
		this.projectId = data.projectId;
		this.userId = data.userId;
		this.phonenumber = data.phonenumber;
		this.nickName = data.nickName;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
	}
}

export class ZkCorePhoto {
	id: string;
	images: string;
	targetUrl: string;
	boreholeId: string;
	sort: number;
	startDepth: string;
	endDepth: string;
	count: number;
	description: string;
	createTime?: string;
	updateTime?: string;
	imageType: string;

	constructor(data: Partial<ZkCorePhoto>) {
		this.id = data.id;
		this.images = data.images;
		this.targetUrl = data.targetUrl;
		this.boreholeId = data.boreholeId;
		this.sort = data.sort;
		this.startDepth = data.startDepth;
		this.endDepth = data.endDepth;
		this.count = data.count;
		this.description = data.description;
		this.createTime = data.createTime;
		this.updateTime = data.updateTime;
		this.imageType = data.imageType;
	}
}


