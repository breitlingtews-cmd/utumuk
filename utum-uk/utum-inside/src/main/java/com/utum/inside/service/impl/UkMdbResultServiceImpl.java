package com.utum.inside.service.impl;

import com.utum.common.core.page.TableDataInfo;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.inside.domain.UkMdbResultFile;
import com.utum.inside.domain.dto.MdbBoreholeContent;
import com.utum.inside.domain.dto.MdbBoreholeSummaryDTO;
import com.utum.inside.domain.dto.MdbResultSyncRequest;
import com.utum.inside.domain.dto.MdbResultTableViewDTO;
import com.utum.inside.domain.dto.MdbResultTablePayload;
import com.utum.inside.domain.dto.MdbResultViewerDTO;
import com.utum.inside.service.IUkMdbResultService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 成果数据同步服务。
 *
 * <p>旧实现依赖上传 MDB 后解析为 JSON；重构后以勘察报告辅助软件同步表为准，
 * 后台直接读写 uk_mdb_result schema 下的核心成果表。</p>
 */
@Service
public class UkMdbResultServiceImpl implements IUkMdbResultService {

    private static final String SCHEMA_NAME = "uk_mdb_result";
    private static final int DEFAULT_DISPLAY_PAGE_SIZE = 100;
    private static final int MAX_DISPLAY_PAGE_SIZE = 500;

    private static final List<String> CORE_TABLES = Collections.unmodifiableList(Arrays.asList(
            "x_GongCheng",
            "x_DiCeng",
            "z_ZuanKong",
            "z_ZuanKong_Buf",
            "g_STuCengGC",
            "z_g_TuCeng",
            "z_g_ShuiWei",
            "z_g_YXRQD",
            "z_c_QuYang",
            "z_c_ZhiJian",
            "z_y_BiaoGuan",
            "z_y_DongTan",
            "z_y_JingTan",
            "z_y_JingTanSQ",
            "z_y_LuoXuanBan",
            "z_y_ZaiHe",
            "z_y_ZhuShui",
            "z_y_ChouShui_SJ",
            "z_y_YaShui_SJ",
            "z_y_BoSu",
            "z_y_BoSuChao",
            "z_y_PangYa",
            "z_y_ShiZiBan",
            "t_BianBanCZSYSJ",
            "t_y_YingLiChanShuJu",
            "z_c_KeFen",
            "z_c_KeFenCSXM",
            "z_c_GuJie",
            "z_c_GuJieCSXM",
            "z_c_GuJieShP",
            "z_c_ZhiJianCSXM",
            "z_c_SanZhou",
            "z_c_SanZhouCSXM",
            "z_c_ShiXian",
            "z_c_PengZhangTu",
            "t_PengZhangXing",
            "t_DongTu",
            "t_DongTuCeng",
            "t_YanShi",
            "t_ShuiZhiJianFX",
            "t_ShuiZhiQuanFX",
            "z_c_ShuiZhi",
            "z_c_ShuiZhiCSXM",
            "t_YiRongYan",
            "z_c_YRYAndYZT",
            "z_c_YRYAndYZT_Temp",
            "g_PeiZhi",
            "g_ZiDuan",
            "g_GJZiDuan"
    ));

    private static final Set<String> CORE_TABLE_SET = Collections.unmodifiableSet(new HashSet<>(CORE_TABLES));

