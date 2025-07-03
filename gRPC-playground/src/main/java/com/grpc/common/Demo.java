package com.grpc.common;

import com.grpc.bank_service.BankService;
import com.grpc.deadline_example.DeadlineBankService;
import com.grpc.server_interceptors.interceptors.ApiKeyValidationInterceptor;
import com.grpc.server_interceptors.interceptors.GzipResponseInterceptor;
import com.grpc.server_interceptors.interceptors.UserTokenInterceptor;

public class Demo {
    public static void main(String[] args) {

        GrpcServer.create(6565,builder -> {
                    builder.addService(new BankService())
                    .intercept(new UserTokenInterceptor());
                })
                .start()
                .await();


//        GrpcServer
////                .create(new BankService(), new TransferService())
////                .create(new FlowControlService())
////                .create(new BankService())
//                .create(6565, builder -> {
//                    builder.addService(new BankService())
//                            .intercept(new GzipResponseInterceptor());
//                })
//                .start()
//                .await();
    }

    private static class BankInstance1 {
        public static void main(String[] args) {
            GrpcServer.create(new BankService())
                    .start()
                    .await();
        }
    }

    private static class BankInstance2 {
        public static void main(String[] args) {
            GrpcServer.create(7575, new BankService())
                    .start()
                    .await();
        }
    }
}
