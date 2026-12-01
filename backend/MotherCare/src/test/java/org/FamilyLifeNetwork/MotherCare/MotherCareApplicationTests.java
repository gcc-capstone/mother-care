package org.FamilyLifeNetwork.MotherCare;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class MotherCareApplicationTests {

	@MockitoBean
	private ClientRegistrationRepository clients;

	@Test
	void contextLoads() {
	}

}
