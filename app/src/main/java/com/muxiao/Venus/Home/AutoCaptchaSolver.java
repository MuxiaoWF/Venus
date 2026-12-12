package com.muxiao.Venus.Home;

import android.content.Context;

import com.muxiao.Venus.User.UserManager;
import com.muxiao.Venus.common.Constants;
import com.muxiao.Venus.common.Logger;
import com.muxiao.Venus.common.Notification;
import com.muxiao.Venus.common.data.ConfigRepository;
import com.muxiao.Venus.common.tools;

import java.util.Map;

/**
 * 极验自动打码调度：挂起后尝试全程本地求解——协议走 {@link GeetestV3Solver}，答案由
 * {@link SolverInference} 识别，validate 经 {@link Geetest#verifySecondPass} 完成后落库续跑。
 */
public final class AutoCaptchaSolver {

    /** 单次挂起的最大求解尝试数（轨迹风控会导致「正确但失败」，需重试）。 */
    private static final int MAX_ATTEMPTS = 2;

    /** 正在本地求解的账号：前台点击路径据此避让，不与在途求解抢同一份 challenge。 */
    private static final java.util.Set<String> SOLVING_USERS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private AutoCaptchaSolver() {
    }

    /** 求解结果。 */
    public enum SolveOutcome {
        /** 已接管：solution 落库、续跑已排，无需人工。 */
        SOLVED,
        /** 已尝试但失败：求解过程已在极验侧消费原 challenge，落人工前须刷新。 */
        FAILED,
        /** 未尝试（开关关闭 / 无组件 / 无 pending）：challenge 未被动过，可直接落人工。 */
        SKIPPED,
        /** 同账号求解已在途（挂起流程并发触发）。 */
        IN_FLIGHT
    }

    /** 该账号是否有本地求解在途。 */
    public static boolean isSolving(String userId) {
        return userId != null && SOLVING_USERS.contains(userId);
    }

    /** 自动打码总开关（设置页「后台运行」抽屉内）。 */
    public static boolean isEnabled(Context context) {
        return "true".equals(new ConfigRepository(context)
                .get(Constants.Prefs.AUTO_CAPTCHA_ENABLED, "false"));
    }

    public static void setEnabled(Context context, boolean enabled) {
        new ConfigRepository(context).putString(Constants.Prefs.AUTO_CAPTCHA_ENABLED,
            Boolean.toString(enabled));
    }

    /** 识别组件（native 库 + 模型）是否已下载就位。 */
    public static boolean assetsReady(Context context) {
        return SolverInference.isAvailable(context);
    }

    /**
     * 尝试自动求解（后台线程调用）。成功时已落 Solution、排续跑；失败时 Pending 原样保留。
     */
    public static SolveOutcome attempt(Context context, String userId, Notification notification) {
        if (!isEnabled(context)) return SolveOutcome.SKIPPED;
        CaptchaStore.Pending pending = CaptchaStore.getPending(context, userId);
        if (pending == null) return SolveOutcome.SKIPPED;
        if (!assetsReady(context)) {
            Logger.debug(TAG_LOG, "auto-solve skipped: assets not ready for " + userId);
            return SolveOutcome.SKIPPED;
        }
        if (!SOLVING_USERS.add(userId)) {
            Logger.debug(TAG_LOG, "auto-solve already in flight for " + userId);
            return SolveOutcome.IN_FLIGHT;
        }
        try {
            Logger.debug(TAG_LOG, "auto-solve start: " + userId + " tasks=" + pending.taskIds().size());

            boolean oversea = new UserManager(context).isOversea(userId);
            GeetestV3Solver.AnswerProvider provider = SolverInference.provider(context);
            // 失败轨迹：release 包 Logger.debug 被 R8 剔除，用户侧日志必须自带最后一次的死因，
            // 否则「4 次尝试全挂却不知道死在 gettype/get.php 取图还是 API2」无从排查
            String lastError = null;
            String lastPicType = null;
            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                GeetestV3Solver.Result result = GeetestV3Solver.solve(
                        pending.gt, pending.challenge, provider, 4000L);
                lastError = result.error;
                lastPicType = result.picType;
                if (!result.success) {
                    Logger.debug(TAG_LOG, "auto-solve attempt " + attempt + " failed: " + result.error);
                    continue;
                }
                Map<String, String> code = Geetest.verifySecondPass(context, pending.headers,
                        pending.challenge, result.validate, oversea);
                if (code == null) {
                    lastError = "API2 rejected validate";
                    Logger.debug(TAG_LOG, "auto-solve attempt " + attempt + ": " + lastError);
                    continue;
                }
                // 与人工验证成功后的收口完全同口径：落 Solution、清 Pending、撤通知、排续跑
                CaptchaStore.saveSolution(context, userId, code);
                CaptchaStore.clearPending(context, userId);
                if (notification != null) notification.dismissCaptchaNotification();
                tools.writeLog(context, "captcha auto-solved: " + userId
                        + " (picType=" + result.picType + ", attempt=" + attempt + ")");
                DailyTaskScheduler.enqueueCaptchaResume(context, userId, pending.taskIds());
                return SolveOutcome.SOLVED;
            }
            tools.writeLog(context, "captcha auto-solve failed after " + MAX_ATTEMPTS
                    + " attempts (" + userId + "), picType=" + lastPicType
                    + ", last error: " + lastError + ", fall back to manual");
            return SolveOutcome.FAILED;
        } finally {
            SOLVING_USERS.remove(userId);
        }
    }

    private static final String TAG_LOG = "VenusCaptcha";
}
