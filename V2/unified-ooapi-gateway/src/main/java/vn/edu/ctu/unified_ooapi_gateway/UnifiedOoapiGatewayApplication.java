package vn.edu.ctu.unified_ooapi_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UnifiedOoapiGatewayApplication {

public static void main(String[] args) {
SpringApplication.run(UnifiedOoapiGatewayApplication.class, args);

System.out.println("\n" +
"═════════════════════════════════════════════════════════╗\n" +
"║         UNIFIED OOAPI GATEWAY - SUCCESSFULLY STARTED          \n" +
"  Running on: http://localhost:8888                            \n" +
"  Actuator:   http://localhost:8888/actuator                  ║\n" +
"╚═════════════════════════════════════════════════════\n");
}
}