# Vendored unchanged from https://github.com/arm/meta-remoteproc-runtime (Apache-2.0,
# commit 633c2799c1e4d73190d4b29c2144e1beb2f7ff7b). See remoteproc-runtime.inc.

SUMMARY = "OCI container runtime for deploying firmware via Linux remoteproc"
DESCRIPTION = "An OCI-compliant container runtime that deploys firmware to \
auxiliary processors using the Linux remoteproc framework. Enables deploying \
firmware to embedded co-processors using standard container tools."

require remoteproc-runtime.inc

do_compile() {
    cd ${S}
    go build -trimpath -ldflags="${GO_LDFLAGS}" -o ${B}/remoteproc-runtime ./cmd/remoteproc-runtime
}
do_compile[dirs] = "${B} ${WORKDIR}/build-tmp"
do_compile[cleandirs] = "${B} ${WORKDIR}/build-tmp"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/remoteproc-runtime ${D}${bindir}/
}

FILES:${PN} = "${bindir}/remoteproc-runtime"

RRECOMMENDS:${PN} = "kernel-module-remoteproc"
