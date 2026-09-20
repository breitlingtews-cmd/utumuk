FROM docker.1ms.run/eclipse-temurin:17-jdk-jammy

ARG LIBREOFFICE_PACKAGE=LibreOffice_26.2.4_Linux_x86-64_deb.tar.gz
ARG APT_MIRROR=http://mirrors.aliyun.com/ubuntu/

ENV TZ=Asia/Shanghai \
    LANG=C.UTF-8 \
    LC_ALL=C.UTF-8 \
    SAL_USE_VCLPLUGIN=svp \
    OFFICE_PDF_MANAGER_TYPE=local \
    OFFICE_PDF_OFFICE_HOME=/opt/libreoffice \
    OFFICE_PDF_TEMPLATE_PROFILE_DIR=/opt/libreoffice-profile \
    HOME=/tmp

WORKDIR /app

RUN set -eux; \
    if command -v apt-get >/dev/null 2>&1; then \
        . /etc/os-release; \
        cp /etc/apt/sources.list /etc/apt/sources.list.bak; \
        printf 'deb %s %s main restricted universe multiverse\n' "${APT_MIRROR}" "${VERSION_CODENAME}" > /etc/apt/sources.list; \
        printf 'deb %s %s-updates main restricted universe multiverse\n' "${APT_MIRROR}" "${VERSION_CODENAME}" >> /etc/apt/sources.list; \
        printf 'deb %s %s-backports main restricted universe multiverse\n' "${APT_MIRROR}" "${VERSION_CODENAME}" >> /etc/apt/sources.list; \
        printf 'deb %s %s-security main restricted universe multiverse\n' "${APT_MIRROR}" "${VERSION_CODENAME}" >> /etc/apt/sources.list; \
        apt-get update; \
        DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
            bash binutils bzip2 ca-certificates findutils fontconfig gzip procps tar tzdata xz-utils \
            libatk-bridge2.0-0 libatk1.0-0 libatspi2.0-0 libcairo2 libcups2 libdbus-1-3 \
            libdbus-glib-1-2 libfontconfig1 libfreetype6 libglib2.0-0 libgtk-3-0 libice6 \
            libkrb5-3 libnss3 libnspr4 libpango-1.0-0 libpangocairo-1.0-0 libsm6 libx11-6 \
            libx11-xcb1 libxau6 libxcb1 libxcomposite1 libxdamage1 libxdmcp6 libxext6 libxfixes3 \
            libxinerama1 libxkbcommon0 libxml2 libxrandr2 libxrender1 libxslt1.1 libxt6; \
        rm -rf /var/lib/apt/lists/*; \
    elif command -v microdnf >/dev/null 2>&1; then \
        microdnf install -y \
            bash binutils bzip2 ca-certificates findutils fontconfig gzip procps-ng tar tzdata xz \
            atk at-spi2-atk at-spi2-core cairo cups-libs dbus-glib dbus-libs fontconfig freetype \
            glib2 gtk3 krb5-libs libICE libSM libX11 libXau libXcomposite libXdamage libXdmcp \
            libX11-xcb libXext libXfixes libXinerama libXrandr libXrender libXt libxcb libxkbcommon libxml2 \
            libxslt nspr nss pango; \
        microdnf clean all; \
    elif command -v dnf >/dev/null 2>&1; then \
        dnf install -y \
            bash binutils bzip2 ca-certificates findutils fontconfig gzip procps-ng tar tzdata xz \
            atk at-spi2-atk at-spi2-core cairo cups-libs dbus-glib dbus-libs fontconfig freetype \
            glib2 gtk3 krb5-libs libICE libSM libX11 libXau libXcomposite libXdamage libXdmcp \
            libX11-xcb libXext libXfixes libXinerama libXrandr libXrender libXt libxcb libxkbcommon libxml2 \
            libxslt nspr nss pango; \
        dnf clean all; \
    elif command -v yum >/dev/null 2>&1; then \
        yum install -y \
            bash binutils bzip2 ca-certificates findutils fontconfig gzip procps-ng tar tzdata xz \
            atk at-spi2-atk at-spi2-core cairo cups-libs dbus-glib dbus-libs fontconfig freetype \
            glib2 gtk3 krb5-libs libICE libSM libX11 libXau libXcomposite libXdamage libXdmcp \
            libX11-xcb libXext libXfixes libXinerama libXrandr libXrender libXt libxcb libxkbcommon libxml2 \
            libxslt nspr nss pango; \
        yum clean all; \
    else \
        echo "No supported package manager found. Expected apt-get, microdnf, dnf, or yum." >&2; \
        exit 1; \
    fi

COPY ${LIBREOFFICE_PACKAGE} /tmp/libreoffice.tar.gz

RUN set -eux; \
    mkdir -p /tmp/libreoffice-install; \
    tar -xf /tmp/libreoffice.tar.gz -C /tmp/libreoffice-install; \
    for deb in /tmp/libreoffice-install/*/DEBS/*.deb; do \
        [ -f "${deb}" ] || continue; \
        tmp_dir="$(mktemp -d)"; \
        (cd "${tmp_dir}" && ar x "${deb}"); \
        data_archive="$(ls "${tmp_dir}"/data.tar* | head -n 1)"; \
        tar -xf "${data_archive}" -C /; \
        rm -rf "${tmp_dir}"; \
    done; \
    office_home="$(find /opt -maxdepth 1 -type d -name 'libreoffice*' | sort | tail -n 1)"; \
    test -n "${office_home}"; \
    ln -sfn "${office_home}" /opt/libreoffice; \
    ldd /opt/libreoffice/program/soffice.bin | grep 'not found' && exit 1 || true; \
    /opt/libreoffice/program/soffice --headless --nologo --nodefault --nofirststartwizard --version; \
    rm -rf /tmp/libreoffice.tar.gz /tmp/libreoffice-install

COPY fonts/ /usr/local/share/fonts/utum/
RUN set -eux; \
    fc-cache -f /usr/local/share/fonts/utum

COPY config/ /opt/libreoffice-profile/

COPY scripts/docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh

RUN set -eux; \
    mkdir -p /opt/libreoffice-profile/user /home/utum/uploadPath; \
    chmod +x /usr/local/bin/docker-entrypoint.sh; \
    chmod -R 0777 /opt/libreoffice-profile /home/utum/uploadPath

ENTRYPOINT ["docker-entrypoint.sh"]
CMD ["java", "-jar", "/app/utum-admin.jar"]
