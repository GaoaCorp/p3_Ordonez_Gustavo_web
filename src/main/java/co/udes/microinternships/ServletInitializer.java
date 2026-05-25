package co.udes.microinternships;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Permite empaquetar la app como WAR y desplegarla en un servidor
 * de aplicaciones externo (Tomcat). Para JAR ejecutable no es necesario.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(MicroInternshipsApplication.class);
    }
}
