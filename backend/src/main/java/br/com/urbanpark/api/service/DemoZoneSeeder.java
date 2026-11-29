package br.com.urbanpark.api.service;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.GeoPoint;
import com.google.cloud.firestore.QuerySnapshot;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DemoZoneSeeder implements CommandLineRunner {
    private final Firestore firestore;

    public DemoZoneSeeder(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public void run(String... args) throws Exception {
        QuerySnapshot existing = firestore.collection("zonas_estacionamento").limit(1).get().get();
        if (!existing.isEmpty()) return;

        List<Map<String, Object>> zones = List.of(
                zone("Centro - Praça Central", "Av. Central, 100", "Zona próxima à praça central e ao comércio.", 40, 18, 4.50, -22.9050, -47.0605, true),
                zone("Centro - Rua Principal", "Rua Principal, 250", "Área próxima a lojas, restaurantes e serviços.", 30, 7, 5.00, -22.9080, -47.0630, true),
                zone("Shopping", "Rua das Flores, 800", "Zona de estacionamento próxima ao centro comercial.", 50, 25, 3.50, -22.9005, -47.0550, false),
                zone("Terminal", "Av. dos Trabalhadores, 50", "Área próxima ao terminal de transporte.", 25, 3, 4.00, -22.9100, -47.0570, true)
        );

        for (Map<String, Object> zone : zones) {
            firestore.collection("zonas_estacionamento").add(zone).get();
        }
    }

    private Map<String, Object> zone(
            String name, String address, String description,
            int total, int available, double price,
            double latitude, double longitude, boolean isOpen
    ) {
        Map<String, Object> data = new HashMap<>();
        data.put("nome", name);
        data.put("endereco", address);
        data.put("descricao", description);
        data.put("totalVagas", total);
        data.put("vagasDisponiveis", available);
        data.put("valorPorHora", price);
        data.put("localizacao", new GeoPoint(latitude, longitude));
        data.put("isOpen", isOpen);
        return data;
    }
}
