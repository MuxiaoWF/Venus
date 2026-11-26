package com.muxiao.Venus.common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * ORT native 库手动加载器：构建期 .so 被剥离，首次推理前由九宫格识别模块调 {@link #load} 加载。
 * 加载顺序：onnxruntime → onnxruntime4j_jni（后者 dlopen 依赖前者）。
 *
 * <p>为什么 load 之后还要反射接管 init：ORT 1.x 在 Android 分支硬编码
 * {@code System.loadLibrary("onnxruntime4j_jni")}（skip 属性 / onnxruntime.native.path 仅桌面生效），
 * 按名字查找只认 APK nativeLibraryDir——下载组件目录不在搜索路径，且该 .so 无 DT_SONAME，
 * bionic 也无法按 SONAME 命中已加载库。因此 load 后用反射补完 init() 被卡住的剩余步骤
 * （native 方法已在 System.load 时随 JNI_OnLoad 注册完毕），此后 init() 走 loaded 早退。
 */
public final class OrtLoader {

    private static final String LIB_RUNTIME = "libonnxruntime.so";
    // 注意拼写：AAR 里的实际文件名是 4j_jni（带下划线）
    private static final String LIB_JNI = "libonnxruntime4j_jni.so";

    private static volatile boolean loaded;

    private OrtLoader() {
    }

    /** 组件根目录：filesDir/geetest_solver/（.so 与模型权重都在这里，按子目录分置）。 */
    public static File baseDir(Context context) {
        return new File(context.getFilesDir(), "geetest_solver");
    }

    /** 当前设备首选 ABI 对应的库目录。 */
    public static File nativeDir(Context context) {
        return new File(baseDir(context), primaryAbi());
    }

    /** 模型权重目录。 */
    public static File modelDir(Context context) {
        return new File(baseDir(context), "models");
    }

    /** 设备首选 ABI（SUPPORTED_ABIS 首位即系统安装时选用的 ABI 顺序）。 */
    public static String primaryAbi() {
        String[] abis = Build.SUPPORTED_ABIS;
        return abis.length > 0 ? abis[0] : "arm64-v8a";
    }

    /** 两个 native 库是否都已下载就位（不校验完整性——校验在下载器做）。 */
    public static boolean isReady(Context context) {
        File dir = nativeDir(context);
        return new File(dir, LIB_RUNTIME).isFile() && new File(dir, LIB_JNI).isFile();
    }

    /**
     * 加载两个 native 库并接管 ORT 初始化（幂等）。失败抛 UnsatisfiedLinkError/IllegalStateException，
     * 调用方据此回落人工验证。
     */
    @SuppressLint("UnsafeDynamicallyLoadedCode")
    public static synchronized void load(Context context) {
        if (loaded) return;
        File dir = nativeDir(context);
        File runtime = new File(dir, LIB_RUNTIME);
        File jni = new File(dir, LIB_JNI);
        if (!runtime.isFile() || !jni.isFile())
            throw new IllegalStateException("solver native libs missing in " + dir);
        System.load(runtime.getAbsolutePath());
        System.load(jni.getAbsolutePath());
        try {
            initOrtInternals();
        } catch (Exception e) {
            loaded = false;
            throw new IllegalStateException("ORT init takeover failed: "
                    + tools.describeError(e), e);
        }
        loaded = true;
        Logger.debug("VenusCaptcha", "ORT native libs loaded from " + dir);
    }

    // ==================== ORT init 接管 ====================

    /**
     * 反射复刻 {@code ai.onnxruntime.OnnxRuntime.init()} 在 loadLibrary 之后的全部赋值：
     * initialiseAPIBase → training/compile API → providers/version → loaded=true。
     * 成员名由 proguard-rules.pro 的 ONNX 段 keep 固化。
     */
    private static void initOrtInternals() throws Exception {
        Class<?> ort = Class.forName("ai.onnxruntime.OnnxRuntime");
        if (getStatic(ort) == Boolean.TRUE) return;
        Object apiResult = staticMethod(ort, "initialiseAPIBase", int.class)
                .invoke(null, maxApiVersion(ort));
        long apiHandle = apiResult instanceof Long ? (Long) apiResult : 0L;
        if (apiHandle == 0)
            throw new IllegalStateException("ORT API handle is 0 (native lib / binding version mismatch)");
        setStatic(ort, "ortApiHandle", apiHandle);
        Object trainingResult = staticMethod(ort, "initialiseTrainingAPIBase", long.class, int.class)
                .invoke(null, apiHandle, trainingApiVersion(ort));
        long trainingHandle = trainingResult instanceof Long ? (Long) trainingResult : 0L;
        setStatic(ort, "ortTrainingApiHandle", trainingHandle);
        setStatic(ort, "ortCompileApiHandle",
                (Long) staticMethod(ort, "initialiseCompileAPIBase", long.class).invoke(null, apiHandle));
        setStatic(ort, "trainingEnabled", trainingHandle != 0);
        setStatic(ort, "providers",
                staticMethod(ort, "initialiseProviders", long.class).invoke(null, apiHandle));
        setStatic(ort, "version", staticMethod(ort, "initialiseVersion").invoke(null));
        setStatic(ort, "loaded", true);
    }

    /** init() 传入的 ORT API 版本 = 类里 ORT_API_VERSION_* 常量的最大值（与 AAR 版本绑定）。 */
    private static int maxApiVersion(Class<?> ort) throws IllegalAccessException {
        int max = 0;
        for (Field f : ort.getDeclaredFields()) {
            if (f.getName().startsWith("ORT_API_VERSION_") && f.getType() == int.class) {
                f.setAccessible(true);
                max = Math.max(max, f.getInt(null));
            }
        }
        return max;
    }

    private static int trainingApiVersion(Class<?> ort) throws IllegalAccessException {
        for (Field f : ort.getDeclaredFields()) {
            if (f.getName().startsWith("ORT_TRAINING_API_VERSION_") && f.getType() == int.class) {
                f.setAccessible(true);
                return f.getInt(null);
            }
        }
        return 23;
    }

    private static Method staticMethod(Class<?> ort, String name, Class<?>... params) throws Exception {
        Method m = ort.getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    private static Object getStatic(Class<?> ort) throws Exception {
        Field f = ort.getDeclaredField("loaded");
        f.setAccessible(true);
        return f.get(null);
    }

    private static void setStatic(Class<?> ort, String name, Object value) throws Exception {
        Field f = ort.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }
}
