package com.grpc.version.parser;

import com.google.protobuf.InvalidProtocolBufferException;
import com.proto.models.section5.v3.Television;

public class V3Parser {
    public static void parse(byte[] bytes) throws InvalidProtocolBufferException {
        var tv = Television.parseFrom(bytes);
        System.out.println("brand: " + tv.getBrand());
        System.out.println("type: " + tv.getType());
    }
}
