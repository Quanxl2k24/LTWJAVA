package org.example.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    SUCCESS(200, "Thao tác thành công", HttpStatus.OK),
    BAD_REQUEST(400, "Yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),
    VALIDATION_ERROR(422, "Dữ liệu không thỏa mãn điều kiện kiểm tra", HttpStatus.UNPROCESSABLE_ENTITY),
    UNAUTHORIZED(401, "Chưa xác thực danh tính", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(403, "Bạn không có quyền truy cập tài nguyên này", HttpStatus.FORBIDDEN),
    NOT_FOUND(404, "Không tìm thấy tài nguyên yêu cầu", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED(405, "Phương thức HTTP không được hỗ trợ", HttpStatus.METHOD_NOT_ALLOWED),
    CONFLICT(409, "Dữ liệu đã tồn tại hoặc xảy ra xung đột", HttpStatus.CONFLICT),
    INTERNAL_SERVER_ERROR(500, "Lỗi hệ thống nội bộ, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR),

    // Business domain errors
    RESOURCE_NOT_FOUND(1001, "Tài nguyên không tồn tại trong hệ thống", HttpStatus.NOT_FOUND),
    RESOURCE_ALREADY_EXISTS(1002, "Tài nguyên đã tồn tại", HttpStatus.CONFLICT),
    USER_NOT_FOUND(2001, "Không tìm thấy thông tin người dùng", HttpStatus.NOT_FOUND),
    INVALID_CREDENTIALS(2002, "Email/Số điện thoại hoặc mật khẩu không chính xác", HttpStatus.UNAUTHORIZED),
    EMAIL_ALREADY_EXISTS(2003, "Email đã được đăng ký trên hệ thống", HttpStatus.CONFLICT),
    PHONE_ALREADY_EXISTS(2004, "Số điện thoại đã được đăng ký trên hệ thống", HttpStatus.CONFLICT),
    USER_INACTIVE(2005, "Tài khoản của bạn hiện đang bị tạm khóa", HttpStatus.FORBIDDEN),
    INVALID_TOKEN(2006, "Token không hợp lệ hoặc phiên đăng nhập đã hết hạn", HttpStatus.UNAUTHORIZED),
    ROLE_NOT_FOUND(2007, "Vai trò người dùng không tồn tại trong hệ thống", HttpStatus.NOT_FOUND),
    OLD_PASSWORD_INCORRECT(2008, "Mật khẩu hiện tại không chính xác", HttpStatus.BAD_REQUEST),
    PASSWORD_CONFIRMATION_MISMATCH(2009, "Xác nhận mật khẩu mới không trùng khớp", HttpStatus.BAD_REQUEST),
    CANNOT_DELETE_USER_WITH_DEPENDENCIES(2010, "Không thể xóa người dùng do đã có dữ liệu giao dịch hoặc hồ sơ liên quan", HttpStatus.CONFLICT),

    // Specialty domain errors
    SPECIALTY_NOT_FOUND(3001, "Không tìm thấy thông tin chuyên khoa yêu cầu", HttpStatus.NOT_FOUND),
    SPECIALTY_NAME_EXISTS(3002, "Tên chuyên khoa đã tồn tại trên hệ thống", HttpStatus.CONFLICT),
    SPECIALTY_SLUG_EXISTS(3003, "Đường dẫn slug chuyên khoa đã được sử dụng", HttpStatus.CONFLICT),
    CANNOT_DELETE_SPECIALTY_HAS_DOCTORS(3004, "Không thể xóa chuyên khoa do đang có bác sĩ trực thuộc. Vui lòng tắt hoạt động thay vì xóa.", HttpStatus.CONFLICT),

    // Examination Room domain errors
    ROOM_NOT_FOUND(4001, "Không tìm thấy thông tin phòng khám yêu cầu", HttpStatus.NOT_FOUND),
    ROOM_NUMBER_EXISTS(4002, "Số phòng khám đã tồn tại trong cùng khu nhà / tòa nhà", HttpStatus.CONFLICT),
    CANNOT_DELETE_ROOM_WITH_SCHEDULES(4003, "Không thể xóa phòng khám do đang có lịch làm việc của bác sĩ hoặc giao dịch liên kết. Vui lòng tắt hoạt động thay vì xóa.", HttpStatus.CONFLICT),

    // Time Slot domain errors
    SLOT_NOT_FOUND(5001, "Không tìm thấy khung giờ khám yêu cầu", HttpStatus.NOT_FOUND),
    SLOT_TIME_INVALID(5002, "Thời gian không hợp lệ: Giờ kết thúc phải lớn hơn giờ bắt đầu", HttpStatus.BAD_REQUEST),
    SLOT_OVERLAPPED_OR_EXISTS(5003, "Khung giờ khám bị trùng lặp với một khung giờ đã có", HttpStatus.CONFLICT),
    CANNOT_DELETE_SLOT_IN_USE(5004, "Không thể xóa khung giờ khám vì đã có ca trực của bác sĩ sử dụng khung giờ này", HttpStatus.CONFLICT),

    // Doctor Profile domain errors
    DOCTOR_PROFILE_NOT_FOUND(6001, "Không tìm thấy hồ sơ bác sĩ yêu cầu", HttpStatus.NOT_FOUND),
    DOCTOR_PROFILE_ALREADY_EXISTS(6002, "Người dùng này đã có hồ sơ bác sĩ trong hệ thống", HttpStatus.CONFLICT),
    INVALID_USER_ROLE(6003, "Tài khoản được chọn không có vai trò Bác sĩ (DOCTOR)", HttpStatus.BAD_REQUEST),
    SPECIALTY_INACTIVE(6004, "Chuyên khoa được chọn hiện đang tạm ngưng hoạt động", HttpStatus.BAD_REQUEST),

    // Medical Service domain errors
    MEDICAL_SERVICE_NOT_FOUND(7001, "Không tìm thấy thông tin dịch vụ khám", HttpStatus.NOT_FOUND),
    MEDICAL_SERVICE_ALREADY_EXISTS(7002, "Tên dịch vụ khám đã tồn tại trong phạm vi chuyên khoa này", HttpStatus.CONFLICT),
    INVALID_PRICE_RANGE(7003, "Khoảng giá lọc không hợp lệ: minPrice phải nhỏ hơn hoặc bằng maxPrice", HttpStatus.BAD_REQUEST),
    CONFLICTING_FILTERS(7004, "Bộ lọc xung đột: không thể đồng thời lọc theo specialtyId và generalOnly=true", HttpStatus.BAD_REQUEST),

    // Patient Profile domain errors
    PATIENT_PROFILE_NOT_FOUND(8001, "Không tìm thấy hồ sơ bệnh nhân yêu cầu", HttpStatus.NOT_FOUND),
    CANNOT_DELETE_PATIENT_PROFILE_WITH_APPOINTMENTS(8002, "Không thể xóa hồ sơ bệnh nhân do đã có lịch hẹn khám liên kết", HttpStatus.CONFLICT),

    // Doctor Schedule domain errors
    SCHEDULE_NOT_FOUND(9001, "Không tìm thấy lịch làm việc của bác sĩ", HttpStatus.NOT_FOUND),
    SCHEDULE_ALREADY_EXISTS(9002, "Bác sĩ đã có lịch làm việc trong khung giờ và ngày này", HttpStatus.CONFLICT),
    ROOM_INACTIVE(9003, "Phòng khám được chọn hiện đang tạm ngưng / bảo trì", HttpStatus.BAD_REQUEST),
    CANNOT_DELETE_SCHEDULE_WITH_APPOINTMENTS(9004, "Không thể xóa ca trực đã có lịch hẹn của bệnh nhân", HttpStatus.CONFLICT),

    // Appointment domain errors
    APPOINTMENT_NOT_FOUND(10001, "Không tìm thấy lịch hẹn khám", HttpStatus.NOT_FOUND),
    SCHEDULE_NOT_AVAILABLE(10002, "Ca trực này hiện không khả dụng để đặt lịch", HttpStatus.BAD_REQUEST),
    SCHEDULE_FULL(10003, "Ca trực đã đạt số lượng bệnh nhân tối đa", HttpStatus.CONFLICT),
    INVALID_APPOINTMENT_STATUS_TRANSITION(10004, "Không thể chuyển đổi trạng thái lịch hẹn theo yêu cầu", HttpStatus.BAD_REQUEST),

    // Payment domain errors
    PAYMENT_NOT_FOUND(11001, "Không tìm thấy thông tin thanh toán", HttpStatus.NOT_FOUND),
    PAYMENT_ALREADY_EXISTS(11002, "Lịch hẹn này đã được tạo giao dịch thanh toán", HttpStatus.CONFLICT),
    INVALID_PAYMENT_STATUS(11003, "Trạng thái thanh toán không hợp lệ để thực hiện thao tác này", HttpStatus.BAD_REQUEST),

    // Inventory & Supply domain errors
    SUPPLY_CATEGORY_NOT_FOUND(12001, "Không tìm thấy danh mục vật tư", HttpStatus.NOT_FOUND),
    SUPPLIER_NOT_FOUND(12002, "Không tìm thấy nhà cung cấp", HttpStatus.NOT_FOUND),
    SUPPLY_NOT_FOUND(12003, "Không tìm thấy vật tư y tế", HttpStatus.NOT_FOUND),
    SUPPLY_SKU_EXISTS(12004, "Mã SKU vật tư đã tồn tại", HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK(12005, "Số lượng tồn kho khả dụng không đủ để xuất", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
