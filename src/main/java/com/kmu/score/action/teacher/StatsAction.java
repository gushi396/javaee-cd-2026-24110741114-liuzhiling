package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.entity.CourseStat;
import com.kmu.score.service.ScoreStatService;

import java.util.List;

/** 成绩统计：教师任教的每门课程的平均分、最高分、最低分、及格率（计算逻辑见 ScoreStatService） */
public class StatsAction extends BaseAction {

    private final ScoreStatService statService = new ScoreStatService();

    private List<CourseStat> stats;

    @Override
    public String execute() throws Exception {
        stats = statService.statsByTeacher(getLoginUser().getId());
        return SUCCESS;
    }

    public List<CourseStat> getStats() { return stats; }
}
