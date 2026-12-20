package com.gdou.controller;

import com.gdou.common.Result;
import com.gdou.dto.AddressDTO;
import com.gdou.entity.Address;
import com.gdou.service.AddressService;
import com.gdou.util.UserContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {
    @Autowired
    private AddressService addressService;

    @GetMapping("/list")
    public Result<List<Address>> list() {
        return Result.success(addressService.listMy(UserContext.getUserId().intValue()));
    }

    @GetMapping("/default")
    public Result<Address> defaultAddress() {
        return Result.success(addressService.getDefault(UserContext.getUserId().intValue()));
    }

    /** 新增或编辑（DTO 带 id 即为编辑） */
    @PostMapping
    public Result<Void> save(@Valid @RequestBody AddressDTO dto) {
        addressService.save(dto, UserContext.getUserId().intValue());
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody AddressDTO dto) {
        addressService.save(dto, UserContext.getUserId().intValue());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id, UserContext.getUserId().intValue());
        return Result.success();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id, UserContext.getUserId().intValue());
        return Result.success();
    }
}
