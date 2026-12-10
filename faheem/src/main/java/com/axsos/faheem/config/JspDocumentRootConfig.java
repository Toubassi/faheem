package com.axsos.faheem.config;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.system.ApplicationHome;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.axsos.faheem.FaheemApplication;

@Configuration(proxyBeanMethods = false)
public class JspDocumentRootConfig {

	@Bean
	WebServerFactoryCustomizer<TomcatServletWebServerFactory> jspDocumentRoot() {
		return factory -> {
			Path source = new ApplicationHome(FaheemApplication.class).getSourcePath();
			// Packaged WARs already provide their own document root.
			if (source == null || !Files.isDirectory(source)) {
				return;
			}
			// IntelliJ and Maven can launch the classes from a different working directory.
			Path module = source;
			while (module != null && !Files.isRegularFile(module.resolve("pom.xml"))) {
				module = module.getParent();
			}
			if (module != null) {
				Path webapp = module.resolve("src/main/webapp");
				if (Files.isDirectory(webapp)) {
					factory.setDocumentRoot(webapp.toFile());
				}
			}
		};
	}
}
