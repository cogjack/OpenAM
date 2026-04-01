package com.iplanet.dpro.session.service;

import com.iplanet.am.util.SystemProperties;
import com.iplanet.services.naming.WebtopNaming;
import com.sun.identity.shared.Constants;
import com.sun.identity.shared.debug.Debug;
import org.forgerock.openam.session.SessionServiceURLService;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;

public class SessionServerConfigTest {

    @Test
    public void localServerIsPrimaryServerIfNoSiteSetup() throws Exception {
        try (MockedStatic<SystemProperties> spMock = Mockito.mockStatic(SystemProperties.class);
             MockedStatic<WebtopNaming> wnMock = Mockito.mockStatic(WebtopNaming.class)) {
            // Given
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVER_PROTOCOL)).thenReturn("http");
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVER_HOST)).thenReturn("openam.example.com");
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVER_PORT)).thenReturn("8080");
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVICES_DEPLOYMENT_DESCRIPTOR)).thenReturn("/openam");

            String primary = "01";
            wnMock.when(() -> WebtopNaming.getServerID("http", "openam.example.com", "8080", "/openam")).thenReturn(primary);
            wnMock.when(WebtopNaming::getAMServerID).thenReturn("01");
            wnMock.when(WebtopNaming::getLocalServer).thenReturn("http://openam.example.com:8080/openam");

            // When
            SessionServerConfig config = new SessionServerConfig(mock(Debug.class), mock(SessionServiceURLService.class));

            // Then
            assertThat(config.getPrimaryServerID()).isEqualTo(primary);
        }
    }

    @Test
    public void localServerAndPrimaryServerDifferIfSiteSetup() throws Exception {
        try (MockedStatic<SystemProperties> spMock = Mockito.mockStatic(SystemProperties.class);
             MockedStatic<WebtopNaming> wnMock = Mockito.mockStatic(WebtopNaming.class)) {
            // Given
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVER_PROTOCOL)).thenReturn("http");
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVER_HOST)).thenReturn("openam.example.com");
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVER_PORT)).thenReturn("8080");
            spMock.when(() -> SystemProperties.get(Constants.AM_SERVICES_DEPLOYMENT_DESCRIPTOR)).thenReturn("/openam");

            String primary = "01";
            wnMock.when(() -> WebtopNaming.getServerID("http", "openam.example.com", "8080", "/openam")).thenReturn(primary);
            wnMock.when(() -> WebtopNaming.isSiteEnabled(anyString())).thenReturn(true); // enable site
            wnMock.when(() -> WebtopNaming.getSiteID(anyString())).thenReturn("02");
            wnMock.when(WebtopNaming::getAMServerID).thenReturn("01");
            wnMock.when(WebtopNaming::getLocalServer).thenReturn("http://openam.example.com:8080/openam");

            // When
            SessionServerConfig config = new SessionServerConfig(mock(Debug.class), mock(SessionServiceURLService.class));

            // Then
            assertThat(config.getPrimaryServerID()).isNotEqualTo(primary);
        }
    }

}
