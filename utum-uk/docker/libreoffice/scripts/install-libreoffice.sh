#!/usr/bin/env bash
set -euo pipefail
export PATH="/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:${PATH:-}"

LO_BUNDLE_DIR="${LO_BUNDLE_DIR:-/opt/utum-libreoffice/install}"
LO_RUNTIME_DIR="${LO_RUNTIME_DIR:-/opt/libreoffice-runtime}"
LO_RUNTIME_ROOT="${LO_RUNTIME_DIR}/root"
LO_ARCHIVE_DIR="${LO_RUNTIME_DIR}/archives"
LO_HOME_LINK="${LO_HOME_LINK:-${LO_RUNTIME_DIR}/current}"
LO_PROFILE_DIR="${LO_PROFILE_DIR:-/opt/libreoffice-profile}"
LO_FONT_DIR="${LO_FONT_DIR:-/usr/local/share/fonts/utum}"
LO_EXTRA_LIB_DIR="${LO_EXTRA_LIB_DIR:-/opt/utum-libreoffice/libs}"
LO_INSTALL_APT_DEPS="${LO_INSTALL_APT_DEPS:-true}"
LO_INIT_ENABLED="${LO_INIT_ENABLED:-true}"

log() {
  echo "[libreoffice-init] $*" >&2
}

ensure_profile_dir() {
  mkdir -p "${LO_PROFILE_DIR}/user"
}

if [ "${LO_INIT_ENABLED}" != "true" ]; then
  log "skip LibreOffice local initialization because LO_INIT_ENABLED=${LO_INIT_ENABLED}"
  exit 0
fi

install_offline_dependency_debs() {
  local deps_dir="${LO_BUNDLE_DIR}/deps"
  if [ ! -d "${deps_dir}" ]; then
    return 0
  fi

  log "installing offline dependency debs from ${deps_dir}"
  local found=false
  local deb
  for deb in "${deps_dir}"/*.deb; do
    if [ ! -f "${deb}" ]; then
      continue
    fi
    found=true
    dpkg -i "${deb}" || true
  done

  if [ "${found}" = "false" ]; then
    log "no offline dependency debs found in ${deps_dir}"
  fi
}

install_apt_dependencies() {
  if [ "${LO_INSTALL_APT_DEPS}" != "true" ]; then
    log "skip apt dependencies because LO_INSTALL_APT_DEPS=${LO_INSTALL_APT_DEPS}"
    return 0
  fi

  if ! command -v apt-get >/dev/null 2>&1; then
    log "apt-get not found, skip dependency installation"
    return 0
  fi

  log "installing LibreOffice runtime dependencies"
  apt-get update
  DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
    fontconfig \
    libxinerama1 \
    libxrender1 \
    libxt6 \
    libxext6 \
    libsm6 \
    libcups2 \
    libdbus-glib-1-2 \
    libnss3 \
    libxml2 \
    libxslt1.1 \
    libgtk-3-0
  rm -rf /var/lib/apt/lists/*
}

find_soffice() {
  if [ -x "${LO_HOME_LINK}/program/soffice" ]; then
    echo "${LO_HOME_LINK}/program/soffice"
    return 0
  fi

  local candidate
  for candidate in \
    "${LO_RUNTIME_ROOT}"/opt/libreoffice*/program/soffice \
    "${LO_RUNTIME_ROOT}"/usr/lib/libreoffice/program/soffice; do
    if [ -x "${candidate}" ]; then
      echo "${candidate}"
      return 0
    fi
  done

  return 0
}

