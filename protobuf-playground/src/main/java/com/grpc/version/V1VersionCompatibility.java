package com.grpc.version;

import com.google.protobuf.InvalidProtocolBufferException;
import com.grpc.version.parser.V1Parser;
import com.grpc.version.parser.V2Parser;
import com.grpc.version.parser.V3Parser;
import com.proto.models.section5.v1.Television;

public class V1VersionCompatibility {

    public static void main(String[] args) throws InvalidProtocolBufferException {
        var tv = Television.newBuilder()
                .setBrand("samsung")
                .setYear(2019)
                .build();

        V1Parser.parse(tv.toByteArray());
        V2Parser.parse(tv.toByteArray());
        V3Parser.parse(tv.toByteArray());
    }
}
