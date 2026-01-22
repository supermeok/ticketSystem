package com.demo.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Train {
    private Long trainId;
    private String trainNumber;
    private String trainType;
    private String departureStation;
    private String arrivalStation;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String duration;
    private String seatTypesJson;  // JSON字段
    private Integer maxCapacity;
    private String currentStatus;

    // 临时字段，不存储到数据库
    private List<SeatType> seatTypes;


    public Long getTrainId() {
        return trainId;
    }

    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public String getTrainType() {
        return trainType;
    }

    public void setTrainType(String trainType) {
        this.trainType = trainType;
    }

    public String getDepartureStation() {
        return departureStation;
    }

    public void setDepartureStation(String departureStation) {
        this.departureStation = departureStation;
    }

    public String getArrivalStation() {
        return arrivalStation;
    }

    public void setArrivalStation(String arrivalStation) {
        this.arrivalStation = arrivalStation;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getSeatTypesJson() {
        return seatTypesJson;
    }

    public void setSeatTypesJson(String seatTypesJson) {
        this.seatTypesJson = seatTypesJson;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(Integer maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    // JSON序列化和反序列化方法
    public List<SeatType> getSeatTypes() {
        if (seatTypes == null && seatTypesJson != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                seatTypes = mapper.readValue(seatTypesJson, new TypeReference<List<SeatType>>() {});
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return seatTypes;
    }

    public void setSeatTypes(List<SeatType> seatTypes) {
        this.seatTypes = seatTypes;
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.seatTypesJson = mapper.writeValueAsString(seatTypes);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
