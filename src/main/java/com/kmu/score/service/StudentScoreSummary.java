package com.kmu.score.service;

/** 学生成绩汇总：已出成绩门数、平均分、不及格门数（只统计已录入成绩的课程） */
public class StudentScoreSummary {

    private final int scoredCount;
    private final Double average;
    private final int failCount;

    public StudentScoreSummary(int scoredCount, Double average, int failCount) {
        this.scoredCount = scoredCount;
        this.average = average;
        this.failCount = failCount;
    }

    /** 已出成绩门数 */
    public int getScoredCount() { return scoredCount; }

    /** 已出成绩的平均分，没有成绩时为 null */
    public Double getAverage() { return average; }

    /** 不及格门数（成绩 < 60） */
    public int getFailCount() { return failCount; }
}
