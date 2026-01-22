package com.demo.document;

import com.demo.entity.SeatType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Elasticsearch车次文档
 * 索引名：trains，分片数：1，副本数：1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "trains")
public class TrainDocument {

    @Id
    private Long trainId;

    @Field(type = FieldType.Keyword)
    private String trainNumber;

    @Field(type = FieldType.Keyword)
    private String trainType;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String departureStation;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String arrivalStation;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime departureTime;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime arrivalTime;

    @Field(type = FieldType.Keyword)
    private String duration;

    @Field(type = FieldType.Nested)
    private List<SeatType> seatTypes;

    @Field(type = FieldType.Integer)
    private Integer maxCapacity;

    @Field(type = FieldType.Keyword)
    private String currentStatus;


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

    public List<SeatType> getSeatTypes() {
        return seatTypes;
    }

    public void setSeatTypes(List<SeatType> seatTypes) {
        this.seatTypes = seatTypes;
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

    /**
     * 从Train实体转换为TrainDocument
     */
    public static TrainDocument fromTrain(com.demo.entity.Train train) {
        TrainDocument doc = new TrainDocument();
        doc.setTrainId(train.getTrainId());
        doc.setTrainNumber(train.getTrainNumber());
        doc.setTrainType(train.getTrainType());
        doc.setDepartureStation(train.getDepartureStation());
        doc.setArrivalStation(train.getArrivalStation());
        doc.setDepartureTime(train.getDepartureTime());
        doc.setArrivalTime(train.getArrivalTime());
        doc.setDuration(train.getDuration());
        doc.setSeatTypes(train.getSeatTypes());
        doc.setMaxCapacity(train.getMaxCapacity());
        doc.setCurrentStatus(train.getCurrentStatus());
        return doc;
    }

    /**
     * 转换为Train实体
     */
    public com.demo.entity.Train toTrain() {
        com.demo.entity.Train train = new com.demo.entity.Train();
        train.setTrainId(this.trainId);
        train.setTrainNumber(this.trainNumber);
        train.setTrainType(this.trainType);
        train.setDepartureStation(this.departureStation);
        train.setArrivalStation(this.arrivalStation);
        train.setDepartureTime(this.departureTime);
        train.setArrivalTime(this.arrivalTime);
        train.setDuration(this.duration);
        train.setSeatTypes(this.seatTypes);
        train.setMaxCapacity(this.maxCapacity);
        train.setCurrentStatus(this.currentStatus);
        return train;
    }
}
