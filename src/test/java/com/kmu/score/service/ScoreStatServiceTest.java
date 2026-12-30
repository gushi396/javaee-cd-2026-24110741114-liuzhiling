package com.kmu.score.service;

import com.kmu.score.entity.CourseStat;
import com.kmu.score.entity.ScoreRow;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 成绩统计口径的单元测试（不需要数据库）。
 * 覆盖：未录入不参与计算、及格线边界 60、全部不及格、及格线常量。
 */
public class ScoreStatServiceTest {

    private final ScoreStatService service = new ScoreStatService();

    private ScoreRow row(String score) {
        ScoreRow r = new ScoreRow();
        r.setScore(score == null ? null : new BigDecimal(score));
        return r;
    }

    @Test
    public void noScoreAtAllReturnsNullAverage() {
        List<ScoreRow> rows = Arrays.asList(row(null), row(null));
        StudentScoreSummary s = service.summarizeStudent(rows);
        assertEquals(0, s.getScoredCount());
        assertNull(s.getAverage());
        assertEquals(0, s.getFailCount());
    }

    @Test
    public void onlyScoredCoursesCountIntoSummary() {
        List<ScoreRow> rows = Arrays.asList(row("90"), row(null), row("50"));
        StudentScoreSummary s = service.summarizeStudent(rows);
        assertEquals(2, s.getScoredCount());
        assertEquals(70.0, s.getAverage(), 0.001);
        assertEquals(1, s.getFailCount());
    }

    @Test
    public void passLineIsSixtyInclusive() {
        List<ScoreRow> rows = Arrays.asList(row("60"), row("59.9"));
        StudentScoreSummary s = service.summarizeStudent(rows);
        assertEquals(1, s.getFailCount());
        assertEquals(60D, ScoreStatService.PASS_LINE, 0.001);
    }

    @Test
    public void decimalScoresAreAveragedWithoutRounding() {
        List<ScoreRow> rows = Arrays.asList(row("80.5"), row("90.5"), row("70"));
        StudentScoreSummary s = service.summarizeStudent(rows);
        assertEquals(3, s.getScoredCount());
        assertEquals(80.3333, s.getAverage(), 0.001);
    }

    @Test
    public void emptyRowListIsTreatedAsNoScore() {
        StudentScoreSummary s = service.summarizeStudent(Collections.emptyList());
        assertEquals(0, s.getScoredCount());
        assertNull(s.getAverage());
    }

    @Test
    public void passedHandlesNullAndBoundary() {
        assertNull(ScoreStatService.passed(null));
        assertTrue(ScoreStatService.passed(new BigDecimal("60")));
        assertFalse(ScoreStatService.passed(new BigDecimal("59.9")));
    }

    @Test
    public void noneScoredDetectsUnfilledList() {
        List<ScoreRow> allEmpty = new ArrayList<>(Arrays.asList(row(null), row(null)));
        assertTrue(ScoreStatService.noneScored(allEmpty));
        List<ScoreRow> partly = new ArrayList<>(Arrays.asList(row(null), row("88")));
        assertFalse(ScoreStatService.noneScored(partly));
    }

    @Test
    public void courseStatPassRateUsesScoredCountAsDenominator() {
        CourseStat stat = new CourseStat();
        stat.setStudentCount(10);
        stat.setScoredCount(0);
        assertNull(stat.getPassRate());

        stat.setScoredCount(5);
        stat.setPassCount(4);
        assertEquals(80.0, stat.getPassRate(), 0.001);
    }
}
