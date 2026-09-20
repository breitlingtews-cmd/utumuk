let editContext = null

export function setProcessDataEditContext(context) {
  editContext = context ? {
    ...context,
    samples: Array.isArray(context.samples) ? context.samples.map(item => ({ ...item })) : []
  } : null
}

export function getProcessDataEditContext() {
  return editContext
}
