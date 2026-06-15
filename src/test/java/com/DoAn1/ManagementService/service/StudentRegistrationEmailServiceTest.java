package com.DoAn1.ManagementService.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentDTO;

class StudentRegistrationEmailServiceTest {

    @Test
    void sendRegistrationConfirmationBuildsExpectedEmail() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        StudentRegistrationEmailService service = new StudentRegistrationEmailService(mailSender,
                "noreply@bhpmath.test");
        ResStudentDTO student = ResStudentDTO.builder()
                .fullName("Nguyen Van A")
                .phoneNumber("0900000001")
                .parentName("Nguyen Van B")
                .parentNumber("0900000002")
                .fbLink("https://facebook.com/student")
                .email("student@example.com")
                .school("High School")
                .className("10A1")
                .grades(Set.of(
                        ResGradeDTO.builder().id(11L).name("Grade 11").build(),
                        ResGradeDTO.builder().id(10L).name("Grade 10").build()))
                .build();

        service.sendRegistrationConfirmation(student);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage message = messageCaptor.getValue();
        assertThat(message.getFrom()).isEqualTo("noreply@bhpmath.test");
        assertThat(message.getTo()).containsExactly("student@example.com");
        assertThat(message.getSubject()).isEqualTo("Xác nhận thông tin tư vấn BHP Math");
        assertThat(message.getText())
                .contains("Lớp BHP Math đã ghi nhận thông tin tư vấn của bạn, bao gồm:")
                .contains("Họ tên học sinh: Nguyen Van A")
                .contains("Số điện thoại học sinh: 0900000001")
                .contains("Họ tên phụ huynh: Nguyen Van B")
                .contains("Số điện thoại phụ huynh: 0900000002")
                .contains("Các khối đăng kí: Grade 10, Grade 11")
                .contains("Trường học: High School")
                .contains("Lớp (trên trường): 10A1")
                .contains("Facebook: https://facebook.com/student")
                .contains("Chúng tôi sẽ liên hệ và tư vấn với bạn trong 24h");
    }
}
