#!/usr/bin/env bash
set -euo pipefail

export PATH="/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:${PATH:-}"
export SAL_USE_VCLPLUGIN="${SAL_USE_VCLPLUGIN:-svp}"
export OFFICE_PDF_MANAGER_TYPE="${OFFICE_PDF_MANAGER_TYPE:-local}"
export OFFICE_PDF_OFFICE_HOME="${OFFICE_PDF_OFFICE_HOME:-/opt/libreoffice}"
export OFFICE_PDF_TEMPLATE_PROFILE_DIR="${OFFICE_PDF_TEMPLATE_PROFILE_DIR:-/opt/libreoffice-profile}"

if [ ! -x "${OFFICE_PDF_OFFICE_HOME}/program/soffice" ]; then
  echo "[libreoffice-runtime] soffice not found: ${OFFICE_PDF_OFFICE_HOME}/program/soffice" >&2
  exit 1
fi

mkdir -p "${OFFICE_PDF_TEMPLATE_PROFILE_DIR}/user"
fc-cache -f /usr/local/share/fonts/utum >/dev/null 2>&1 || true

echo "[libreoffice-runtime] $(${OFFICE_PDF_OFFICE_HOME}/program/soffice --headless --nologo --nodefault --nofirststartwizard --version)" >&2

exec "$@"
