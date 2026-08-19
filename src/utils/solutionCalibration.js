/**
 * EDTA二钠标定结果换算为单位电荷浓度，保留4位有效数字。
 */
export function edtaEquivalentConcentration(value) {
  if (value === null || value === undefined || value === '') return null
  const concentration = Number(value)
  if (!Number.isFinite(concentration) || concentration <= 0) return null
  return Number((concentration * 2).toPrecision(4))
}
