# Vendored from https://github.com/arm/meta-remoteproc-runtime (Apache-2.0,
# commit 633c2799c1e4d73190d4b29c2144e1beb2f7ff7b), recipes-containers/
# remoteproc-runtime/remoteproc-runtime.inc. Local changes are marked "balena:".
#
# Why vendored (copied here) instead of adding the upstream layer as a submodule:
# a new layer would have to be added to every bblayers template, including the
# secure-boot one in the meta-balena-hab submodule, which this repo does not
# control. Recipes inside this layer are picked up by every template as they are.
# The release pin and the scoped Go toolchain are edited in place rather than
# layered on with bbappends, and are marked "balena:".

HOMEPAGE = "https://github.com/arm/remoteproc-runtime"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=e0d54384330ad9d555f164ed84dc5c79"

GO_IMPORT = "github.com/arm/remoteproc-runtime"

SRC_URI = "git://github.com/arm/remoteproc-runtime.git;protocol=https;branch=main"

# balena: pinned to a release so builds are reproducible. Upstream uses
# SRCREV = "${AUTOREV}" (follows main), which silently changes the source and the
# Go version it needs. v1.1.2: go.mod "go 1.26.6", vendor/ present, so no module
# download is needed. When bumping, also bump go-binary-remoteproc-native.
SRCREV = "55fd9fed6e815b4f344ca1e283b3027fd046e0d1"
PV = "1.1.2"

# balena: a dedicated toolchain recipe (recipes-devtools/go) instead of
# go-binary-native, which is meta-balena's Go 1.24.x and also bootstraps the OS's
# own go-cross.
DEPENDS = "go-binary-remoteproc-native"

inherit goarch

S = "${WORKDIR}/git"
B = "${WORKDIR}/build"

export GOOS = "${TARGET_GOOS}"
export GOARCH = "${TARGET_GOARCH}"
export GOARM = "${TARGET_GOARM}"
export CGO_ENABLED = "0"
export GOCACHE = "${B}/.cache"
export GOMODCACHE = "${B}/.mod"
# Go module/toolchain cache defaults to read-only, which prevents BitBake
# cleandirs from removing ${B} after an auto-downloaded toolchain.
export GOFLAGS = "-modcacherw"
export GOTMPDIR = "${WORKDIR}/build-tmp"
# balena: never let Go download another toolchain. If go.mod outgrows the
# provided Go the build fails with a clear message instead of a network error.
export GOTOOLCHAIN = "local"

GO_LDFLAGS = "\
    -s -w \
    -X ${GO_IMPORT}/internal/version.Version=${PV} \
    -X ${GO_IMPORT}/internal/version.GitCommit=${SRCREV} \
"

do_configure[noexec] = "1"

INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_SYSROOT_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INSANE_SKIP:${PN} += "ldflags"

COMPATIBLE_HOST = ".*-linux.*"
