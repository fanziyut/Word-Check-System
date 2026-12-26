package com.word.dao;

import com.word.model.RankItem;
import com.word.model.StudyRecord;
import com.word.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** 背诵记录数据访问：插入成绩、查历史、排行榜 */
public class RecordDao {

    public int insert(StudyRecord r) {
        String sql = "INSERT INTO study_record(uid, study_date, total_num, right_num, max_combo, score) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getUid());
            ps.setDate(2, new Date(r.getStudyDate().getTime()));
            ps.setInt(3, r.getTotalNum());
            ps.setInt(4, r.getRightNum());
            ps.setInt(5, r.getMaxCombo());
            ps.setInt(6, r.getScore());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存背诵记录失败：" + e.getMessage(), e);
        }
    }

    /** 我的全部记录：按日期倒序 */
    public List<StudyRecord> findByUser(int uid) {
        String sql = "SELECT rid, uid, study_date, total_num, right_num, max_combo, score "
                + "FROM study_record WHERE uid = ? ORDER BY study_date DESC, rid DESC";
        List<StudyRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudyRecord r = new StudyRecord();
                    r.setRid(rs.getInt("rid"));
                    r.setUid(rs.getInt("uid"));
                    r.setStudyDate(rs.getDate("study_date"));
                    r.setTotalNum(rs.getInt("total_num"));
                    r.setRightNum(rs.getInt("right_num"));
                    r.setMaxCombo(rs.getInt("max_combo"));
                    r.setScore(rs.getInt("score"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询背诵记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 近 n 天记录（含今天），用于柱状图 */
    public List<StudyRecord> findRecent(int uid, int days) {
        String sql = "SELECT rid, uid, study_date, total_num, right_num, max_combo, score "
                + "FROM study_record WHERE uid = ? "
                + "AND study_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY) "
                + "ORDER BY study_date ASC";
        List<StudyRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            ps.setInt(2, days - 1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudyRecord r = new StudyRecord();
                    r.setStudyDate(rs.getDate("study_date"));
                    r.setTotalNum(rs.getInt("total_num"));
                    r.setRightNum(rs.getInt("right_num"));
                    r.setScore(rs.getInt("score"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询近期记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 排行榜：单次得分最高的若干条 */
    public List<RankItem> ranking(int limit) {
        String sql = "SELECT u.username, r.score, r.right_num, r.total_num, r.study_date "
                + "FROM study_record r JOIN `user` u ON r.uid = u.uid "
                + "ORDER BY r.score DESC, r.right_num DESC LIMIT ?";
        List<RankItem> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("study_date");
                    list.add(new RankItem(rs.getString("username"), rs.getInt("score"),
                            rs.getInt("right_num"), rs.getInt("total_num"),
                            ts == null ? null : new Date(ts.getTime())));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询排行榜失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 今日已背诵题数（用于每日目标进度） */
    public int todayTotal(int uid) {
        String sql = "SELECT IFNULL(SUM(total_num), 0) FROM study_record "
                + "WHERE uid = ? AND study_date = CURDATE()";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计今日进度失败：" + e.getMessage(), e);
        }
    }

    /** 近 n 天有打卡记录的日期（去重，含今天），用于计算连续打卡天数 */
    public List<Date> recentDistinctDates(int uid, int days) {
        String sql = "SELECT DISTINCT study_date FROM study_record "
                + "WHERE uid = ? AND study_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY) "
                + "ORDER BY study_date DESC";
        List<Date> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            ps.setInt(2, Math.max(0, days - 1));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getDate("study_date"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询打卡日期失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 汇总：{场次, 累计题数, 累计答对} */
    public int[] summarize(int uid) {
        String sql = "SELECT COUNT(*), IFNULL(SUM(total_num),0), IFNULL(SUM(right_num),0) "
                + "FROM study_record WHERE uid = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3)};
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计学习数据失败：" + e.getMessage(), e);
        }
        return new int[3];
    }
}
