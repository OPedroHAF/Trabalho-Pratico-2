package com.trabalho_pratico.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"app.admin.email=",
		"app.admin.password="
})
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
