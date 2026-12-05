//! Allocation-free PTY operations called by the existing Java JNI bridge.
//! Process creation remains in C; no Rust runtime executes between fork and exec.
#![cfg_attr(not(test), no_std)]
use core::ffi::{c_int, c_ulong};

#[cfg(not(test))]
#[panic_handler]
fn panic(_: &core::panic::PanicInfo) -> ! { unsafe { abort() } }

extern "C" {
    fn ioctl(fd: c_int, request: c_ulong, ...) -> c_int;
    fn waitpid(pid: c_int, status: *mut c_int, options: c_int) -> c_int;
    fn close(fd: c_int) -> c_int;
    fn __errno() -> *mut c_int;
    #[cfg(not(test))] fn abort() -> !;
}

#[repr(C)]
#[derive(Debug, PartialEq)]
struct WindowSize { rows: u16, cols: u16, width: u16, height: u16 }
fn window(rows: i32, cols: i32, cw: i32, ch: i32) -> WindowSize {
    // Preserve the existing unsigned-short ABI, including wrapping pixel dimensions.
    WindowSize { rows: rows as u16, cols: cols as u16,
        width: cols.wrapping_mul(cw) as u16, height: rows.wrapping_mul(ch) as u16 }
}

#[no_mangle]
pub unsafe extern "C" fn termux_rust_resize(fd: i32, rows: i32, cols: i32, cw: i32, ch: i32) -> i32 {
    let size = window(rows, cols, cw, ch);
    ioctl(fd, 0x5414, &size as *const WindowSize) // TIOCSWINSZ on supported Android ABIs.
}

fn exit_status(status: i32) -> i32 {
    let signal = status & 0x7f;
    if signal == 0 { (status >> 8) & 0xff }
    else if signal != 0x7f { -signal }
    else { 0 }
}

/// Writes the result only after a successful wait. Returns errno on failure.
#[no_mangle]
pub unsafe extern "C" fn termux_rust_wait(pid: i32, result: *mut i32) -> i32 {
    if pid <= 0 || result.is_null() { return 22; } // EINVAL
    let mut status = 0;
    loop {
        if waitpid(pid, &mut status, 0) >= 0 {
            *result = exit_status(status);
            return 0;
        }
        let error = *__errno();
        if error != 4 { return error; } // Retry EINTR.
    }
}

#[no_mangle]
pub unsafe extern "C" fn termux_rust_close(fd: i32) {
    // Never retry close: the descriptor may already have been reused by another thread.
    close(fd);
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test] fn shell_exit_and_signal() {
        assert_eq!(exit_status(0), 0);
        assert_eq!(exit_status(42 << 8), 42);
        assert_eq!(exit_status(9), -9);
        assert_eq!(exit_status(11 | 0x80), -11);
    }
    #[test] fn dimensions_preserve_abi_without_overflow_panics() {
        assert_eq!(window(24, 80, 8, 16), WindowSize { rows:24, cols:80, width:640, height:384 });
        let _ = window(i32::MAX, i32::MAX, i32::MAX, i32::MAX);
    }
    #[test] fn invalid_pid_cannot_wait_for_unrelated_child() {
        let mut result = 123;
        assert_eq!(unsafe { termux_rust_wait(-1, &mut result) }, 22);
        assert_eq!(result, 123);
    }
}
