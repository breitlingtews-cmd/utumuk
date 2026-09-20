export function decodeBoreholeCode(value?: string | string[] | null) {
  const rawValue = Array.isArray(value) ? value[0] : value
  if (rawValue === undefined || rawValue === null) {
    return ''
  }

  try {
    return decodeURIComponent(String(rawValue))
  } catch (e) {
    return String(rawValue)
  }
}

export function formatBoreholeTitle(title: string, boreholeCode?: string | string[] | null) {
  const code = decodeBoreholeCode(boreholeCode).trim()
  return code ? `${code} ${title}` : title
}

export function appendBoreholeCode(url: string, boreholeCode?: string | string[] | null) {
  const code = decodeBoreholeCode(boreholeCode).trim()
  if (!code) {
    return url
  }

  const separator = url.includes('?') ? '&' : '?'
  return `${url}${separator}boreholeCode=${encodeURIComponent(code)}`
}
