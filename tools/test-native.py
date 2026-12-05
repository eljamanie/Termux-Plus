"""Exercise the actual ARM64 Rust/C library without touching installed app sessions."""
import ctypes, errno, fcntl, os, pty, signal, struct
from pathlib import Path
lib = ctypes.CDLL(str(Path(__file__).resolve().parents[1] / 'terminal-emulator/src/main/jniLibs/arm64-v8a/libtermux.so'))
lib.termux_rust_wait.argtypes = [ctypes.c_int, ctypes.POINTER(ctypes.c_int)]
master, slave = pty.openpty()
try:
    assert lib.termux_rust_resize(master, 30, 100, 9, 18) == 0
    assert struct.unpack('HHHH', fcntl.ioctl(master, 0x5413, bytes(8))) == (30, 100, 900, 540)
finally:
    lib.termux_rust_close(master)
    os.close(slave)
try: os.fstat(master)
except OSError as error: assert error.errno == errno.EBADF
else: raise AssertionError('descriptor still open')
for killed in (False, True):
    pid = os.fork()
    if pid == 0:
        if killed: os.kill(os.getpid(), signal.SIGKILL)
        os._exit(42)
    result = ctypes.c_int()
    assert lib.termux_rust_wait(pid, ctypes.byref(result)) == 0
    assert result.value == (-9 if killed else 42)
    assert lib.termux_rust_wait(pid, ctypes.byref(result)) == errno.ECHILD
print('PASS: actual PTY resize, descriptor close, child exit, signal exit, ECHILD')
