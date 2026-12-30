package com.evcharging.dto;

import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.ChargerType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ChargerFormDto {

    private Long id;

    @NotNull(message = "Station is required")
    private Long stationId;

    @NotBlank(message = "Charger code is required")
    @Size(max = 30)
    private String chargerCode;

    @NotBlank(message = "Charger name is required")
    @Size(max = 80)
    private String chargerName;

    @NotNull(message = "Charger type is required")
    private ChargerType chargerType = ChargerType.AC;

    @NotBlank(message = "Connector type is required")
    private String connectorType = "Type 2";

    @NotNull(message = "Power capacity is required")
    @DecimalMin(value = "3.0")
    @DecimalMax(value = "500.0")
    private BigDecimal powerCapacityKw;

    @NotNull(message = "Price per kWh is required")
    @DecimalMin(value = "1.0")
    private BigDecimal pricePerKwh;

    @NotNull(message = "Status is required")
    private ChargerStatus status = ChargerStatus.AVAILABLE;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStationId() { return stationId; }
    public void setStationId(Long stationId) { this.stationId = stationId; }
    public String getChargerCode() { return chargerCode; }
    public void setChargerCode(String chargerCode) { this.chargerCode = chargerCode; }
    public String getChargerName() { return chargerName; }
    public void setChargerName(String chargerName) { this.chargerName = chargerName; }
    public ChargerType getChargerType() { return chargerType; }
    public void setChargerType(ChargerType chargerType) { this.chargerType = chargerType; }
    public String getConnectorType() { return connectorType; }
    public void setConnectorType(String connectorType) { this.connectorType = connectorType; }
    public BigDecimal getPowerCapacityKw() { return powerCapacityKw; }
    public void setPowerCapacityKw(BigDecimal powerCapacityKw) { this.powerCapacityKw = powerCapacityKw; }
    public BigDecimal getPricePerKwh() { return pricePerKwh; }
    public void setPricePerKwh(BigDecimal pricePerKwh) { this.pricePerKwh = pricePerKwh; }
    public ChargerStatus getStatus() { return status; }
    public void setStatus(ChargerStatus status) { this.status = status; }
}
