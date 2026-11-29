package br.com.urbanpark.api.controller;

import br.com.urbanpark.api.security.AuthorizationService;
import br.com.urbanpark.api.util.FirestoreJson;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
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
@RequestMapping("/api/usuarios/{uid}/veiculos")
public class VehicleController {
    private final Firestore firestore;
    private final AuthorizationService authorization;

    public VehicleController(Firestore firestore, AuthorizationService authorization) {
        this.firestore = firestore;
        this.authorization = authorization;
    }

    @GetMapping
    public List<Map<String, Object>> list(@PathVariable String uid, HttpServletRequest request) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        QuerySnapshot snapshot = userVehicles(uid).get().get();
        List<Map<String, Object>> result = new ArrayList<>();
        for (QueryDocumentSnapshot document : snapshot.getDocuments()) {
            result.add(FirestoreJson.document(document));
        }
        return result;
    }

    @PostMapping
    public Map<String, Object> create(
            @PathVariable String uid,
            HttpServletRequest request,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        String plate = FirestoreJson.requiredText(body, "placa").toUpperCase();
        String type = FirestoreJson.requiredText(body, "tipo");

        QuerySnapshot duplicate = userVehicles(uid).whereEqualTo("placa", plate).get().get();
        if (!duplicate.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta placa já está cadastrada.");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("placa", plate);
        data.put("tipo", type);
        data.put("dataCadastro", Timestamp.now());

        DocumentReference reference = userVehicles(uid).document();
        reference.set(data).get();
        return FirestoreJson.document(reference.get().get());
    }

    @PutMapping("/{vehicleId}")
    public Map<String, Object> update(
            @PathVariable String uid,
            @PathVariable String vehicleId,
            HttpServletRequest request,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        DocumentReference reference = userVehicles(uid).document(vehicleId);
        DocumentSnapshot existing = reference.get().get();
        if (!existing.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado.");
        }

        Map<String, Object> updates = new HashMap<>();
        if (body.containsKey("placa")) updates.put("placa", body.get("placa").toString().trim().toUpperCase());
        if (body.containsKey("tipo")) updates.put("tipo", body.get("tipo").toString().trim());
        if (updates.isEmpty()) throw new IllegalArgumentException("Informe placa ou tipo para atualizar.");

        reference.update(updates).get();
        return FirestoreJson.document(reference.get().get());
    }

    @DeleteMapping("/{vehicleId}")
    public Map<String, String> delete(
            @PathVariable String uid,
            @PathVariable String vehicleId,
            HttpServletRequest request
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        DocumentReference reference = userVehicles(uid).document(vehicleId);
        if (!reference.get().get().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado.");
        }
        reference.delete().get();
        return Map.of("message", "Veículo removido com sucesso.");
    }

    private CollectionReference userVehicles(String uid) {
        return firestore.collection("usuarios").document(uid).collection("veiculos");
    }
}
