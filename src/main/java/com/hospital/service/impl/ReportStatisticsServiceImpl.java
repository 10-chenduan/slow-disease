package com.hospital.service.impl;



import com.hospital.domain.vo.report.FollowUpMonthlyCountRow;

import com.hospital.domain.entity.FollowUpRecord;

import com.hospital.domain.vo.report.HighRiskMonthRow;

import com.hospital.domain.vo.report.MonthlyAdverseEventPointVO;

import com.hospital.domain.vo.report.MonthlyCountPointVO;

import com.hospital.domain.vo.report.MonthlyRatePointVO;

import com.hospital.domain.vo.report.NamedSliceVO;

import com.hospital.domain.vo.report.ReportOverviewVO;

import com.hospital.domain.vo.report.TaskAdherenceBucketRow;

import com.hospital.domain.vo.report.TaskMonthAggRow;

import com.hospital.mapper.FollowUpRecordMapper;

import com.hospital.mapper.FollowUpTaskMapper;

import com.hospital.mapper.HealthRiskAssessmentMapper;

import com.hospital.mapper.MedicationReminderInstanceMapper;

import com.hospital.service.ReportStatisticsService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;


import java.time.LocalDate;

import java.time.LocalDateTime;

import java.time.LocalTime;

import java.time.YearMonth;

import java.util.ArrayList;

import java.util.LinkedHashMap;

import java.util.List;

import java.util.Map;

import java.util.stream.Collectors;



@Service

@Transactional(readOnly = true)

public class ReportStatisticsServiceImpl implements ReportStatisticsService {



    private static final int DEFAULT_TREND_MONTHS = 12;

    private static final int MAX_TREND_MONTHS = 36;



    @Autowired

    private FollowUpTaskMapper followUpTaskMapper;



    @Autowired

    private FollowUpRecordMapper followUpRecordMapper;



    @Autowired

    private HealthRiskAssessmentMapper healthRiskAssessmentMapper;



    @Autowired

    private MedicationReminderInstanceMapper medicationReminderInstanceMapper;



    @Override

    public ReportOverviewVO getOverview(Long doctorId, int trendMonths, Long diseaseTypeId) {

        int months = trendMonths > 0 ? trendMonths : DEFAULT_TREND_MONTHS;

        if (months > MAX_TREND_MONTHS) {

            months = MAX_TREND_MONTHS;

        }



        LocalDate today = LocalDate.now();

        YearMonth endYm = YearMonth.from(today);

        YearMonth startYm = endYm.minusMonths(months - 1L);

        LocalDate rangeStart = startYm.atDay(1);

        LocalDate rangeEnd = today;

        LocalDateTime rangeStartDt = rangeStart.atStartOfDay();

        LocalDateTime rangeEndDt = LocalDateTime.of(today, LocalTime.MAX);



        ReportOverviewVO vo = new ReportOverviewVO();

        vo.setTrendMonths(months);



        Map<String, TaskMonthAggRow> rehabMap = followUpTaskMapper

                .aggregateRehabCompletionByMonth(doctorId, rangeStart, rangeEnd, diseaseTypeId)

                .stream()

                .collect(Collectors.toMap(TaskMonthAggRow::getYearMonth, r -> r, (a, b) -> a, LinkedHashMap::new));

        vo.setRehabTaskCompletionTrend(buildRateSeries(rehabMap, startYm, months));



        Map<String, TaskMonthAggRow> routineMap = followUpTaskMapper

                .aggregateRoutineCompletionByMonth(doctorId, rangeStart, rangeEnd, diseaseTypeId)

                .stream()

                .collect(Collectors.toMap(TaskMonthAggRow::getYearMonth, r -> r, (a, b) -> a, LinkedHashMap::new));

        vo.setRoutineFollowCompletionTrend(buildRateSeries(routineMap, startYm, months));



        Map<String, FollowUpMonthlyCountRow> recordMap = followUpRecordMapper

                .countByFollowUpMonth(doctorId, rangeStart, rangeEnd, diseaseTypeId)

                .stream()

                .collect(Collectors.toMap(FollowUpMonthlyCountRow::getYearMonth, r -> r, (a, b) -> a, LinkedHashMap::new));

        vo.setFollowUpPlanExecutionTrend(buildPlanExecutionSeries(routineMap, recordMap, startYm, months));



        Map<String, TaskMonthAggRow> medMap = medicationReminderInstanceMapper

                .aggregateMedicationCompletionBySentMonth(doctorId, rangeStartDt, rangeEndDt, diseaseTypeId)

                .stream()

                .collect(Collectors.toMap(TaskMonthAggRow::getYearMonth, r -> r, (a, b) -> a, LinkedHashMap::new));

        vo.setMedicationReminderCompletionTrend(buildRateSeries(medMap, startYm, months));



        Map<String, HighRiskMonthRow> riskMap = healthRiskAssessmentMapper

                .countHighRiskDistinctPatientsByMonth(doctorId, rangeStart, rangeEnd, diseaseTypeId)

                .stream()

                .collect(Collectors.toMap(HighRiskMonthRow::getYearMonth, r -> r, (a, b) -> a, LinkedHashMap::new));

        vo.setHighRiskPatientTrend(buildCountSeries(riskMap, startYm, months));



        LocalDate adherenceStart = today.minusDays(29);

        TaskAdherenceBucketRow buckets = followUpTaskMapper

                .aggregatePatientTaskAdherenceBuckets(doctorId, adherenceStart, today, diseaseTypeId);

        vo.setPatientTaskAdherenceDistribution(buildAdherenceSlices(buckets));



        vo.setAdverseEventMonthly(buildAdverseFromRecords(rangeStart, rangeEnd, startYm, months));



        return vo;

    }



