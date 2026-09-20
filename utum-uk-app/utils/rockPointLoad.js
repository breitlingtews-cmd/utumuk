import * as math from 'mathjs'

const bn = value => math.bignumber(String(value))

export function createRockPointLoadPoints(points = []) {
  const pointMap = new Map(points.map(point => [Number(point.pointNo), point]))
  return Array.from({ length: 9 }, (_, index) => ({
    ...(pointMap.get(index + 1) || {}),
    pointNo: index + 1
  }))
}

export function calculateRockPointLoad(point) {
  const height = positive(point?.failureHeight)
  const width = positive(point?.failureWidth)
  const load = positive(point?.failureLoad)
  if (!height || !width || !load) return emptyResult()

  try {
    const de = math.sqrt(math.divide(math.multiply(bn(4), height, width), bn(math.pi)))
    const uncorrectedStrength = math.divide(math.multiply(load, bn(1000)), math.pow(de, bn(2)))
    const pointLoadIndex = math.multiply(
      math.pow(math.divide(de, bn(50)), bn('0.4')),
      uncorrectedStrength
    )
    const uniaxialStrength = math.multiply(bn('22.82'), math.pow(pointLoadIndex, bn('0.75')))
    return {
      de: decimal(de),
      uncorrectedStrength: decimal(uncorrectedStrength),
      pointLoadIndex: decimal(pointLoadIndex),
      uniaxialStrength: decimal(uniaxialStrength)
    }
  } catch (error) {
    return emptyResult()
  }
}

export function isRockPointComplete(point) {
  return Boolean(positive(point?.failureHeight) && positive(point?.failureWidth) && positive(point?.failureLoad))
}

export function formatRockPointValue(value) {
  if (value === null || value === undefined || value === '') return '-'
  try {
    return decimal(bn(value))
  } catch (error) {
    return '-'
  }
}

function positive(value) {
  if (value === null || value === undefined || value === '') return null
  try {
    const result = bn(value)
    return math.larger(result, 0) ? result : null
  } catch (error) {
    return null
  }
}

function decimal(value) {
  const fixed = math.format(math.round(value, 4), { notation: 'fixed', precision: 4 })
  return fixed.replace(/\.0+$/, '').replace(/(\.\d*?)0+$/, '$1')
}

function emptyResult() {
  return { de: null, uncorrectedStrength: null, pointLoadIndex: null, uniaxialStrength: null }
}
