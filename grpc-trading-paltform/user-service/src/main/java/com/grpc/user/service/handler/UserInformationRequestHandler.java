package com.grpc.user.service.handler;

import org.springframework.stereotype.Service;

import com.grpc.user.exceptions.UnknownUserException;
import com.grpc.user.repository.CustomerRepo;
import com.grpc.user.repository.PortfolioItemRepo;
import com.grpc.user.utils.EntityMessageMapper;
import com.proto.models.user.UserInformation;
import com.proto.models.user.UserInformationRequest;

@Service
public class UserInformationRequestHandler {

    private final CustomerRepo customerRepo;
    private final PortfolioItemRepo portfolioItemRepo;

    public UserInformationRequestHandler(CustomerRepo customerRepo, PortfolioItemRepo portfolioItemRepo) {
        this.customerRepo = customerRepo;
        this.portfolioItemRepo = portfolioItemRepo;
    }

    public UserInformation getUserInformation(UserInformationRequest request) {
        var user = this.customerRepo.findById(request.getUserId())
                .orElseThrow(() -> new UnknownUserException(request.getUserId()));

        var portfolioItems = this.portfolioItemRepo.findAllByUserId(request.getUserId());

        return EntityMessageMapper.toUserInformation(user, portfolioItems);
    }

}