    private static final Set<String> SYSTEM_COLUMNS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "id",
            "project_id",
            "import_time"
    )));

    private static final Map<String, List<String>> DEFAULT_DISPLAY_FIELDS = createDefaultDisplayFields();

    private static final Map<String, List<String>> REQUIRED_DISPLAY_FIELDS = createRequiredDisplayFields();

    private static final Map<String, List<String>> DEFAULT_ORDER_FIELDS = createDefaultOrderFields();

    private static final Map<String, String> FIELD_LABELS = createFieldLabels();

    private static final Map<String, Integer> DEFAULT_NUM_POINTS = createDefaultNumPoints();

    private static final Map<String, IndoorTableConfig> INDOOR_TEST_TABLES = createIndoorTestTables();

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public UkMdbResultServiceImpl(JdbcTemplate jdbcTemplate,
                                  NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    private static Map<String, List<String>> createDefaultDisplayFields() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("z_ZuanKong", Arrays.asList("ZKBH", "ZKLX", "ZKX", "ZKY", "ZKBG", "ZKSD", "ZKKSRQ", "ZKZZRQ", "ZKSFCY", "BZ", "ZKJYK"));
        map.put("x_DiCeng", Arrays.asList("ZCBH", "YCBH", "CYCBH", "DCBH", "DCYX", "YXLB", "DCSW", "DCMD", "DCSD", "DCCD", "DCFHCD", "DCJYCD", "DCBHW", "DCMS"));
        map.put("g_STuCengGC", Arrays.asList("TCZCBH", "TCYCBH", "TCCYCBH", "TCDZSD", "TCDZCY", "TCMC", "TCLM", "TCYS", "TCMSD", "TCSID", "TCKSX", "TCHYD", "TCFHCD", "TCYSQX", "TCYSQJ", "TCZTX", "TCJYCD", "TCBHW", "TCMS"));
        map.put("z_g_TuCeng", Arrays.asList("TCZCBH", "TCYCBH", "TCCYCBH", "TCDZSD", "TCDZCY", "TCCDSD", "TCHD", "TCMC", "TCMDH", "TCLM", "TCYS", "TCMSD", "TCSID", "XABHD", "TCKSX", "TCHYD", "TCFHCD", "XACLGZ", "TCYSQX", "TCYSQJ", "TCZTX", "TCJYCD", "TCBHW", "XACDJCGX", "TCMS"));
        map.put("z_g_ShuiWei", Arrays.asList("SWCH", "SWXZ", "SWSD", "SWCSRQ", "CJSWSD", "CJSWCSRQ", "CY"));
        map.put("z_g_YXRQD", Arrays.asList("YRSD", "YRCQL", "YRRQD", "YRSCQL", "YRSRQD", "BZ"));
        map.put("z_c_QuYang", Arrays.asList("QYBH", "QYDC", "QYSD", "QYHD", "QYLX", "QYZLMD", "QYBZ", "QYHSL", "QYYX", "QYSY", "QYZXMD", "QYZDMD", "QYXZJ1", "QYXZJ2", "QYSTXS", "QYSPSTXS", "QYCZSTXS", "QYSZBQD", "QYSZBCYQD", "QYSZBLMD", "QYKYDYZ", "QYKYDCS", "QYLMD", "QYTSL", "QYJQBS", "QYZBBS", "QYDTML", "QYDJML", "QYDBSB", "QYTXML", "QYJQML", "QYBSB", "QYHTML", "QYZYHSL", "QYYJZHL", "QYHYL", "QYTXKLXS", "CY", "QYKXB", "QYTRZLMD", "QYKXD", "QYBHD", "QYTRMDG", "QYTRGZD", "QYBHMD", "QYBHZD", "QYYXZS", "QYSXZS", "QYHSB", "QYYSB", "QYYXKXB", "QYZXKXB", "QYZDKXB", "QYXDMD", "SNDM", "ZCL", "BZ", "EXTR1", "EXTR2", "EXTR3", "EXTR4", "EXTR5"));
        map.put("z_y_BiaoGuan", Arrays.asList("BGDSDTOP", "BGGC", "BGYZCD", "BGYZJS", "BGJS", "BGXZJS", "BGTZZ", "CY"));
        map.put("z_y_DongTan", Arrays.asList("DTLX", "DTDSDTOP", "DTGC", "DTCD", "DTYZJS", "DTJS", "DTXZJS", "DTTZZ", "CY"));
        map.put("z_c_KeFen", Arrays.asList("QYBH", "KLSYFF", "KL10", "KL2", "KL1", "KL_5", "KL_25", "KL_075", "KL_05", "KL_005", "KL0", "KLD10", "KLD30", "KLD60", "KLHL", "KLBJXS", "KLQLXS", "KLTYZL"));
        map.put("z_c_KeFenCSXM", Arrays.asList("QYBH", "XH", "KLLJ", "KLSYZL"));
        map.put("z_c_ZhiJian", Arrays.asList("QYBH", "ZJSYFF", "ZJMJ", "ZJNMJ00", "ZJNJL00"));
        map.put("z_c_ZhiJianCSXM", Arrays.asList("QYBH", "XH", "ZJCZYL", "ZJYBXS", "ZJYBDS", "ZJKJQD"));
        map.put("z_c_GuJie", Arrays.asList("QYBH", "GJSYFF", "GJSYGD", "GJYSZS", "GJHTZS", "GJQQGJYL", "GJKXSYLXSA", "GJKXSYLXSB", "GJBXML", "GJTXML", "GJBSB", "IFGYGJ"));
        map.put("z_c_GuJieCSXM", Arrays.asList("QYBH", "XH", "GJCZYL", "GJYSBX", "GJSFZYL"));
        map.put("z_c_GuJieShP", Arrays.asList("QYBH", "GYSZS", "GHTZS", "GQQGJYL", "GKXSYLXSA", "GKXSYLXSB", "GBXML", "GTXML", "GBSB"));
        map.put("z_c_SanZhou", Arrays.asList("QYBH", "SYFF", "SYRQ", "SHZC00", "SHZF01", "SHZC10", "SHZF11", "SHZC20", "SHZF21", "SHZC30", "SHZF31"));
        map.put("z_c_SanZhouCSXM", Arrays.asList("QYBH", "SJBH", "SHJHXH", "SHWY", "SHYSGD", "SHYSZJ", "SHCXS", "SHCLHDS", "SHZXDS", "SHTJBH", "SHCSTZ"));
        map.put("z_c_ShiXian", Arrays.asList("QYBH", "SXJSYL", "SXXS", "SXSX02", "SXSX03", "SXZXS", "SXQSYL"));
        map.put("z_c_PengZhangTu", Arrays.asList("QYBH", "YLZJHL", "MTSHLP", "PZZYPZL", "PZHZPZL", "PZSSXS", "PZPZYL", "PZXZL", "PZTSL", "CY"));
        map.put("t_PengZhangXing", Arrays.asList("QYBH", "WTBH", "QYDDLC", "QYSD", "ZYPZLP", "YLZJHL", "MTSHLP"));
        map.put("t_DongTu", Arrays.asList("QYBH", "QYSD", "QYKL_60", "QYKL_20", "QYKL_2", "QYKL_05", "QYKL_025", "QYKL_0075", "QYKL_0070", "QYKL_0005", "QYKL_0000", "QYZHSL", "QYTJHBL", "QYKLMD", "QYTRMD", "QYDTGMD", "QYYX", "QYSX", "QYWDHSL", "QYXDHBL", "QYRHXCXX", "QYYSXX"));
        map.put("t_DongTuCeng", Arrays.asList("SDTOP", "SDBOT"));
        map.put("t_YanShi", Arrays.asList("QYBH", "QYDC", "QYSDTOP", "QYCD", "XCJDMC", "DHZQD", "HSL", "TRMD", "GMD", "KLMD", "XSL", "BHXSL", "DZKYQD_TR", "DZKYQD_HG", "DZKYQD_BH", "RHXS", "KLSY", "KJDQD_NJL", "KJDQD_NMCJ", "KJQJZJ_NJL", "KJQJZJ_NMCJ", "PZXSY_PZLV", "PZXSY_PZLI", "PZXSY_NBJZS", "SBBS_ZBBS", "SBBS_HBBS", "YSDTML", "YSDJML", "YSDBSB", "YSTXML", "YSJQML", "YSBSB", "PZXSY_PDJG", "TSXM1", "TSXM2", "TSXM3"));
        map.put("t_ShuiZhiJianFX", Arrays.asList("QYBH", "SZQSSD", "SZSA", "SZQW", "SZSW", "SZHW", "SZTMD", "WEI", "QYZD", "QYXFW", "PH", "QYSSD", "QYXIU", "NJLZHLCB", "NJLZHLPB", "GLZHLCB", "GLZHLPB", "MLZHLCB", "MLZHLPB"));
        map.put("t_ShuiZhiQuanFX", Arrays.asList("QYBH", "QYSD", "QYSSD", "XIU", "QYGMLZZHCB", "QYD_", "NAK", "QYNJHLZHNPB", "CA", "GLZHLPB", "MG", "MLZHLPB", "QYIZB", "QYIZBPB", "QYGCB", "QYGPB", "TSGCB", "TSGPB", "HCO3", "TSHGPB", "CL", "CL_", "SO4", "SO4_", "WEI", "QYZD", "PH"));
        map.put("z_c_ShuiZhi", Arrays.asList("QYBH", "SZSA", "SZQSSD", "SZQW", "SZSW", "SZHW", "SZQSRQ", "SZSYRQ", "SZBGRQ", "SZQN", "SZKW", "SZSD", "SZTMD", "SZHZD", "SZPDJG"));
        map.put("z_c_ShuiZhiCSXM", Arrays.asList("QYBH", "SZCSXM", "SZCSLB", "SZCSJG", "SZCSJGMOL", "SZCSFF"));
        map.put("t_YiRongYan", Arrays.asList("QYBH", "TSGHL", "TSGHLP", "TSQGHL", "TSQGHLP", "YSGHL", "YSGHLP", "LSGHL", "LSGHLP", "GLZHL", "GLZHLP", "MLZHL", "MLZHLP", "NJLZHL", "NJLZHLP", "QYGHL", "QYGHLP", "AGHL", "AGHLP", "PH", "QSXCO2", "ZKHD", "YZTDM"));
        map.put("z_c_YRYAndYZT", Arrays.asList("QYBH", "YZTDM", "BZ"));
        map.put("z_c_YRYAndYZT_Temp", Arrays.asList("QYBH", "QYSD", "TYCD", "TYLX", "YRYZL", "YRYHL", "PH", "YZTDM", "BZ"));
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, List<String>> createRequiredDisplayFields() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("g_STuCengGC", Collections.singletonList("TCCYCBH"));
        map.put("z_g_TuCeng", Arrays.asList("TCMDH", "XABHD", "XACLGZ", "XACDJCGX", "TCMS"));
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, List<String>> createDefaultOrderFields() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("z_ZuanKong", Collections.singletonList("ZKBH"));
        map.put("g_STuCengGC", Arrays.asList("TCZCBH", "TCYCBH", "TCCYCBH"));
        map.put("z_g_TuCeng", Arrays.asList("TCCDSD", "TCXH"));
        map.put("z_g_ShuiWei", Arrays.asList("XH", "SWCSRQ"));
        map.put("z_g_YXRQD", Collections.singletonList("YRSD"));
        map.put("z_c_QuYang", Arrays.asList("QYSD", "QYBH"));
        map.put("z_y_BiaoGuan", Arrays.asList("BGDSD", "BGDSDTOP"));
        map.put("z_y_DongTan", Arrays.asList("DTDSDTOP", "DTDSD"));
        map.put("t_YanShi", Arrays.asList("QYSDTOP", "QYSD", "QYCD", "QYBH"));
        map.put("t_ShuiZhiJianFX", Arrays.asList("QYSDTOP", "QYSD", "QYSSD", "QYBH"));
        map.put("t_YiRongYan", Arrays.asList("QYSDTOP", "QYSD", "QYBH"));
        for (String tableName : DEFAULT_DISPLAY_FIELDS.keySet()) {
            map.putIfAbsent(tableName, Collections.singletonList("QYBH"));
        }
        map.put("t_DongTuCeng", Arrays.asList("SDTOP", "SDBOT"));
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> createFieldLabels() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("ZKBH", "勘探点编号");
        map.put("ZKLX", "勘探点类型");
        map.put("ZKX", "勘探点坐标X(m)");
        map.put("ZKY", "勘探点坐标Y(m)");
        map.put("ZKBG", "孔口高程(m)");
        map.put("ZKSD", "勘探深度(m)");
        map.put("ZKKSRQ", "开始日期");
        map.put("ZKZZRQ", "终止日期");
        map.put("ZKSFCY", "是否参与");
        map.put("ZKJYK", "建议孔");
        map.put("ZCBH", "主层编号");
        map.put("YCBH", "亚层编号");
        map.put("CYCBH", "次亚层编号");
        map.put("DCBH", "地层编号");
        map.put("DCYX", "岩土名称");
        map.put("YXLB", "岩土类别");
        map.put("DCSW", "颜色");
        map.put("DCMD", "密实度");
        map.put("DCSD", "湿度");
        map.put("DCCD", "可塑性");
        map.put("DCFHCD", "风化程度");
        map.put("DCJYCD", "坚硬程度");
        map.put("DCPSCD", "破碎程度");
        map.put("DCWZX", "完整性");
        map.put("DCBHW", "包含物");
        map.put("DCMS", "地层描述");
        map.put("DCTSDJ", "岩土类别");
        map.put("TCZCBH", "主层编号");
        map.put("TCYCBH", "亚层编号");
        map.put("TCCYCBH", "次亚层编号");
        map.put("TCDZSD", "时代/火成岩");
        map.put("TCDZCY", "成因/侵入期");
        map.put("TCCDSD", "层底深度(m)");
        map.put("TCHD", "地层厚度(m)");
        map.put("TCMC", "岩土名称");
        map.put("TCMDH", "岩性代号");
        map.put("TCLM", "岩土类名");
        map.put("TCYS", "颜色");
        map.put("TCMSD", "密实度");
        map.put("TCSID", "湿度");
        map.put("XABHD", "饱和度");
        map.put("TCKSX", "可塑性");
        map.put("TCHYD", "浑圆度");
        map.put("TCFHCD", "风化程度");
        map.put("XACLGZ", "层理构造");
        map.put("TCYSQX", "岩层倾向(度)");
        map.put("TCYSQJ", "岩层倾角(度)");
        map.put("TCZTX", "完整程度");
        map.put("TCJYCD", "坚硬程度");
        map.put("TCBHW", "包含物");
        map.put("XACDJCGX", "层底接触关系");
        map.put("TCMS", "其他描述");
        map.put("SWCH", "地下水位层号");
        map.put("SWXZ", "地下水类型");
        map.put("SWSD", "稳定水位深度(m)");
        map.put("SWCSRQ", "稳定水位测试日期");
        map.put("CJSWSD", "初见水位深度(m)");
        map.put("CJSWCSRQ", "初见水位测试日期");
        map.put("CY", "是否参与");
        map.put("YRSD", "深度(m)");
        map.put("YRCQL", "岩芯采取率(%)");
        map.put("YRRQD", "RQD(%)");
        map.put("YRSCQL", "采取率参与否");
        map.put("YRSRQD", "RQD参与否");
        map.put("QYBH", "取样编号");
        map.put("QYDC", "所在地层");
        map.put("QYSD", "取样顶深度(m)");
        map.put("QYSDTOP", "取样顶深度(m)");
        map.put("QYHD", "取样长度(m)");
        map.put("QYCD", "取样长度(m)");
        map.put("QYLX", "取样类型");
        map.put("QYZLMD", "质量密度ρ(g/cm³)");
        map.put("QYBZ", "土粒比重Gs");
        map.put("QYHSL", "含水率(%)");
        map.put("QYYX", "液限wL(%)");
        map.put("QYSY", "塑限wP(%)");
        map.put("QYZXMD", "最小干密度ρdmin(g/cm³)");
        map.put("QYZDMD", "最大干密度ρdmax(g/cm³)");
        map.put("QYXZJ1", "休止角φ(度)水上");
        map.put("QYXZJ2", "休止角φ(度)水下");
        map.put("QYSTXS", "渗透系数K(10^-6 cm/s)");
        map.put("QYSPSTXS", "水平渗透系数Kh(10^-6 cm/s)");
        map.put("QYCZSTXS", "竖向渗透系数Kv(10^-6 cm/s)");
        map.put("QYSZBQD", "十字板原状土强度cu(kPa)");
        map.put("QYSZBCYQD", "十字板重塑土强度cu′(kPa)");
        map.put("QYSZBLMD", "剪切灵敏度");
        map.put("QYKYDYZ", "无侧限抗压强度(原状)qu(kPa)");
        map.put("QYKYDCS", "无侧限抗压强度(重塑)qu′(kPa)");
        map.put("QYLMD", "灵敏度St");
        map.put("QYTSL", "透水率q(Lu)");
        map.put("QYJQBS", "剪切波速Vs(m/s)");
        map.put("QYZBBS", "纵波波速Vp(m/s)");
        map.put("QYDTML", "动弹性模量Ed(MPa)");
        map.put("QYDJML", "动剪切模量Gd(MPa)");
        map.put("QYDBSB", "动泊松比μd");
        map.put("QYTXML", "弹性模量(MPa)");
        map.put("QYJQML", "剪切模量G(MPa)");
        map.put("QYBSB", "泊松比μ");
        map.put("QYHTML", "回弹模量Esr(MPa)");
        map.put("QYZYHSL", "最优含水量");
        map.put("QYYJZHL", "有机质含量");
        map.put("QYHYL", "含盐量");
        map.put("QYTXKLXS", "弹性抗力系数K0");
        map.put("QYKXB", "天然孔隙比e");
        map.put("QYTRZLMD", "重力密度γ(kN/m³)");
        map.put("QYKXD", "孔隙度n(%)");
        map.put("QYBHD", "饱和度Sr(%)");
        map.put("QYTRMDG", "干密度ρd(g/cm³)");
        map.put("QYTRGZD", "干重度γd(kN/m³)");
        map.put("QYBHMD", "饱和密度ρsat(g/cm³)");
        map.put("QYBHZD", "饱和重度γsat(kN/m³)");
        map.put("QYYXZS", "液性指数IL");
        map.put("QYSXZS", "塑性指数Ip");
        map.put("QYHSB", "含水比αw");
        map.put("QYYSB", "液塑比Ir");
        map.put("QYYXKXB", "液限/孔隙比(%)");
        map.put("QYZXKXB", "最小孔隙比emin");
        map.put("QYZDKXB", "最大孔隙比emax");
        map.put("QYXDMD", "相对密度Dr");
        map.put("SNDM", "室内定名");
        map.put("ZCL", "锥沉量h(mm)");
        map.put("EXTR1", "扩展字段1");
        map.put("EXTR2", "扩展字段2");
        map.put("EXTR3", "扩展字段3");
        map.put("EXTR4", "扩展字段4");
        map.put("EXTR5", "扩展字段5");
        map.put("BGDSDTOP", "试验点顶深度(m)");
        map.put("BGGC", "杆长(m)");
        map.put("BGYZCD", "贯入深度(cm)");
        map.put("BGYZJS", "连续击数(击)");
        map.put("BGJS", "标贯击数(击/30cm)");
        map.put("BGXZJS", "修正击数(击/30cm)");
        map.put("BGTZZ", "特征值");
        map.put("DTLX", "动探类型");
        map.put("DTDSDTOP", "试验点顶深度(m)");
        map.put("DTGC", "杆长(m)");
        map.put("DTCD", "贯入深度(cm)");
        map.put("DTYZJS", "连续击数(击)");
        map.put("DTJS", "动探击数(击)");
        map.put("DTXZJS", "修正后击数(击)");
        map.put("DTTZZ", "特征值");
        map.put("XCJDMC", "现场鉴定名称");
        map.put("DHZQD", "点荷载强度(MPa)");
        map.put("TRMD", "天然密度ρ(g/cm³)");
        map.put("GMD", "干密度ρd(g/cm³)");
        map.put("KLMD", "颗粒密度ρ(g/cm³)");
        map.put("HSL", "含水率w(%)");
        map.put("XSL", "天然孔隙率%");
        map.put("BHXSL", "饱和吸水率(%)");
        map.put("DZKYQD_TR", "天然单轴抗压强度R(MPa)");
        map.put("DZKYQD_HG", "干燥单轴抗压强度Rc(MPa)");
        map.put("DZKYQD_BH", "饱和单轴抗压强度Rb(MPa)");
        map.put("RHXS", "软化系数KR");
        map.put("KLSY", "抗拉强度(劈裂法)_垂直风干(MPa)");
        map.put("KJDQD_NJL", "抗剪断强度_黏聚力_垂直风干(MPa)");
        map.put("KJDQD_NMCJ", "抗剪断强度_内摩擦角_垂直风干(°)");
        map.put("KJQJZJ_NJL", "抗剪强度(直剪)_黏聚力(MPa)");
        map.put("KJQJZJ_NMCJ", "抗剪强度(直剪)_内摩擦角(°)");
        map.put("PZXSY_PZLV", "膨胀性试验_膨胀率Fs(%)");
        map.put("PZXSY_PZLI", "膨胀性试验_膨胀力Pp(MPa)");
        map.put("PZXSY_NBJZS", "膨胀性试验_耐崩解指数(%)");
        map.put("SBBS_ZBBS", "声波速度_纵波波速(m/s)");
        map.put("SBBS_HBBS", "声波速度_横波波速(m/s)");
        map.put("YSDTML", "动弹性模量Ed(MPa)");
        map.put("YSDJML", "动剪切模量Gd(MPa)");
        map.put("YSDBSB", "动泊松比μd");
        map.put("YSTXML", "弹性模量x10⁴ MPa");
        map.put("YSJQML", "剪切模量G(MPa)");
        map.put("YSBSB", "泊松比μ");
        map.put("PZXSY_PDJG", "膨胀性试验判定结果");
        map.put("TSXM1", "特殊项目1");
        map.put("TSXM2", "特殊项目2");
        map.put("TSXM3", "特殊项目3");
        map.put("PH", "pH值");
        map.put("BZ", "备注");
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, Integer> createDefaultNumPoints() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("ZKBG", 2);
        map.put("ZKSD", 2);
        map.put("ZKX", 3);
        map.put("ZKY", 3);
        map.put("TCCDSD", 2);
        map.put("TCHD", 2);
        map.put("XABHD", 2);
        map.put("SWSD", 2);
        map.put("CJSWSD", 2);
        map.put("YRSD", 2);
        map.put("YRCQL", 2);
        map.put("YRRQD", 2);
        map.put("QYSD", 2);
        map.put("QYSDTOP", 2);
        map.put("QYHD", 2);
        map.put("QYCD", 2);
        map.put("BGDSDTOP", 2);
        map.put("BGDSD", 2);
        map.put("BGJS", 0);
        map.put("BGXZJS", 1);
        map.put("DTDSDTOP", 2);
        map.put("DTDSD", 2);
        map.put("DTXZJS", 1);
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, IndoorTableConfig> createIndoorTestTables() {
        Map<String, IndoorTableConfig> map = new LinkedHashMap<>();
        map.put("soil-routine", new IndoorTableConfig("z_c_QuYang", " and coalesce(\"QYLX\", 0) = 0", Arrays.asList("QYSD", "QYBH")));
        map.put("soil-grain", new IndoorTableConfig("z_c_KeFen", null, Collections.singletonList("QYBH")));
        map.put("soil-grain-items", new IndoorTableConfig("z_c_KeFenCSXM", null, Arrays.asList("QYBH", "XH")));
        map.put("soil-direct-shear", new IndoorTableConfig("z_c_ZhiJian", null, Collections.singletonList("QYBH")));
        map.put("soil-direct-shear-items", new IndoorTableConfig("z_c_ZhiJianCSXM", null, Arrays.asList("QYBH", "XH")));
        map.put("soil-consolidation", new IndoorTableConfig("z_c_GuJie", null, Collections.singletonList("QYBH")));
        map.put("soil-consolidation-items", new IndoorTableConfig("z_c_GuJieCSXM", null, Arrays.asList("QYBH", "XH")));
        map.put("soil-consolidation-horizontal", new IndoorTableConfig("z_c_GuJieShP", null, Collections.singletonList("QYBH")));
        map.put("soil-triaxial", new IndoorTableConfig("z_c_SanZhou", null, Collections.singletonList("QYBH")));
        map.put("soil-triaxial-items", new IndoorTableConfig("z_c_SanZhouCSXM", null, Arrays.asList("QYBH", "SJBH", "SHJHXH")));
        map.put("soil-collapsible", new IndoorTableConfig("z_c_ShiXian", null, Arrays.asList("QYSD", "QYBH")));
        map.put("soil-expansive", new IndoorTableConfig("z_c_PengZhangTu", null, Arrays.asList("QYSD", "QYBH")));
        map.put("soil-expansibility", new IndoorTableConfig("t_PengZhangXing", null, Arrays.asList("QYSDTOP", "QYSD", "QYBH")));
        map.put("soil-dynamic", new IndoorTableConfig("t_DongTu", null, Arrays.asList("QYSDTOP", "QYSD", "QYBH")));
        map.put("soil-dynamic-layer", new IndoorTableConfig("t_DongTuCeng", null, Arrays.asList("SDTOP", "SDBOT")));
        map.put("rock", new IndoorTableConfig("t_YanShi", null, Arrays.asList("QYSDTOP", "QYSD", "QYCD", "QYBH")));
        map.put("chem-water-simple", new IndoorTableConfig("t_ShuiZhiJianFX", null, Arrays.asList("QYSDTOP", "QYSD", "QYSSD", "QYBH")));
        map.put("chem-soil-salt", new IndoorTableConfig("t_YiRongYan", null, Arrays.asList("QYSDTOP", "QYSD", "QYBH")));
        return Collections.unmodifiableMap(map);
    }

    @Override
    public TableDataInfo selectUkMdbResultFileList(UkMdbResultFile query, Integer pageNum, Integer pageSize) {
        StringBuilder whereSql = new StringBuilder(" where 1 = 1 ");

        MapSqlParameterSource params = new MapSqlParameterSource();
        if (query != null && StringUtils.isNotBlank(query.getProjectId())) {
            whereSql.append("and project_id = :projectId ");
            params.addValue("projectId", query.getProjectId());
        }
        if (query != null && query.getIsLatest() != null) {
            whereSql.append("and is_latest = :isLatest ");
            params.addValue("isLatest", query.getIsLatest());
        }

        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int offset = (safePageNum - 1) * safePageSize;

        StringBuilder sql = new StringBuilder();
        sql.append("select id, project_id, source_data_path, total_record_count, table_count, is_latest, remark, ");
        sql.append("create_by, create_time, update_by, update_time ");
        sql.append("from ").append(SCHEMA_NAME).append(".sync_batch");
        sql.append(whereSql);
        sql.append("order by is_latest desc, create_time desc limit :limit offset :offset");
        params.addValue("limit", safePageSize);
        params.addValue("offset", offset);

        List<Map<String, Object>> rows = namedParameterJdbcTemplate.queryForList(sql.toString(), params);
        List<UkMdbResultFile> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            result.add(mapBatchRecord(row));
        }

        MapSqlParameterSource countParams = new MapSqlParameterSource();
        for (String paramName : params.getValues().keySet()) {
            if (!"limit".equals(paramName) && !"offset".equals(paramName)) {
                countParams.addValue(paramName, params.getValue(paramName));
            }
        }
        String countSql = "select count(*) from " + SCHEMA_NAME + ".sync_batch" + whereSql;
        Integer total = namedParameterJdbcTemplate.queryForObject(countSql, countParams, Integer.class);

        TableDataInfo tableDataInfo = new TableDataInfo();
        tableDataInfo.setCode(200);
        tableDataInfo.setMsg("查询成功");
        tableDataInfo.setRows(result);
        tableDataInfo.setTotal(total == null ? 0 : total);
        return tableDataInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UkMdbResultFile syncUpload(MdbResultSyncRequest request) throws Exception {
        if (request == null || StringUtils.isBlank(request.getProjectId())) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        List<MdbResultTablePayload> tables = safeList(request.getTables());
        if (tables.isEmpty()) {
            throw new IllegalArgumentException("同步表数据不能为空");
        }

        String batchId = StringUtils.defaultIfBlank(request.getId(), IdUtils.fastSimpleUUID());
        String username = safeUsername();
        int successTableCount = 0;
        int totalRecordCount = 0;

        ensureUnboundedNumericColumns();

        jdbcTemplate.update("update " + SCHEMA_NAME + ".sync_batch set is_latest = 0 where project_id = ?",
                request.getProjectId());

        jdbcTemplate.update(
                "insert into " + SCHEMA_NAME + ".sync_batch " +
                        "(id, project_id, source_type, source_project_serial, source_data_path, software_version, " +
                        "table_count, success_table_count, failed_table_count, total_record_count, is_latest, " +
                        "sync_direction, status, remark, create_by, create_time) " +
                        "values (?, ?, ?, ?, ?, ?, 0, 0, 0, 0, 1, 'upload', 'PROCESSING', ?, ?, ?)",
                batchId,
                request.getProjectId(),
                StringUtils.defaultIfBlank(request.getSourceType(), "survey_report_assistant"),
                request.getSourceProjectSerial(),
                request.getSourceDataPath(),
                request.getSoftwareVersion(),
                request.getRemark(),
                username,
                DateUtils.getnowDate()
        );

        clearProjectCoreData(request.getProjectId());

        for (MdbResultTablePayload tablePayload : tables) {
            String tableName = normalizeTableName(tablePayload.getTableName());
            List<LinkedHashMap<String, Object>> records = safeList(tablePayload.getRecords());
            replaceTableData(request.getProjectId(), tableName, records);

            String logId = IdUtils.fastSimpleUUID();
            int recordCount = records.size();
            totalRecordCount += recordCount;
            successTableCount += 1;

            jdbcTemplate.update(
                    "insert into " + SCHEMA_NAME + ".sync_table_log " +
                            "(id, batch_id, project_id, table_name, source_table_name, record_count, status, sync_time) " +
                            "values (?, ?, ?, ?, ?, ?, 'COMPLETED', CURRENT_TIMESTAMP)",
                    logId,
                    batchId,
                    request.getProjectId(),
                    tableName,
                    StringUtils.defaultIfBlank(tablePayload.getSourceTableName(), tableName),
                    recordCount
            );

            jdbcTemplate.update(
                    "insert into " + SCHEMA_NAME + ".sync_meta " +
                            "(project_id, table_name, source_table_name, record_count, source_data_path, source_project_serial, batch_id, sync_time) " +
                            "values (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP) " +
                            "on conflict (project_id, table_name) do update set " +
                            "source_table_name = excluded.source_table_name, " +
                            "record_count = excluded.record_count, " +
                            "source_data_path = excluded.source_data_path, " +
                            "source_project_serial = excluded.source_project_serial, " +
                            "batch_id = excluded.batch_id, " +
                            "sync_time = excluded.sync_time",
                    request.getProjectId(),
                    tableName,
                    StringUtils.defaultIfBlank(tablePayload.getSourceTableName(), tableName),
                    recordCount,
                    request.getSourceDataPath(),
                    request.getSourceProjectSerial(),
                    batchId
            );
        }

        jdbcTemplate.update(
                "update " + SCHEMA_NAME + ".sync_batch set " +
                        "table_count = ?, success_table_count = ?, failed_table_count = 0, total_record_count = ?, " +
                        "status = 'COMPLETED', update_by = ?, update_time = CURRENT_TIMESTAMP where id = ?",
                tables.size(),
                successTableCount,
                totalRecordCount,
                username,
                batchId
        );

        return getRecord(batchId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSyncBatch(String id, String requestProjectId) throws Exception {
        if (StringUtils.isBlank(id)) {
            throw new IllegalArgumentException("成果数据同步批次不能为空");
        }
        UkMdbResultFile record = getRecord(id);
        if (StringUtils.isNotBlank(requestProjectId) && !StringUtils.equals(requestProjectId, record.getProjectId())) {
            throw new IllegalArgumentException("所选成果批次不属于当前项目");
        }
        boolean deleteCurrentProjectData = record.getIsLatest() != null && record.getIsLatest() == 1;

        int deleted = jdbcTemplate.update("delete from " + SCHEMA_NAME + ".sync_batch where id = ?", id);
        jdbcTemplate.update("delete from " + SCHEMA_NAME + ".sync_table_log where batch_id = ?", id);

        if (deleteCurrentProjectData) {
            clearProjectCoreData(record.getProjectId());
        } else {
            jdbcTemplate.update("delete from " + SCHEMA_NAME + ".sync_meta where batch_id = ?", id);
        }
        return deleted;
    }

    @Override
    public MdbResultSyncRequest exportSyncData(String id) throws Exception {
        UkMdbResultFile record = getRecord(id);
        MdbResultSyncRequest request = new MdbResultSyncRequest();
        request.setId(record.getId());
        request.setProjectId(record.getProjectId());
        request.setSourceType("web_backend");
        request.setSourceDataPath(record.getFilePath());
        request.setRemark(record.getRemark());

        List<MdbResultTablePayload> tables = new ArrayList<>();
        for (String tableName : listProjectTableNames(record.getProjectId())) {
            MdbResultTablePayload table = new MdbResultTablePayload();
            table.setTableName(tableName);
            table.setSourceTableName(tableName);
            table.setColumns(listTableColumns(tableName));
            table.setRecords(selectRows(tableName, record.getProjectId(), null, null, null));
            tables.add(table);
        }
        request.setTables(tables);
        return request;
    }

    @Override
    public MdbResultViewerDTO getViewer(String id) throws Exception {
        UkMdbResultFile record = getRecord(id);
        String projectId = record.getProjectId();

        MdbResultViewerDTO viewerDTO = new MdbResultViewerDTO();
        viewerDTO.setRecord(buildRecord(record));
        viewerDTO.setBaseInfo(firstRow("x_GongCheng", projectId));
        viewerDTO.setSiteCondition(new LinkedHashMap<String, Object>());
        viewerDTO.setStructureCondition(new LinkedHashMap<String, Object>());
        viewerDTO.setFoundationPlan(new LinkedHashMap<String, Object>());
        viewerDTO.setTechnicalAdvice(new LinkedHashMap<String, Object>());
        viewerDTO.setSiteGroundWater(firstRow("z_g_ShuiWei", projectId));
        viewerDTO.setSiteStrata(new ArrayList<>());
        viewerDTO.setTableSummary(buildTableSummary(projectId));
        viewerDTO.setBoreholeCount(countRows("z_ZuanKong", projectId, null, null));
        return viewerDTO;
    }

    @Override
    public TableDataInfo getBoreholePage(String id, String keyword, Integer pageNum, Integer pageSize) throws Exception {
        UkMdbResultFile record = getRecord(id);
        String projectId = record.getProjectId();

        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int offset = (safePageNum - 1) * safePageSize;

        String where = null;
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("projectId", projectId);
        if (StringUtils.isNotBlank(keyword)) {
            where = " and cast(\"ZKBH\" as text) like :keyword";
            params.addValue("keyword", "%" + keyword.trim() + "%");
        }

        int total = countRows("z_ZuanKong", projectId, where, params);
        List<LinkedHashMap<String, Object>> rows = selectRows("z_ZuanKong", projectId, where, params, "order by \"ZKBH\" asc limit " + safePageSize + " offset " + offset);
        List<MdbBoreholeSummaryDTO> summaries = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            summaries.add(buildBoreholeSummary(projectId, row));
        }

        TableDataInfo tableDataInfo = new TableDataInfo();
        tableDataInfo.setCode(200);
        tableDataInfo.setMsg("查询成功");
        tableDataInfo.setTotal(total);
        tableDataInfo.setRows(summaries);
        return tableDataInfo;
    }

    @Override
    public MdbBoreholeContent getBoreholeDetail(String id, String boreholeCode) throws Exception {
        if (StringUtils.isBlank(boreholeCode)) {
            throw new IllegalArgumentException("钻孔编号不能为空");
        }
        UkMdbResultFile record = getRecord(id);
        String projectId = record.getProjectId();

        LinkedHashMap<String, Object> info = firstRow("z_ZuanKong", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", boreholeCode));
        if (info.isEmpty()) {
            throw new IllegalArgumentException("未找到对应钻孔成果数据");
        }

        MdbBoreholeContent detail = new MdbBoreholeContent();
        String holeCode = toStringValue(info.get("ZKBH"));
        detail.setZkid(toInteger(info.get("id")));
        detail.setBoreholeCode(holeCode);
        detail.setHoleCode(holeCode);
        detail.setCoordinateX(toDouble(info.get("ZKX")));
        detail.setCoordinateY(toDouble(info.get("ZKY")));
        detail.setOpeningElevation(info.get("ZKBG"));
        detail.setHoleElevation(info.get("ZKBG"));
        detail.setHoleDepth(resolveHoleDepth(projectId, holeCode, info));
        detail.setLayerCount(countRows("z_g_TuCeng", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode)));
        detail.setImportTime(toStringValue(info.get("import_time")));
        detail.setItemGuid(toStringValue(info.get("ZKGUID")));
        detail.setInfo(buildBoreholeInfo(detail, info));
        detail.setStrata(mapBoreholeStrata(selectByHole("z_g_TuCeng", projectId, holeCode, "order by \"TCXH\" asc, \"TCCDSD\" asc")));
        detail.setWaterLevels(mapWaterLevels(selectByHole("z_g_ShuiWei", projectId, holeCode, "order by \"XH\" asc")));
        detail.setSoilTests(mapSoilTests(selectByHole("z_c_QuYang", projectId, holeCode, "order by \"QYSD\" asc"), holeCode));
        detail.setStandardPenetrationTests(mapStandardPenetration(selectByHole("z_y_BiaoGuan", projectId, holeCode, "order by \"BGDSDTOP\" asc"), holeCode));
        detail.setDynamicPenetrationTests(mapDynamicPenetration(selectByHole("z_y_DongTan", projectId, holeCode, "order by \"DTDSDTOP\" asc"), holeCode));
        detail.setRockTests(mapRockTests(selectByHole("t_YanShi", projectId, holeCode, "order by \"QYSDTOP\" asc"), holeCode));
        return detail;
    }

    @Override
    public MdbResultTableViewDTO getStandardLayers(String id, String keyword, Integer pageNum, Integer pageSize) throws Exception {
        UkMdbResultFile record = getRecord(id);
        MapSqlParameterSource params = param("projectId", record.getProjectId());
        StringBuilder whereSql = new StringBuilder();
        if (StringUtils.isNotBlank(keyword)) {
            whereSql.append(" and (");
            whereSql.append("cast(\"TCZCBH\" as text) like :keyword ");
            whereSql.append("or cast(\"TCYCBH\" as text) like :keyword ");
            whereSql.append("or cast(\"TCCYCBH\" as text) like :keyword ");
            whereSql.append("or cast(\"TCMC\" as text) like :keyword");
            whereSql.append(")");
            params.addValue("keyword", "%" + keyword.trim() + "%");
        }
        return queryDisplayTable(
                record.getProjectId(),
                "g_STuCengGC",
                whereSql.toString(),
                params,
                DEFAULT_ORDER_FIELDS.get("g_STuCengGC"),
                pageNum,
                pageSize
        );
    }

    @Override
    public MdbResultTableViewDTO getBoreholeTable(String id, String boreholeCode, String tableType, String testType,
                                                  Integer pageNum, Integer pageSize) throws Exception {
        if (StringUtils.isBlank(boreholeCode)) {
            throw new IllegalArgumentException("钻孔编号不能为空");
        }
        UkMdbResultFile record = getRecord(id);
        String projectId = record.getProjectId();
        TableQueryConfig config = resolveTableQueryConfig(tableType, testType);
        MapSqlParameterSource params = param("projectId", projectId, "holeCode", boreholeCode);
        String whereSql = " and \"ZKBH\" = :holeCode";
        if (StringUtils.isNotBlank(config.extraWhereSql)) {
            whereSql += config.extraWhereSql;
        }
        return queryDisplayTable(projectId, config.tableName, whereSql, params, config.orderFields, pageNum, pageSize);
    }

    private void replaceTableData(String projectId, String tableName, List<LinkedHashMap<String, Object>> records) {
        validateTableName(tableName);
        if (records == null || records.isEmpty()) {
            return;
        }

        Map<String, String> tableColumns = getTableColumns(tableName);
        List<String> insertColumns = new ArrayList<>();
        insertColumns.add("project_id");
        for (String column : collectRecordColumns(records)) {
            if (!"project_id".equals(column) && tableColumns.containsKey(column)) {
                insertColumns.add(column);
            }
        }
        if (!insertColumns.contains("id")) {
            insertColumns.add("id");
        }
        if (!insertColumns.contains("import_time") && tableColumns.containsKey("import_time")) {
            insertColumns.add("import_time");
        }

        StringBuilder sql = new StringBuilder();
        sql.append("insert into ").append(tableRef(tableName)).append(" (");
        sql.append(joinQuoted(insertColumns));
        sql.append(") values (");
        sql.append(joinPlaceholders(insertColumns.size()));
        sql.append(")");

        List<Object[]> batchArgs = new ArrayList<>();
        long fallbackId = 1L;
        for (LinkedHashMap<String, Object> record : records) {
            List<Object> values = new ArrayList<>();
            for (String column : insertColumns) {
                if ("project_id".equals(column)) {
                    values.add(projectId);
                } else if ("id".equals(column)) {
                    Object id = record.get("id");
                    values.add(id == null || StringUtils.isBlank(String.valueOf(id)) ? fallbackId : id);
                } else if ("import_time".equals(column)) {
                    Object value = record.get(column);
                    values.add(value == null ? DateUtils.getTime() : value);
                } else {
                    values.add(normalizeColumnValue(record.get(column), tableColumns.get(column)));
                }
            }
            fallbackId += 1;
            batchArgs.add(values.toArray());
        }
        jdbcTemplate.batchUpdate(sql.toString(), batchArgs);
    }

    private void clearProjectCoreData(String projectId) {
        for (String tableName : CORE_TABLES) {
            jdbcTemplate.update("delete from " + tableRef(tableName) + " where \"project_id\" = ?", projectId);
        }
        jdbcTemplate.update("delete from " + SCHEMA_NAME + ".sync_meta where project_id = ?", projectId);
    }

    private void ensureUnboundedNumericColumns() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select table_name, column_name " +
                        "from information_schema.columns " +
                        "where table_schema = ? " +
                        "and data_type = 'numeric' " +
                        "and numeric_precision = 20 " +
                        "and numeric_scale = 8",
                SCHEMA_NAME
        );
        for (Map<String, Object> row : rows) {
            String tableName = toStringValue(row.get("table_name"));
            String columnName = toStringValue(row.get("column_name"));
            if (!CORE_TABLE_SET.contains(tableName) || StringUtils.isBlank(columnName)) {
                continue;
            }
            jdbcTemplate.execute("alter table " + tableRef(tableName) +
                    " alter column " + quoteIdentifier(columnName) + " type numeric");
        }
    }

    private Set<String> collectRecordColumns(List<LinkedHashMap<String, Object>> records) {
        Set<String> columns = new LinkedHashSet<>();
        for (LinkedHashMap<String, Object> record : records) {
            if (record == null) {
                continue;
            }
            columns.addAll(record.keySet());
        }
        return columns;
    }

    private List<String> listProjectTableNames(String projectId) {
        List<String> tableNames = jdbcTemplate.queryForList(
                "select table_name from " + SCHEMA_NAME + ".sync_meta where project_id = ? order by table_name asc",
                String.class,
                projectId
        );
        if (tableNames.isEmpty()) {
            return CORE_TABLES;
        }
        List<String> valid = new ArrayList<>();
        for (String tableName : tableNames) {
            if (CORE_TABLE_SET.contains(tableName)) {
                valid.add(tableName);
            }
        }
        return valid;
    }

    private TableQueryConfig resolveTableQueryConfig(String tableType, String testType) {
        if ("stratum".equals(tableType)) {
            return new TableQueryConfig("z_g_TuCeng", null, DEFAULT_ORDER_FIELDS.get("z_g_TuCeng"));
        }
        if ("groundwater".equals(tableType)) {
            return new TableQueryConfig("z_g_ShuiWei", null, DEFAULT_ORDER_FIELDS.get("z_g_ShuiWei"));
        }
        if ("coreRecovery".equals(tableType)) {
            return new TableQueryConfig("z_g_YXRQD", null, DEFAULT_ORDER_FIELDS.get("z_g_YXRQD"));
        }
        if ("biaoguan".equals(tableType)) {
            return new TableQueryConfig("z_y_BiaoGuan", null, DEFAULT_ORDER_FIELDS.get("z_y_BiaoGuan"));
        }
        if ("dongtan".equals(tableType)) {
            return new TableQueryConfig("z_y_DongTan", null, DEFAULT_ORDER_FIELDS.get("z_y_DongTan"));
        }
        if ("indoor".equals(tableType)) {
            IndoorTableConfig config = INDOOR_TEST_TABLES.get(StringUtils.defaultIfBlank(testType, "soil-routine"));
            if (config == null) {
                throw new IllegalArgumentException("不支持的室内试验类型：" + testType);
            }
            return new TableQueryConfig(config.tableName, config.extraWhereSql, config.orderFields);
        }
        throw new IllegalArgumentException("不支持的成果数据表类型：" + tableType);
    }

    private MdbResultTableViewDTO queryDisplayTable(String projectId,
                                                   String tableName,
                                                   String whereSql,
                                                   MapSqlParameterSource params,
                                                   List<String> orderFields,
                                                   Integer pageNum,
                                                   Integer pageSize) {
        validateTableName(tableName);
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1
                ? DEFAULT_DISPLAY_PAGE_SIZE
                : Math.min(pageSize, MAX_DISPLAY_PAGE_SIZE);
        int offset = (safePageNum - 1) * safePageSize;
        MapSqlParameterSource sqlParams = params == null ? new MapSqlParameterSource() : params;
        if (!sqlParams.hasValue("projectId")) {
            sqlParams.addValue("projectId", projectId);
        }

        List<LinkedHashMap<String, Object>> columns = buildDisplayColumns(projectId, tableName);
        List<String> fieldNames = new ArrayList<>();
        fieldNames.add("id");
        for (LinkedHashMap<String, Object> column : columns) {
            String key = toStringValue(column.get("key"));
            if (StringUtils.isNotBlank(key) && !fieldNames.contains(key)) {
                fieldNames.add(key);
            }
        }

        String filterSql = StringUtils.defaultString(whereSql);
        String countSql = "select count(*) from " + tableRef(tableName) + " where \"project_id\" = :projectId" + filterSql;
        Integer total = namedParameterJdbcTemplate.queryForObject(countSql, sqlParams, Integer.class);

        MapSqlParameterSource dataParams = copyParams(sqlParams);
        dataParams.addValue("limit", safePageSize);
        dataParams.addValue("offset", offset);
        String dataSql = "select " + joinQuoted(fieldNames) +
                " from " + tableRef(tableName) +
                " where \"project_id\" = :projectId" +
                filterSql +
                " order by " + buildOrderBy(tableName, orderFields) +
                " limit :limit offset :offset";
        List<Map<String, Object>> rows = namedParameterJdbcTemplate.queryForList(dataSql, dataParams);
        List<LinkedHashMap<String, Object>> data = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            data.add(formatDisplayRow(new LinkedHashMap<>(row), columns));
        }

        MdbResultTableViewDTO result = new MdbResultTableViewDTO();
        result.setColumns(columns);
        result.setData(data);
        result.setTotal(total == null ? 0 : total);
        result.setPageNum(safePageNum);
        result.setPageSize(safePageSize);
        return result;
    }

    private List<LinkedHashMap<String, Object>> buildDisplayColumns(String projectId, String tableName) {
        Map<String, String> availableColumns = getTableColumns(tableName);
        DisplayFieldResolution resolution = resolveDisplayFields(projectId, tableName, availableColumns);
        List<String> fields = resolution.fields;

        Map<String, LinkedHashMap<String, Object>> metaMap = getFieldMeta(projectId, fields);
        List<LinkedHashMap<String, Object>> columns = new ArrayList<>();
        for (int index = 0; index < fields.size(); index++) {
            String field = fields.get(index);
            LinkedHashMap<String, Object> meta = metaMap.get(field);
            LinkedHashMap<String, Object> column = new LinkedHashMap<>();
            column.put("title", normalizeFieldTitle(resolveFieldTitle(field, meta)));
            column.put("key", field);
            column.put("sourceField", field);
            Object numPoint = meta == null ? null : meta.get("NUMPOINT");
            column.put("numPoint", numPoint == null ? DEFAULT_NUM_POINTS.get(field) : numPoint);
            column.put("valueType", meta == null ? null : meta.get("ZDTYPE"));
            column.put("type", availableColumns.get(field));
            column.put("sortable", false);
            Integer width = index < resolution.widths.size() ? normalizeDisplayWidth(resolution.widths.get(index)) : null;
            if (width != null) {
                column.put("width", width + "px");
                column.put("minWidth", width + "px");
            }
            columns.add(column);
        }
        return columns;
    }

    private DisplayFieldResolution resolveDisplayFields(String projectId,
                                                        String tableName,
                                                        Map<String, String> availableColumns) {
        if (availableColumns == null || availableColumns.isEmpty()) {
            return new DisplayFieldResolution(new ArrayList<String>(), new ArrayList<String>());
        }

        List<PeizhiDisplayCandidate> candidates = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : getPeizhiRows(projectId, tableName)) {
            PeizhiDisplayCandidate candidate = scorePeizhiRow(row, availableColumns);
            if (!candidate.fields.isEmpty()) {
                candidates.add(candidate);
            }
        }
        Collections.sort(candidates, new Comparator<PeizhiDisplayCandidate>() {
            @Override
            public int compare(PeizhiDisplayCandidate left, PeizhiDisplayCandidate right) {
                int rankCompare = Integer.compare(left.defaultRank, right.defaultRank);
                if (rankCompare != 0) {
                    return rankCompare;
                }
                int fieldCountCompare = Integer.compare(right.fieldCount, left.fieldCount);
                if (fieldCountCompare != 0) {
                    return fieldCountCompare;
                }
                return Long.compare(left.id, right.id);
            }
        });

        if (!candidates.isEmpty()) {
            PeizhiDisplayCandidate selected = candidates.get(0);
            return appendRequiredFields(tableName, availableColumns, selected.fields, selected.widths);
        }

        List<String> fields = new ArrayList<>();
        List<String> fallbackFields = DEFAULT_DISPLAY_FIELDS.get(tableName);
        if (fallbackFields == null || fallbackFields.isEmpty()) {
            fallbackFields = new ArrayList<>(availableColumns.keySet());
        }
        for (String field : fallbackFields) {
            if (availableColumns.containsKey(field) && !isSystemColumn(field) && !fields.contains(field)) {
                fields.add(field);
            }
        }
        return appendRequiredFields(tableName, availableColumns, fields, new ArrayList<String>());
    }

    private DisplayFieldResolution appendRequiredFields(String tableName,
                                                        Map<String, String> availableColumns,
                                                        List<String> fields,
                                                        List<String> widths) {
        List<String> nextFields = new ArrayList<>(fields == null ? Collections.<String>emptyList() : fields);
        List<String> nextWidths = new ArrayList<>(widths == null ? Collections.<String>emptyList() : widths);
        while (nextWidths.size() < nextFields.size()) {
            nextWidths.add("");
        }

        List<String> preferredOrder = DEFAULT_DISPLAY_FIELDS.get(tableName);
        if (preferredOrder == null) {
            preferredOrder = Collections.emptyList();
        }
        List<String> requiredFields = REQUIRED_DISPLAY_FIELDS.get(tableName);
        if (requiredFields == null) {
            requiredFields = Collections.emptyList();
        }

        for (String field : requiredFields) {
            if (!availableColumns.containsKey(field) || nextFields.contains(field)) {
                continue;
            }
            int preferredIndex = preferredOrder.indexOf(field);
            int insertIndex = -1;
            if (preferredIndex >= 0) {
                for (int index = preferredIndex - 1; index >= 0; index--) {
                    int previousFieldIndex = nextFields.indexOf(preferredOrder.get(index));
                    if (previousFieldIndex != -1) {
                        insertIndex = previousFieldIndex + 1;
                        break;
                    }
                }
                if (insertIndex == -1) {
                    for (int index = preferredIndex + 1; index < preferredOrder.size(); index++) {
                        int nextFieldIndex = nextFields.indexOf(preferredOrder.get(index));
                        if (nextFieldIndex != -1) {
                            insertIndex = nextFieldIndex;
                            break;
                        }
                    }
                }
            }
            if (insertIndex == -1) {
                insertIndex = nextFields.size();
            }
            nextFields.add(insertIndex, field);
            nextWidths.add(insertIndex, "");
        }
        return new DisplayFieldResolution(nextFields, nextWidths);
    }

    private PeizhiDisplayCandidate scorePeizhiRow(LinkedHashMap<String, Object> row,
                                                  Map<String, String> availableColumns) {
        List<String> pzcxFields = filterAvailableFields(parseDisplayFieldList(toStringValue(row.get("PZCX"))), availableColumns);
        List<String> pzymFields = filterAvailableFields(parseDisplayFieldList(toStringValue(row.get("PZYM"))), availableColumns);
        List<String> fields = pzcxFields.isEmpty() ? pzymFields : pzcxFields;
        int defaultTradeRank = numberEquals(row.get("GCBZ"), -1) ? 0 : 1;
        int defaultPlanRank = numberEquals(row.get("PZFA"), -1) ? 0 : 1;
        int defaultRank = defaultTradeRank * 10 + defaultPlanRank;
        int fieldCount = pzcxFields.isEmpty() ? pzymFields.size() : pzcxFields.size();
        return new PeizhiDisplayCandidate(
                row,
                fields,
                splitDisplayWidths(toStringValue(row.get("PZCD"))),
                defaultRank,
                fieldCount,
                safeLong(row.get("id"))
        );
    }

    private List<String> filterAvailableFields(List<String> fields, Map<String, String> availableColumns) {
        List<String> result = new ArrayList<>();
        for (String field : fields) {
            if (availableColumns.containsKey(field) && !result.contains(field)) {
                result.add(field);
            }
        }
        return result;
    }

    private List<String> parseDisplayFieldList(String value) {
        List<String> result = new ArrayList<>();
        if (StringUtils.isBlank(value)) {
            return result;
        }
        for (String item : value.split(",")) {
            String field = StringUtils.trimToEmpty(item);
            if (isValidIdentifier(field) && !isSystemColumn(field) && !result.contains(field)) {
                result.add(field);
            }
        }
        return result;
    }

    private List<String> splitDisplayWidths(String value) {
        List<String> result = new ArrayList<>();
        if (StringUtils.isBlank(value)) {
            return result;
        }
        for (String item : value.split(",")) {
            result.add(StringUtils.trimToEmpty(item));
        }
        return result;
    }

    private boolean isValidIdentifier(String value) {
        return StringUtils.isNotBlank(value) && value.matches("[A-Za-z_][A-Za-z0-9_]*");
    }

    private boolean isSystemColumn(String columnName) {
        return StringUtils.isNotBlank(columnName) && SYSTEM_COLUMNS.contains(columnName.toLowerCase(Locale.ROOT));
    }

    private List<LinkedHashMap<String, Object>> getPeizhiRows(String projectId, String tableName) {
        List<LinkedHashMap<String, Object>> result = new ArrayList<>();
        if (StringUtils.isBlank(projectId) || getTableColumns("g_PeiZhi").isEmpty()) {
            return result;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select \"PZCX\", \"PZYM\", \"PZCD\", \"GCBZ\", \"PZFA\", \"PZPZ\", \"PZLX\", \"PZHEIGHT\", \"id\" " +
                        "from " + tableRef("g_PeiZhi") + " where \"project_id\" = ? and \"PZGN\" = ?",
                projectId,
                tableName
        );
        for (Map<String, Object> row : rows) {
            result.add(new LinkedHashMap<>(row));
        }
        return result;
    }

    private String resolveFieldTitle(String field, LinkedHashMap<String, Object> meta) {
        String metaTitle = meta == null ? null : toStringValue(meta.get("ZDMS"));
        return StringUtils.defaultIfBlank(metaTitle, StringUtils.defaultIfBlank(FIELD_LABELS.get(field), field));
    }

    private Integer normalizeDisplayWidth(Object value) {
        Double numeric = toDouble(value);
        if (numeric == null || numeric <= 0) {
            return null;
        }
        int px = (int) Math.round(numeric / 18D);
        return Math.min(Math.max(px, 88), 260);
    }

    private Map<String, LinkedHashMap<String, Object>> getFieldMeta(String projectId, List<String> fields) {
        Map<String, LinkedHashMap<String, Object>> result = new LinkedHashMap<>();
        if (StringUtils.isBlank(projectId) || fields == null || fields.isEmpty()) {
            return result;
        }
        String placeholders = StringUtils.join(Collections.nCopies(fields.size(), "?"), ", ");
        List<Object> args = new ArrayList<>();
        args.add(projectId);
        args.addAll(fields);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select \"ZDMC\", \"ZDMS\", \"NUMPOINT\", \"ZDTYPE\" from " + tableRef("g_ZiDuan") +
                        " where \"project_id\" = ? and \"ZDMC\" in (" + placeholders + ") " +
                        "and (\"ZDSHOW\" is null or cast(\"ZDSHOW\" as integer) <> 0) order by \"id\" asc",
                args.toArray()
        );
        for (Map<String, Object> row : rows) {
            String field = toStringValue(row.get("ZDMC"));
            if (StringUtils.isNotBlank(field) && !result.containsKey(field)) {
                result.put(field, new LinkedHashMap<>(row));
            }
        }
        return result;
    }

    private LinkedHashMap<String, Object> formatDisplayRow(LinkedHashMap<String, Object> row,
                                                           List<LinkedHashMap<String, Object>> columns) {
        LinkedHashMap<String, Object> formatted = new LinkedHashMap<>(row);
        for (LinkedHashMap<String, Object> column : columns) {
            String field = toStringValue(column.get("key"));
            formatted.put(field, formatDisplayCell(formatted.get(field), field, column));
        }
        return formatted;
    }

    private Object formatDisplayCell(Object value, String field, LinkedHashMap<String, Object> column) {
        if (value == null || StringUtils.isBlank(String.valueOf(value))) {
            return null;
        }
        if ("ZKX".equals(field) || "ZKY".equals(field)) {
            return formatCoordinate(value);
        }
        if ("SWXZ".equals(field)) {
            return mapGroundwaterType(value);
        }
        if ("DTLX".equals(field)) {
            return mapDynamicPenetrationType(value);
        }
        if ("YRSCQL".equals(field) || "YRSRQD".equals(field)) {
            return formatYesNo(value);
        }
        if ("TCMS".equals(field)) {
            return formatDescription(value);
        }
        if (value instanceof Number) {
            Integer digits = toInteger(column.get("numPoint"));
            if (digits != null) {
                return formatNumber(value, digits);
            }
        }
        return value;
    }

    private String buildOrderBy(String tableName, List<String> preferredFields) {
        Map<String, String> availableColumns = getTableColumns(tableName);
        List<String> fields = new ArrayList<>();
        if (preferredFields != null) {
            fields.addAll(preferredFields);
        }
        List<String> defaults = DEFAULT_ORDER_FIELDS.get(tableName);
        if (defaults != null) {
            fields.addAll(defaults);
        }
        fields.add("id");
        List<String> parts = new ArrayList<>();
        for (String field : fields) {
            String item = quoteIdentifier(field) + " asc";
            if (("id".equals(field) || availableColumns.containsKey(field)) && !parts.contains(item)) {
                parts.add(item);
            }
        }
        return parts.isEmpty() ? "\"id\" asc" : StringUtils.join(parts, ", ");
    }

    private MapSqlParameterSource copyParams(MapSqlParameterSource source) {
        MapSqlParameterSource copy = new MapSqlParameterSource();
        for (String name : source.getValues().keySet()) {
            copy.addValue(name, source.getValue(name));
        }
        return copy;
    }

    private UkMdbResultFile getRecord(String id) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select id, project_id, source_data_path, total_record_count, table_count, is_latest, remark, " +
                        "create_by, create_time, update_by, update_time " +
                        "from " + SCHEMA_NAME + ".sync_batch where id = ?",
                id
        );
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("成果数据同步记录不存在");
        }
        return mapBatchRecord(rows.get(0));
    }

    private UkMdbResultFile mapBatchRecord(Map<String, Object> row) {
        UkMdbResultFile record = new UkMdbResultFile();
        record.setId(toStringValue(row.get("id")));
        record.setProjectId(toStringValue(row.get("project_id")));
        String sourcePath = toStringValue(row.get("source_data_path"));
        record.setOriginalFileName(StringUtils.defaultIfBlank(sourcePath, "辅助软件同步成果"));
        record.setFilePath(sourcePath);
        record.setFileSize(toLong(row.get("total_record_count")));
        record.setBoreholeCount(toInteger(row.get("table_count")));
        record.setIsLatest(toInteger(row.get("is_latest")));
        record.setRemark(toStringValue(row.get("remark")));
        record.setCreateBy(toStringValue(row.get("create_by")));
        record.setCreateTime(toDate(row.get("create_time")));
        record.setUpdateBy(toStringValue(row.get("update_by")));
        record.setUpdateTime(toDate(row.get("update_time")));
        return record;
    }

    private LinkedHashMap<String, Object> buildRecord(UkMdbResultFile record) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();
        data.put("id", record.getId());
        data.put("projectId", record.getProjectId());
        data.put("originalFileName", record.getOriginalFileName());
        data.put("sourceDataPath", record.getFilePath());
        data.put("tableCount", record.getBoreholeCount());
        data.put("totalRecordCount", record.getFileSize());
        data.put("isLatest", record.getIsLatest());
        data.put("remark", record.getRemark());
        data.put("createBy", record.getCreateBy());
        data.put("createTime", record.getCreateTime());
        return data;
    }

    private LinkedHashMap<String, Integer> buildTableSummary(String projectId) {
        LinkedHashMap<String, Integer> result = new LinkedHashMap<>();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select table_name, record_count from " + SCHEMA_NAME + ".sync_meta where project_id = ? order by table_name asc",
                projectId
        );
        if (!rows.isEmpty()) {
            for (Map<String, Object> row : rows) {
                result.put(toStringValue(row.get("table_name")), Number.class.isInstance(row.get("record_count")) ? ((Number) row.get("record_count")).intValue() : toInteger(row.get("record_count")));
            }
            return result;
        }
        for (String tableName : CORE_TABLES) {
            int count = countRows(tableName, projectId, null, null);
            if (count > 0) {
                result.put(tableName, count);
            }
        }
        return result;
    }

    private MdbBoreholeSummaryDTO buildBoreholeSummary(String projectId, LinkedHashMap<String, Object> row) {
        String holeCode = toStringValue(row.get("ZKBH"));
        MdbBoreholeSummaryDTO summaryDTO = new MdbBoreholeSummaryDTO();
        summaryDTO.setZkid(toInteger(row.get("id")));
        summaryDTO.setBoreholeCode(holeCode);
        summaryDTO.setHoleCode(holeCode);
        summaryDTO.setCoordinateX(toDouble(row.get("ZKX")));
        summaryDTO.setCoordinateY(toDouble(row.get("ZKY")));
        summaryDTO.setOpeningElevation(row.get("ZKBG"));
        summaryDTO.setHoleElevation(row.get("ZKBG"));
        summaryDTO.setHoleDepth(resolveHoleDepth(projectId, holeCode, row));
        Integer layerCount = countRows("z_g_TuCeng", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode));
        summaryDTO.setLayerCount(layerCount);
        summaryDTO.setStrataCount(layerCount);
        summaryDTO.setWaterLevelCount(countRows("z_g_ShuiWei", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode)));
        summaryDTO.setSoilTestCount(countRows("z_c_QuYang", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode)));
        summaryDTO.setStandardPenetrationCount(countRows("z_y_BiaoGuan", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode)));
        summaryDTO.setDynamicPenetrationCount(countRows("z_y_DongTan", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode)));
        summaryDTO.setRockTestCount(countRows("t_YanShi", projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode)));
        summaryDTO.setImportTime(toStringValue(row.get("import_time")));
        return summaryDTO;
    }

    private LinkedHashMap<String, Object> buildBoreholeInfo(MdbBoreholeContent detail, LinkedHashMap<String, Object> source) {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();
        data.put("holeCode", detail.getHoleCode());
        data.put("holeElevation", detail.getHoleElevation());
        data.put("coordinateX", detail.getCoordinateX());
        data.put("coordinateY", detail.getCoordinateY());
        data.put("holeDepth", detail.getHoleDepth());
        data.put("layerCount", detail.getLayerCount());
        data.put("import_time", detail.getImportTime());
        data.putAll(source);
        return data;
    }

    private Double resolveHoleDepth(String projectId, String holeCode, LinkedHashMap<String, Object> info) {
        Double fromInfo = toDouble(info.get("ZKSD"));
        if (fromInfo != null) {
            return fromInfo;
        }
        MapSqlParameterSource params = param("projectId", projectId, "holeCode", holeCode);
        Double maxDepth = namedParameterJdbcTemplate.queryForObject(
                "select max(\"TCCDSD\") from " + tableRef("z_g_TuCeng") + " where \"project_id\" = :projectId and \"ZKBH\" = :holeCode",
                params,
                Double.class
        );
        return maxDepth;
    }

    private List<LinkedHashMap<String, Object>> mapSiteStrata(List<LinkedHashMap<String, Object>> rows) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("stratumCode", formatLayerCode(row));
            mapped.put("rockName", first(row, "TCMC", "TCYMC", "TCLM"));
            mapped.put("color", row.get("TCYS"));
            mapped.put("topDepth", null);
            mapped.put("bottomDepth", null);
            mapped.put("stratumState", first(row, "TCKSX", "TCZTX"));
            mapped.put("wetState", row.get("TCSID"));
            mapped.put("compactness", row.get("TCMSD"));
            mapped.put("weatheringDegree", row.get("TCFHCD"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private List<LinkedHashMap<String, Object>> mapBoreholeStrata(List<LinkedHashMap<String, Object>> rows) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("holeCode", row.get("ZKBH"));
            mapped.put("stratumCode", formatLayerCode(row));
            mapped.put("depth", row.get("TCCDSD"));
            mapped.put("rockName", first(row, "TCMC", "TCYMC", "TCLM"));
            mapped.put("color", row.get("TCYS"));
            mapped.put("topDepth", null);
            mapped.put("bottomDepth", row.get("TCCDSD"));
            mapped.put("stratumState", first(row, "TCKSX", "TCZTX"));
            mapped.put("wetState", row.get("TCSID"));
            mapped.put("compactness", row.get("TCMSD"));
            mapped.put("weatheringDegree", row.get("TCFHCD"));
            mapped.put("stratumDescription", first(row, "TCMS", "TCDCMS", "TCMS_PJ"));
            mapped.put("standardPenetration", null);
            mapped.put("standardPenetrationCorrection", null);
            mapped.put("layerNumber", row.get("FZBH"));
            mapped.put("isUnified", row.get("IsTJT"));
            mapped.put("unifiedStratumCode", row.get("TJTDCBH"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private List<LinkedHashMap<String, Object>> mapWaterLevels(List<LinkedHashMap<String, Object>> rows) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("holeCode", row.get("ZKBH"));
            mapped.put("KCSJ", row.get("SWCSRQ"));
            mapped.put("SWMS", row.get("SWSD"));
            mapped.put("DXSLX", row.get("SWLX"));
            mapped.put("SWCH", row.get("SWCH"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private List<LinkedHashMap<String, Object>> mapSoilTests(List<LinkedHashMap<String, Object>> rows, String holeCode) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("holeCode", holeCode);
            mapped.put("sampleCode", row.get("QYBH"));
            mapped.put("sampleDepthUp", row.get("QYSD"));
            mapped.put("sampleDepthDown", null);
            mapped.put("massDensity", row.get("QYZLMD"));
            mapped.put("saturationUnitWeight", row.get("QYBHZD"));
            mapped.put("naturalPorosity", row.get("QYKXB"));
            mapped.put("moistureContent", row.get("QYHSL"));
            mapped.put("plasticLimit", row.get("QYSY"));
            mapped.put("liquidLimit", row.get("QYYX"));
            mapped.put("plasticityIndex", row.get("QYSXZS"));
            mapped.put("liquidIndex", row.get("QYYXZS"));
            mapped.put("saltContent", row.get("QYHYL"));
            mapped.put("verticalPermeability", row.get("QYCZSTXS"));
            mapped.put("horizontalPermeability", row.get("QYSPSTXS"));
            mapped.put("unconfinedCompressiveStrengthInSitu", row.get("QYKYDYZ"));
            mapped.put("ucrStrength", row.get("QYKYDCS"));
            mapped.put("sensitivity", row.get("QYLMD"));
            mapped.put("resilienceModulus", row.get("QYHTML"));
            mapped.put("waterRatio", row.get("QYHSB"));
            mapped.put("saturation", row.get("QYBHD"));
            mapped.put("dynamicPoissonRatio", row.get("QYBSB"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private List<LinkedHashMap<String, Object>> mapStandardPenetration(List<LinkedHashMap<String, Object>> rows, String holeCode) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("holeCode", holeCode);
            mapped.put("testPointDepthDown", first(row, "BGDSDTOP", "BGDSD"));
            mapped.put("standardPenetrationBlows", row.get("BGJS"));
            mapped.put("standardPenetrationBlowsCorrected", row.get("BGXZJS"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private List<LinkedHashMap<String, Object>> mapDynamicPenetration(List<LinkedHashMap<String, Object>> rows, String holeCode) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("holeCode", holeCode);
            mapped.put("testPointDepthDown", first(row, "DTDSDTOP", "DTDSD"));
            mapped.put("lightDynamicPenetrationBlows", row.get("N10"));
            mapped.put("heavyDynamicPenetrationBlows", first(row, "N63_5", "DTJS"));
            mapped.put("heavyDynamicPenetrationBlowsCorrected", first(row, "NX63_5", "DTXZJS"));
            mapped.put("superHeavyDynamicPenetrationBlows", row.get("N120"));
            mapped.put("superHeavyDynamicPenetrationBlowsCorrected", row.get("NX120"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private List<LinkedHashMap<String, Object>> mapRockTests(List<LinkedHashMap<String, Object>> rows, String holeCode) {
        List<LinkedHashMap<String, Object>> mappedRows = new ArrayList<>();
        for (LinkedHashMap<String, Object> row : rows) {
            LinkedHashMap<String, Object> mapped = new LinkedHashMap<>();
            mapped.put("holeCode", holeCode);
            mapped.put("sampleCode", row.get("QYBH"));
            mapped.put("sampleDepthUp", first(row, "QYSDTOP", "QYSD"));
            mapped.put("sampleDepthDown", row.get("QYSDBOT"));
            mapped.put("naturalDensity", row.get("TRMD"));
            mapped.put("shearStrengthCohesion", row.get("KJQJZJ_NJL"));
            mapped.put("shearStrengthInternalFrictionAngle", row.get("KJQJZJ_NMCJ"));
            mapped.put("soundWaveLongitudinalVelocity", row.get("SBBS_ZBBS"));
            mapped.put("shearWaveVelocity", row.get("SBBS_HBBS"));
            mapped.put("moistureContent", row.get("HSL"));
            mapped.put("tensileStrength", row.get("KLSY"));
            mapped.put("naturalUniaxialCompressiveStrength", row.get("DZKYQD_TR"));
            mapped.put("saturationUniaxialCompressiveStrength", row.get("DZKYQD_BH"));
            mapped.put("softeningCoefficient", row.get("RHXS"));
            mapped.put("waterAbsorptionRate", row.get("XSL"));
            mapped.put("saturationWaterAbsorption", row.get("BHXSL"));
            mapped.put("elasticModulus", row.get("YSTXML"));
            mapped.put("resistanceIndex", row.get("PZXSY_NBJZS"));
            mapped.put("import_time", row.get("import_time"));
            mappedRows.add(mapped);
        }
        return mappedRows;
    }

    private LinkedHashMap<String, Object> firstRow(String tableName, String projectId) {
        return firstRow(tableName, projectId, null, null);
    }

    private LinkedHashMap<String, Object> firstRow(String tableName, String projectId, String whereSql, MapSqlParameterSource params) {
        List<LinkedHashMap<String, Object>> rows = selectRows(tableName, projectId, whereSql, params, "limit 1");
        return rows.isEmpty() ? new LinkedHashMap<String, Object>() : rows.get(0);
    }

    private List<LinkedHashMap<String, Object>> selectByHole(String tableName, String projectId, String holeCode, String suffix) {
        return selectRows(tableName, projectId, " and \"ZKBH\" = :holeCode", param("projectId", projectId, "holeCode", holeCode), suffix);
    }

    private List<LinkedHashMap<String, Object>> selectRows(String tableName, String projectId, String whereSql, MapSqlParameterSource params, String suffix) {
        validateTableName(tableName);
        MapSqlParameterSource sqlParams = params == null ? new MapSqlParameterSource() : params;
        if (!sqlParams.hasValue("projectId")) {
            sqlParams.addValue("projectId", projectId);
        }
        StringBuilder sql = new StringBuilder();
        sql.append("select * from ").append(tableRef(tableName)).append(" where \"project_id\" = :projectId");
        if (StringUtils.isNotBlank(whereSql)) {
            sql.append(whereSql);
        }
        if (StringUtils.isNotBlank(suffix)) {
            sql.append(" ").append(suffix);
        }
        List<Map<String, Object>> rows = namedParameterJdbcTemplate.queryForList(sql.toString(), sqlParams);
        List<LinkedHashMap<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            result.add(new LinkedHashMap<>(row));
        }
        return result;
    }

    private int countRows(String tableName, String projectId, String whereSql, MapSqlParameterSource params) {
        validateTableName(tableName);
        MapSqlParameterSource sqlParams = params == null ? new MapSqlParameterSource() : params;
        if (!sqlParams.hasValue("projectId")) {
            sqlParams.addValue("projectId", projectId);
        }
        StringBuilder sql = new StringBuilder();
        sql.append("select count(*) from ").append(tableRef(tableName)).append(" where \"project_id\" = :projectId");
        if (StringUtils.isNotBlank(whereSql)) {
            sql.append(whereSql);
        }
        Integer count = namedParameterJdbcTemplate.queryForObject(sql.toString(), sqlParams, Integer.class);
        return count == null ? 0 : count;
    }

    private Map<String, String> getTableColumns(String tableName) {
        validateTableName(tableName);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select column_name, data_type from information_schema.columns " +
                        "where table_schema = ? and table_name = ? order by ordinal_position asc",
                SCHEMA_NAME,
                tableName
        );
        Map<String, String> columns = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            columns.put(toStringValue(row.get("column_name")), toStringValue(row.get("data_type")));
        }
        return columns;
    }

    private List<LinkedHashMap<String, Object>> listTableColumns(String tableName) {
        validateTableName(tableName);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select column_name, data_type, ordinal_position " +
                        "from information_schema.columns where table_schema = ? and table_name = ? " +
                        "order by ordinal_position asc",
                SCHEMA_NAME,
                tableName
        );
        List<LinkedHashMap<String, Object>> columns = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String name = toStringValue(row.get("column_name"));
            if ("id".equals(name) || "project_id".equals(name) || "import_time".equals(name)) {
                continue;
            }
            LinkedHashMap<String, Object> column = new LinkedHashMap<>();
            column.put("name", name);
            column.put("type", toStringValue(row.get("data_type")));
            column.put("ordinal", row.get("ordinal_position"));
            columns.add(column);
        }
        return columns;
    }

    private String normalizeTableName(String tableName) {
        if (StringUtils.isBlank(tableName)) {
            throw new IllegalArgumentException("同步表名不能为空");
        }
        validateTableName(tableName);
        return tableName;
    }

    private void validateTableName(String tableName) {
        if (!CORE_TABLE_SET.contains(tableName)) {
            throw new IllegalArgumentException("不支持的成果同步表：" + tableName);
        }
    }

    private String tableRef(String tableName) {
        validateTableName(tableName);
        return SCHEMA_NAME + "." + quoteIdentifier(tableName);
    }

    private String quoteIdentifier(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String joinQuoted(List<String> columns) {
        List<String> quoted = new ArrayList<>();
        for (String column : columns) {
            quoted.add(quoteIdentifier(column));
        }
        return StringUtils.join(quoted, ", ");
    }

    private String joinPlaceholders(int count) {
        List<String> placeholders = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            placeholders.add("?");
        }
        return StringUtils.join(placeholders, ", ");
    }

    private String formatLayerCode(Map<String, Object> row) {
        Object merged = first(row, "DCBHMerge", "TCLSDCBH", "TJTDCBH");
        if (merged != null && StringUtils.isNotBlank(String.valueOf(merged))) {
            return String.valueOf(merged);
        }
        String main = toStringValue(row.get("TCZCBH"));
        String sub = toStringValue(row.get("TCYCBH"));
        String sub2 = toStringValue(row.get("TCCYCBH"));
        List<String> parts = new ArrayList<>();
        if (StringUtils.isNotBlank(main)) parts.add(main);
        if (StringUtils.isNotBlank(sub)) parts.add(sub);
        if (StringUtils.isNotBlank(sub2)) parts.add(sub2);
        return StringUtils.join(parts, "-");
    }

    private Object first(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            Object value = row.get(key);
            if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                return value;
            }
        }
        return null;
    }

    private Object normalizeColumnValue(Object value, String dataType) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            String text = removePostgresUnsupportedChars((String) value);
            if (StringUtils.isBlank(text) && isNumericDataType(dataType)) {
                return null;
            }
            return text;
        }
        return value;
    }

    private String removePostgresUnsupportedChars(String value) {
        if (value == null || value.indexOf((char) 0) < 0) {
            return value;
        }
        return value.replace(String.valueOf((char) 0), "");
    }

    private boolean isNumericDataType(String dataType) {
        if (StringUtils.isBlank(dataType)) {
            return false;
        }
        String text = dataType.toLowerCase(Locale.ROOT);
        return text.contains("numeric")
                || text.contains("integer")
                || text.contains("bigint")
                || text.contains("double")
                || text.contains("real")
                || text.contains("decimal");
    }

    private Object formatNumber(Object value, int digits) {
        Double numeric = toDouble(value);
        if (numeric == null) {
            return value;
        }
        double factor = Math.pow(10, Math.max(0, digits));
        double rounded = Math.round(numeric * factor) / factor;
        if (digits == 0) {
            return (long) rounded;
        }
        return rounded;
    }

    private Object formatCoordinate(Object value) {
        Double numeric = toDouble(value);
        if (numeric == null) {
            return value;
        }
        if (numeric <= -99900000 || numeric >= 99900000) {
            return null;
        }
        return formatNumber(numeric, 6);
    }

    private String formatYesNo(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        if ("1".equals(text) || "true".equalsIgnoreCase(text) || "是".equals(text)) {
            return "是";
        }
        if ("0".equals(text) || "false".equalsIgnoreCase(text) || "否".equals(text)) {
            return "否";
        }
        return text;
    }

    private String formatDescription(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        return text.startsWith("LZPS&") ? null : text;
    }

    private String mapGroundwaterType(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        if ("1".equals(text)) return "潜水";
        if ("2".equals(text)) return "承压水";
        if ("3".equals(text)) return "上层滞水";
        return text;
    }

    private String mapDynamicPenetrationType(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        if ("1".equals(text)) return "轻型";
        if ("2".equals(text)) return "重型";
        if ("3".equals(text)) return "超重型";
        return text;
    }

    private String normalizeFieldTitle(String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        return value
                .replace("@3", "³")
                .replace("@2", "²")
                .replaceAll("@-?(\\d+)", "^$1")
                .replace("!", "")
                .replace("#", "")
                .replace("$", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private MapSqlParameterSource param(Object... args) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        for (int i = 0; i + 1 < args.length; i += 2) {
            params.addValue(String.valueOf(args[i]), args[i + 1]);
        }
        return params;
    }

    private <T> List<T> safeList(List<T> list) {
        return list == null ? new ArrayList<T>() : list;
    }

    private String safeUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception ignored) {
            return "system";
        }
    }

    private String toStringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Double toDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.valueOf(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private Integer toInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private boolean numberEquals(Object value, long expected) {
        Long numeric = toLong(value);
        return numeric != null && numeric == expected;
    }

    private long safeLong(Object value) {
        Long numeric = toLong(value);
        return numeric == null ? 0L : numeric;
    }

    private java.util.Date toDate(Object value) {
        if (value == null) return null;
        if (value instanceof java.util.Date) return (java.util.Date) value;
        if (value instanceof Timestamp) return new java.util.Date(((Timestamp) value).getTime());
        return null;
    }

    private static class IndoorTableConfig {
        private final String tableName;
        private final String extraWhereSql;
        private final List<String> orderFields;

        private IndoorTableConfig(String tableName, String extraWhereSql, List<String> orderFields) {
            this.tableName = tableName;
            this.extraWhereSql = extraWhereSql;
            this.orderFields = orderFields;
        }
    }

    private static class DisplayFieldResolution {
        private final List<String> fields;
        private final List<String> widths;

        private DisplayFieldResolution(List<String> fields, List<String> widths) {
            this.fields = fields;
            this.widths = widths;
        }
    }

    private static class PeizhiDisplayCandidate {
        private final LinkedHashMap<String, Object> row;
        private final List<String> fields;
        private final List<String> widths;
        private final int defaultRank;
        private final int fieldCount;
        private final long id;

        private PeizhiDisplayCandidate(LinkedHashMap<String, Object> row,
                                       List<String> fields,
                                       List<String> widths,
                                       int defaultRank,
                                       int fieldCount,
                                       long id) {
            this.row = row;
            this.fields = fields;
            this.widths = widths;
            this.defaultRank = defaultRank;
            this.fieldCount = fieldCount;
            this.id = id;
        }
    }

    private static class TableQueryConfig {
        private final String tableName;
        private final String extraWhereSql;
        private final List<String> orderFields;

        private TableQueryConfig(String tableName, String extraWhereSql, List<String> orderFields) {
            this.tableName = tableName;
            this.extraWhereSql = extraWhereSql;
            this.orderFields = orderFields;
        }
    }
}
