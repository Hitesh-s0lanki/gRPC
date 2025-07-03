package com.grpc.basic;

import com.grpc.models.section3.Address;
import com.grpc.models.section3.School;
import com.grpc.models.section3.Student;

public class Composition {

    public static void main(String[] args) {
        // create address
        Address address = Address.newBuilder()
                .setStreet("123 main st")
                .setCity("atlanta")
                .setState("GA")
                .build();

        // create student
        Student student = Student.newBuilder()
                .setName("sam")
                .setAddress(address)
                .build();

        // create school
        School school = School.newBuilder()
                .setId(1)
                .setName("high school")
                .setAddress(address.toBuilder().setStreet("234 main st").build())
                .build();

        System.out.println("school: " + school);
        System.out.println("student: " + student);
    }

}
