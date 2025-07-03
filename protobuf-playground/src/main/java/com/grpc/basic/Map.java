package com.grpc.basic;

import com.grpc.models.section3.BodyStyle;
import com.grpc.models.section3.Car;
import com.grpc.models.section3.Dealer;

public class Map {
    public static void main(String[] args) {

        var car1 = Car.newBuilder()
                .setMake("honda")
                .setModel("civic")
                .setYear(2000)
                .setBodyStyle(BodyStyle.COUPE)
                .build();
        var car2 = Car.newBuilder()
                .setMake("honda")
                .setModel("accord")
                .setYear(2002)
                .setBodyStyle(BodyStyle.SEDAN)
                .build();

        var dealer = Dealer.newBuilder()
                .putInventory(car1.getYear(), car1)
                .putInventory(car2.getYear(), car2)
                .build();


        System.out.println(dealer);

        System.out.println("2002 ? : " + dealer.containsInventory(2002));
        System.out.println("2003 ? : "+ dealer.containsInventory(2003));

        System.out.println("2002 model: "+ dealer.getInventoryOrThrow(2002).getBodyStyle());

    }
}
