package com.wordgame.controller;

import com.wordgame.dao.ErrorWordDao;
import com.wordgame.dao.RecordDao;
import com.wordgame.dao.WordDao;
import com.wordgame.model.ErrorWord;
import com.wordgame.model.Question;
import com.wordgame.model.RankItem;
import com.wordgame.model.StudyRecord;
import com.wordgame.model.Word;
import com.wordgame.util.ForgetCurve;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 背诵/闯关核心业务逻辑：
 * 随机出题、干扰项生成、错题间隔复习调度、计分、统计。
 */
public class StudyController {
    private final WordDao wordDao = new WordDao();
    private final ErrorWordDao errorWordDao = new ErrorWordDao();
    private final RecordDao recordDao = new RecordDao();
    private final Random random = new Random();

    // ---------- 1. 随机出题 ----------

    /** level: 0=全部, 1=四级基础, 2=高频进阶；用 shuffle 打乱后取前 count 个 */
    public List<Word> buildWords(int count, int level) {
        List<Word> pool = (level == 0) ? wordDao.findAll() : wordDao.findByLevel(level);
        Collections.shuffle(pool, random);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }

    /** 生成选择题：题干=英文，选项=中文释义 */
    public List<Question> buildStudyQuestions(int count, int level) {
        List<Word> words = buildWords(count, level);
        Map<Integer, Word> pool = wordDao.findAllAsMap();   // HashMap 索引，O(1) 查词
        List<Question> questions = new ArrayList<>();
        for (Word w : words) {
            Question q = new Question();
            q.setWord(w);
            q.setPrompt(w.getEnglish());
            List<String> distractors = distractors(w.getChinese(), pool, false);
            int idx = random.nextInt(4);
            List<String> options = new ArrayList<>(distractors);
            options.add(idx, w.getChinese());
            q.setOptions(options);
            q.setCorrectIndex(idx);
            q.setReviewMode(false);
            questions.add(q);
        }
        return questions;
    }

    /** 生成错题复习题：题干=中文，选项=英文；顺序沿用 err_count DESC */
    public List<Question> buildReviewQuestions(int uid, int limit) {
        List<ErrorWord> due = errorWordDao.findDueReview(uid);
        Map<Integer, Word> pool = wordDao.findAllAsMap();
        List<Question> questions = new ArrayList<>();
        for (ErrorWord e : due) {
            if (questions.size() >= limit) break;
            Word w = e.getWord();
            Question q = new Question();
            q.setWord(w);
            q.setPrompt(w.getChinese());
            List<String> distractors = distractors(w.getEnglish(), pool, true);
            int idx = random.nextInt(4);
            List<String> options = new ArrayList<>(distractors);
            options.add(idx, w.getEnglish());
            q.setOptions(options);
            q.setCorrectIndex(idx);
            q.setReviewMode(true);
            questions.add(q);
        }
        return questions;
    }

    /** 从 HashMap 词库中取 3 个不重复的错误干扰项 */
    private List<String> distractors(String correctText, Map<Integer, Word> pool, boolean english) {
        List<String> all = new ArrayList<>();
        for (Word w : pool.values()) {
            String t = english ? w.getEnglish() : w.getChinese();
            if (!t.equals(correctText)) {
                all.add(t);
            }
        }
        all = new ArrayList<>(new LinkedHashSet<>(all));  // 去重
        Collections.shuffle(all, random);
        return new ArrayList<>(all.subList(0, Math.min(3, all.size())));
    }

    // ---------- 2. 答错 / 答对：更新错题本 ----------

    /** 答错：无记录则新增（1 天后复习）；有记录则 err_count+1、阶段归零、3 天后复习 */
    public void onWrong(int uid, Word word) {
        Date today = ForgetCurve.addDays(new Date(), 0);
        ErrorWord e = errorWordDao.findByUserAndWord(uid, word.getWid());
        if (e == null) {
            e = new ErrorWord();
            e.setUid(uid);
            e.setWord(word);
            e.setErrCount(1);
            e.setStage(0);
            e.setLastStudy(today);
            e.setNextStudy(ForgetCurve.nextAfterWrong(1));
            errorWordDao.insert(e);
        } else {
            int errCount = e.getErrCount() + 1;
            e.setErrCount(errCount);
            e.setStage(0);
            e.setLastStudy(today);
            e.setNextStudy(ForgetCurve.nextAfterWrong(errCount));
            errorWordDao.update(e);
        }
    }

    /** 答对：若该词在错题本中，按阶段拉长间隔 7→15→30 天 */
    public void onRight(int uid, Word word) {
        ErrorWord e = errorWordDao.findByUserAndWord(uid, word.getWid());
        if (e == null) {
            return; // 本来就不在错题本，无需处理
        }
        int stage = Math.min(e.getStage() + 1, ForgetCurve.MAX_STAGE);
        e.setStage(stage);
        e.setLastStudy(ForgetCurve.addDays(new Date(), 0));
        e.setNextStudy(ForgetCurve.nextAfterRight(stage));
        errorWordDao.update(e);
    }

    // ---------- 3. 计分与记录 ----------

    /** 得分 = 正确率百分制 + 连击奖励（每连对一题 +3），上限 200 */
    public int calcScore(int total, int right, int maxCombo) {
        if (total <= 0) return 0;
        int base = right * 100 / total;
        return Math.min(base + maxCombo * 3, 200);
    }

    /** 一轮结束：写入 study_record 并返回该记录 */
    public StudyRecord finish(int uid, int total, int right, int maxCombo) {
        StudyRecord r = new StudyRecord();
        r.setUid(uid);
        r.setStudyDate(ForgetCurve.addDays(new Date(), 0));
        r.setTotalNum(total);
        r.setRightNum(right);
        r.setMaxCombo(maxCombo);
        r.setScore(calcScore(total, right, maxCombo));
        recordDao.insert(r);
        return r;
    }

    // ---------- 4. 统计与查询 ----------

    public List<StudyRecord> getRecords(int uid) { return recordDao.findByUser(uid); }

    public List<RankItem> ranking(int limit) { return recordDao.ranking(limit); }

    public int[] summarize(int uid) { return recordDao.summarize(uid); }

    public int errorCount(int uid) { return errorWordDao.countByUser(uid); }

    public int dueCount(int uid) { return errorWordDao.findDueReview(uid).size(); }

    /** 近 7 天每天的答题总数（下标 0 = 6 天前，6 = 今天） */
    public int[] weekCounts(int uid) {
        int[] counts = new int[7];
        Date[] days = ForgetCurve.lastDays(7);
        for (StudyRecord r : recordDao.findRecent(uid, 7)) {
            for (int i = 0; i < days.length; i++) {
                if (days[i].equals(r.getStudyDate())) {
                    counts[i] += r.getTotalNum();
                    break;
                }
            }
        }
        return counts;
    }

    public int wordCount() { return wordDao.count(); }
}
