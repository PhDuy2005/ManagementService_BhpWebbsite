package com.DoAn1.ManagementService.grpc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.DoAn1.ManagementService.service.StudentResolverGrpcApplicationService;

import io.grpc.BindableService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import management.v1.StudentResolver.ResolveStudentsRequest;
import management.v1.StudentResolver.ResolveStudentsResponse;
import management.v1.StudentResolver.ResolvedStudent;
import management.v1.StudentResolverServiceGrpc;

@Component
public class StudentResolverGrpcController extends StudentResolverServiceGrpc.StudentResolverServiceImplBase
        implements BindableService {
    private static final Logger log = LoggerFactory.getLogger(StudentResolverGrpcController.class);

    private final StudentResolverGrpcApplicationService studentResolverGrpcApplicationService;

    public StudentResolverGrpcController(
            StudentResolverGrpcApplicationService studentResolverGrpcApplicationService) {
        this.studentResolverGrpcApplicationService = studentResolverGrpcApplicationService;
    }

    @Override
    public void resolveStudents(ResolveStudentsRequest request,
            StreamObserver<ResolveStudentsResponse> responseObserver) {
        log.info(">>> gRPC resolveStudents called: schoolYear={}, studentIdCount={}",
                request.getSchoolYear(), request.getStudentIdsCount());

        Integer schoolYear;
        try {
            schoolYear = Integer.valueOf(request.getSchoolYear().trim());
        } catch (Exception exception) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("school_year phai la so nguyen hop le")
                    .withCause(exception)
                    .asRuntimeException());
            return;
        }

        var result = studentResolverGrpcApplicationService.resolveStudents(schoolYear, request.getStudentIdsList());
        ResolveStudentsResponse response = ResolveStudentsResponse.newBuilder()
                .addAllStudents(result.students().stream()
                        .map(student -> ResolvedStudent.newBuilder()
                                .setUserUuid(student.userUuid().toString())
                                .setStudentId(student.studentId())
                                .setFullname(student.fullName())
                                .build())
                        .toList())
                .addAllUnresolvedStudentIds(result.unresolvedStudentIds())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
        log.info(">>> gRPC resolveStudents completed: resolvedCount={}, unresolvedCount={}",
                response.getStudentsCount(), response.getUnresolvedStudentIdsCount());
    }
}
