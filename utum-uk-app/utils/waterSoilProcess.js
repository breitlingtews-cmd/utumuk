import * as math from 'mathjs'

const WATER_EQUIVALENTS = {
  hco3Phenol: '61.02', hco3Methyl: '61.02', co2Free: '44', cl: '35.46',
  totalAlkali: '50.05', ca: '40.08/2', mg: '24.31/2', so4: '96.06/2',
  co2Corr: '22', oh: '17', co3: '30', nh4: '18.04'
}

const SOIL_EQUIVALENTS = {
  hco3Phenol: '61.02', hco3Methyl: '61.02', co2Free: '44', cl: '35.46',
  totalAlkali: '50.05', ca: '40.08', mg: '24.31', so4: '96.06', co3: '60.00'
}

export const WATER_INPUT_ITEMS = [
  { key: 'hco3Phenol', label: 'HCO₃⁻ 酚酞' },
  { key: 'hco3Methyl', label: 'HCO₃⁻ 甲基橙' },
  { key: 'co2Free', label: '游离 CO₂' },
  { key: 'cl', label: 'Cl⁻', blank: true },
  { key: 'totalAlkali', label: '1/2 总硬' },
  { key: 'ca', label: '1/2 Ca²⁺' },
  { key: 'so4', label: '1/2 SO₄²⁻', blank: true },
  { key: 'co2Corr', label: '侵蚀性 CO₂' }
]

export const WATER_DERIVED_ITEMS = [
  { key: 'mg', label: '1/2 Mg²⁺', concentration: false },
  { key: 'oh', label: 'OH⁻', concentration: true },
  { key: 'co3', label: '1/2 CO₃²⁻', concentration: true }
]

export const SOIL_INPUT_ITEMS = [
  { key: 'hco3Phenol', label: 'HCO₃⁻ 酚酞' },
  { key: 'hco3Methyl', label: 'HCO₃⁻ 甲基橙' },
  { key: 'cl', label: 'Cl⁻', blank: true },
  { key: 'totalAlkali', label: '1/2 总硬' },
  { key: 'ca', label: '1/2 Ca²⁺' },
  { key: 'so4', label: '1/2 SO₄²⁻', blank: true }
]

export const SOIL_DERIVED_ITEMS = [
  { key: 'mg', label: '1/2 Mg²⁺', concentration: false },
  { key: 'co3', label: '1/2 CO₃²⁻', concentration: true }
]

const WATER_DILUTION_KEYS = [
  ...WATER_INPUT_ITEMS.map(item => item.key),
  ...WATER_DERIVED_ITEMS.map(item => item.key),
  'nh4'
]
const SOIL_DILUTION_KEYS = [
  ...SOIL_INPUT_ITEMS.map(item => item.key),
  ...SOIL_DERIVED_ITEMS.map(item => item.key)
]

export function defaultProcessValues(type) {
  const equivalents = type === 'water' ? WATER_EQUIVALENTS : SOIL_EQUIVALENTS
  const result = {}
  Object.keys(equivalents).forEach(key => { result[key + 'Equiv'] = equivalents[key] })
  dilutionKeys(type).forEach(key => { result[key + 'DilutionFactor'] = 1 })
  if (type === 'water') result.nh4BlankInit = 0
  return result
}

export function normalizeDilutionFactors(type, form) {
  dilutionKeys(type).forEach(key => {
    const factor = number(form[key + 'DilutionFactor'])
    form[key + 'DilutionFactor'] = factor !== null && larger(factor, 0) ? toNumber(factor) : 1
  })
  if (type === 'water') form.nh4BlankInit = 0
  return form
}

export function copyPreviousValues(type, previous) {
  if (!previous) return {}
  const molarKeys = type === 'water'
    ? ['hco3Phenol', 'hco3Methyl', 'co2Free', 'cl', 'totalAlkali', 'ca', 'mg', 'so4', 'co2Corr', 'oh', 'co3', 'nh4']
    : ['hco3Phenol', 'hco3Methyl', 'cl', 'totalAlkali', 'ca', 'mg', 'so4', 'co3']
  const blankKeys = type === 'water'
    ? ['clBlankInit', 'clBlankFinal', 'so4BlankInit', 'so4BlankFinal', 'nh4BlankFinal']
    : ['clBlankInit', 'clBlankFinal', 'so4BlankInit', 'so4BlankFinal']
  const result = {}
  molarKeys.forEach(key => copyDefined(result, previous, key + 'Molar'))
  blankKeys.forEach(key => copyDefined(result, previous, key))
  return result
}

