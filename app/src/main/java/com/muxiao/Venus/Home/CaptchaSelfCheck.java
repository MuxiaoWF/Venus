package com.muxiao.Venus.Home;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.muxiao.Venus.BuildConfig;
import com.muxiao.Venus.User.UserManager;
import com.muxiao.Venus.common.AppExecutors;
import com.muxiao.Venus.common.HeaderManager;
import com.muxiao.Venus.common.tools;

import java.util.HashMap;
import java.util.Map;

/**
 * 自动打码端到端自检（仅 debug 生效，release 直接 no-op）：用当前登录账号真实走一遍完整求解链
 * API1 取挑战 → 极验注册/取图 → 本地识别 → ajax 提交 → API2 二次验证。
 *
 * <p>触发：adb shell am broadcast -n com.muxiao.Venus/.Home.CaptchaSelfCheck
 * 可带 extra user_id 指定账号，缺省用当前账号。结果看 logcat 的 VenusSelfCheck 标签
 * （VenusCaptcha 有协议层过程明细）。
 *
 * <p>说明：没有真实 1034 会话时 API2 大概率被服务端拒绝——那一步需要「任务真的撞上验证」的会话，
 * 自检能证明的是挑战获取、取图、识别、validate 这些前置环节全部成立。
 */
public class CaptchaSelfCheck extends BroadcastReceiver {

    private static final String TAG = "VenusSelfCheck";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!BuildConfig.DEBUG) return;
        final Context app = context.getApplicationContext();
        final Intent input = intent != null ? intent : new Intent();
        AppExecutors.get().execute(() -> run(app, input));
    }

    private static void run(Context context, Intent intent) {
        Log.i(TAG, "==== 自动打码自检开始 ====");
        UserManager userManager = new UserManager(context);
        String userId = intent.getStringExtra("user_id");
        if (userId == null || userId.isEmpty()) userId = userManager.getCurrentUser();
        if (userId == null || userId.isEmpty()) {
            fail("无已登录账号");
            return;
        }
        log("账号: " + userManager.displayName(userId) + (userManager.isOversea(userId) ? "（国际服）" : ""));

        log("1/4 识别组件: " + (AutoCaptchaSolver.assetsReady(context) ? "就绪" : "未就绪"));

        // extra install=true 或组件未就绪时先跑一次组件安装（下载器自带跳过已就位条目）
        if (!AutoCaptchaSolver.assetsReady(context) || intent.getBooleanExtra("install", false)) {
            try {
                String v = new com.muxiao.Venus.common.SolverAssetManager(context).install(null);
                log("组件安装完成: v" + v);
            } catch (Exception e) {
                fail("组件安装失败: " + tools.describeError(e));
                return;
            }
        }
        if (!AutoCaptchaSolver.assetsReady(context)) {
            fail("识别组件仍未就绪");
            return;
        }

        // 2. 请求头（与 buildCaptchaHeaders 同口径：按账号服别构头 + 注入 Cookie）
        boolean oversea = userManager.isOversea(userId);
        Map<String, String> headers = new HashMap<>(new HeaderManager(context, oversea).get_bbs_headers());
        String cookie = tools.buildUserCookie(context, userId);
        if (cookie == null || cookie.isEmpty()) {
            fail("取不到账号 Cookie");
            return;
        }
        headers.put("Cookie", cookie);

        // 3. API1 挑战
        String[] challenge;
        try {
            challenge = Geetest.requestChallenge(headers, oversea);
        } catch (RuntimeException e) {
            fail("API1 异常: " + tools.describeError(e));
            return;
        }
        if (challenge == null) {
            fail("API1 未返回挑战");
            return;
        }
        log("2/4 API1 挑战: gt=" + challenge[0] + ", challenge=" + challenge[1]);

        // 4. 本地求解（真实识别真实图片）
        GeetestV3Solver.Result result = GeetestV3Solver.solve(
                challenge[0], challenge[1], SolverInference.provider(context), 4000L);
        if (!result.success) {
            fail("本地求解失败 (picType=" + result.picType + "): " + result.error);
            return;
        }
        log("3/4 本地求解: 通过 (picType=" + result.picType + ")");

        // 5. API2 二次验证
        Map<String, String> code = Geetest.verifySecondPass(
                context, headers, challenge[1], result.validate, oversea);
        if (code != null) {
            log("4/4 API2 二次验证: 通过");
            Log.i(TAG, "==== 自检全部通过 ====");
        } else {
            log("4/4 API2 二次验证: 被服务端拒绝（当前无真实 1034 会话时属预期，"
                    + "协议链路已验证到 validate）");
            Log.i(TAG, "==== 自检完成（API2 拒绝属预期）====");
        }
        tools.writeLog(context, "captcha self-check finished: " + userId);
    }

    private static void log(String msg) {
        Log.i(TAG, msg);
    }

    private static void fail(String reason) {
        Log.e(TAG, "==== 自检失败: " + reason + " ====");
    }
}
