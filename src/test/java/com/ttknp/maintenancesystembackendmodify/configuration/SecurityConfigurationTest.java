package com.ttknp.maintenancesystembackendmodify.configuration;

import com.ttknp.maintenancesystembackendmodify.configuration.jwt.JwtAuthenticateTokenConfiguration;
import com.ttknp.maintenancesystembackendmodify.dto.AccountDTO;
import com.ttknp.maintenancesystembackendmodify.dto.CompanyDTO;
import com.ttknp.maintenancesystembackendmodify.dto.InvoiceDTO;
import com.ttknp.maintenancesystembackendmodify.dto.RoomDTO;
import com.ttknp.maintenancesystembackendmodify.dto.SignUpDTO;
import com.ttknp.maintenancesystembackendmodify.dto.SocialLoginDTO;
import com.ttknp.maintenancesystembackendmodify.dto.UserDTO;
import com.ttknp.maintenancesystembackendmodify.dto.ProblemDTO;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.services.social.SocialLoginService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProblemDTO problemDTO; // no database needed
    @MockitoBean
    private CompanyDTO companyDTO;
    @MockitoBean
    private UserDTO userDTO;
    @MockitoBean
    private AccountDTO accountDTO;
    @MockitoBean
    private RoomDTO roomDTO;
    @MockitoBean
    private InvoiceDTO invoiceDTO;
    @MockitoBean
    private SignUpDTO signUpDTO;
    @MockitoBean
    private SocialLoginDTO socialLoginDTO;
    @MockitoBean
    private SocialLoginService socialLoginService;

    @Test
    void maintenanceHistoryNeedsAnAdmin() throws Exception {
        for (String url : new String[]{"/api/problem/selectAll", "/api/problem/selectOneIncludeInvoicesDetailAndCompany?pid=1"}) {
            mockMvc.perform(get(url)).andExpect(status().isUnauthorized());
            mockMvc.perform(get(url).with(user("u").authorities(new SimpleGrantedAuthority("user")))).andExpect(status().isForbidden());
            mockMvc.perform(get(url).with(user("a").authorities(new SimpleGrantedAuthority("admin")))).andExpect(status().isOk());
        }
    }

    @Test
    void userMayOnlyLookAtCompaniesAndOwnInvoices() throws Exception {
        JwtAuthenticateTokenConfiguration resident = login(5L, "user");
        mockMvc.perform(get("/api/company/selectAll").with(authentication(resident))).andExpect(status().isOk());
        mockMvc.perform(get("/api/invoice/selectAllMine").with(authentication(resident))).andExpect(status().isOk());
        verify(invoiceDTO).findAllIncludeRelationByUserId(5L); // the id in the token, not one that was asked for

        for (MockHttpServletRequestBuilder request : new MockHttpServletRequestBuilder[]{
                get("/api/user/selectAll"),
                get("/api/room/selectAll"),
                post("/api/room/insertOne").contentType("application/json").content("{}"),
                put("/api/room/updateOne").contentType("application/json").content("{}"),
                delete("/api/room/deleteOne?rid=1"),
                get("/api/invoice/selectAllIncludeInvoicesDetailAndProblemAndCompanyAndMember"),
                get("/api/invoiceDetail/pdf?ivId=1"),
                get("/api/register/selectOne?id=1"),
                delete("/api/company/deleteOne?cid=1"),
                delete("/api/user/deleteOne?id=1"),
                post("/api/user/resendLink?id=1"),
                put("/api/user/updateOne").contentType("application/json").content("{}")}) {
            mockMvc.perform(request.with(authentication(resident))).andExpect(status().isForbidden());
        }
        mockMvc.perform(get("/api/invoice/selectAllMine")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/company/selectAll")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/room/selectAll")).andExpect(status().isUnauthorized());
    }

    @Test
    void everybodyChangesOnlyTheirOwnAccount() throws Exception {
        mockMvc.perform(get("/api/account")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/account/details").contentType("application/json").content("{\"id\":1,\"fullname\":\"x\"}")
                .with(authentication(login(5L, "user")))).andExpect(status().isOk());
        verify(accountDTO).editDetails(eq(5L), any()); // the id in the token, not the one that was sent
    }

    @Test
    void signingUpTakesNoLogin() throws Exception {
        for (String url : new String[]{"signUp", "social/start", "social/login", "social/signUp", "social/email", "social/confirm"}) {
            mockMvc.perform(post("/api/register/" + url).contentType("application/json").content("{}")).andExpect(status().isOk());
        }
        mockMvc.perform(post("/api/account/social").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
    }

    @Test
    void confirmingAnEmailTakesNoLogin() throws Exception {
        when(accountDTO.confirmEmailChange("t")).thenReturn("new@example.com");
        mockMvc.perform(post("/api/account/email/confirm").contentType("application/json").content("{\"token\":\"t\"}")).andExpect(status().isOk());
        when(accountDTO.acceptInvitation("t", "p")).thenReturn("new@example.com");
        mockMvc.perform(post("/api/account/invitation").contentType("application/json").content("{\"token\":\"t\"}")).andExpect(status().isOk());
        mockMvc.perform(post("/api/account/invitation/accept").contentType("application/json").content("{\"token\":\"t\",\"password\":\"p\"}")).andExpect(status().isOk());
        mockMvc.perform(post("/api/account/email").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
    }

    private static JwtAuthenticateTokenConfiguration login(Long id, String authority) {
        User user = new User();
        user.setId(id);
        user.setAuthorities(authority);
        return new JwtAuthenticateTokenConfiguration(user, null, null, null);
    }

    // The browser asks first, without a token, whether it may send one
    @Test
    void browserMaySendTheToken() throws Exception {
        for (String[] request : new String[][]{{"/api/problem/selectAll", "GET"}, {"/api/room/insertOne", "POST"}, {"/api/room/updateOne", "PUT"}, {"/api/room/deleteOne", "DELETE"}}) {
            mockMvc.perform(options(request[0])
                            .header("Origin", "http://localhost:4200")
                            .header("Access-Control-Request-Method", request[1])
                            .header("Access-Control-Request-Headers", "authorization"))
                    .andExpect(status().isOk());
        }
    }

}
