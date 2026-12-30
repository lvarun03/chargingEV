package com.evcharging.dto;

import com.evcharging.entity.ChargerType;
import com.evcharging.entity.StationStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class StationFormDto {

    private Long id;

    @NotBlank(message = "Station code is required")
    @Size(max = 30, message = "Station code cannot exceed 30 characters")
    private String stationCode;

    @NotBlank(message = "Station name is required")
    @Size(max = 150, message = "Station name cannot exceed 150 characters")
    private String name;

    @NotBlank(message = "Location / Address is required")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 80, message = "City cannot exceed 80 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 80, message = "State cannot exceed 80 characters")
    private String state;

    @NotNull(message = "Charger type is required")
    private ChargerType chargerType = ChargerType.DC_FAST;

    @NotNull(message = "Charging capacity (kW) is required")
    @DecimalMin(value = "3.0", message = "Capacity must be at least 3.0 kW")
    @DecimalMax(value = "500.0", message = "Capacity cannot exceed 500.0 kW")
    private BigDecimal chargingCapacityKw;

    @NotNull(message = "Price per kWh is required")
    @DecimalMin(value = "1.0", message = "Price per kWh must be at least ₹1")
    @DecimalMax(value = "100.0", message = "Price per kWh cannot exceed ₹100")
    private BigDecimal pricePerKwh;

    @NotNull(message = "Status is required")
    private StationStatus status = StationStatus.ACTIVE;

    private String openingHours = "24/7";
    private String amenities;
    private String description;

    @Min(value = 0, message = "Initial chargers cannot be negative")
    @Max(value = 20, message = "Cannot create more than 20 initial chargers at once")
    private Integer initialChargers = 2;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStationCode() { return stationCode; }
    public void setStationCode(String stationCode) { this.stationCode = stationCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public ChargerType getChargerType() { return chargerType; }
    public void setChargerType(ChargerType chargerType) { this.chargerType = chargerType; }
    public BigDecimal getChargingCapacityKw() { return chargingCapacityKw; }
    public void setChargingCapacityKw(BigDecimal chargingCapacityKw) { this.chargingCapacityKw = chargingCapacityKw; }
    public BigDecimal getPricePerKwh() { return pricePerKwh; }
    public void setPricePerKwh(BigDecimal pricePerKwh) { this.pricePerKwh = pricePerKwh; }
    public StationStatus getStatus() { return status; }
    public void setStatus(StationStatus status) { this.status = status; }
    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getInitialChargers() { return initialChargers; }
    public void setInitialChargers(Integer initialChargers) { this.initialChargers = initialChargers; }
}
