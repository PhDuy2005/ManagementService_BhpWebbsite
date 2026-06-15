package com.DoAn1.ManagementService.service;

import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentDTO;

@Service
public class StudentRegistrationEmailService {
    private static final Logger log = LoggerFactory.getLogger(StudentRegistrationEmailService.class);
    private static final String MISSING_VALUE = "Chưa cung cấp";

    private final JavaMailSender mailSender;
    private final String mailFrom;

    public StudentRegistrationEmailService(JavaMailSender mailSender, @Value("${app.mail.from:}") String mailFrom) {
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
    }

    @Async
    public void sendRegistrationConfirmation(ResStudentDTO student) {
        if (student == null || !StringUtils.hasText(student.getEmail())) {
            log.warn(">>> Skipping student registration confirmation email because recipient email is missing");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (StringUtils.hasText(mailFrom)) {
                message.setFrom(mailFrom);
            }
            message.setTo(student.getEmail());
            message.setSubject("Xác nhận thông tin tư vấn BHP Math");
            message.setText(buildRegistrationConfirmationBody(student));
            mailSender.send(message);
            log.info(">>> Student registration confirmation email sent: email={}", student.getEmail());
        } catch (MailException exception) {
            log.warn(">>> Failed to send student registration confirmation email: email={}", student.getEmail(),
                    exception);
        }
    }

    private String buildRegistrationConfirmationBody(ResStudentDTO student) {
        return String.join(System.lineSeparator(),
                "Lớp BHP Math đã ghi nhận thông tin tư vấn của bạn, bao gồm:",
                "",
                "Họ tên học sinh: " + valueOrMissing(student.getFullName()),
                "Số điện thoại học sinh: " + valueOrMissing(student.getPhoneNumber()),
                "Họ tên phụ huynh: " + valueOrMissing(student.getParentName()),
                "Số điện thoại phụ huynh: " + valueOrMissing(student.getParentNumber()),
                "Các khối đăng kí: " + formatGrades(student.getGrades()),
                "Trường học: " + valueOrMissing(student.getSchool()),
                "Lớp (trên trường): " + valueOrMissing(student.getClassName()),
                "Facebook: " + valueOrMissing(student.getFbLink()),
                "",
                "Chúng tôi sẽ liên hệ và tư vấn với bạn trong 24h");
    }

    private String formatGrades(Set<ResGradeDTO> grades) {
        if (grades == null || grades.isEmpty()) {
            return MISSING_VALUE;
        }

        String gradeNames = grades.stream()
                .map(ResGradeDTO::getName)
                .filter(StringUtils::hasText)
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.joining(", "));

        return StringUtils.hasText(gradeNames) ? gradeNames : MISSING_VALUE;
    }

    private String valueOrMissing(String value) {
        return StringUtils.hasText(value) ? value : MISSING_VALUE;
    }
}
