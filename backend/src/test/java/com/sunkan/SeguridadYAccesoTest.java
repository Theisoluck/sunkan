package com.sunkan;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sunkan.area.Area;
import com.sunkan.area.AreaRepository;
import com.sunkan.usuario.Rol;
import com.sunkan.usuario.Usuario;
import com.sunkan.usuario.UsuarioRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Pruebas de autenticación, validación de entradas y control de acceso entre roles y áreas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadYAccesoTest {

    private static final String PASSWORD = "Clave-segura-123";
    private static final String COOKIE = "sunkan_sesion";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private AreaRepository areas;
    @Autowired
    private PasswordEncoder encoder;

    private Area areaA;
    private Area areaB;
    private String correoSuper;
    private String correoAdminA;
    private String correoEmpleadoA;
    private String correoAdminB;

    @BeforeEach
    void prepararDatos() {
        areaA = areaPorNombre("Area Pruebas A");
        areaB = areaPorNombre("Area Pruebas B");
        correoSuper = "super@sunkan.test";
        correoAdminA = "admin-a@sunkan.test";
        correoEmpleadoA = "empleado-a@sunkan.test";
        correoAdminB = "admin-b@sunkan.test";
        crearUsuarioSiNoExiste(correoSuper, Rol.SUPER_ADMIN, null);
        crearUsuarioSiNoExiste(correoAdminA, Rol.ADMIN_AREA, areaA);
        crearUsuarioSiNoExiste(correoEmpleadoA, Rol.EMPLEADO, areaA);
        crearUsuarioSiNoExiste(correoAdminB, Rol.ADMIN_AREA, areaB);
    }

    @Test
    void loginCorrectoEmiteCookieDeSesion() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(login(correoAdminA, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString(COOKIE + "=")))
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=")));
    }

    @Test
    void credencialesIncorrectasDanMensajeGenerico() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(login(correoAdminA, "otra-clave-equivocada")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Credenciales inválidas"));
    }

    @Test
    void endpointPrivadoSinSesionResponde401() throws Exception {
        mvc.perform(get("/api/tickets")).andExpect(status().isUnauthorized());
    }

    @Test
    void validacionRechazaCorreoInvalidoConMensajeGenerico() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"correo\":\"no-es-correo\",\"password\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.correo").exists());
    }

    @Test
    void empleadoNoPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/usuarios").cookie(sesion(correoEmpleadoA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminDeAreaNoVeTicketDeOtraArea() throws Exception {
        long idTicket = crearTicket(sesion(correoAdminB), areaB.getId());

        mvc.perform(get("/api/tickets/" + idTicket).cookie(sesion(correoAdminA)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/tickets/" + idTicket).cookie(sesion(correoAdminB)))
                .andExpect(status().isOk());
    }

    @Test
    void adminDeAreaNoPuedeCrearTicketEnOtraArea() throws Exception {
        mvc.perform(post("/api/tickets")
                        .cookie(sesion(correoAdminA))
                        .contentType("application/json")
                        .content("{\"titulo\":\"Prueba\",\"prioridad\":\"MEDIA\",\"areaId\":" + areaB.getId() + "}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void empleadoNoPuedeAsignarNiEditarOtrosCampos() throws Exception {
        long idTicket = crearTicket(sesion(correoAdminA), areaA.getId());
        Long idEmpleado = usuarios.findByCorreoIgnoreCase(correoEmpleadoA).orElseThrow().getId();

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoEmpleadoA))
                        .contentType("application/json")
                        .content("{\"asignadoId\":" + idEmpleado + "}"))
                .andExpect(status().isNotFound());

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoAdminA))
                        .contentType("application/json")
                        .content("{\"asignadoId\":" + idEmpleado + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asignadoId").value(idEmpleado));

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoEmpleadoA))
                        .contentType("application/json")
                        .content("{\"titulo\":\"Cambio no permitido\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoEmpleadoA))
                        .contentType("application/json")
                        .content("{\"estado\":\"EN_PROCESO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PROCESO"));
    }

    @Test
    void superAdminNoCreaTickets() throws Exception {
        mvc.perform(post("/api/tickets")
                        .cookie(sesion(correoSuper))
                        .contentType("application/json")
                        .content("{\"titulo\":\"Ticket del superadmin\",\"prioridad\":\"MEDIA\",\"areaId\":" + areaA.getId() + "}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void empleadoNoPuedeCrearTickets() throws Exception {
        mvc.perform(post("/api/tickets")
                        .cookie(sesion(correoEmpleadoA))
                        .contentType("application/json")
                        .content("{\"titulo\":\"Reporte del empleado\",\"prioridad\":\"MEDIA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void empleadoSoloVeTicketsAsignadosAEl() throws Exception {
        long idTicket = crearTicket(sesion(correoAdminA), areaA.getId());

        mvc.perform(get("/api/tickets").cookie(sesion(correoEmpleadoA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + idTicket + ")]").doesNotExist());

        mvc.perform(get("/api/tickets/" + idTicket).cookie(sesion(correoEmpleadoA)))
                .andExpect(status().isNotFound());
    }

    @Test
    void soloElAdministradorDeAreaCierraElTicket() throws Exception {
        long idTicket = crearTicket(sesion(correoAdminA), areaA.getId());
        Long idEmpleado = usuarios.findByCorreoIgnoreCase(correoEmpleadoA).orElseThrow().getId();
        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoAdminA))
                        .contentType("application/json")
                        .content("{\"asignadoId\":" + idEmpleado + "}"))
                .andExpect(status().isOk());

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoEmpleadoA))
                        .contentType("application/json")
                        .content("{\"estado\":\"CERRADO\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoAdminA))
                        .contentType("application/json")
                        .content("{\"estado\":\"CERRADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADO"));

        mvc.perform(put("/api/tickets/" + idTicket)
                        .cookie(sesion(correoEmpleadoA))
                        .contentType("application/json")
                        .content("{\"estado\":\"EN_PROCESO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminListaCatalogosYCreaArea() throws Exception {
        mvc.perform(get("/api/usuarios").cookie(sesion(correoSuper)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist());
        mvc.perform(post("/api/areas")
                        .cookie(sesion(correoSuper))
                        .contentType("application/json")
                        .content("{\"nombre\":\"Area Nueva " + System.nanoTime() + "\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void errorInternoNoRevelaDetalles() throws Exception {
        MvcResult r = mvc.perform(get("/api/tickets/999999999").cookie(sesion(correoSuper)))
                .andExpect(status().isNotFound())
                .andReturn();
        String cuerpo = r.getResponse().getContentAsString();
        org.assertj.core.api.Assertions.assertThat(cuerpo).doesNotContain("sql", "Exception", "com.sunkan");
    }

    private long crearTicket(Cookie cookie, Long areaId) throws Exception {
        MvcResult r = mvc.perform(post("/api/tickets")
                        .cookie(cookie)
                        .contentType("application/json")
                        .content("{\"titulo\":\"Ticket de prueba\",\"prioridad\":\"ALTA\",\"areaId\":" + areaId + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        String json = r.getResponse().getContentAsString();
        return Long.parseLong(json.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    private Cookie sesion(String correo) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(login(correo, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        String cabecera = r.getResponse().getHeader("Set-Cookie");
        String valor = cabecera.substring(cabecera.indexOf('=') + 1, cabecera.indexOf(';'));
        return new Cookie(COOKIE, valor);
    }

    private String login(String correo, String password) {
        return "{\"correo\":\"" + correo + "\",\"password\":\"" + password + "\"}";
    }

    private Area areaPorNombre(String nombre) {
        return areas.findAllByOrderByNombreAsc().stream()
                .filter(a -> a.getNombre().equals(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Area a = new Area();
                    a.setNombre(nombre);
                    return areas.save(a);
                });
    }

    private void crearUsuarioSiNoExiste(String correo, Rol rol, Area area) {
        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            return;
        }
        Usuario u = new Usuario();
        u.setNombre("Usuario de prueba " + rol);
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(PASSWORD));
        u.setRol(rol);
        u.setArea(area);
        u.setActivo(true);
        usuarios.save(u);
    }
}
