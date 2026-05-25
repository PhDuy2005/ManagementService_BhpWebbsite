package com.DoAn1.ManagementService.domain.responseDTO;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResLessonAttendanceCandidateDTO {
    @JsonProperty("user_uuid")
    private UUID userUuid;

    @JsonProperty("student_id")
    private String studentId;

    @JsonProperty("user_fullname")
    private String fullName;

    @JsonProperty("week_left")
    private Integer weekLeft;

    @JsonProperty("previous_same_week_lesson_type_attendance")
    private ResAttendanceDTO.PreviousAttendanceInfo previousAttendance;
}
