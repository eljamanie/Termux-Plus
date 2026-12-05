LOCAL_PATH:= $(call my-dir)
include $(CLEAR_VARS)
LOCAL_MODULE := termux-pty-rust
LOCAL_SRC_FILES := ../rust/prebuilt/$(TARGET_ARCH_ABI)/libtermux_pty.a
include $(PREBUILT_STATIC_LIBRARY)
include $(CLEAR_VARS)
LOCAL_MODULE:= libtermux
LOCAL_SRC_FILES:= termux.c
LOCAL_STATIC_LIBRARIES := termux-pty-rust
include $(BUILD_SHARED_LIBRARY)
