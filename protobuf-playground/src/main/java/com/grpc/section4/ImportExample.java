package com.grpc.section4;

import com.proto.models.common.Address;
import com.proto.models.common.BodyStyle;
import com.proto.models.common.Car;
import com.proto.models.section4.Person;

public class ImportExample {
    public static void main(String[] args) {
        var address = Address.newBuilder().setCity("atlanta").build();
        var car = Car.newBuilder().setBodyStyle(BodyStyle.COUPE).build();
        var person = Person.newBuilder()
                .setName("sam")
                .setAge(12)
                .setCar(car)
                .setAddress(address)
                .build();

        System.out.println(person);
    }
}
