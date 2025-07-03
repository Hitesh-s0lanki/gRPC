package com.grpc.user.service.handler;

import org.springframework.stereotype.Service;

import com.grpc.user.exceptions.InsufficientBalanceException;
import com.grpc.user.exceptions.InsufficientSharesException;
import com.grpc.user.exceptions.UnknownTickerException;
import com.grpc.user.exceptions.UnknownUserException;
import com.grpc.user.repository.CustomerRepo;
import com.grpc.user.repository.PortfolioItemRepo;
import com.grpc.user.utils.EntityMessageMapper;
import com.proto.models.common.Ticker;
import com.proto.models.user.StockTradeRequest;
import com.proto.models.user.StockTradeResponse;

import jakarta.transaction.Transactional;

@Service
public class StockTradeRequestHandler {

    private final CustomerRepo customerRepo;
    private final PortfolioItemRepo portfolioItemRepo;

    public StockTradeRequestHandler(CustomerRepo customerRepo, PortfolioItemRepo portfolioItemRepo) {
        this.customerRepo = customerRepo;
        this.portfolioItemRepo = portfolioItemRepo;
    }

    @Transactional
    public StockTradeResponse buyStock(StockTradeRequest request) {
        // validate the ticker
        this.validateTicker(request.getTicker());

        var user = this.customerRepo.findById(request.getUserId())
                .orElseThrow(() -> new UnknownUserException(request.getUserId()));

        var totalPrice = request.getQuantity() * request.getPrice();
        this.validateUserBalance(user.getId(), user.getBalance(), totalPrice);

        // Update the User and stock
        user.setBalance(user.getBalance() - totalPrice);
        this.portfolioItemRepo.findByUserIdAndTicker(user.getId(), request.getTicker())
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + request.getQuantity()),
                        () -> this.portfolioItemRepo.save(EntityMessageMapper.toPortfolioItem(request)));

        return EntityMessageMapper.toStockTradeResponse(request, user.getBalance());
    }

    @Transactional
    public StockTradeResponse sellStock(StockTradeRequest request) {
        // validate
        this.validateTicker(request.getTicker());
        var user = this.customerRepo.findById(request.getUserId())
                .orElseThrow(() -> new UnknownUserException(request.getUserId()));
        var portfolioItem = this.portfolioItemRepo.findByUserIdAndTicker(user.getId(), request.getTicker())
                .filter(pi -> pi.getQuantity() >= request.getQuantity())
                .orElseThrow(() -> new InsufficientSharesException(user.getId()));

        // valid request
        var totalPrice = request.getQuantity() * request.getPrice();
        user.setBalance(user.getBalance() + totalPrice);
        portfolioItem.setQuantity(portfolioItem.getQuantity() - request.getQuantity());
        return EntityMessageMapper.toStockTradeResponse(request, user.getBalance());
    }

    private void validateTicker(Ticker ticker) {
        if (Ticker.UNKNOWN.equals(ticker)) {
            throw new UnknownTickerException();
        }
    }

    private void validateUserBalance(Integer userId, Integer userBalance, Integer totalPrice) {
        if (totalPrice > userBalance) {
            throw new InsufficientBalanceException(userId);
        }
    }
}
