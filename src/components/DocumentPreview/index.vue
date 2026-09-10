<template>
  <span ref="host" hidden />
</template>

<script setup>
import { onBeforeUnmount, ref } from 'vue'
import '@ranui/preview'
import { getConfigKey } from '@/api/manage/system/config'

const host = ref(null)
const mimeTypes = {
  pdf: 'application/pdf',
  xls: 'application/vnd.ms-excel',
  xlsx: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
}
let active = null
let configPromise = null
let disposed = false

function documentServer() {
  if (!configPromise) {
    configPromise = getConfigKey('sys.document.server').then(response => {
      const value = response.msg?.trim()
      if (!value) throw new Error('\u672a\u914d\u7f6e\u6587\u6863\u9884\u89c8\u670d\u52a1 sys.document.server')
      const url = new URL(value, window.location.origin)
      if (!['http:', 'https:'].includes(url.protocol)) {
        throw new Error('\u6587\u6863\u9884\u89c8\u670d\u52a1\u5730\u5740\u65e0\u6548')
      }
      return url.href
    }).catch(error => {
      configPromise = null
      throw error
    })
  }
  return configPromise
}

function destroyPdf(pdf) {
  if (typeof pdf?.destroy === 'function') Promise.resolve().then(() => pdf.destroy()).catch(() => {})
}

function release(session) {
  clearTimeout(session.timer)
  session.removeFrameListeners?.()
  session.stopPdfObservation?.()
  document.removeEventListener('keydown', session.onKeydown, true)
  destroyPdf(session.pdf)
  const element = session.element
  if (element) {
    // The alpha component removes its PDF container without checking ownership.
    if (!element.previewContext?.contains(element.previewContextPdf)) element.previewContextPdf = null
    try {
      session.nativeClose?.()
    } catch (error) {
      console.warn('Document preview cleanup failed:', error)
    } finally {
      if (element.preview?.parentNode !== document.body) element.preview = null
      element.remove()
      session.mask?.remove()
    }
  }
  if (session.previousFocus?.isConnected) session.previousFocus.focus({ preventScroll: true })
}

function close() {
  const session = active
  if (!session) return
  active = null
  session.resolve(false)
  release(session)
}

function fail(session, error) {
  if (active !== session) return
  active = null
  session.reject(error instanceof Error ? error : new Error('\u6587\u4ef6\u9884\u89c8\u5931\u8d25'))
  release(session)
}

function loaded(session) {
  if (active !== session) return
  session.element._loadingElement?.remove()
  clearTimeout(session.timer)
  session.resolve(true)
}

function observePdf(session) {
  const pdf = session.pdf
  const container = session.element.previewContextPdf
  if (!Number.isInteger(pdf?.numPages) || pdf.numPages < 1 || !container) {
    throw new Error('\u6587\u4ef6\u9884\u89c8\u5931\u8d25')
  }
  // This alpha version renders page 1, then pages 1..N. Remove only its second canvas.
  const expectedRenders = pdf.numPages + 1
  let canvasCount = 0
  let completedRenders = 0
  const finish = () => {
    if (active === session && canvasCount >= expectedRenders && completedRenders >= expectedRenders) {
      session.stopPdfObservation()
      loaded(session)
    }
  }
  const observer = new MutationObserver(records => {
    for (const record of records) {
      for (const node of record.addedNodes) {
        if (node.nodeName !== 'CANVAS') continue
        if (++canvasCount === 2) node.remove()
      }
    }
    finish()
  })
  observer.observe(container, { childList: true })

  const originalGetPage = pdf.getPage
  const pageRenderMethods = new Map()
  session.stopPdfObservation = () => {
    observer.disconnect()
    pdf.getPage = originalGetPage
    for (const [page, render] of pageRenderMethods) page.render = render
    pageRenderMethods.clear()
    session.stopPdfObservation = null
  }
  // Observe native RenderTask promises without changing their arguments or drawing pages.
  pdf.getPage = function (...args) {
    return originalGetPage.apply(this, args).then(page => {
      if (active !== session || pageRenderMethods.has(page)) return page
      const originalRender = page.render
      pageRenderMethods.set(page, originalRender)
      page.render = function (...renderArgs) {
        const task = originalRender.apply(this, renderArgs)
        task.promise.then(() => {
          completedRenders++
          finish()
        }, error => fail(session, error))
        return task
      }
      return page
    })
  }
}

