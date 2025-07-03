package com.grpc.version;

import com.google.protobuf.InvalidProtocolBufferException;
import com.grpc.version.parser.V1Parser;
import com.grpc.version.parser.V2Parser;
import com.proto.models.section5.v2.Television;
import com.proto.models.section5.v2.Type;

public class V2VersionCompatibility {
    public static void main(String[] args) throws InvalidProtocolBufferException {

        var tv = Television.newBuilder()
                .setBrand("samsung")
                .setModel(2019)
                .setType(Type.UHD)
                .build();

        V1Parser.parse(tv.toByteArray());
        V2Parser.parse(tv.toByteArray());
//        V3Parser.parse(tv.toByteArray());

    }
}
