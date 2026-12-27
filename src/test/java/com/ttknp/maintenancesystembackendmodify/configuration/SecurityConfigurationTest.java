package com.ttknp.maintenancesystembackendmodify.configuration;

import com.ttknp.maintenancesystembackendmodify.dto.ProblemDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProblemDTO problemDTO; // no database needed

    @Test
    void maintenanceHistoryNeedsAnAdmin() throws Exception {
        for (String url : new String[]{"/api/problem/selectAll", "/api/problem/selectOneIncludeInvoicesDetailAndCompany?pid=1"}) {
            mockMvc.perform(get(url)).andExpect(status().isUnauthorized());
            mockMvc.perform(get(url).with(user("u").authorities(new SimpleGrantedAuthority("user")))).andExpect(status().isForbidden());
            mockMvc.perform(get(url).with(user("a").authorities(new SimpleGrantedAuthority("admin")))).andExpect(status().isOk());
        }
    }

    // The browser asks first, without a token, whether it may send one
    @Test
    void browserMaySendTheToken() throws Exception {
        mockMvc.perform(options("/api/problem/selectAll")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk());
    }

}
