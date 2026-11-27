package org.yuris.kernel;

/**
 * {@code libyu_host_android.so} 的 JNI 绑定。
 *
 * <p><b>类名与包名由 so 的导出符号固定</b>（{@code Java_org_yuris_kernel_NativeHost_*}），
 * 不能改成 {@code com.tyranor.next.yuris.*} —— 改了之后 {@code System.loadLibrary}
 * 能成功，但每个 native 调用都会抛 {@link UnsatisfiedLinkError}。这里只放声明，
 * 实现全在 yuris-kernel 仓库的 {@code crates/yu-platform/host-android}。
 *
 * <p>除 {@code nativeShutdown} / {@code nativeResizeSurface} / {@code nativeSuspend} /
 * {@code nativeResume} / {@code nativePendingDialogs} / {@code nativeAnswerDialog}
 * 外，其余方法必须在<b>同一个渲染线程</b>调用：内核会话状态在 thread-local 里。
 */
public final class NativeHost {
    static {
        System.loadLibrary("yu_host_android");
    }

    private NativeHost() {}

    /** 按 JSON 配置启动会话；返回 {@code OK ...} 或 {@code ERR: ...}。 */
    public static native String nativeInitJson(String json);

    /** 注入 JavaVM / Application Context（oboe 音频需要）；进程内只需调用一次。 */
    public static native int nativeInitAndroidContext(android.content.Context context);

    /** 推进一帧：0 继续 / 1 游戏结束 / 4 宿主销毁请求 / -1 未初始化 / -2 失败。 */
    public static native int nativeTick();

    /** 当前帧尺寸 {@code [w, h]}；尚未出帧时为 {@code [0, 0]}。 */
    public static native int[] nativeFrameSize();

    /** 写 ARGB_8888 像素；返回像素数，负值表示失败。 */
    public static native int nativeCopyFrame(int[] out);

    /** 绑定原生窗口（wgpu 零拷贝上屏）；返回 0 表示成功。 */
    public static native int nativeAttachSurface(android.view.Surface surface);

    /** 视口变化后登记重建（渲染线程下一帧执行）。 */
    public static native int nativeResizeSurface(int width, int height);

    /** 注入按钮，例如 {@code MOUSE_L} / {@code KEY_ENTER}。 */
    public static native int nativeSetInput(String button, boolean pressed);

    /** 注入光标（游戏视口像素坐标）。 */
    public static native int nativeSetCursor(int x, int y);

    /** 诊断摘要（状态、帧号、后端、最近错误）。 */
    public static native String nativeStatus();

    public static native int nativeSuspend();

    public static native int nativeResume();

    /** 引擎构建目标标记（版本名）。 */
    public static native String nativeVersion();

    /** 请求释放会话；返回 0 表示请求已登记。 */
    public static native int nativeShutdown();

    /** 取走并清除“宿主销毁”请求（挂起空转时也要响应）。 */
    public static native int nativeTakeShutdownRequest();

    /** 当前待答 DIALOG 的 JSON；空串表示没有。 */
    public static native String nativePendingDialogs();

    /** 启动阶段进度 JSON：`{"active":bool,"detail":"…"}`；纯展示，解析失败不影响启动。 */
    public static native String nativeBootProgress();

    /**
     * 导出文本/角色表（纯文件 IO，可在任意后台线程调用，不启动引擎）。
     *
     * @param dataRoot  游戏数据目录
     * @param outDir    输出目录（不存在时创建）
     * @param format    `translate-json` 只出 translate.json
     * @param textCodec `auto` / `cp932` / `gbk` / `big5`
     * @param scriptKey 显式 YSTB 密钥（8 位十六进制）；空 = 自动探测
     * @return `OK: ...` 或 `ERR: ...`
     */
    public static native String nativeExportText(
            String dataRoot, String outDir, String format, String textCodec, String scriptKey);

    /** 回答一条 DIALOG；按钮为 1 基序号，返回 {@code OK} 或 {@code ERR: ...}。 */
    public static native String nativeAnswerDialog(long id, int button, String text);
}