export function waterContent(form) {
  return waterContentState(form).value
}

export function waterContentValidationMessage(form) {
  return waterContentState(form).error
}

export function nh4Content(form) {
  const absorbance = number(form.nh4Absorbance)
  if (absorbance === null) return null
  const blank = blankDiff(form, 'nh4') ?? 0
  return round(divide(add(subtract(absorbance, blank), '0.0034'), '0.3934'), 3)
}

export function nh4Absorbance(form) {
  const content = number(form.nh4Content)
  if (content === null) return null
  const blank = blankDiff(form, 'nh4') ?? 0
  return round(add(subtract(multiply('0.3934', content), '0.0034'), blank), 4)
}

export function processMetrics(type, form, key) {
  if (key === 'nh4') {
    const baseContent = number(form.nh4Content)
    const content = baseContent === null ? null : multiply(baseContent, dilutionFactor(type, form, key))
    const baseMolar = baseContent === null ? null : divide(baseContent, '18.04')
    const molar = baseMolar === null ? null : multiply(baseMolar, dilutionFactor(type, form, key))
    return metric(null, null, blankDiff(form, key), null, molar, content,
      molar === null ? null : multiply(molar, '50.05'))
  }
  const diffA = difference(form, key, 'A')
  const diffB = difference(form, key, 'B')
  const blank = blankDiff(form, key)
  const vAverage = type === 'water' ? waterAverage(form, key) : soilAverage(form, key)
  const baseMolar = baseMolarContent(type, form, key, vAverage)
  const molar = baseMolar === null ? null : multiply(baseMolar, dilutionFactor(type, form, key))
  const content = type === 'water' ? waterContentMgL(form, key, molar) : null
  const hardness = type === 'water' && molar !== null ? multiply(molar, '50.05') : null
  const massMolar = type === 'salt' ? massMolarContent(form, key, molar) : null
  const equivalent = type === 'salt' ? soilEquivalentNumber(key) : null
  return metric(diffA, diffB, blank, vAverage, molar, content, hardness,
    massMolar, massMolar === null || equivalent === null ? null : divide(multiply(massMolar, equivalent), '10000'),
    massMolar === null || equivalent === null ? null : multiply(massMolar, equivalent))
}

export function applyCalculatedFields(type, form) {
  normalizeDilutionFactors(type, form)
  if (type === 'salt') {
    ;['wetSoilBoxWeight', 'drySoilBoxWeight', 'boxWeight'].forEach(key => {
      if (form[key] !== null && form[key] !== undefined && form[key] !== '') {
        form[key] = rounded(form[key], 2)
      }
    })
    if (form.waterContent !== null && form.waterContent !== undefined && form.waterContent !== '') {
      form.waterContent = rounded(form.waterContent, 1)
    }
    const calculatedWaterContent = waterContent(form)
    if (number(form.waterContent) === null && calculatedWaterContent !== null) {
      form.waterContent = calculatedWaterContent
    }
  }
  if (type === 'water') {
    const keys = ['hco3Phenol', 'hco3Methyl', 'co2Free', 'cl', 'totalAlkali', 'ca', 'mg', 'so4', 'co2Corr', 'oh', 'co3', 'nh4']
    keys.forEach(key => {
      const values = processMetrics(type, form, key)
      form[key + 'DiffVAvg'] = values.vAverage
      form[key + 'MolarCalculate'] = values.molar
      form[key + 'EquivCalculate'] = values.content
      form[key + 'HardnessCalculate'] = values.hardness
    })
  } else {
    const resultKeys = [
      ['co3', 'co3'], ['hco3Methyl', 'hco3'], ['cl', 'cl'],
      ['so4', 'so4'], ['ca', 'ca'], ['mg', 'mg']
    ]
    resultKeys.forEach(([key, field]) => {
      const values = processMetrics(type, form, key)
      form[field + 'MmolKg'] = values.massMolar
      form[field + 'Percent'] = values.percent
      form[field + 'MgKg'] = values.mgKg
    })
  }
  return form
}

export function formatNumber(value, digits = 4) {
  const result = number(value)
  if (result === null) return '-'
  const roundedValue = round(result, digits)
  return roundedValue === null ? '-' : String(roundedValue)
}

/** EDTA二钠标定结果换算为单位电荷浓度，保留4位有效数字。 */
export function edtaEquivalentConcentration(value) {
  const concentration = decimal(value)
  if (concentration === null || !math.larger(concentration, math.bignumber(0))) return null
  const converted = math.multiply(concentration, math.bignumber(2))
  return math.format(converted, {
    notation: 'auto',
    precision: 4,
    lowerExp: -12,
    upperExp: 20
  })
}

