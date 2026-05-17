package org.example.minecavemonitoringbe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
public class MineCaveMonitoringBeApplication {

	public static void main(String[] args) {
		SpringApplication.run(MineCaveMonitoringBeApplication.class, args);
		System.out.println("========================================");
		System.out.println("  后端启动成功！");
		System.out.println("  访问: http://localhost:8082/api/latest");
		System.out.println("========================================");
	}
}