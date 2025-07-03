package com.grpc.basic;

import com.grpc.models.section2.Library;
import com.grpc.models.section3.Address;
import com.grpc.models.section3.Car;
import com.grpc.models.section3.Dealer;
import com.grpc.models.section3.School;

public class DefaultValues {
    public static void main(String[] args) {
        var school = School.newBuilder().build();

        System.out.println("The default id of the School -> " + school.getId());
        System.out.println("The default name of the School -> " + school.getName());
        System.out.println("The default address of the School -> " + school.getAddress().getCity());


        System.out.println("is default? : " + school.getAddress().equals(Address.getDefaultInstance()));

        // has
        System.out.println("has address? " + school.hasAddress());

        // collection
        var lib = Library.newBuilder().build();
        System.out.println(lib.getBooksList());

        // map
        var dealer = Dealer.newBuilder().build();
        System.out.println(dealer.getInventoryMap());

        // enum
        var car = Car.newBuilder().build();
        System.out.println(car.getBodyStyle());
    }
}
