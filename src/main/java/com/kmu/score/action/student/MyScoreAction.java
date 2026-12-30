package com.kmu.score.action.student;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.entity.ScoreRow;
import com.kmu.score.service.ScoreStatService;
import com.kmu.score.service.StudentScoreSummary;

import java.util.List;

/** 学生查询自己的各科成绩（学生 id 取自 session，不能查别人的成绩） */
public class MyScoreAction extends BaseAction {

    private final ScoreStatService statService = new ScoreStatService();

    private List<ScoreRow> rows;
    private StudentScoreSummary summary;

    @Override
    public String execute() throws Exception {
        rows = new ScoreDao().findByStudent(getLoginUser().getId());
        summary = statService.summarizeStudent(rows);
        return SUCCESS;
    }

    /** 已出成绩门数 */
    public long getScoredCount() { return summary.getScoredCount(); }

    /** 已出成绩的平均分，没有成绩时返回 null */
    public Double getAverage() { return summary.getAverage(); }

    /** 不及格门数（<60） */
    public long getFailCount() { return summary.getFailCount(); }

    public List<ScoreRow> getRows() { return rows; }
}
