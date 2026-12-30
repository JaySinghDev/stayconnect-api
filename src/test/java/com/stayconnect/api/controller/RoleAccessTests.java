package com.stayconnect.api.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.stayconnect.api.entity.Customer;
import com.stayconnect.api.entity.Hotel;
import com.stayconnect.api.entity.HotelType;
import com.stayconnect.api.repository.CustomerRepository;
import com.stayconnect.api.repository.HotelRepository;
import com.stayconnect.api.repository.HotelTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Checks which records each role can reach. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoleAccessTests {

    private static final String CUSTOMERS = "/api/v1/customers";
    private static final String HOTELS = "/api/v1/hotels";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private HotelTypeRepository hotelTypes;
    @Autowired
    private HotelRepository hotels;
    @Autowired
    private CustomerRepository customers;

    private Long ownHotel;
    private Long otherHotel;
    private Customer own;
    private Customer sameHotel;
    private Customer elsewhere;

    @BeforeEach
    void addRecords() {
        HotelType type = hotelTypes.save(new HotelType("Resort"));
        ownHotel = hotels.save(new Hotel("Sea View", type)).getId();
        otherHotel = hotels.save(new Hotel("City Inn", type)).getId();
        own = customer("own@example.com", ownHotel);
        own.setUsername("asha");
        sameHotel = customer("same@example.com", ownHotel);
        elsewhere = customer("elsewhere@example.com", otherHotel);
        customer("none@example.com", null);
    }

    @Test
    void superadminSeesEverything() throws Exception {
        RequestPostProcessor superadmin = as("SUPERADMIN", null, null);
        expectTotal(CUSTOMERS, superadmin, 4);
        expectTotal(HOTELS, superadmin, 2);
        expectStatus(CUSTOMERS + "/" + elsewhere.getId(), superadmin, 200);
    }

    @Test
    void managerSeesOnlyTheirHotelAndItsCustomers() throws Exception {
        RequestPostProcessor manager = as("ADMIN", "hotelId", ownHotel);
        expectTotal(CUSTOMERS, manager, 2);
        expectTotal(HOTELS, manager, 1);
        expectStatus(CUSTOMERS + "/" + sameHotel.getId(), manager, 200);
        expectStatus(CUSTOMERS + "/" + elsewhere.getId(), manager, 404);
        expectStatus(HOTELS + "/" + ownHotel, manager, 200);
        expectStatus(HOTELS + "/" + otherHotel, manager, 404);

        sameHotel.setActiveInd(Customer.INACTIVE);
        expectStatus(CUSTOMERS + "/" + sameHotel.getId(), manager, 404);
    }

    @Test
    void customerSeesOnlyThemselvesAndTheirHotel() throws Exception {
        RequestPostProcessor customer = customer("asha");
        expectTotal(CUSTOMERS, customer, 1);
        expectTotal(HOTELS, customer, 1);
        expectStatus(CUSTOMERS + "/" + own.getId(), customer, 200);
        expectStatus(CUSTOMERS + "/" + sameHotel.getId(), customer, 404);
        expectStatus(HOTELS + "/" + ownHotel, customer, 200);
        expectStatus(HOTELS + "/" + otherHotel, customer, 404);

        own.setHotelId(null);
        expectTotal(HOTELS, customer, 0);
    }

    @Test
    void refusesTokensWithoutARecordId() throws Exception {
        expectStatus(CUSTOMERS, as("ADMIN", null, null), 403);
        expectStatus(HOTELS, as("ADMIN", null, null), 403);
        // A login without a customer record yet sees nothing.
        expectTotal(CUSTOMERS, customer("new"), 0);
        expectTotal(HOTELS, customer("new"), 0);
    }

    @Test
    void customerFillsInTheirOwnDetails() throws Exception {
        RequestPostProcessor customer = customer("new");
        mvc.perform(get(HOTELS + "/options").with(customer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].hotelName").value("City Inn"))
                .andExpect(jsonPath("$.data[0].hotelType").value("Resort"));

        saveMine(customer, "new@example.com", ownHotel, 200);
        expectTotal(CUSTOMERS, customer, 1);
        // Saving again changes the same record.
        saveMine(customer, "new@example.com", otherHotel, 200);
        expectTotal(CUSTOMERS, customer, 1);
        expectStatus(HOTELS + "/" + otherHotel, customer, 200);

        saveMine(customer, "own@example.com", otherHotel, 409);
        saveMine(customer, "new@example.com", 999999L, 404);
        saveMine(customer, "new@example.com", null, 400);
        saveMine(as("ADMIN", "hotelId", ownHotel), "x@example.com", ownHotel, 403);
        saveMine(as("SUPERADMIN", null, null), "x@example.com", ownHotel, 403);

        customers.findByUsername("new").orElseThrow().setActiveInd(Customer.INACTIVE);
        saveMine(customer, "new@example.com", ownHotel, 403);
    }

    private void saveMine(RequestPostProcessor user, String email, Long hotelId, int status) throws Exception {
        mvc.perform(put(CUSTOMERS + "/me").with(user).contentType(MediaType.APPLICATION_JSON).content("""
                        {"firstName": "Asha", "lastName": "Rao", "email": "%s", "hotelId": %s}"""
                        .formatted(email, hotelId)))
                .andExpect(status().is(status));
    }

    @ParameterizedTest
    @CsvSource({"superadmin, SuperAdmin@12345, SUPERADMIN", "admin, Admin@12345, ADMIN", "user, User@12345, USER"})
    void eachAccountLogsInWithItsRole(String username, String password, String role) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "%s"}""".formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value(role))
                .andReturn().getResponse().getContentAsString();
        String bearer = "Bearer " + JsonPath.read(body, "$.data.accessToken");

        for (String path : new String[] {CUSTOMERS, HOTELS, "/api/v1/hotel-types"}) {
            mvc.perform(get(path).header("Authorization", bearer)).andExpect(status().isOk());
        }
        // An empty body: 400 means the role was allowed through to validation.
        int write = role.equals("SUPERADMIN") ? 400 : 403;
        mvc.perform(post(CUSTOMERS).header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().is(write));
        mvc.perform(put(HOTELS + "/" + ownHotel).header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().is(write));
        mvc.perform(delete(CUSTOMERS + "/" + own.getId()).header("Authorization", bearer))
                .andExpect(status().is(role.equals("SUPERADMIN") ? 200 : 403));
    }

    private void expectTotal(String path, RequestPostProcessor user, int total) throws Exception {
        mvc.perform(get(path).with(user))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page.totalElements").value(total));
    }

    private void expectStatus(String path, RequestPostProcessor user, int status) throws Exception {
        mvc.perform(get(path).with(user)).andExpect(status().is(status));
    }

    private Customer customer(String email, Long hotelId) {
        Customer customer = new Customer();
        customer.setFirstName("Asha");
        customer.setLastName("Rao");
        customer.setEmail(email);
        customer.setHotelId(hotelId);
        return customers.save(customer);
    }

    private static RequestPostProcessor customer(String username) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")).jwt(token -> token.subject(username));
    }

    private static RequestPostProcessor as(String role, String claim, Long id) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role))
                .jwt(token -> {
                    if (claim != null) {
                        token.claim(claim, id);
                    }
                });
    }
}
