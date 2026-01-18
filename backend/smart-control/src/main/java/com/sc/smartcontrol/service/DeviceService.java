package com.sc.smartcontrol.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.sc.smartcontrol.entity.Device;
import com.sc.smartcontrol.repository.DeviceRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class DeviceService {

    private final DeviceRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final InfluxDBClient influxClient;

    @Value("${influx.bucket}")
    private String bucket;

    @Value("${influx.org}")
    private String org;

    public DeviceService(DeviceRepository repository, RabbitTemplate rabbitTemplate, InfluxDBClient influxClient) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
        this.influxClient = influxClient;
    }

    @Transactional
    public void setDeviceState(String deviceId, boolean active) {
        Device device = repository.findById(deviceId)
                .orElse(new Device(deviceId, false));
        device.setActive(active);
        device.setLastUpdated(Instant.now());
        repository.save(device);

        String payload = active ? "ON" : "OFF";
        rabbitTemplate.convertAndSend("amq.topic", "devices." + deviceId + ".command", payload);

        Thread.ofVirtual().start(() -> {
            try {
                Point point = Point.measurement("device_log")
                        .addTag("device_id", deviceId)
                        .addField("state", active ? 1 : 0)
                        .time(Instant.now(), WritePrecision.MS);

                influxClient.getWriteApiBlocking().writePoint(bucket, org, point);
            } catch (Exception e) {
                System.err.println("Error Influx: " + e.getMessage());
            }
        });
    }

    public boolean getDeviceState(String deviceId) {
        return repository.findById(deviceId)
                .map(Device::isActive)
                .orElse(false);
    }
}