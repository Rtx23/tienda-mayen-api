package com.tienda.gestion;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.tienda.gestion.config.SecurityAuditFilter;
import org.junit.jupiter.api.*;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class SecurityAuditTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    Logger logger;
    ListAppender<ILoggingEvent> sink;
    @BeforeEach void setup(){
        logger=(Logger)LoggerFactory.getLogger("SECURITY_AUDIT");
        sink=new ListAppender<>();sink.start();logger.addAppender(sink);
    }
    @AfterEach void stop(){logger.detachAppender(sink);sink.stop();}
    String messages(){return sink.list.stream().map(ILoggingEvent::getFormattedMessage).reduce("",(a,b)->a+"\n"+b);}

    @Test void loginSospechosoNoAccedeNiCambiaUsuarios() throws Exception {
        int before=jdbc.queryForObject("select count(*) from usuarios",Integer.class);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin' OR 1=1 --\",\"password\":\"NeverLogThisPassword\"}"))
                .andExpect(status().isUnauthorized()).andExpect(header().exists("X-Request-Id"));
        assertEquals(before,jdbc.queryForObject("select count(*) from usuarios",Integer.class));
        assertTrue(messages().contains("POSSIBLE_INJECTION"));assertTrue(messages().contains("LOGIN_REJECTED"));
        assertFalse(messages().contains("NeverLogThisPassword"));assertFalse(messages().contains("OR 1=1"));
    }
    @Test void tokenInvalidoSeRegistraSinRevelarlo() throws Exception {
        mvc.perform(get("/api/productos").header("Authorization","Bearer NeverLogThisToken"))
                .andExpect(status().isUnauthorized());
        assertTrue(messages().contains("AUTH_REQUIRED"));assertFalse(messages().contains("NeverLogThisToken"));
    }
    @Test void urlsSospechosasNoSeCopianALosLogs() throws Exception {
        var request=new MockHttpServletRequest("GET","/api/productos");
        request.setQueryString("q=UNION%20SELECT%20secret\r\nFAKE_LOG");
        var response=new MockHttpServletResponse();
        new SecurityAuditFilter().doFilter(request,response,(req,res)->((jakarta.servlet.http.HttpServletResponse)res).setStatus(403));
        assertTrue(messages().contains("POSSIBLE_INJECTION"));assertTrue(messages().contains("ACCESS_DENIED"));
        assertFalse(messages().contains("secret"));assertFalse(messages().contains("FAKE_LOG"));
    }
    @Test void textoNormalNoEsAlertaDeInyeccion(){
        assertFalse(SecurityAuditFilter.suspicious("maria.ventas"));
        assertFalse(SecurityAuditFilter.suspicious(null));
        assertTrue(SecurityAuditFilter.suspicious("1; DROP TABLE usuarios"));
    }
}
