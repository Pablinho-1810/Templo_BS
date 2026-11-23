package com.templo.templo_BS.controller;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludController {

    private final JdbcTemplate jdbc;

    public SaludController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/salud")
    public Map<String, Object> salud() {
        Integer facturas = jdbc.queryForObject("SELECT COUNT(*) FROM factura", Integer.class);
        return Map.of("estado", "ok", "facturas", facturas);
    }
}