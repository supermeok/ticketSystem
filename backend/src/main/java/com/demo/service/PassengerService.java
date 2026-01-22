package com.demo.service;

import com.demo.entity.Passenger;
import com.demo.mapper.PassengerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PassengerService {

    @Autowired
    private PassengerMapper passengerMapper;

    public Passenger getById(Long id) {
        return passengerMapper.selectById(id);
    }

    public List<Passenger> getByUserId(Long userId) {
        return passengerMapper.selectByUserId(userId);
    }

    public Passenger addPassenger(Passenger passenger) {
        passengerMapper.insert(passenger);
        return passenger;
    }

    public Passenger updatePassenger(Passenger passenger) {
        passengerMapper.update(passenger);
        return passengerMapper.selectById(passenger.getId());
    }

    public void deletePassenger(Long id) {
        passengerMapper.delete(id);
    }
}
