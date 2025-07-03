package com.grpc.basic;

import com.grpc.models.section3.Credentials;
import com.grpc.models.section3.Email;
import com.grpc.models.section3.Phone;

public class OneOf {
    public static void main(String[] args) {
        var email = Email.newBuilder().setAddress("sam@gmail.com").setPassword("admin").build();
        var phone = Phone.newBuilder().setNumber(123456789).setCode(123).build();

        login(Credentials.newBuilder().setEmail(email).build());
        login(Credentials.newBuilder().setPhone(phone).build());

        // what will happen if we set both?
        // last one wins!
        login(Credentials.newBuilder()
//                .setEmail(email)
//                .setPhone(phone)
                .build());

    }

    private static void login(Credentials credentials){
        switch (credentials.getLoginTypeCase()){
            case LOGINTYPE_NOT_SET -> System.out.println("Value is not set");
            case EMAIL -> System.out.println("email -> " + credentials.getEmail());
            case PHONE -> System.out.println("phone -> " + credentials.getPhone());
        }
    }
}
