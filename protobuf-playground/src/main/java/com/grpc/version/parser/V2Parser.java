package com.grpc.version.parser;

import com.google.protobuf.InvalidProtocolBufferException;
import com.proto.models.section5.v2.Television;

public class V2Parser {
    public static void parse(byte[] bytes) throws InvalidProtocolBufferException {
        var tv = Television.parseFrom(bytes);
        System.out.println("brand: " + tv.getBrand());
        System.out.println("model:  " + tv.getModel());
        System.out.println("type: " + tv.getType());
    }
}
