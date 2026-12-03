package com.gdufe.metacoin.controller;

import com.gdufe.metacoin.common.Result;
import com.gdufe.metacoin.dto.TransferRecordRequest;
import com.gdufe.metacoin.entity.TokenTransaction;
import com.gdufe.metacoin.service.MetaCoinAppService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final MetaCoinAppService appService;

    @PostMapping
    public Result<TokenTransaction> recordTransaction(@Valid @RequestBody TransferRecordRequest request) {
        return Result.ok("交易记录已同步至 MySQL", appService.recordTransaction(request));
    }

    @GetMapping
    public Result<List<TokenTransaction>> listTransactions(
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "txType", required = false) String txType,
            @RequestParam(value = "keyword", required = false) String keyword
    ) {
        return Result.ok(appService.listTransactions(address, txType, keyword));
    }

    @GetMapping("/{txHash}")
    public Result<TokenTransaction> getTransaction(@PathVariable("txHash") String txHash) {
        return Result.ok(appService.getTransactionByHash(txHash));
    }
}