find_deb_dir() {
  local deb_dir
  for deb_dir in \
    "${LO_BUNDLE_DIR}"/DEBS \
    "${LO_BUNDLE_DIR}"/*/DEBS \
    "${LO_ARCHIVE_DIR}"/DEBS \
    "${LO_ARCHIVE_DIR}"/*/DEBS; do
    if [ -d "${deb_dir}" ]; then
      echo "${deb_dir}"
      return 0
    fi
  done

  local archive
  for archive in \
    "${LO_BUNDLE_DIR}"/LibreOffice*_Linux_x86-64_deb.tar.gz \
    "${LO_BUNDLE_DIR}"/LibreOffice*_Linux_x86-64_deb.tar.xz \
    "${LO_BUNDLE_DIR}"/LibreOffice*_Linux_x86-64_deb.tgz; do
    if [ ! -f "${archive}" ]; then
      continue
    fi

    mkdir -p "${LO_ARCHIVE_DIR}"
    log "extracting LibreOffice archive ${archive} to ${LO_ARCHIVE_DIR}"
    tar -xf "${archive}" -C "${LO_ARCHIVE_DIR}"

    for deb_dir in "${LO_ARCHIVE_DIR}"/DEBS "${LO_ARCHIVE_DIR}"/*/DEBS; do
      if [ -d "${deb_dir}" ]; then
        echo "${deb_dir}"
        return 0
      fi
    done
  done

  return 0
}

extract_deb_file() {
  local deb_file="$1"
  local target_dir="$2"

  if command -v dpkg-deb >/dev/null 2>&1; then
    dpkg-deb -x "${deb_file}" "${target_dir}"
    return 0
  fi

  local ar_command=""
  if command -v ar >/dev/null 2>&1; then
    ar_command="ar"
  elif command -v busybox >/dev/null 2>&1 && busybox ar --help >/dev/null 2>&1; then
    ar_command="busybox ar"
  fi

  if [ -z "${ar_command}" ]; then
    log "dpkg-deb/ar not found, cannot extract deb: ${deb_file}"
    log "please extract LibreOffice debs on the host into /home/application/docker_libreoffice/runtime/root, or use an image/container that contains dpkg-deb or ar"
    exit 1
  fi

  local tmp_dir="${LO_RUNTIME_DIR}/deb-tmp"
  rm -rf "${tmp_dir}"
  mkdir -p "${tmp_dir}"

  (
    cd "${tmp_dir}"
    ${ar_command} x "${deb_file}"
  )

  local data_archive=""
  local candidate
  for candidate in "${tmp_dir}"/data.tar "${tmp_dir}"/data.tar.gz "${tmp_dir}"/data.tar.xz "${tmp_dir}"/data.tar.zst "${tmp_dir}"/data.tar.bz2; do
    if [ -f "${candidate}" ]; then
      data_archive="${candidate}"
      break
    fi
  done

  if [ -z "${data_archive}" ]; then
    log "data archive not found in deb: ${deb_file}"
    rm -rf "${tmp_dir}"
    exit 1
  fi

  if [[ "${data_archive}" == *.xz ]] && ! command -v xz >/dev/null 2>&1; then
    log "xz not found, cannot extract ${data_archive}"
    log "please pre-extract LibreOffice on the host into /home/application/docker_libreoffice/runtime/root"
    rm -rf "${tmp_dir}"
    exit 1
  fi

  tar -xf "${data_archive}" -C "${target_dir}"
  rm -rf "${tmp_dir}"
}

extract_libreoffice() {
  local soffice
  soffice="$(find_soffice)"
  if [ -n "${soffice}" ] && [ -x "${soffice}" ]; then
    log "LibreOffice already exists: ${soffice}"
    return 0
  fi

  local deb_dir
  deb_dir="$(find_deb_dir)"
  if [ -z "${deb_dir}" ]; then
    log "LibreOffice package DEBS directory not found under ${LO_BUNDLE_DIR}"
    log "please put LibreOffice_26.2.4_Linux_x86-64_deb.tar.gz or LibreOffice_*_Linux_x86-64_deb/DEBS/*.deb into the mounted install directory"
    exit 1
  fi

  mkdir -p "${LO_RUNTIME_ROOT}"
  log "extracting LibreOffice debs from ${deb_dir} to ${LO_RUNTIME_ROOT}"
  for deb in "${deb_dir}"/*.deb; do
    if [ ! -f "${deb}" ]; then
      continue
    fi
    extract_deb_file "${deb}" "${LO_RUNTIME_ROOT}"
  done

  soffice="$(find_soffice)"
  if [ -z "${soffice}" ] || [ ! -x "${soffice}" ]; then
    log "soffice not found after extraction"
    exit 1
  fi
}

link_office_home() {
  local soffice
  soffice="$(find_soffice)"
  if [ -z "${soffice}" ] || [ ! -x "${soffice}" ]; then
    log "soffice not found, cannot link office home"
    exit 1
  fi

  local office_home
  office_home="$(cd -P "$(dirname "${soffice}")/.." && pwd)"
  local link_parent
  local link_name
  link_parent="$(dirname "${LO_HOME_LINK}")"
  link_name="$(basename "${LO_HOME_LINK}")"
  if [ "${office_home}" = "${LO_HOME_LINK}" ]; then
    if [ -x "${LO_HOME_LINK}/program/soffice" ]; then
      log "office home already available: ${LO_HOME_LINK}"
      return 0
    fi
    log "office home resolved to itself but soffice is unavailable: ${LO_HOME_LINK}"
    exit 1
  fi

  mkdir -p "${link_parent}"
  rm -f "${LO_HOME_LINK}"
  (
    cd "${link_parent}"
    ln -sfn "${office_home}" "${link_name}"
  )
  log "office home linked: ${LO_HOME_LINK} -> ${office_home}"
}

refresh_font_cache() {
  if command -v fc-cache >/dev/null 2>&1; then
    if [ -d "${LO_FONT_DIR}" ]; then
      log "refreshing font cache: ${LO_FONT_DIR}"
      fc-cache -f "${LO_FONT_DIR}" || true
    else
      fc-cache -f || true
    fi
  fi
}

verify_libreoffice() {
  local soffice="${LO_HOME_LINK}/program/soffice"
  if [ ! -x "${soffice}" ]; then
    log "LibreOffice executable not found: ${soffice}"
    exit 1
  fi

  log "verifying LibreOffice"
  if [ -d "${LO_EXTRA_LIB_DIR}" ]; then
    export LD_LIBRARY_PATH="${LO_EXTRA_LIB_DIR}:${LO_HOME_LINK}/program:${LD_LIBRARY_PATH:-}"
  fi
  if command -v ldd >/dev/null 2>&1; then
    ldd "${LO_HOME_LINK}/program/oosplash" 2>/dev/null | grep "not found" >&2 || true
  fi
  "${soffice}" --headless --nologo --nodefault --nofirststartwizard --version
}

ensure_profile_dir
install_offline_dependency_debs
install_apt_dependencies
extract_libreoffice
link_office_home
refresh_font_cache
verify_libreoffice
