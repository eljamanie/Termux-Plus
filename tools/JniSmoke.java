package com.termux.terminal;
public class JniSmoke {
    public static void main(String[] args) throws Exception {
        int[] pid = new int[1];
        int fd = JNI.createSubprocess("/system/bin/sh", "/", new String[]{"sh", "-c", "printf rust-jni-ok; exit 42"}, new String[]{"PATH=/system/bin"}, pid, 24, 80, 8, 16);
        if (fd < 0 || pid[0] <= 0) throw new AssertionError("subprocess failed");
        JNI.setPtyWindowSize(fd, 30, 100, 9, 18);
        int status = JNI.waitFor(pid[0]);
        JNI.close(fd);
        if (status != 42) throw new AssertionError("exit=" + status);
        System.out.println("PASS: Java -> JNI -> C/Rust, create shell, resize, wait exit42, close");
    }
}
