package ro.fabrica.linear_factory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ro.fabrica.linear_factory.service.FabricaService;

@Configuration
public class AppConfig {

    @Bean
    public FabricaService fabricaService(){
        FabricaService service = new FabricaService();
        service.incarcaDateDemo();
        return service;
    }
}
