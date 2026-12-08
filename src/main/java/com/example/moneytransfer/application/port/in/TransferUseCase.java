package com.example.moneytransfer.application.port.in;

import com.example.moneytransfer.application.dto.TransferCommand;
import com.example.moneytransfer.application.dto.TransferResult;

import java.util.List;

public interface TransferUseCase {

    TransferResult transfer(TransferCommand command);

    TransferResult get(String transferId);

    List<TransferResult> listForAccount(String accountId);
}
