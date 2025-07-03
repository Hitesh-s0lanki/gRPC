package com.grpc.basic;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.InvalidProtocolBufferException;
import com.grpc.models.section1.PersonOuterClass;

public class PerformanceTest {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {

        var protoPerson = PersonOuterClass.Person.newBuilder()
                .setName("hitesh")
                .setAge(12)
                .setEmail("hiteshsolanki4623@gmail.com")
                .setEmployed(true)
                .setSalary(1000.2345)
                .setBankAccountNumber(123456789012L)
                .setBalance(-10000)
                .build();

        var jsonPerson = new JsonPerson(
                "hitesh",
                12,
                "hiteshsolanki4623@gmail.com",
                true,
                1000.2345,
                123456789012L,
                -10000
        );

        json(jsonPerson);
        proto(protoPerson);

        for (int i = 0; i < 5; i++) {
            runTest("json", () -> json(jsonPerson));
            runTest("proto", () -> proto(protoPerson));
        }

    }

    private static void proto(PersonOuterClass.Person person){
        try {
            var bytes = person.toByteArray();
//            System.out.println("Proto bytes length: "+ bytes.length);
            PersonOuterClass.Person.parseFrom(bytes);
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException(e);
        }
    }

    private static void json(JsonPerson person){
        try{
            var bytes = mapper.writeValueAsBytes(person);
//            System.out.println("JSON bytes length: "+ bytes.length);
            mapper.readValue(bytes, JsonPerson.class);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    private static void runTest(String testName, Runnable runnable){
        var start = System.currentTimeMillis();
        for (int i = 0; i < 5_000_000; i++) {
            runnable.run();
        }
        var end = System.currentTimeMillis();

        System.out.println(testName + " Time Taken -> " + (end - start));
    }

}
