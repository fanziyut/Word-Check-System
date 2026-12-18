package com.wordgame.util;

import java.util.Calendar;
import java.util.Date;

/**
 * 简易艾宾浩斯遗忘曲线（间隔复习策略）。
 *
 * 答辩口径：
 *   采用间隔重复（Spaced Repetition）模拟遗忘曲线——
 *   答错立刻缩短间隔（第 1 次错 1 天，再错 3 天），
 *   答对则按阶段逐级拉长间隔（7 天 → 15 天 → 30 天），
 *   让复习节奏与记忆衰减规律相匹配。
 */
public final class ForgetCurve {

    /** 答对后的间隔天数，下标 = stage */
    public static final int[] RIGHT_INTERVALS = {1, 7, 15, 30};
    public static final int MAX_STAGE = RIGHT_INTERVALS.length - 1;

    private ForgetCurve() {}

    /** 答错后：第 1 次错 1 天，第 2 次及以上 3 天 */
    public static Date nextAfterWrong(int newErrCount) {
        return addDays(new Date(), newErrCount <= 1 ? 1 : 3);
    }

    /** 答对后：stage 越大间隔越长 */
    public static Date nextAfterRight(int stage) {
        int s = Math.max(0, Math.min(stage, MAX_STAGE));
        return addDays(new Date(), RIGHT_INTERVALS[s]);
    }

    /** 距今天 days 天后的日期（清零时分秒） */
    public static Date addDays(Date from, int days) {
        Calendar c = Calendar.getInstance();
        c.setTime(from);
        c.add(Calendar.DATE, days);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /** 取最近 n 天的日期（含今天），下标 0 表示 n-1 天前 */
    public static Date[] lastDays(int n) {
        Date[] days = new Date[n];
        Date today = addDays(new Date(), 0);
        for (int i = 0; i < n; i++) {
            days[i] = addDays(today, i - n + 1);
        }
        return days;
    }
}
