/**
 * 试验子角色映射工具
 *
 * 成果审批第一节点的「试验」确认人按试验类型拆分为三个角色：
 *   - 土工试验 soil_tester  ：业务类型 1（岩土试验）、6（抗剪曲线）、7（e-P/e-logP曲线）
 *   - 岩石试验 rock_tester  ：业务类型 2（岩石单轴）、3（岩石点荷载）
 *   - 水工试验 water_tester ：业务类型 4（水腐蚀性）、5（土可溶盐）
 *
 * 「选了哪几类试验类型，就需要哪几个试验角色确认」：
 *   对所选 businessType 逐个映射后去重，得到本次审批必需的试验角色集合。
 */

// 三个试验角色的元数据。idField/timeField/nameField 与后端 GeoResultApproval 字段对应。
export const TESTER_ROLES = [
  { key: 'soil_tester', label: '土工试验', idField: 'soilTesterId', timeField: 'soilTesterTime', nameField: 'soilTesterName' },
  { key: 'rock_tester', label: '岩石试验', idField: 'rockTesterId', timeField: 'rockTesterTime', nameField: 'rockTesterName' },
  { key: 'water_tester', label: '水工试验', idField: 'waterTesterId', timeField: 'waterTesterTime', nameField: 'waterTesterName' }
]

// 业务类型 -> 试验角色 key
const BUSINESS_TYPE_TO_ROLE = {
  '1': 'soil_tester',
  '6': 'soil_tester',
  '7': 'soil_tester',
  '2': 'rock_tester',
  '3': 'rock_tester',
  '4': 'water_tester',
  '5': 'water_tester'
}

const ROLE_MAP = TESTER_ROLES.reduce((acc, role) => {
  acc[role.key] = role
  return acc
}, {})

/**
 * 根据业务类型字符串（逗号分隔，如 "1,2,4"）解析出本次审批必需的试验角色元数据列表。
 * 去重并保持 TESTER_ROLES 的固定顺序（土工 -> 岩石 -> 水工）。
 * @param {string} businessType
 * @returns {Array<{key,label,idField,timeField,nameField}>}
 */
export function getRequiredTesterRoles(businessType) {
  if (!businessType) return []
  const keys = new Set()
  businessType.split(',').forEach((bt) => {
    const role = BUSINESS_TYPE_TO_ROLE[bt.trim()]
    if (role) keys.add(role)
  })
  return TESTER_ROLES.filter((role) => keys.has(role.key))
}

/**
 * 根据角色 key 获取角色元数据。
 * @param {string} key
 */
export function getTesterRoleByKey(key) {
  return ROLE_MAP[key] || null
}
