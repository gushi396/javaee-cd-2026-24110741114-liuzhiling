package com.kmu.score.service;

import com.kmu.score.dao.ScoreDao;
import com.kmu.score.entity.CourseStat;
import com.kmu.score.entity.ScoreRow;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * 成绩统计业务层：把“平均分 / 最高分 / 最低分 / 及格率 / 不及格门数”的计算从 Action 中抽离，
 * 让 Struts 控制层只负责取参数和选页面，计算逻辑可以单独重复使用和验证。
 *
 * 统计口径（与需求文档 B-09 一致）：
 *   1. 分母是“已录入成绩的人数”，未录入成绩的学生不算不及格，也不参与平均分；
 *   2. 及格线为 60 分，及格率 = 成绩 ≥ 60 人数 ÷ 已录入人数；
 *   3. 全部未录入时平均分、最高分、最低分为 null，及格率为 null，页面显示 “—”。
 */
public class ScoreStatService {

    /** 及格线 */
    public static final double PASS_LINE = 60D;

    private final ScoreDao scoreDao;

    public ScoreStatService() {
        this(new ScoreDao());
    }

    public ScoreStatService(ScoreDao scoreDao) {
        this.scoreDao = scoreDao;
    }

    /** 教师任教课程的成绩统计，按课程 id 升序 */
    public List<CourseStat> statsByTeacher(int teacherId) throws SQLException {
        return scoreDao.statsByTeacher(teacherId);
    }

    /** 学生本人成绩汇总 */
    public StudentScoreSummary summarizeStudent(List<ScoreRow> rows) {
        int scored = 0;
        int fail = 0;
        double sum = 0D;
        for (ScoreRow row : rows) {
            BigDecimal score = row.getScore();
            if (score == null) continue;
            double value = score.doubleValue();
            scored++;
            sum += value;
            if (value < PASS_LINE) fail++;
        }
        Double average = scored == 0 ? null : sum / scored;
        return new StudentScoreSummary(scored, average, fail);
    }

    /** 单条成绩是否及格，成绩为空时返回 null（页面显示“—”而不是“不及格”） */
    public static Boolean passed(BigDecimal score) {
        return score == null ? null : score.doubleValue() >= PASS_LINE;
    }

    /** 成绩列表是否都还没录入，用于页面提示 */
    public static boolean noneScored(List<ScoreRow> rows) {
        return rows.stream().map(ScoreRow::getScore).allMatch(Objects::isNull);
    }
}
