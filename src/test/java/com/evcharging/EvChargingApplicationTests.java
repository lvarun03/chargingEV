package com.evcharging;

import com.evcharging.dto.*;
import com.evcharging.entity.*;
import com.evcharging.exception.BookingConflictException;
import com.evcharging.exception.DuplicateResourceException;
import com.evcharging.service.*;
import com.evcharging.util.EnergyCalculator;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests covering all 15 required test scenarios using the H2 MySQL-mode profile.
 * Exercises the real Spring Security filter chain, CSRF tokens, JPA repositories,
 * ScheduledExecutorService charging simulation, automatic billing, and admin RBAC.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EvChargingApplicationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserService userService;
    @Autowired private StationService stationService;
    @Autowired private BookingService bookingService;
    @Autowired private ChargingService chargingService;
    @Autowired private PaymentService paymentService;

    private static Long testUserId;
    private static Long testBookingId;
    private static Long testSessionId;
    private static Long testPaymentId;
    private static Long addedStationId;

    private MockHttpSession loginThroughForm(String loginPage, String loginType, String email, String password,
                                             String expectedRedirect) throws Exception {
        MvcResult pageResult = mockMvc.perform(get(loginPage))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) pageResult.getRequest().getSession(true);
        CsrfToken csrf = (CsrfToken) pageResult.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(csrf, "CSRF token must be present on login page");

        MvcResult loginResult = mockMvc.perform(post("/perform-login")
                        .session(session)
                        .param(csrf.getParameterName(), csrf.getToken())
                        .param("loginType", loginType)
                        .param("email", email)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(expectedRedirect))
                .andReturn();

        return (MockHttpSession) loginResult.getRequest().getSession(false);
    }

    @Test
    @Order(1)
    void test01_registerNewCustomerAndPreventDuplicate() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Kiran Reddy");
        dto.setEmail("kiran.test@evcharge.in");
        dto.setPhone("9988776655");
        dto.setPassword("Secret@123");
        dto.setConfirmPassword("Secret@123");

        User saved = userService.registerCustomer(dto);
        assertNotNull(saved.getId());
        assertEquals(Role.CUSTOMER, saved.getRole());
        assertNotEquals("Secret@123", saved.getPassword(), "Password must be BCrypt hashed");
        testUserId = saved.getId();

        assertThrows(DuplicateResourceException.class, () -> userService.registerCustomer(dto));
    }

    @Test
    @Order(2)
    void test02_loginSuccessfully() throws Exception {
        MockHttpSession customerSession = loginThroughForm(
                "/login", "customer", "kiran.test@evcharge.in", "Secret@123", "/customer/dashboard");
        assertNotNull(customerSession);

        mockMvc.perform(get("/customer/dashboard").session(customerSession))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/dashboard"));
    }

    @Test
    @Order(3)
    void test03_loginWithIncorrectPasswordFails() throws Exception {
        loginThroughForm("/login", "customer", "kiran.test@evcharge.in", "WrongPass!", "/login?error=true");
    }

    @Test
    @Order(4)
    void test04_viewAvailableStations() throws Exception {
        List<ChargingStation> stations = stationService.findAllStations();
        assertTrue(stations.size() >= 8, "Should seed at least 8 stations across Indian cities");

        mockMvc.perform(get("/stations"))
                .andExpect(status().isOk())
                .andExpect(view().name("stations/list"))
                .andExpect(model().attributeExists("stations"));
    }

    @Test
    @Order(5)
    void test05_searchStations() {
        List<ChargingStation> blr = stationService.searchStations("Indiranagar", "Bengaluru", ChargerType.DC_FAST);
        assertFalse(blr.isEmpty());
        assertEquals("Bengaluru", blr.get(0).getCity());
    }

    @Test
    @Order(6)
    void test06_bookChargingSlot() {
        ChargingStation station = stationService.searchStations(null, "Mumbai", null).get(0);
        Charger charger = stationService.findAvailableChargersByStation(station.getId()).get(0);

        BookingRequestDto req = new BookingRequestDto();
        req.setStationId(station.getId());
        req.setChargerId(charger.getId());
        req.setBookingDate(LocalDate.now().plusDays(2));
        req.setTimeSlot("12:00-13:00");
        req.setVehicleNumber("MH-01-EV-9999");
        req.setVehicleModel("Tata Curvv EV");

        Booking booking = bookingService.createBooking(req, testUserId);
        assertNotNull(booking.getId());
        assertTrue(booking.getBookingCode().startsWith("EVB-"));
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        testBookingId = booking.getId();
    }

    @Test
    @Order(7)
    void test07_preventDuplicateBooking() {
        Booking existing = bookingService.findByIdWithDetails(testBookingId);
        BookingRequestDto dup = new BookingRequestDto();
        dup.setStationId(existing.getStation().getId());
        dup.setChargerId(existing.getCharger().getId());
        dup.setBookingDate(existing.getBookingDate());
        dup.setTimeSlot(existing.getTimeSlot());

        assertThrows(BookingConflictException.class, () -> bookingService.createBooking(dup, testUserId));
    }

    @Test
    @Order(8)
    void test08_startChargingAndVerifyChargerOccupied() {
        ChargingSession session = chargingService.startCharging(testBookingId, testUserId, false);
        assertNotNull(session.getId());
        assertEquals(SessionStatus.IN_PROGRESS, session.getStatus());
        testSessionId = session.getId();

        Charger charger = stationService.findChargerById(session.getCharger().getId());
        assertEquals(ChargerStatus.OCCUPIED, charger.getStatus());

        Booking booking = bookingService.findByIdWithDetails(testBookingId);
        assertEquals(BookingStatus.ACTIVE, booking.getStatus());
    }

    @Test
    @Order(9)
    void test09_monitorChargingProgress() {
        chargingService.advanceSimulationTick(testSessionId);
        chargingService.advanceSimulationTick(testSessionId);

        ChargingStatusDto status = chargingService.getLiveStatus(testSessionId, testUserId, false);
        assertTrue(status.getEnergyConsumedKwh().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(status.getEstimatedCost().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(status.getCurrentSocPercent().compareTo(status.getInitialSocPercent()) > 0);

        // Verify exact textbook example: 7 kW for 1 hour (3600s) = 7 kWh * ₹12 = ₹84
        BigDecimal energy7 = EnergyCalculator.calculateEnergyKwh(new BigDecimal("7.00"), 3600);
        BigDecimal cost84 = EnergyCalculator.calculateCost(energy7, new BigDecimal("12.00"));
        assertEquals(0, new BigDecimal("7.0000").compareTo(energy7));
        assertEquals(0, new BigDecimal("84.00").compareTo(cost84));
    }

    @Test
    @Order(10)
    void test10_stopChargingAndGenerateBill() {
        ChargingSession stopped = chargingService.stopCharging(testSessionId, testUserId, false);
        assertEquals(SessionStatus.STOPPED, stopped.getStatus());
        assertNotNull(stopped.getEndTime());

        Charger released = stationService.findChargerById(stopped.getCharger().getId());
        assertEquals(ChargerStatus.AVAILABLE, released.getStatus());

        Payment invoice = paymentService.findBySessionId(testSessionId);
        assertNotNull(invoice);
        assertTrue(invoice.getInvoiceCode().startsWith("INV-"));
        assertEquals(PaymentStatus.PENDING, invoice.getPaymentStatus());
        assertTrue(invoice.getTotalAmount().compareTo(BigDecimal.ZERO) > 0);
        testPaymentId = invoice.getId();
    }

    @Test
    @Order(11)
    void test11_completeDemoPayment() {
        PaymentRequestDto payReq = new PaymentRequestDto();
        payReq.setPaymentMethod(PaymentMethod.UPI);
        Payment paid = paymentService.processPayment(testPaymentId, payReq, testUserId, false);

        assertEquals(PaymentStatus.PAID, paid.getPaymentStatus());
        assertNotNull(paid.getReceiptCode());
        assertTrue(paid.getReceiptCode().startsWith("RCP-"));
        assertNotNull(paid.getTransactionRef());
    }

    @Test
    @Order(12)
    void test12_viewChargingHistory() {
        List<ChargingSession> history = chargingService.findSessionsForUser(testUserId);
        assertFalse(history.isEmpty());
        assertEquals(testSessionId, history.get(0).getId());
    }

    @Test
    @Order(13)
    void test13_adminLoginAndRoleRestriction() throws Exception {
        // Customer cannot sign in via admin login page
        loginThroughForm("/admin/login", "admin", "kiran.test@evcharge.in", "Secret@123",
                "/admin/login?error=unauthorized");

        // Customer cannot access admin dashboard directly
        MockHttpSession customerSession = loginThroughForm(
                "/login", "customer", "kiran.test@evcharge.in", "Secret@123", "/customer/dashboard");
        mockMvc.perform(get("/admin/dashboard").session(customerSession))
                .andExpect(status().isForbidden());

        // Admin can sign in via admin login and reach all admin views
        MockHttpSession adminSession = loginThroughForm(
                "/admin/login", "admin", "admin@evcharge.in", "Admin@123", "/admin/dashboard");
        assertNotNull(adminSession);

        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
        mockMvc.perform(get("/admin/stations").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stations"));
        mockMvc.perform(get("/admin/chargers").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/chargers"));
        mockMvc.perform(get("/admin/customers").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/customers"));
        mockMvc.perform(get("/admin/bookings").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/bookings"));
        mockMvc.perform(get("/admin/sessions").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/sessions"));
        mockMvc.perform(get("/admin/payments").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/payments"));
    }

    @Test
    @Order(14)
    void test14_addAndUpdateChargingStation() {
        StationFormDto form = new StationFormDto();
        form.setStationCode("STN-NGP-99");
        form.setName("OrangeCity EV Hub");
        form.setAddress("Wardha Road, Near Airport");
        form.setCity("Nagpur");
        form.setState("Maharashtra");
        form.setChargerType(ChargerType.DC_FAST);
        form.setChargingCapacityKw(new BigDecimal("60.00"));
        form.setPricePerKwh(new BigDecimal("12.00"));
        form.setStatus(StationStatus.ACTIVE);
        form.setInitialChargers(2);

        ChargingStation created = stationService.createStation(form);
        assertNotNull(created.getId());
        assertEquals(2, created.getTotalChargers());
        addedStationId = created.getId();

        form.setName("OrangeCity EV Super Hub");
        form.setPricePerKwh(new BigDecimal("13.50"));
        ChargingStation updated = stationService.updateStation(addedStationId, form);
        assertEquals("OrangeCity EV Super Hub", updated.getName());
        assertEquals(0, new BigDecimal("13.50").compareTo(updated.getPricePerKwh()));
    }

    @Test
    @Order(15)
    void test15_renderKeyPagesSuccessfully() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
        mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/admin/login")).andExpect(status().isOk()).andExpect(view().name("admin-login"));
        mockMvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("register"));

        MockHttpSession customerSession = loginThroughForm(
                "/login", "customer", "rahul@evcharge.in", "Customer@123", "/customer/dashboard");
        mockMvc.perform(get("/stations/1").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/bookings/new").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/bookings").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/charging/history").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/profile").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/payments/invoice/1").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/payments/receipt/1").session(customerSession)).andExpect(status().isOk());
        mockMvc.perform(get("/payments/pay/5").session(customerSession)).andExpect(status().is4xxClientError());
        mockMvc.perform(get("/api/stations").session(customerSession)).andExpect(status().isOk());
    }
}
