package com.vedha.service;

import com.vedha.grpc.hello.HelloGrpc;
import com.vedha.grpc.hello.HelloRequest;
import com.vedha.grpc.hello.HelloResponse;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

// grpc server will run on 9090 port
@GrpcService
public class HelloServiceImpl extends HelloGrpc.HelloImplBase {

    // winget install -e --id fullstorydev.grpcurl
    // grpcurl -plaintext localhost:9090 grpc.health.v1.Health/Check
    // grpcurl -plaintext -d '{"name": "sarath"}' localhost:9090 Hello.SayHello
    @Override
    public void sayHello(HelloRequest request, StreamObserver<HelloResponse> responseObserver) {

        System.out.println("request = " + request);

        String message = "Hello, %s".formatted(request.getName());
        HelloResponse response = HelloResponse.newBuilder().setMessage(message).build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
