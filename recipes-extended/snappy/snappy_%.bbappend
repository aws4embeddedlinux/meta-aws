# snappy 1.3.1 enables its RISC-V vector (RVV) code whenever its CMake check compiles,
# which also succeeds on targets without the "v" extension; the build then fails with
# "requires the 'v' ISA extension". Disable RVV unless the tune has it.
# snappy is needed by aws-iot-fleetwise-edge. Remove once fixed in snappy/meta-oe.
# nooelint: oelint.vars.noncoreoverride
EXTRA_OECMAKE:append:riscv64 = " ${@bb.utils.contains('TUNE_FEATURES', 'v', '', '-DSNAPPY_RVV_1=0 -DSNAPPY_RVV_0_7=0', d)}"
