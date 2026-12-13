package org.example.feature.doctorschedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết ca trực của bác sĩ")
public class DoctorScheduleResponse {

    private Long id;
    private Long doctorId;
    private String doctorName;
    private String doctorTitle;
    private Integer specialtyId;
    private String specialtyName;
    private Integer roomId;
    private String roomNumber;
    private String building;
    private LocalDate workDate;
    private Integer slotId;
    private LocalTime startTime;
    private LocalTime endTime;
    private String session;
    private Integer maxPatients;
    private String status;
}
