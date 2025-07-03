package com.grpc.aggregator.service;

import com.proto.models.user.UserInformation;
import com.proto.models.user.UserInformationRequest;
import com.proto.models.user.UserServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub client;

    public UserInformation getUserInformation(int userId){
        var request = UserInformationRequest.newBuilder()
                .setUserId(userId)
                .build();

        return this.client.getUserInformation(request);
    }

}
