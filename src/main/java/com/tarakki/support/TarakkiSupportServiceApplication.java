package com.tarakki.support;

import com.tarakki.common.config.MapperConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(MapperConfig.class)
public class TarakkiSupportServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TarakkiSupportServiceApplication.class, args);
	}

}
