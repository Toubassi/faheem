package com.axsos.faheem;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FaheemApplication {

	public static void main(String[] args) {
		SpringApplication.run(FaheemApplication.class, args);
	}

	@Bean
	WebServerFactoryCustomizer<TomcatServletWebServerFactory> jspDocumentRoot() {
		return factory -> {
			Path source = new ApplicationHome(FaheemApplication.class).getSourcePath();
			// Local runs load classes from a directory. A packaged WAR supplies its own JSPs.
			if (source == null || !Files.isDirectory(source)) return;
			for (Path directory = source; directory != null; directory = directory.getParent()) {
				Path webapp = directory.resolve("src/main/webapp");
				if (Files.isRegularFile(directory.resolve("pom.xml")) && Files.isDirectory(webapp)) {
					factory.setDocumentRoot(webapp.toFile());
					return;
				}
			}
		};
	}
}
