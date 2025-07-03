package com.grpc.basic;

import com.grpc.models.section1.PersonOuterClass;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Serialization {
    private static final Path PATH = Path.of("person.out");

    public static void main(String[] args) throws IOException {

        PersonOuterClass.Person person = PersonOuterClass.Person.newBuilder()
                .setName("Hitesh")
                .setAge(22)
                .setEmail("hiteshsolanki4623@gmail.com")
                .setEmployed(false)
                .setSalary(1000.2345)
                .setBankAccountNumber(123456789012L)
                .setBalance(123456723)
                .build();

        serialize(person);

        PersonOuterClass.Person message = deserialize();

        System.out.println(message);
    }

    public static void serialize(PersonOuterClass.Person person) throws IOException {
        try(var stream = Files.newOutputStream(PATH)) {
            person.writeTo(stream);
        }
    }

    public static PersonOuterClass.Person deserialize() throws IOException {
        try(var stream = Files.newInputStream(PATH)){
            return PersonOuterClass.Person.parseFrom(stream);
        }
    }
}
