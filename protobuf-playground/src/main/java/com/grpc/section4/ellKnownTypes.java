package com.grpc.section4;

import com.google.protobuf.Int32Value;
import com.google.protobuf.Timestamp;
import com.proto.models.section4.Sample;

import java.time.Instant;

public class ellKnownTypes {
    public static void main(String[] args) {

        var sample = Sample.newBuilder()
                .setAge(Int32Value.of(12))
                .setLoginTime(Timestamp.newBuilder().setSeconds(Instant.now().getEpochSecond()).build())
                .build();

        System.out.println(Instant.ofEpochSecond(sample.getLoginTime().getSeconds()));

    }
}
