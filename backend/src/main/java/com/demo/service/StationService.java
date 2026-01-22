package com.demo.service;

import com.demo.entity.Station;
import com.demo.mapper.StationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StationService {

    @Autowired
    private StationMapper stationMapper;

    public Station getById(Long stationId) {
        return stationMapper.selectById(stationId);
    }

    public List<Station> getAllStations() {
        return stationMapper.selectAll();
    }

    public Station createStation(Station station) {
        stationMapper.insert(station);
        return station;
    }

    public Station updateStation(Station station) {
        stationMapper.update(station);
        return stationMapper.selectById(station.getStationId());
    }

    public void deleteStation(Long stationId) {
        stationMapper.delete(stationId);
    }
}
