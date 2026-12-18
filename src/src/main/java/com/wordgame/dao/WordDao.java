package com.wordgame.dao;

import com.wordgame.model.Word;
import com.wordgame.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 词库数据访问：全量查询、随机抽题、Map 索引（哈希考点） */
public class WordDao {

    /** 查询全部单词 */
    public List<Word> findAll() {
        return query("SELECT wid, english, chinese, level FROM word", null);
    }

    /** 按难度查询：1 基础 / 2 进阶 */
    public List<Word> findByLevel(int level) {
        return query("SELECT wid, english, chinese, level FROM word WHERE level = ?",
                ps -> ps.setInt(1, level));
    }

    /** 数据库层面随机抽题（备用方案）；主流程用 findAll + Collections.shuffle */
    public List<Word> findRandom(int limit) {
        String sql = "SELECT wid, english, chinese, level FROM word ORDER BY RAND() LIMIT ?";
        return query(sql, ps -> ps.setInt(1, limit));
    }

    /** 哈希索引：key = wid，value = Word，O(1) 查找（答辩数据结构考点） */
    public Map<Integer, Word> findAllAsMap() {
        Map<Integer, Word> map = new HashMap<>();
        for (Word w : findAll()) {
            map.put(w.getWid(), w);
        }
        return map;
    }

    public Word findById(int wid) {
        List<Word> list = query("SELECT wid, english, chinese, level FROM word WHERE wid = ?",
                ps -> ps.setInt(1, wid));
        return list.isEmpty() ? null : list.get(0);
    }

    public int count() {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM word");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计词库失败：" + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    private List<Word> query(String sql, ParamSetter setter) {
        List<Word> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (setter != null) {
                setter.set(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Word(rs.getInt("wid"), rs.getString("english"),
                            rs.getString("chinese"), rs.getInt("level")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询词库失败：" + e.getMessage(), e);
        }
        return list;
    }
}
