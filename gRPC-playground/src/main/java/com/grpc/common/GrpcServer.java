package com.grpc.common;

import com.grpc.bank_service.BankService;
import io.grpc.*;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class GrpcServer {

    private static final Logger log = LogManager.getLogger(GrpcServer.class);

    private final Server server;

    private GrpcServer(Server server){
        this.server = server;
    }

    public static GrpcServer create(BindableService... services){
        return create(6565, services);
    }

    public static GrpcServer create(int port, BindableService... services){
        //        <------------------ Alive Time Example ------------>

//        var builder = ServerBuilder.forPort(port)
//                .keepAliveTime(10, TimeUnit.SECONDS)
//                .keepAliveTimeout(1, TimeUnit.SECONDS)
//                .maxConnectionIdle(25, TimeUnit.SECONDS);
        //        <------------------ Alive Time Example ------------>

        return create(port, builder -> {
            Arrays.asList(services).forEach(builder::addService);
        });

//        var builder = ServerBuilder.forPort(port);
//        Arrays.asList(services).forEach(builder::addService);
//        return new GrpcServer(builder.build());
    }

    public static GrpcServer create(int port, Consumer<NettyServerBuilder> consumer){
        var builder = ServerBuilder.forPort(port);
        consumer.accept((NettyServerBuilder) builder);
        return new GrpcServer(builder.build());
    }

    public  GrpcServer start(){
        var services = server.getServices()
                .stream()
                .map(ServerServiceDefinition::getServiceDescriptor)
                .map(ServiceDescriptor::getName)
                .toList();

        try{
            server.start();
            log.info("Server started. listing on port {}. services: {}", server.getPort(), services);
            return this;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void await()  {
        try{
            server.awaitTermination();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void stop(){
        server.shutdownNow();
        log.info("Server stopped.");
    }

}