    private static List<MonthlyRatePointVO> buildRateSeries(

            Map<String, TaskMonthAggRow> byMonth, YearMonth startYm, int months) {

        List<MonthlyRatePointVO> list = new ArrayList<>();

        for (int i = 0; i < months; i++) {

            YearMonth ym = startYm.plusMonths(i);

            String key = ym.toString();

            TaskMonthAggRow row = byMonth.get(key);

            long completed = row != null && row.getCompleted() != null ? row.getCompleted() : 0L;

            long total = row != null && row.getTotal() != null ? row.getTotal() : 0L;

            double pct = total > 0 ? (completed * 100.0) / total : 0.0;

            MonthlyRatePointVO p = new MonthlyRatePointVO();

            p.setMonth(key);

            p.setLabel(ym.getYear() + "年" + ym.getMonthValue() + "月");

            p.setRatePercent(Math.round(pct * 10) / 10.0);

            p.setCompleted(completed);

            p.setTotal(total);

            list.add(p);

        }

        return list;

    }



    /**

     * 执行率：随访记录条数 / 计划类随访任务总数（分母为当月非取消随访任务数）。

     */

    private static List<MonthlyRatePointVO> buildPlanExecutionSeries(

            Map<String, TaskMonthAggRow> routineByMonth,

            Map<String, FollowUpMonthlyCountRow> recordsByMonth,

            YearMonth startYm,

            int months) {

        List<MonthlyRatePointVO> list = new ArrayList<>();

        for (int i = 0; i < months; i++) {

            YearMonth ym = startYm.plusMonths(i);

            String key = ym.toString();

            TaskMonthAggRow task = routineByMonth.get(key);

            FollowUpMonthlyCountRow rec = recordsByMonth.get(key);

            long planned = task != null && task.getTotal() != null ? task.getTotal() : 0L;

            long actual = rec != null && rec.getCnt() != null ? rec.getCnt() : 0L;

            double pct = planned > 0 ? Math.min(100.0, (actual * 100.0) / planned) : 0.0;

            MonthlyRatePointVO p = new MonthlyRatePointVO();

            p.setMonth(key);

            p.setLabel(ym.getYear() + "年" + ym.getMonthValue() + "月");

            p.setRatePercent(Math.round(pct * 10) / 10.0);

            p.setCompleted(actual);

            p.setTotal(planned);

            list.add(p);

        }

        return list;

    }



    private static List<MonthlyCountPointVO> buildCountSeries(

            Map<String, HighRiskMonthRow> byMonth, YearMonth startYm, int months) {

        List<MonthlyCountPointVO> list = new ArrayList<>();

        for (int i = 0; i < months; i++) {

            YearMonth ym = startYm.plusMonths(i);

            String key = ym.toString();

            HighRiskMonthRow row = byMonth.get(key);

            long c = row != null && row.getDistinctPatients() != null ? row.getDistinctPatients() : 0L;

            MonthlyCountPointVO p = new MonthlyCountPointVO();

            p.setMonth(key);

            p.setLabel(ym.getYear() + "年" + ym.getMonthValue() + "月");

            p.setCount(c);

            list.add(p);

        }

        return list;

    }



    private static List<NamedSliceVO> buildAdherenceSlices(TaskAdherenceBucketRow row) {

        List<NamedSliceVO> list = new ArrayList<>();

        if (row == null) {

            return list;

        }

        addNamedSlice(list, "高依从性（≥80%）", nz(row.getHighCount()));

        addNamedSlice(list, "中依从性（50%–80%）", nz(row.getMediumCount()));

        addNamedSlice(list, "低依从性（＜50%）", nz(row.getLowCount()));

        return list;

    }



    /**

     * 环形图三段均展示（含 0），前端可据此显示「暂无该档患者」。

     */

    private static void addNamedSlice(List<NamedSliceVO> list, String name, long v) {

        NamedSliceVO s = new NamedSliceVO();

        s.setName(name);

        s.setValue(v);

        list.add(s);

    }



    private static long nz(Long v) {

        return v != null ? v : 0L;

    }



    private List<MonthlyAdverseEventPointVO> buildAdverseFromRecords(
            LocalDate rangeStart, LocalDate rangeEnd, YearMonth startYm, int months) {

        List<FollowUpRecord> records = followUpRecordMapper.selectList(
                Wrappers.<FollowUpRecord>lambdaQuery()
                        .eq(FollowUpRecord::getFollowUpResult, 3)
                        .between(FollowUpRecord::getFollowUpDate, rangeStart, rangeEnd));

        Map<String, Long> countByMonth = records.stream()
                .filter(r -> r.getFollowUpDate() != null)
                .collect(Collectors.groupingBy(
                        r -> YearMonth.from(r.getFollowUpDate()).toString(),
                        Collectors.counting()));

        List<MonthlyAdverseEventPointVO> list = new ArrayList<>();

        for (int i = 0; i < months; i++) {

            YearMonth ym = startYm.plusMonths(i);

            String key = ym.toString();

            long c = countByMonth.getOrDefault(key, 0L);

            MonthlyAdverseEventPointVO p = new MonthlyAdverseEventPointVO();

            p.setMonth(key);

            p.setLabel(ym.getYear() + "年" + ym.getMonthValue() + "月");

            p.setPainIncreased((int) c);

            p.setFall(0);

            p.setUnplannedVisit(0);

            list.add(p);

        }

        return list;

    }

}

