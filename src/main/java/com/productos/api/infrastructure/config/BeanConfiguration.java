package com.productos.api.infrastructure.config;

import com.productos.api.application.service.ProductoImagenService;
import com.productos.api.application.service.ProductoService;
import com.productos.api.application.validator.ImageValidator;
import com.productos.api.domain.port.in.ProductoImagenUseCase;
import com.productos.api.domain.port.in.ProductoUseCase;
import com.productos.api.domain.port.out.ImageStoragePort;
import com.productos.api.domain.port.out.ProductoRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanConfiguration {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    public ImageValidator imageValidator() {
        return new ImageValidator();
    }

    @Bean
    public ProductoUseCase productoUseCase(
            ProductoRepositoryPort productoRepositoryPort,
            ImageStoragePort imageStoragePort,
            Clock clock
    ) {
        return new ProductoService(productoRepositoryPort, imageStoragePort, clock);
    }

    @Bean
    public ProductoImagenUseCase productoImagenUseCase(
            ProductoRepositoryPort productoRepositoryPort,
            ImageStoragePort imageStoragePort,
            ImageValidator imageValidator,
            Clock clock
    ) {
        return new ProductoImagenService(productoRepositoryPort, imageStoragePort, imageValidator, clock);
    }
}
