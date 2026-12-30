package com.evcharging.config;

import com.evcharging.entity.*;
import com.evcharging.repository.*;
import com.evcharging.util.EnergyCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds realistic sample data into MySQL (or H2) on startup when tables are empty.
 * Creates:
 *   - 1 Admin account and 3 Customer accounts (BCrypt-encrypted passwords)
 *   - 10 EV charging stations across major Indian cities
 *   - 32 chargers (mix of AC & DC Fast)
 *   - Realistic sample completed bookings, sessions, invoices, and upcoming bookings
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final StationRepository stationRepository;
    private final BookingRepository bookingRepository;
    private final ChargingSessionRepository sessionRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataInitializer(UserRepository userRepository,
                           StationRepository stationRepository,
                           BookingRepository bookingRepository,
                           ChargingSessionRepository sessionRepository,
                           PaymentRepository paymentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.stationRepository = stationRepository;
        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
        this.paymentRepository = paymentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        seedUsers();
        seedStationsAndChargers();
        seedSampleActivity();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("admin@evcharge.in")) {
            userRepository.save(new User(
                    "System Administrator",
                    "admin@evcharge.in",
                    "9876543210",
                    passwordEncoder.encode("Admin@123"),
                    Role.ADMIN
            ));
            log.info("Seeded default admin user: admin@evcharge.in");
        }
        if (!userRepository.existsByEmailIgnoreCase("rahul@evcharge.in")) {
            userRepository.save(new User(
                    "Rahul Sharma",
                    "rahul@evcharge.in",
                    "9820112233",
                    passwordEncoder.encode("Customer@123"),
                    Role.CUSTOMER
            ));
        }
        if (!userRepository.existsByEmailIgnoreCase("priya@evcharge.in")) {
            userRepository.save(new User(
                    "Priya Nair",
                    "priya@evcharge.in",
                    "9845001122",
                    passwordEncoder.encode("Customer@123"),
                    Role.CUSTOMER
            ));
        }
        if (!userRepository.existsByEmailIgnoreCase("arjun@evcharge.in")) {
            userRepository.save(new User(
                    "Arjun Mehta",
                    "arjun@evcharge.in",
                    "9811223344",
                    passwordEncoder.encode("Customer@123"),
                    Role.CUSTOMER
            ));
        }
    }

    private void seedStationsAndChargers() {
        if (stationRepository.count() > 0) {
            return;
        }

        ChargingStation blr = createStation("STN-BLR-01", "VoltHub Indiranagar Fast Charge",
                "100 Feet Road, Indiranagar, Near Metro Station", "Bengaluru", "Karnataka",
                ChargerType.DC_FAST, "60.00", "14.50", "24/7",
                "Cafe, Restrooms, Wi-Fi, Waiting Lounge",
                "Premier DC fast charging hub in East Bengaluru with shaded bays and lounge seating.",
                List.of(
                        new ChargerSpec("BLR01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "60.00", "14.50"),
                        new ChargerSpec("BLR01-DC2", "Bay D2", ChargerType.DC_FAST, "CCS2", "120.00", "16.50"),
                        new ChargerSpec("BLR01-AC1", "Bay A1", ChargerType.AC, "Type 2", "7.40", "10.50"),
                        new ChargerSpec("BLR01-AC2", "Bay A2", ChargerType.AC, "Type 2", "22.00", "12.00")
                ));

        ChargingStation mum = createStation("STN-MUM-01", "GreenGrid BKC Mobility Hub",
                "G Block, Bandra Kurla Complex, Near Jio Garden", "Mumbai", "Maharashtra",
                ChargerType.DC_FAST, "120.00", "16.00", "24/7",
                "Valet Parking, Lounge, Coffee Bar, Security",
                "Ultra-fast charging destination serving Mumbai's premier business district.",
                List.of(
                        new ChargerSpec("MUM01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "120.00", "16.00"),
                        new ChargerSpec("MUM01-DC2", "Bay D2", ChargerType.DC_FAST, "CCS2", "60.00", "14.50"),
                        new ChargerSpec("MUM01-AC1", "Bay A1", ChargerType.AC, "Type 2", "22.00", "12.50")
                ));

        ChargingStation del = createStation("STN-DEL-01", "EcoCharge Connaught Plaza",
                "Outer Circle, Block M, Connaught Place", "New Delhi", "Delhi",
                ChargerType.DC_FAST, "60.00", "13.50", "06:00 - 23:00",
                "Shopping Access, Restrooms, CCTV, Lighting",
                "Central Delhi fast charging hub ideal for city commuters and intercity travelers.",
                List.of(
                        new ChargerSpec("DEL01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "60.00", "13.50"),
                        new ChargerSpec("DEL01-DC2", "Bay D2", ChargerType.DC_FAST, "Bharat DC-001", "30.00", "12.50"),
                        new ChargerSpec("DEL01-AC1", "Bay A1", ChargerType.AC, "Type 2", "7.40", "9.50"),
                        new ChargerSpec("DEL01-AC2", "Bay A2", ChargerType.AC, "Type 2", "7.40", "9.50")
                ));

        ChargingStation hyd = createStation("STN-HYD-01", "ChargePoint HITEC City",
                "Cyber Towers Road, Madhapur, HITEC City", "Hyderabad", "Telangana",
                ChargerType.DC_FAST, "50.00", "13.00", "24/7",
                "Tech Park Access, Food Court, Wi-Fi",
                "High-reliability EV station designed for Hyderabad's IT corridor.",
                List.of(
                        new ChargerSpec("HYD01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "50.00", "13.00"),
                        new ChargerSpec("HYD01-AC1", "Bay A1", ChargerType.AC, "Type 2", "11.00", "10.00"),
                        new ChargerSpec("HYD01-AC2", "Bay A2", ChargerType.AC, "Type 2", "22.00", "11.50")
                ));

        ChargingStation chn = createStation("STN-CHN-01", "SunVolt OMR Express Station",
                "Old Mahabalipuram Road, Thoraipakkam", "Chennai", "Tamil Nadu",
                ChargerType.AC, "22.00", "11.50", "24/7",
                "Solar Canopy, Restrooms, Refreshments",
                "Solar-assisted charging hub along Chennai's bustling OMR expressway.",
                List.of(
                        new ChargerSpec("CHN01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "60.00", "14.00"),
                        new ChargerSpec("CHN01-AC1", "Bay A1", ChargerType.AC, "Type 2", "22.00", "11.50"),
                        new ChargerSpec("CHN01-AC2", "Bay A2", ChargerType.AC, "Type 2", "7.40", "9.50")
                ));

        ChargingStation pun = createStation("STN-PUN-01", "AmpUp Hinjewadi Phase 2",
                "Infotech Park Main Road, Hinjewadi", "Pune", "Maharashtra",
                ChargerType.AC, "22.00", "11.00", "24/7",
                "Covered Parking, Cafeteria, 24x7 Security",
                "Convenient workplace and highway access EV charging center in Pune.",
                List.of(
                        new ChargerSpec("PUN01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "50.00", "13.50"),
                        new ChargerSpec("PUN01-AC1", "Bay A1", ChargerType.AC, "Type 2", "22.00", "11.00"),
                        new ChargerSpec("PUN01-AC2", "Bay A2", ChargerType.AC, "Type 2", "7.40", "9.00")
                ));

        ChargingStation kol = createStation("STN-KOL-01", "EastVolt Salt Lake Sector V",
                "EP Block, Sector V, Bidhannagar", "Kolkata", "West Bengal",
                ChargerType.AC, "22.00", "10.50", "07:00 - 22:00",
                "Lounge, Parking, Drinking Water",
                "Reliable AC and DC charging station in Kolkata's Salt Lake tech hub.",
                List.of(
                        new ChargerSpec("KOL01-AC1", "Bay A1", ChargerType.AC, "Type 2", "7.40", "9.50"),
                        new ChargerSpec("KOL01-AC2", "Bay A2", ChargerType.AC, "Type 2", "22.00", "10.50"),
                        new ChargerSpec("KOL01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "30.00", "12.50")
                ));

        ChargingStation amd = createStation("STN-AMD-01", "Sabarmati GreenCharge Hub",
                "SG Highway, Bodakdev, Near Rajpath Club", "Ahmedabad", "Gujarat",
                ChargerType.DC_FAST, "60.00", "12.00", "24/7",
                "Drive-In Cafe, Air Pump, Restrooms, Wi-Fi",
                "Spacious highway-side EV hub with rapid DC chargers and solar roof.",
                List.of(
                        new ChargerSpec("AMD01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "60.00", "12.00"),
                        new ChargerSpec("AMD01-DC2", "Bay D2", ChargerType.DC_FAST, "CCS2", "60.00", "12.00"),
                        new ChargerSpec("AMD01-AC1", "Bay A1", ChargerType.AC, "Type 2", "7.40", "9.00")
                ));

        ChargingStation jpr = createStation("STN-JPR-01", "PinkCity Charge Lounge",
                "MI Road, Near Panch Batti Circle", "Jaipur", "Rajasthan",
                ChargerType.DC_FAST, "50.00", "12.50", "06:00 - 23:30",
                "AC Waiting Room, Tourist Info, Tea Bar",
                "Heritage city EV station supporting local drivers and Golden Triangle tourists.",
                List.of(
                        new ChargerSpec("JPR01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "50.00", "12.50"),
                        new ChargerSpec("JPR01-AC1", "Bay A1", ChargerType.AC, "Type 2", "11.00", "10.00"),
                        new ChargerSpec("JPR01-AC2", "Bay A2", ChargerType.AC, "Type 2", "7.40", "9.00")
                ));

        ChargingStation koc = createStation("STN-KOC-01", "Backwater Volt Edappally",
                "NH-66 Bypass, Near Lulu Mall, Edappally", "Kochi", "Kerala",
                ChargerType.DC_FAST, "60.00", "13.00", "24/7",
                "Mall Access, EV Lounge, Restrooms",
                "Clean green-energy EV charging hub connecting Kochi's highway corridor.",
                List.of(
                        new ChargerSpec("KOC01-DC1", "Bay D1", ChargerType.DC_FAST, "CCS2", "60.00", "13.00"),
                        new ChargerSpec("KOC01-AC1", "Bay A1", ChargerType.AC, "Type 2", "22.00", "11.00"),
                        new ChargerSpec("KOC01-AC2", "Bay A2", ChargerType.AC, "Type 2", "7.40", "9.50")
                ));

        stationRepository.saveAll(List.of(blr, mum, del, hyd, chn, pun, kol, amd, jpr, koc));
        log.info("Seeded 10 EV charging stations across Indian cities.");
    }

    private ChargingStation createStation(String code, String name, String address, String city, String state,
                                          ChargerType type, String kw, String price, String hours,
                                          String amenities, String desc, List<ChargerSpec> specs) {
        ChargingStation s = new ChargingStation(
                code, name, address, city, state, type,
                new BigDecimal(kw), new BigDecimal(price),
                StationStatus.ACTIVE, hours, amenities, desc
        );
        for (ChargerSpec spec : specs) {
            Charger c = new Charger(s, spec.code, spec.name, spec.type, spec.connector,
                    new BigDecimal(spec.kw), new BigDecimal(spec.price), ChargerStatus.AVAILABLE);
            s.addCharger(c);
        }
        return s;
    }

    private void seedSampleActivity() {
        if (bookingRepository.count() > 0) {
            return;
        }
        User rahul = userRepository.findByEmailIgnoreCase("rahul@evcharge.in").orElse(null);
        User priya = userRepository.findByEmailIgnoreCase("priya@evcharge.in").orElse(null);
        User arjun = userRepository.findByEmailIgnoreCase("arjun@evcharge.in").orElse(null);
        if (rahul == null || priya == null || arjun == null) {
            return;
        }

        ChargingStation blr = stationRepository.findByStationCodeIgnoreCase("STN-BLR-01").orElse(null);
        ChargingStation mum = stationRepository.findByStationCodeIgnoreCase("STN-MUM-01").orElse(null);
        ChargingStation del = stationRepository.findByStationCodeIgnoreCase("STN-DEL-01").orElse(null);
        ChargingStation hyd = stationRepository.findByStationCodeIgnoreCase("STN-HYD-01").orElse(null);
        if (blr == null || mum == null || del == null || hyd == null) {
            return;
        }

        // Completed paid sessions for realistic dashboards and charts
        createCompletedSample(rahul, blr, blr.getChargers().get(0), "EVB-SEED-1001", "SES-SEED-1001",
                "INV-SEED-1001", "RCP-SEED-1001", LocalDate.now().minusDays(5), "09:00-10:00",
                "KA-01-EV-4521", "Tata Nexon EV Max", 1800L, PaymentMethod.UPI, PaymentStatus.PAID);

        createCompletedSample(rahul, blr, blr.getChargers().get(2), "EVB-SEED-1002", "SES-SEED-1002",
                "INV-SEED-1002", "RCP-SEED-1002", LocalDate.now().minusDays(2), "18:00-19:00",
                "KA-01-EV-4521", "Tata Nexon EV Max", 3600L, PaymentMethod.CARD, PaymentStatus.PAID);

        createCompletedSample(priya, mum, mum.getChargers().get(0), "EVB-SEED-1003", "SES-SEED-1003",
                "INV-SEED-1003", "RCP-SEED-1003", LocalDate.now().minusDays(4), "11:00-12:00",
                "MH-02-EV-8820", "MG ZS EV", 1200L, PaymentMethod.UPI, PaymentStatus.PAID);

        createCompletedSample(arjun, del, del.getChargers().get(0), "EVB-SEED-1004", "SES-SEED-1004",
                "INV-SEED-1004", "RCP-SEED-1004", LocalDate.now().minusDays(3), "15:00-16:00",
                "DL-03-EV-2299", "Hyundai Ioniq 5", 1500L, PaymentMethod.CASH, PaymentStatus.PAID);

        createCompletedSample(priya, hyd, hyd.getChargers().get(0), "EVB-SEED-1005", "SES-SEED-1005",
                "INV-SEED-1005", null, LocalDate.now().minusDays(1), "14:00-15:00",
                "TS-09-EV-7741", "Mahindra XUV400", 1800L, null, PaymentStatus.PENDING);

        // Upcoming confirmed booking ready to click "Start Charging" immediately!
        Booking upcoming1 = new Booking();
        upcoming1.setBookingCode("EVB-SEED-2001");
        upcoming1.setUser(rahul);
        upcoming1.setStation(blr);
        upcoming1.setCharger(blr.getChargers().get(1));
        upcoming1.setBookingDate(LocalDate.now());
        upcoming1.setTimeSlot("16:00-17:00");
        upcoming1.setEstimatedDurationMinutes(60);
        upcoming1.setVehicleNumber("KA-01-EV-4521");
        upcoming1.setVehicleModel("Tata Nexon EV Max");
        upcoming1.setStatus(BookingStatus.CONFIRMED);
        upcoming1.setNotes("Ready for live charging simulation demo.");
        bookingRepository.save(upcoming1);

        Booking upcoming2 = new Booking();
        upcoming2.setBookingCode("EVB-SEED-2002");
        upcoming2.setUser(arjun);
        upcoming2.setStation(del);
        upcoming2.setCharger(del.getChargers().get(2));
        upcoming2.setBookingDate(LocalDate.now().plusDays(1));
        upcoming2.setTimeSlot("10:00-11:00");
        upcoming2.setEstimatedDurationMinutes(60);
        upcoming2.setVehicleNumber("DL-03-EV-2299");
        upcoming2.setVehicleModel("Hyundai Ioniq 5");
        upcoming2.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(upcoming2);

        log.info("Seeded sample bookings, charging sessions, and payments.");
    }

    private void createCompletedSample(User user, ChargingStation station, Charger charger,
                                       String bookingCode, String sessionCode, String invoiceCode, String receiptCode,
                                       LocalDate date, String slot, String vehicleNo, String vehicleModel,
                                       long durationSeconds, PaymentMethod method, PaymentStatus payStatus) {
        Booking b = new Booking();
        b.setBookingCode(bookingCode);
        b.setUser(user);
        b.setStation(station);
        b.setCharger(charger);
        b.setBookingDate(date);
        b.setTimeSlot(slot);
        b.setEstimatedDurationMinutes(60);
        b.setVehicleNumber(vehicleNo);
        b.setVehicleModel(vehicleModel);
        b.setStatus(BookingStatus.COMPLETED);
        b = bookingRepository.save(b);

        BigDecimal battery = charger.getChargerType() == ChargerType.DC_FAST ? new BigDecimal("60.00") : new BigDecimal("40.00");
        BigDecimal initialSoc = new BigDecimal("20.00");
        BigDecimal energy = EnergyCalculator.calculateEnergyKwh(charger.getPowerCapacityKw(), durationSeconds);
        BigDecimal maxEnergy = EnergyCalculator.maxEnergyForRemainingSoc(initialSoc, battery);
        if (energy.compareTo(maxEnergy) > 0) {
            energy = maxEnergy;
        }
        BigDecimal finalSoc = EnergyCalculator.calculateSocPercent(initialSoc, energy, battery);
        BigDecimal cost = EnergyCalculator.calculateCost(energy, charger.getPricePerKwh());

        LocalDateTime start = date.atTime(10, 0);
        ChargingSession cs = new ChargingSession();
        cs.setSessionCode(sessionCode);
        cs.setBooking(b);
        cs.setUser(user);
        cs.setStation(station);
        cs.setCharger(charger);
        cs.setStartTime(start);
        cs.setEndTime(start.plusSeconds(durationSeconds));
        cs.setPowerCapacityKw(charger.getPowerCapacityKw());
        cs.setPricePerKwh(charger.getPricePerKwh());
        cs.setBatteryCapacityKwh(battery);
        cs.setInitialSocPercent(initialSoc);
        cs.setCurrentSocPercent(finalSoc);
        cs.setSimulatedDurationSeconds(durationSeconds);
        cs.setEnergyConsumedKwh(energy);
        cs.setTotalCost(cost);
        cs.setSpeedMultiplier(60);
        cs.setStatus(SessionStatus.COMPLETED);
        cs = sessionRepository.save(cs);

        Payment p = new Payment();
        p.setInvoiceCode(invoiceCode);
        p.setReceiptCode(receiptCode);
        p.setChargingSession(cs);
        p.setUser(user);
        p.setBooking(b);
        p.setEnergyConsumedKwh(energy);
        p.setPricePerKwh(charger.getPricePerKwh());
        p.setTotalAmount(cost);
        p.setPaymentMethod(method);
        p.setPaymentStatus(payStatus);
        if (payStatus == PaymentStatus.PAID) {
            p.setTransactionRef("SIM-" + method.name() + "-" + date.toString().replace("-", "") + "-1001");
            p.setPaidAt(start.plusSeconds(durationSeconds + 120));
        }
        paymentRepository.save(p);
    }

    private record ChargerSpec(String code, String name, ChargerType type, String connector, String kw, String price) {
    }
}
