package com.word.dao;

import com.word.model.ErrorWord;
import com.word.model.Word;
import com.word.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 错题本数据访问：查询到期复习（排序考点）、新增、更新 */
public class ErrorWordDao {

    /** 查询某用户某单词的错题记录；没有返回 null */
    public ErrorWord findByUserAndWord(int uid, int wid) {
        String sql = "SELECT e.eid, e.uid, e.wid, e.err_count, e.stage, e.last_study, e.next_study, "
                + "w.english, w.chinese, w.level "
                + "FROM error_word e JOIN word w ON e.wid = w.wid "
                + "WHERE e.uid = ? AND e.wid = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            ps.setInt(2, wid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询错题失败：" + e.getMessage(), e);
        }
        return null;
    }

    /**
     * 查询到期需要复习的错题。
     * 排序：err_count DESC（错得越多越优先），其次 next_study ASC（越早到期越优先）。
     */
    public List<ErrorWord> findDueReview(int uid) {
        String sql = "SELECT e.eid, e.uid, e.wid, e.err_count, e.stage, e.last_study, e.next_study, "
                + "w.english, w.chinese, w.level "
                + "FROM error_word e JOIN word w ON e.wid = w.wid "
                + "WHERE e.uid = ? AND e.next_study <= CURDATE() "
                + "ORDER BY e.err_count DESC, e.next_study ASC, e.eid ASC";
        return list(sql, uid);
    }

    /** 该用户全部错题，按错误次数降序 */
    public List<ErrorWord> findAllByUser(int uid) {
        String sql = "SELECT e.eid, e.uid, e.wid, e.err_count, e.stage, e.last_study, e.next_study, "
                + "w.english, w.chinese, w.level "
                + "FROM error_word e JOIN word w ON e.wid = w.wid "
                + "WHERE e.uid = ? ORDER BY e.err_count DESC, e.eid ASC";
        return list(sql, uid);
    }

    public int insert(ErrorWord e) {
        String sql = "INSERT INTO error_word(uid, wid, err_count, stage, last_study, next_study) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, e.getUid());
            ps.setInt(2, e.getWord().getWid());
            ps.setInt(3, e.getErrCount());
            ps.setInt(4, e.getStage());
            ps.setDate(5, new Date(e.getLastStudy().getTime()));
            ps.setDate(6, new Date(e.getNextStudy().getTime()));
            return ps.executeUpdate();
        } catch (SQLException e1) {
            throw new RuntimeException("新增错题失败：" + e1.getMessage(), e1);
        }
    }

    public int update(ErrorWord e) {
        String sql = "UPDATE error_word SET err_count = ?, stage = ?, last_study = ?, next_study = ? "
                + "WHERE eid = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, e.getErrCount());
            ps.setInt(2, e.getStage());
            ps.setDate(3, new Date(e.getLastStudy().getTime()));
            ps.setDate(4, new Date(e.getNextStudy().getTime()));
            ps.setInt(5, e.getEid());
            return ps.executeUpdate();
        } catch (SQLException e1) {
            throw new RuntimeException("更新错题失败：" + e1.getMessage(), e1);
        }
    }

    /** 手动标记已掌握：阶段置为最高，下次复习推迟 60 天 */
    public int markMastered(int eid, int maxStage) {
        String sql = "UPDATE error_word SET stage = ?, last_study = CURDATE(), "
                + "next_study = DATE_ADD(CURDATE(), INTERVAL 60 DAY) WHERE eid = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maxStage);
            ps.setInt(2, eid);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("标记已掌握失败：" + e.getMessage(), e);
        }
    }

    public int delete(int eid) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM error_word WHERE eid = ?")) {
            ps.setInt(1, eid);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除错题失败：" + e.getMessage(), e);
        }
    }

    public int countByUser(int uid) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM error_word WHERE uid = ?")) {
            ps.setInt(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计错题失败：" + e.getMessage(), e);
        }
    }

    private List<ErrorWord> list(String sql, int uid) {
        List<ErrorWord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询错题列表失败：" + e.getMessage(), e);
        }
        return list;
    }

    private ErrorWord map(ResultSet rs) throws SQLException {
        ErrorWord e = new ErrorWord();
        e.setEid(rs.getInt("eid"));
        e.setUid(rs.getInt("uid"));
        e.setErrCount(rs.getInt("err_count"));
        e.setStage(rs.getInt("stage"));
        e.setLastStudy(rs.getDate("last_study"));
        e.setNextStudy(rs.getDate("next_study"));
        Word w = new Word(rs.getInt("wid"), rs.getString("english"),
                rs.getString("chinese"), rs.getInt("level"));
        e.setWord(w);
        return e;
    }
}
