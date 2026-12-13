package org.example.feature.patientProfiles.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu yêu cầu tạo mới hồ sơ bệnh nhân")
public class CreatePatientProfileRequest {

    @Schema(description = "ID tài khoản chủ sở hữu (Chỉ ADMIN/STAFF truyền khi tạo hộ; PATIENT tự động lấy từ token)", example = "4")
    private Long userId;

    @NotBlank(message = "Họ và tên bệnh nhân không được để trống")
    @Size(min = 2, max = 100, message = "Họ và tên phải từ 2 đến 100 ký tự")
    @Schema(description = "Họ và tên bệnh nhân", example = "Nguyễn Văn Bé", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "Số điện thoại không hợp lệ (cần 10 chữ số)")
    @Schema(description = "Số điện thoại liên hệ", example = "0912345678", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @Size(max = 20, message = "Số CCCD/BHYT không được vượt quá 20 ký tự")
    @Schema(description = "Số CCCD hoặc mã thẻ BHYT", example = "001201009999")
    private String identityCard;

    @NotNull(message = "Ngày sinh không được để trống")
    @Past(message = "Ngày sinh phải là ngày trong quá khứ")
    @Schema(description = "Ngày tháng năm sinh (YYYY-MM-DD)", example = "2015-05-10", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateOfBirth;

    @NotBlank(message = "Giới tính không được để trống")
    @Pattern(regexp = "^(male|female|other)$", message = "Giới tính chỉ nhận: male, female, other")
    @Schema(description = "Giới tính", example = "male", allowableValues = {"male", "female", "other"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String gender;

    @Size(max = 500, message = "Địa chỉ không được vượt quá 500 ký tự")
    @Schema(description = "Địa chỉ cư trú", example = "Số 10 Phố Huế, Hà Nội")
    private String address;

    @Size(max = 5000, message = "Tiền sử bệnh án không được vượt quá 5000 ký tự")
    @Schema(description = "Tiền sử bệnh án, dị ứng thuốc", example = "Dị ứng hải sản")
    private String medicalHistory;
}
