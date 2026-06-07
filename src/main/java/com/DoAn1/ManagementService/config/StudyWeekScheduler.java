package com.DoAn1.ManagementService.config;

import java.time.LocalDate;
import java.time.ZoneId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.DoAn1.ManagementService.service.StudyWeekService;

@Component
public class StudyWeekScheduler {
    private static final Logger log = LoggerFactory.getLogger(StudyWeekScheduler.class);
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Bangkok");

    private final StudyWeekService studyWeekService;

    public StudyWeekScheduler(StudyWeekService studyWeekService) {
        this.studyWeekService = studyWeekService;
    }

    @Scheduled(cron = "0 0 2 * * SAT", zone = "Asia/Bangkok")
    public void ensureNextTwoStudyWeeks() {
        LocalDate currentDate = LocalDate.now(BUSINESS_ZONE);
        log.info(">>> Weekly study week scheduler started: currentDate={}", currentDate);
        try {
            int createdCount = studyWeekService.ensureNextTwoStudyWeeks(currentDate).size();
            log.info(">>> Weekly study week scheduler completed: currentDate={}, createdCount={}",
                    currentDate, createdCount);
        } catch (RuntimeException ex) {
            log.error(">>> Weekly study week scheduler failed: currentDate={}", currentDate, ex);
        }
    }
}
