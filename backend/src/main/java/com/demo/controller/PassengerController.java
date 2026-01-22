package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Passenger;
import com.demo.service.PassengerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/passengers")
public class PassengerController {

    @Autowired
    private PassengerService passengerService;

    @GetMapping
    public Result<List<Passenger>> getPassengers() {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            List<Passenger> passengers = passengerService.getByUserId(userId);
            return Result.success(passengers);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<Passenger> addPassenger(@RequestBody Passenger passenger) {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            passenger.setUserId(userId); // 确保只能添加自己的乘车人
            Passenger newPassenger = passengerService.addPassenger(passenger);
            return Result.success(newPassenger);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePassenger(@PathVariable Long id) {
        try {
            passengerService.deletePassenger(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    @PutMapping()
    public Result<Passenger> updatePassenger(@RequestBody Passenger passenger) {
        try {
            Passenger updatedPassenger = passengerService.updatePassenger(passenger);
            return Result.success(updatedPassenger);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
