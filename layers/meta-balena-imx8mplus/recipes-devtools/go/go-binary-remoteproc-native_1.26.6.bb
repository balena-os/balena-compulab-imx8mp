# Go toolchain used only by the remoteproc-runtime recipes.
#
# remoteproc-runtime's go.mod needs a newer Go than the 1.24.x that meta-balena
# ships. This is a second, separately named copy of meta-balena's
# go-binary-native recipe (meta-balena-common/recipes-devtools/go/
# go-binary-native_1.24.6.bb) at a newer version.
#
# It is deliberately NOT a go-binary-native bbappend or version bump: that recipe
# bootstraps go-cross, so changing it would change the Go that compiles the whole
# OS. Here the name is different and PROVIDES is not set, so go-native still
# resolves to meta-balena's recipe and only recipes that DEPEND on
# go-binary-remoteproc-native see this toolchain.
#
# Keep PV equal to the "go" directive in go.mod at the SRCREV pinned in
# recipes-containers/remoteproc-runtime/remoteproc-runtime.inc.

SUMMARY = "Go programming language compiler (upstream binary, for remoteproc-runtime only)"
HOMEPAGE = "http://golang.org/"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=7998cb338f82d15c0eff93b7004d272a"

# Checksums available at https://go.dev/dl/
# go_linux_ppc64le is deliberately absent: a ppc64le build host fails the fetch
# instead of building with an unverified toolchain.
SRC_URI = "https://dl.google.com/go/go${PV}.${BUILD_GOOS}-${BUILD_GOARCH}.tar.gz;name=go_${BUILD_GOTUPLE}"
SRC_URI[go_linux_amd64.sha256sum] = "708effb774be8237570d0add163225abbdfaf4fca28b2611df167beba4feef89"
SRC_URI[go_linux_arm64.sha256sum] = "d0507e9e9d7fe012aae570108cbd76c15de879e17130ab8cb90d4d7445cb1f2e"

UPSTREAM_CHECK_URI = "https://golang.org/dl/"
UPSTREAM_CHECK_REGEX = "go(?P<pver>\d+(\.\d+)+)\.linux"

CVE_PRODUCT = "golang:go"

S = "${UNPACKDIR}/go"

inherit goarch native

do_compile() {
    :
}

make_wrapper() {
	rm -f ${D}${bindir}/$1
	cat <<END >${D}${bindir}/$1
#!/bin/bash
here=\`dirname \$0\`
export GOROOT="${GOROOT:-\`readlink -f \$here/../lib/go\`}"
\$here/../lib/go/bin/$1 "\$@"
END
	chmod +x ${D}${bindir}/$1
}

do_install() {
    find ${S} -depth -type d -name testdata -exec rm -rf {} +

	install -d ${D}${bindir} ${D}${libdir}/go
	cp --preserve=mode,timestamps -R ${S}/ ${D}${libdir}/

	for f in ${S}/bin/*
	do
	  	make_wrapper `basename $f`
	done
}
