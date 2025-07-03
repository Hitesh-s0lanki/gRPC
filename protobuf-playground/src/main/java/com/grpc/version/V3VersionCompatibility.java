package com.grpc.version;

import com.google.protobuf.InvalidProtocolBufferException;
import com.grpc.version.parser.V1Parser;
import com.grpc.version.parser.V2Parser;
import com.grpc.version.parser.V3Parser;
import com.proto.models.section5.v3.Television;
import com.proto.models.section5.v3.Type;

public class V3VersionCompatibility {
    public static void main(String[] args) throws InvalidProtocolBufferException {

        var tv = Television.newBuilder()
                .setBrand("samsung")
                .setType(Type.UHD)
                .build();

        V1Parser.parse(tv.toByteArray());
        V2Parser.parse(tv.toByteArray());
        V3Parser.parse(tv.toByteArray());

    }
}