function waterAverage(form, key) {
  const v1 = rawAverage(form, 'hco3Phenol')
  const v2 = rawAverage(form, 'hco3Methyl')
  if (['hco3Phenol', 'hco3Methyl', 'oh', 'co3'].includes(key)) {
    if (v2 === null) return null
    if (v1 === null || equal(v1, 0)) return key === 'hco3Methyl' ? v2 : null
    if (key === 'hco3Phenol') return add(v1, v2)
    if (key === 'hco3Methyl') return smaller(v1, v2) ? subtract(v2, v1) : 0
    if (key === 'oh') return larger(v1, v2) ? subtract(v1, v2) : 0
    return multiply('2', minimum(v1, v2))
  }
  const raw = rawAverage(form, key)
  if (raw === null) return null
  if (key === 'cl') {
    const blank = blankDiff(form, key)
    return blank === null ? null : subtract(raw, blank)
  }
  if (key === 'so4') {
    const total = waterAverage(form, 'totalAlkali')
    const blank = blankDiff(form, key)
    return total === null || blank === null ? null : subtract(add(total, blank), raw)
  }
  if (key === 'co2Corr') {
    return v2 === null ? null : subtract(raw, v2)
  }
  return raw
}

function soilAverage(form, key) {
  if (key === 'hco3Methyl' || key === 'co3') {
    const v2 = rawAverage(form, 'hco3Methyl')
    if (v2 === null) return null
    const v1 = rawAverage(form, 'hco3Phenol')
    if (v1 === null || equal(v1, 0)) return key === 'hco3Methyl' ? v2 : 0
    return key === 'hco3Methyl'
      ? (smaller(v1, v2) ? subtract(v2, v1) : 0)
      : multiply('2', minimum(v1, v2))
  }
  const raw = rawAverage(form, key)
  if (raw === null) return null
  if (key === 'cl') {
    const blank = blankDiff(form, key)
    return blank === null ? null : subtract(raw, blank)
  }
  if (key === 'so4') {
    const total = soilAverage(form, 'totalAlkali')
    const blank = blankDiff(form, key)
    return total === null || blank === null ? null : subtract(add(total, blank), raw)
  }
  return raw
}

function baseMolarContent(type, form, key, vAverage) {
  if (key === 'mg') {
    const totalAverage = type === 'water'
      ? waterAverage(form, 'totalAlkali')
      : soilAverage(form, 'totalAlkali')
    const caAverage = type === 'water' ? waterAverage(form, 'ca') : soilAverage(form, 'ca')
    const total = baseMolarContent(type, form, 'totalAlkali', totalAverage)
    const ca = baseMolarContent(type, form, 'ca', caAverage)
    return total === null || ca === null ? null : subtract(total, ca)
  }
  if (vAverage === null) return null
  const concentration = number(form[key + 'Molar'])
  return concentration === null ? null : multiply('20', vAverage, concentration)
}

function dilutionKeys(type) {
  return type === 'water' ? WATER_DILUTION_KEYS : SOIL_DILUTION_KEYS
}

function dilutionFactor(type, form, key) {
  if (!dilutionKeys(type).includes(key)) return math.bignumber(1)
  const factor = number(form[key + 'DilutionFactor'])
  return factor !== null && larger(factor, 0) ? factor : math.bignumber(1)
}

function waterContentMgL(form, key, molar) {
  if (molar === null) return null
  const factors = {
    hco3Phenol: 61.02, hco3Methyl: 61.02, co2Free: 44, cl: 35.46,
    totalAlkali: 50.05, ca: 20.04, mg: 12.155, so4: 48.03,
    co2Corr: 22, oh: 17, co3: 30
  }
  return factors[key] === undefined ? null : multiply(molar, factors[key])
}

function massMolarContent(form, key, molar) {
  if (molar === null || !['hco3Methyl', 'cl', 'totalAlkali', 'ca', 'mg', 'so4', 'co3'].includes(key)) return null
  const moisture = number(form.waterContent)
  return moisture === null ? null : multiply('5', add('1', multiply('0.01', moisture)), molar)
}

function soilEquivalentNumber(key) {
  return { hco3Methyl: 61.02, cl: 35.46, totalAlkali: 50.05, ca: 40.08, mg: 24.31, so4: 96.06, co3: 60 }[key] ?? null
}

function rawAverage(form, key) {
  const a = difference(form, key, 'A')
  const b = difference(form, key, 'B')
  return a === null || b === null ? null : divide(add(a, b), '2')
}

