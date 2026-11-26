package com.pas.spring;

import java.io.File;
import java.io.IOException;

import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.server.servlet.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = {"com.pas.spring"},
	excludeFilters={@Filter(org.springframework.stereotype.Controller.class)})
public class AppConfig
{
	/*
	 * When run from the IDE (classes dir, not a packaged war), Spring Boot 4 detects the
	 * document root as "<cwd>\.\src\main\webapp". Mojarra 4.1.14 rejects relative
	 * templates (e.g. template="template.xhtml") whose resolved URL doesn't start with
	 * that root string, and the "/./" segment breaks the match. Hand Boot the canonical path.
	 */
	@Bean
	public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> canonicalDocumentRoot()
	{
		return factory ->
		{
			File webapp = new File("src/main/webapp");
			String codeSource = AppConfig.class.getProtectionDomain().getCodeSource().getLocation().toString();
			boolean runningFromArchive = codeSource.contains(".war") || codeSource.contains(".jar");
			if (!runningFromArchive && webapp.isDirectory())
			{
				try
				{
					factory.setDocumentRoot(webapp.getCanonicalFile());
				}
				catch (IOException e)
				{
					factory.setDocumentRoot(webapp.getAbsoluteFile());
				}
			}
		};
	}
}
