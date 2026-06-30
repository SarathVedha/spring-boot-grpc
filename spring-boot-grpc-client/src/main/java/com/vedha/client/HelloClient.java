package com.vedha.client;

import com.vedha.grpc.hello.HelloGrpc;
import com.vedha.grpc.hello.HelloRequest;
import com.vedha.grpc.hello.HelloResponse;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.stereotype.Component;

@Component
@ImportGrpcClients(target = "hello", types = HelloGrpc.HelloBlockingStub.class) // it will use specific url
//@ImportGrpcClients(basePackages = "com.vedha.hello") // it will use specific url
public class HelloClient {

    private final HelloGrpc.HelloBlockingStub helloService;

    public HelloClient(HelloGrpc.HelloBlockingStub helloService) {
        this.helloService = helloService;
    }

    public String callHello(String name) {

        HelloRequest helloRequest = HelloRequest.newBuilder().setName(name).build();

        HelloResponse response = helloService.sayHello(helloRequest);
        System.out.println("response = " + response);

        return response.getMessage();
    }
}
