package com.sunkan.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ControlIntentosLoginTest {

    @Test
    void bloqueaSoloLaCombinacionDeCorreoEIp() {
        ControlIntentosLogin control = new ControlIntentosLogin();
        for (int i = 0; i < ControlIntentosLogin.MAXIMO_FALLOS; i++) {
            control.registrarFallo("ana@sunkan.test", "1.1.1.1");
        }
        assertThat(control.bloqueado("ana@sunkan.test", "1.1.1.1")).isTrue();
        assertThat(control.bloqueado("ana@sunkan.test", "2.2.2.2")).isFalse();
    }

    @Test
    void elRegistroNuncaSuperaElTopeYConservaLosBloqueos() {
        ControlIntentosLogin control = new ControlIntentosLogin();
        for (int i = 0; i < ControlIntentosLogin.MAXIMO_FALLOS; i++) {
            control.registrarFallo("victima@sunkan.test", "9.9.9.9");
        }
        for (int i = 0; i < ControlIntentosLogin.LIMITE_REGISTROS + 500; i++) {
            control.registrarFallo("relleno" + i + "@sunkan.test", "5.5.5.5");
            assertThat(control.tamano()).isLessThanOrEqualTo(ControlIntentosLogin.LIMITE_REGISTROS);
        }
        assertThat(control.bloqueado("victima@sunkan.test", "9.9.9.9")).isTrue();
    }

    @Test
    void tomaLaUltimaIpDeXForwardedFor() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("172.18.0.5");
        request.addHeader("X-Forwarded-For", "6.6.6.6, 203.0.113.7");
        assertThat(AuthController.ipCliente(request)).isEqualTo("203.0.113.7");

        MockHttpServletRequest sinCabecera = new MockHttpServletRequest();
        sinCabecera.setRemoteAddr("172.18.0.5");
        assertThat(AuthController.ipCliente(sinCabecera)).isEqualTo("172.18.0.5");
    }
}
