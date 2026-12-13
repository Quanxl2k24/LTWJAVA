package org.example.feature.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết lịch hẹn khám")
public class AppointmentResponse {
    private Long id;
    private String appointmentCode;
    private Long patientProfileId;
    private String patientName;
    private String patientPhone;
    private Long doctorId;
    private String doctorName;
    private Long scheduleId;
    private LocalDate appointmentDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomNumber;
    private Integer serviceId;
    private String serviceName;
    private Integer queueNumber;
    private String symptoms;
    private String status;
    private String cancellationReason;
    private Instant createdAt;
    private List<AppointmentLogItem> logs;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppointmentLogItem {
        private Long id;
        private String oldStatus;
        private String newStatus;
        private String changedByName;
        private String note;
        private Instant createdAt;
    }
}
