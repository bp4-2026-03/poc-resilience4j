package com.github.sanchezih.cache.config;

import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * Configuracion del sistema de cache utilizado por la aplicacion.
 * 
 * Se utiliza Caffeine como proveedor de cache en memoria debido a su alto
 * rendimiento y bajo consumo de recursos.
 * 
 * La configuracion define:
 * 
 * - un cache llamado "items"
 * 
 * - expiracion automatica luego de 30 segundos
 * 
 * - capacidad maxima de 100 elementos almacenados
 * 
 */
@Configuration
public class CacheConfig {

	/**
	 * Define el CacheManager principal utilizado por Spring Cache.
	 * 
	 * El cache almacena respuestas en memoria para evitar llamadas repetidas a
	 * operaciones lentas o costosas.
	 * 
	 * @return administrador de cache basado en Caffeine
	 */
	@Bean
	CacheManager cacheManager() {
		CaffeineCacheManager manager = new CaffeineCacheManager("items");
		manager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(30, TimeUnit.SECONDS).maximumSize(100));
		return manager;
	}
}