async function initialize(session, file) {
  const [baseUrl] = await Promise.all([documentServer(), customElements.whenDefined('r-preview')])
  if (active !== session || disposed) return

  // Set baseUrl before connecting: connectedCallback immediately creates the Office iframe.
  const element = document.createElement('r-preview')
  session.element = element
  session.nativeClose = element.closePreview
  element.setAttribute('baseUrl', baseUrl)
  element.setAttribute('closeable', 'true')
  element.setAttribute('label', file.name)
  element.closePreview = close
  element.onError = error => fail(session, error)
  element.onLoad = result => {
    if (active !== session) {
      destroyPdf(result?.data)
      return
    }
    session.pdf = result?.data
    if (file.type === mimeTypes.pdf) {
      try {
        observePdf(session)
      } catch (error) {
        fail(session, error)
      }
    } else {
      loaded(session)
    }
  }
  host.value.appendChild(element)

  const mask = element.preview
  if (!mask || !element.previewContext || !element.previewIframe) {
    throw new Error('\u6587\u6863\u9884\u89c8\u7ec4\u4ef6\u521d\u59cb\u5316\u5931\u8d25')
  }
  session.mask = mask
  // Keep the same native full-screen layout as the process-data page.
  mask.style.setProperty('z-index', '99999', 'important')
  mask.setAttribute('aria-label', file.name)
  mask.style.display = 'block'
  if (element._loadingText) element._loadingText.textContent = '\u6b63\u5728\u52a0\u8f7d\u6587\u4ef6...'
  const closeButton = mask.querySelector('.r-preview-options-close')
  if (closeButton) {
    closeButton.setAttribute('role', 'button')
    closeButton.setAttribute('tabindex', '0')
    closeButton.setAttribute('aria-label', '\u5173\u95ed\u9884\u89c8')
    closeButton.setAttribute('title', '\u5173\u95ed\u9884\u89c8')
    closeButton.addEventListener('keydown', event => {
      if (event.key === 'Enter' || event.key === ' ') {
        event.preventDefault()
        close()
      }
    })
  }
  session.onKeydown = event => {
    if (event.key === 'Escape') {
      event.preventDefault()
      event.stopImmediatePropagation()
      close()
    }
  }
  document.addEventListener('keydown', session.onKeydown, true)

  const iframe = element.previewIframe
  iframe.setAttribute('title', file.name)
  iframe.setAttribute('sandbox', 'allow-scripts allow-same-origin allow-forms allow-popups allow-modals allow-downloads')
  const render = () => {
    session.removeFrameListeners?.()
    if (active === session) element.handleFile(file).catch(error => fail(session, error))
  }
  if (file.type === mimeTypes.pdf) {
    render()
  } else {
    const frameError = () => fail(session, new Error('\u6587\u6863\u9884\u89c8\u670d\u52a1\u52a0\u8f7d\u5931\u8d25'))
    iframe.addEventListener('load', render, { once: true })
    iframe.addEventListener('error', frameError, { once: true })
    session.removeFrameListeners = () => {
      iframe.removeEventListener('load', render)
      iframe.removeEventListener('error', frameError)
    }
  }
}

async function open(file) {
  close()
  if (disposed) return false
  if (!(file instanceof File) || !file.size) throw new Error('\u6682\u65e0\u53ef\u9884\u89c8\u6587\u4ef6')
  const extension = file.name.split('.').pop().toLowerCase()
  const type = mimeTypes[extension]
  if (!type) throw new Error('\u4ec5\u652f\u6301 Excel \u548c PDF \u6587\u4ef6\u9884\u89c8')
  const normalizedFile = new File([file], file.name, { type, lastModified: file.lastModified })
  return new Promise((resolve, reject) => {
    const session = { resolve, reject, previousFocus: document.activeElement }
    active = session
    // handleFile does not await its renderer, and some alpha PDF errors are swallowed.
    session.timer = setTimeout(() => fail(session, new Error('\u6587\u4ef6\u9884\u89c8\u8d85\u65f6\uff0c\u8bf7\u68c0\u67e5\u6587\u6863\u670d\u52a1\u540e\u91cd\u8bd5')), 60000)
    initialize(session, normalizedFile).catch(error => fail(session, error))
  })
}

onBeforeUnmount(() => {
  disposed = true
  close()
})

defineExpose({ open, close })
</script>
