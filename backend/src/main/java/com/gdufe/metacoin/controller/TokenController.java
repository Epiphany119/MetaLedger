package com.gdufe.metacoin.controller;

import com.gdufe.metacoin.common.Result;
import com.gdufe.metacoin.dto.BalanceResponse;
import com.gdufe.metacoin.dto.TokenOverviewResponse;
import com.gdufe.metacoin.service.MetaCoinAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/token")
@RequiredArgsConstructor
public class TokenController {

    private final MetaCoinAppService appService;

    @GetMapping("/overview")
    public Result<TokenOverviewResponse> getOverview(
            @RequestParam(value = "contractAddress", required = false) String contractAddress
    ) {
        return Result.ok(appService.getOverview(contractAddress));
    }

    @GetMapping("/balance/{address}")
    public Result<BalanceResponse> getBalance(
            @PathVariable("address") String address,
            @RequestParam(value = "contractAddress", required = false) String contractAddress
    ) {
        return Result.ok(appService.queryBalance(address, contractAddress));
    }
}
