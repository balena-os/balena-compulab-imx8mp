# Vendored unchanged from https://github.com/arm/meta-remoteproc-runtime (Apache-2.0,
# commit 633c2799c1e4d73190d4b29c2144e1beb2f7ff7b). See remoteproc-runtime.inc.

SUMMARY = "Containerd shim for remoteproc-runtime"
DESCRIPTION = "Containerd shim that exposes remoteproc-runtime as \
io.containerd.remoteproc.v1 for Docker and K3s integration."

require remoteproc-runtime.inc

do_compile() {
    cd ${S}
    go build -trimpath -ldflags="${GO_LDFLAGS}" -o ${B}/containerd-shim-remoteproc-v1 ./cmd/containerd-shim-remoteproc-v1
}
do_compile[dirs] = "${B} ${WORKDIR}/build-tmp"
do_compile[cleandirs] = "${B} ${WORKDIR}/build-tmp"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${B}/containerd-shim-remoteproc-v1 ${D}${bindir}/
}

FILES:${PN} = "${bindir}/containerd-shim-remoteproc-v1"

RDEPENDS:${PN} = "remoteproc-runtime virtual-containerd"