function difference(form, key, sample) {
  const initial = number(form[key + 'Init' + sample])
  const terminal = number(form[key + 'Final' + sample])
  return initial === null || terminal === null ? null : subtract(terminal, initial)
}

function blankDiff(form, key) {
  const initial = number(form[key + 'BlankInit'])
  const terminal = number(form[key + 'BlankFinal'])
  return initial === null || terminal === null ? null : subtract(terminal, initial)
}

function metric(diffA, diffB, blank, vAverage, molar, content, hardness,
                massMolar = null, percent = null, mgKg = null) {
  return {
    diffA: rounded(diffA), diffB: rounded(diffB), blank: rounded(blank),
    vAverage: rounded(vAverage), molar: rounded(molar, 6), content: rounded(content, 6),
    hardness: rounded(hardness, 6), massMolar: rounded(massMolar, 6),
    percent: rounded(percent, 8), mgKg: rounded(mgKg, 6)
  }
}

function rounded(value, digits = 4) {
  return value === null || value === undefined ? null : round(value, digits)
}

function round(value, digits) {
  const decimalValue = decimal(value)
  if (decimalValue === null) return null
  return toNumber(math.round(decimalValue, digits))
}

function number(value) {
  return decimal(value)
}

function copyDefined(target, source, key) {
  if (source[key] !== null && source[key] !== undefined && source[key] !== '') target[key] = source[key]
}

function waterContentState(form) {
  const rawValues = [form.wetSoilBoxWeight, form.drySoilBoxWeight, form.boxWeight]
  const filled = rawValues.filter(value => value !== null && value !== undefined && value !== '').length
  if (filled === 0) return { value: null, error: '' }
  if (filled < 3) return { value: null, error: '请完整填写湿土重、干土重和盒重' }

  const wetWithBox = decimal(rawValues[0])
  const dryWithBox = decimal(rawValues[1])
  const box = decimal(rawValues[2])
  if (wetWithBox === null || dryWithBox === null || box === null) {
    return { value: null, error: '请输入有效的称量数据' }
  }

  const wet = math.subtract(wetWithBox, box)
  const dry = math.subtract(dryWithBox, box)
  if (math.smallerEq(dry, math.bignumber(0))) {
    return { value: null, error: '干土重（含盒）必须大于盒重' }
  }
  if (math.smaller(wet, dry)) {
    return { value: null, error: '湿土重（含盒）不能小于干土重（含盒）' }
  }

  const value = math.multiply(
    math.divide(math.subtract(wet, dry), dry),
    math.bignumber(100)
  )
  return { value: round(value, 1), error: '' }
}

function decimal(value) {
  if (value === null || value === undefined || value === '') return null
  try {
    const result = math.isBigNumber(value) ? value : math.bignumber(String(value).trim())
    return result.isFinite() ? result : null
  } catch (error) {
    return null
  }
}

function toNumber(value) {
  const result = math.number(value)
  return Number.isFinite(result) ? result : null
}

function add(...values) {
  return calculateSequential(math.add, values)
}

function subtract(left, right) {
  return calculate(math.subtract, [left, right])
}

function multiply(...values) {
  return calculateSequential(math.multiply, values)
}

function divide(left, right) {
  const divisor = decimal(right)
  if (divisor === null || math.equal(divisor, math.bignumber(0))) return null
  return calculate(math.divide, [left, divisor])
}

function minimum(...values) {
  return calculate(math.min, values)
}

function smaller(left, right) {
  const leftValue = decimal(left)
  const rightValue = decimal(right)
  return leftValue !== null && rightValue !== null && math.smaller(leftValue, rightValue)
}

function larger(left, right) {
  const leftValue = decimal(left)
  const rightValue = decimal(right)
  return leftValue !== null && rightValue !== null && math.larger(leftValue, rightValue)
}

function equal(left, right) {
  const leftValue = decimal(left)
  const rightValue = decimal(right)
  return leftValue !== null && rightValue !== null && math.equal(leftValue, rightValue)
}

function calculate(operation, values) {
  const operands = values.map(decimal)
  if (operands.some(value => value === null)) return null
  try {
    return operation(...operands)
  } catch (error) {
    return null
  }
}

function calculateSequential(operation, values) {
  const operands = values.map(decimal)
  if (operands.length === 0 || operands.some(value => value === null)) return null
  try {
    return operands.slice(1).reduce((result, operand) => operation(result, operand), operands[0])
  } catch (error) {
    return null
  }
}
