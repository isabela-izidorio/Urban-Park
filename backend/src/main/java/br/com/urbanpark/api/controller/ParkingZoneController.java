package br.com.urbanpark.api.controller;

import br.com.urbanpark.api.security.AuthorizationService;
import br.com.urbanpark.api.util.FirestoreJson;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.GeoPoint;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/zonas_estacionamento")
public class ParkingZoneController {
    private final Firestore firestore;
    private final AuthorizationService authorization;

    public ParkingZoneController(Firestore firestore, AuthorizationService authorization) {
        this.firestore = firestore;
        this.authorization = authorization;
    }

    @GetMapping
    public List<Map<String, Object>> list() throws Exception {
        QuerySnapshot snapshot = firestore.collection("zonas_estacionamento").get().get();
        List<Map<String, Object>> result = new ArrayList<>();
        for (QueryDocumentSnapshot document : snapshot.getDocuments()) {
            result.add(FirestoreJson.document(document));
        }
        return result;
    }

    @GetMapping("/{zoneId}")
    public Map<String, Object> get(@PathVariable String zoneId) throws Exception {
        DocumentSnapshot document = zoneReference(zoneId).get().get();
        if (!document.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Zona não encontrada.");
        return FirestoreJson.document(document);
    }

    @PostMapping
    public Map<String, Object> create(HttpServletRequest request, @RequestBody Map<String, Object> body) throws Exception {
        authorization.requireAdmin(request);
        Map<String, Object> data = zoneData(body);
        DocumentReference reference = firestore.collection("zonas_estacionamento").document();
        reference.set(data).get();
        return FirestoreJson.document(reference.get().get());
    }

    @PutMapping("/{zoneId}")
    public Map<String, Object> update(
            @PathVariable String zoneId,
            HttpServletRequest request,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        authorization.requireAdmin(request);
        DocumentReference reference = zoneReference(zoneId);
        if (!reference.get().get().exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Zona não encontrada.");
        reference.set(zoneData(body), com.google.cloud.firestore.SetOptions.merge()).get();
        return FirestoreJson.document(reference.get().get());
    }

    @DeleteMapping("/{zoneId}")
    public Map<String, String> delete(@PathVariable String zoneId, HttpServletRequest request) throws Exception {
        authorization.requireAdmin(request);
        DocumentReference reference = zoneReference(zoneId);
        if (!reference.get().get().exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Zona não encontrada.");
        reference.delete().get();
        return Map.of("message", "Zona removida com sucesso.");
    }

    private DocumentReference zoneReference(String zoneId) {
        return firestore.collection("zonas_estacionamento").document(zoneId);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> zoneData(Map<String, Object> body) {
        String name = FirestoreJson.requiredText(body, "nome");
        String address = FirestoreJson.requiredText(body, "endereco");
        String description = body.getOrDefault("descricao", "").toString();
        int total = FirestoreJson.requiredInt(body, "totalVagas");
        int available = FirestoreJson.requiredInt(body, "vagasDisponiveis");
        double price = FirestoreJson.requiredDouble(body, "valorPorHora");

        if (total < 0 || available < 0 || available > total || price < 0) {
            throw new IllegalArgumentException("Verifique a quantidade de vagas e o valor por hora.");
        }

        Object rawLocation = body.get("localizacao");
        if (!(rawLocation instanceof Map<?, ?> location)) {
            throw new IllegalArgumentException("Informe a latitude e a longitude da zona.");
        }
        Object rawLatitude = location.get("latitude");
        Object rawLongitude = location.get("longitude");
        if (!(rawLatitude instanceof Number latitude) || !(rawLongitude instanceof Number longitude)) {
            throw new IllegalArgumentException("Coordenadas inválidas.");
        }

        Object rawIsOpen = body.get("isOpen");
        boolean isOpen = rawIsOpen instanceof Boolean value && value;

        Map<String, Object> data = new HashMap<>();
        data.put("nome", name);
        data.put("endereco", address);
        data.put("descricao", description);
        data.put("totalVagas", total);
        data.put("vagasDisponiveis", available);
        data.put("valorPorHora", price);
        data.put("localizacao", new GeoPoint(latitude.doubleValue(), longitude.doubleValue()));
        data.put("isOpen", isOpen);
        return data;
    }
}
