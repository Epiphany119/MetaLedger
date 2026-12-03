package com.gdufe.metacoin.controller;

import com.gdufe.metacoin.common.Result;
import com.gdufe.metacoin.dto.AddressBookRequest;
import com.gdufe.metacoin.entity.AddressBook;
import com.gdufe.metacoin.service.MetaCoinAppService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address-book")
@RequiredArgsConstructor
public class AddressBookController {

    private final MetaCoinAppService appService;

    @GetMapping
    public Result<List<AddressBook>> list(
            @RequestParam(value = "ownerAddress", required = false) String ownerAddress
    ) {
        return Result.ok(appService.listAddressBook(ownerAddress));
    }

    @PostMapping
    public Result<AddressBook> create(@Valid @RequestBody AddressBookRequest request) {
        return Result.ok("地址已保存", appService.addAddressBook(request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        appService.deleteAddressBook(id);
        return Result.ok("已删除", null);
    }
}
