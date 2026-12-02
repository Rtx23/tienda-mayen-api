package com.tienda.gestion;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class EmpleadoIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;
    private String admin;
    @BeforeEach void setup() throws Exception {
        jdbc.update("delete from usuarios where username like 'test_empleado_%'");
        admin = login("admin", "admin123");
    }
    @AfterEach void cleanup() { jdbc.update("delete from usuarios where username like 'test_empleado_%'"); }
    String login(String username, String password) throws Exception {
        var response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\""+username+"\",\"password\":\""+password+"\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(response,"$.accessToken");
    }
    String body(String name, String password, String role) {
        return "{\"username\":\""+name+"\",\"password\":\""+password+"\",\"rol\":\""+role+"\"}";
    }
    @Test void creaEditorConHashLoginYPermisos() throws Exception {
        mvc.perform(post("/api/admin/empleados").header("Authorization","Bearer "+admin)
                .contentType(MediaType.APPLICATION_JSON).content(body("test_empleado_editor","Fixture123!","EDITOR")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.rol").value("EDITOR")).andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist()).andExpect(header().string("Cache-Control","no-store"));
        String hash=jdbc.queryForObject("select password_hash from usuarios where username=?",String.class,"test_empleado_editor");
        assertNotEquals("Fixture123!",hash);assertTrue(encoder.matches("Fixture123!",hash));
        String token=login("test_empleado_editor","Fixture123!");
        mvc.perform(get("/api/ventas").header("Authorization","Bearer "+token)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/empleados").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/productos/9223372036854775807").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
    }
    @Test void creaLectorQueSoloConsultaProductos() throws Exception {
        mvc.perform(post("/api/admin/empleados").header("Authorization","Bearer "+admin)
                .contentType(MediaType.APPLICATION_JSON).content(body("test_empleado_lector","Fixture123!","LECTOR")))
                .andExpect(status().isCreated());
        String token=login("test_empleado_lector","Fixture123!");
        mvc.perform(get("/api/productos").header("Authorization","Bearer "+token)).andExpect(status().isOk());
        mvc.perform(post("/api/productos").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/ventas").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
    }
    @Test void sinToken401YRolesNoAdmin403() throws Exception {
        mvc.perform(get("/api/admin/empleados")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/empleados").contentType(MediaType.APPLICATION_JSON).content(body("test_empleado_denegado","Fixture123!","LECTOR")))
                .andExpect(status().isUnauthorized());
        for(String username:new String[]{"editor","lector"}) {
            String token=login(username,username+"123");
            mvc.perform(get("/api/admin/empleados").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
            mvc.perform(post("/api/admin/empleados").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON)
                    .content(body("test_empleado_denegado","Fixture123!","LECTOR"))).andExpect(status().isForbidden());
        }
        assertEquals(0,jdbc.queryForObject("select count(*) from usuarios where username='test_empleado_denegado'",Integer.class));
    }
    @Test void duplicado409SinCambiarCuentaOriginal() throws Exception {
        String request=body("test_empleado_duplicado","Fixture123!","LECTOR");
        mvc.perform(post("/api/admin/empleados").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isCreated());
        mvc.perform(post("/api/admin/empleados").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON)
                .content(body("test_empleado_duplicado","OtroPassword123!","EDITOR"))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El nombre de usuario ya está registrado. Elige otro."));
        assertNotNull(login("test_empleado_duplicado","Fixture123!"));
        assertEquals("LECTOR",jdbc.queryForObject("select rol from usuarios where username='test_empleado_duplicado'",String.class));
    }
    @Test void rechazaAdminYDatosInvalidosSinInsertar() throws Exception {
        for(String request:new String[]{body("test_empleado_admin","Fixture123!","ADMIN"),body("test_empleado_corto","123","LECTOR"),
                body("test_empleado_bytes","á".repeat(37),"LECTOR"),body("UPPER","Fixture123!","LECTOR"),
                "{\"username\":\"test_empleado_null\",\"password\":\"Fixture123!\"}"}) {
            mvc.perform(post("/api/admin/empleados").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON).content(request))
                    .andExpect(status().isBadRequest());
        }
        assertEquals(0,jdbc.queryForObject("select count(*) from usuarios where username like 'test_empleado_%'",Integer.class));
    }
    @Test void listadoNoExponeHashesNiAdministradores() throws Exception {
        String response=mvc.perform(get("/api/admin/empleados").header("Authorization","Bearer "+admin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertFalse(response.contains("password"));assertFalse(response.contains("$2"));assertFalse(response.contains("ADMIN"));
        assertTrue(response.contains("lector"));assertTrue(response.contains("editor"));
    }
}
