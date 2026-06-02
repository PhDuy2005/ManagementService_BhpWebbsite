# API Guide 21 - gRPC Student Resolver

## 1. Mục đích module

Module này là cổng gRPC đầu tiên của `ManagementService`.

Hiện tại:
- REST vẫn là interface chính trên port `8081`
- gRPC chạy song song trên port `9092`
- chỉ duy nhất 1 service gRPC được expose:
  - `management.v1.StudentResolverService`

Mục tiêu nghiệp vụ:
- nhận `schoolYear`
- nhận danh sách `studentId`
- resolve sang danh sách học sinh hợp lệ trong `ManagementService`
- trả thêm danh sách `studentId` không resolve được

---

## 2. Proto hiện tại

Proto nguồn:
- `../proto/management/v1/student_resolver.proto`

Nội dung nghiệp vụ:

```proto
syntax = "proto3";
package management.v1;

service StudentResolverService {
  rpc ResolveStudents(ResolveStudentsRequest) returns (ResolveStudentsResponse);
}

message ResolveStudentsRequest {
  string school_year = 1;
  repeated string student_ids = 2;
}

message ResolveStudentsResponse {
  repeated ResolvedStudent students = 1;
  repeated string unresolved_student_ids = 2;
}

message ResolvedStudent {
  string user_uuid = 1;
  string student_id = 2;
  string fullname = 3;
}
```

---

## 3. Runtime hiện tại

### 3.1 Port

- REST:
  - `server.port=8081`
- gRPC:
  - `grpc.server.port=9092`

### 3.2 Class runtime liên quan

- `GrpcServerProperties`
- `GrpcServerLifecycle`
- `StudentResolverGrpcController`
- `StudentResolverGrpcApplicationService`

### 3.3 Generated classes

Được sinh từ Gradle protobuf task:
- `management.v1.StudentResolver`
- `management.v1.StudentResolverServiceGrpc`

---

## 4. Cách start gRPC

Không cần start riêng.

Khi start `ManagementService`, app sẽ:
- start REST server ở `8081`
- đồng thời start gRPC server ở `9092`

### 4.1 Chạy bằng Gradle

```powershell
.\gradlew.bat bootRun
```

### 4.2 Chạy bằng IDE

Chạy `ManagementServiceApplication` như bình thường.

Khi app lên thành công, gRPC cũng sẽ lên cùng process đó.

### 4.3 Dấu hiệu gRPC đã start

Trong log sẽ có dòng kiểu:

```text
>>> gRPC server started on port 9092 with 1 service(s)
```

Nếu muốn tắt gRPC mà vẫn giữ REST:
- set thêm property:

```properties
grpc.server.enabled=false
```

---

## 5. Contract gRPC

### 5.1 Service

`management.v1.StudentResolverService`

### 5.2 Method

`ResolveStudents`

### 5.3 Input

`ResolveStudentsRequest`

```json
{
  "school_year": "2027",
  "student_ids": ["10001", "10002", "10003"]
}
```

Ghi chú:
- `school_year` hiện đang truyền dạng `string` theo proto
- backend parse sang `Integer`
- `student_ids` sẽ được:
  - trim
  - loại bỏ chuỗi rỗng
  - loại bỏ trùng lặp theo thứ tự xuất hiện đầu tiên

### 5.4 Output

`ResolveStudentsResponse`

```json
{
  "students": [
    {
      "user_uuid": "019f....",
      "student_id": "10001",
      "fullname": "Nguyen Van A"
    }
  ],
  "unresolved_student_ids": ["10003"]
}
```

---

## 6. Luồng xử lý

1. gRPC client gọi `ResolveStudents`
2. `StudentResolverGrpcController` nhận request
3. validate và parse `school_year`
4. gọi `StudentResolverGrpcApplicationService`
5. service dùng:
   - `StudentRepository.findByStudentIdInAndSchoolYear(...)`
6. map kết quả thành:
   - `students`
   - `unresolved_student_ids`
7. trả response qua gRPC

---

## 7. Rule nghiệp vụ hiện tại

- chỉ resolve theo đúng cặp:
  - `studentId`
  - `schoolYear`
- 1 `studentId` không tồn tại trong `schoolYear` đó sẽ rơi vào:
  - `unresolved_student_ids`
- response hiện chỉ trả:
  - `user_uuid`
  - `student_id`
  - `fullname`

---

## 8. Error handling hiện tại

### 8.1 `school_year` không parse được

Backend trả gRPC error:
- `INVALID_ARGUMENT`

Description:

```text
school_year phai la so nguyen hop le
```

### 8.2 Trường hợp không tìm thấy học sinh

Không ném error toàn request.

Thay vào đó:
- học sinh tìm thấy -> đưa vào `students`
- học sinh không tìm thấy -> đưa vào `unresolved_student_ids`

---

## 9. Logging của gRPC

Có logging.

Hiện tại gRPC dùng cùng hệ thống logging của Spring Boot:
- `SLF4J`
- log level theo config chung của app

### 9.1 Log hiện có

Khi gRPC server start:

```text
>>> gRPC server started on port 9092 with 1 service(s)
```

Khi gọi method:

```text
>>> gRPC resolveStudents called: schoolYear=2027, studentIdCount=3
>>> gRPC resolveStudents completed: resolvedCount=2, unresolvedCount=1
```

### 9.2 Chưa có gì ở mức wire log

Hiện tại chưa bật:
- full request body dump ở cấp transport
- HTTP/2 frame logging
- interceptor log chi tiết payload

Nghĩa là:
- có log nghiệp vụ
- chưa có deep gRPC wire logging

Nếu sau này cần, có thể thêm:
- gRPC `ServerInterceptor`
- request/response logging theo method

---

## 10. Gợi ý test nhanh

Nếu dùng `grpcurl`, có thể test kiểu:

```bash
grpcurl -plaintext -d "{\"school_year\":\"2027\",\"student_ids\":[\"10001\",\"10002\"]}" localhost:9092 management.v1.StudentResolverService/ResolveStudents
```

Lưu ý:
- command này giả định server đang chạy local
- hiện tại guide này chỉ mô tả contract, không ép tool test cụ thể

---

## 11. Phạm vi hiện tại

Hiện tại gRPC mới chỉ phục vụ:
- `StudentResolverService`

Các module còn lại vẫn chỉ chạy qua REST trên `8081`.
