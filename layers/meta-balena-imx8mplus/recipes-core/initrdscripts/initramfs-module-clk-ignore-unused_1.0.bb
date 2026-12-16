SUMMARY = "Pass clk_ignore_unused on to the stage-2 kernel"
DESCRIPTION = "The balena bootloader removes clk_ignore_unused before kexec. The Cortex-M7 support needs it in the running kernel, so forward it through KEXEC_EXTRA_ARGS."
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${BALENA_COREBASE}/COPYING.Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"
RDEPENDS:${PN} = " \
    initramfs-framework-base \
"

inherit allarch

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
SRC_URI = "file://clk_ignore_unused"

# Must run before 92-kexec, which reads KEXEC_EXTRA_ARGS. 81-extrafw sets the
# firmware path the same way.
do_install() {
    install -d ${D}/init.d
    install -m 0755 ${UNPACKDIR}/clk_ignore_unused ${D}/init.d/82-clk_ignore_unused
}

FILES:${PN} = "/init.d/82-clk_ignore_unused"

COMPATIBLE_MACHINE = "(iot-gate-imx8plus|iot-gate-imx8plus-d1d8|iot-gate-imx8plus-sb)"
