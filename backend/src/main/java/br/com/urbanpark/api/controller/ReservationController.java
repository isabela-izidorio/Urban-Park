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
@RequestMapping("/api/usuarios/{uid}/reservas")
public class ReservationController {
    private final Firestore firestore;
    private final AuthorizationService authorization;

    public ReservationController(Firestore firestore, AuthorizationService authorization) {
        this.firestore = firestore;
        this.authorization = authorization;
    }

    @GetMapping
    public List<Map<String, Object>> list(@PathVariable String uid, HttpServletRequest request) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        QuerySnapshot snapshot = userReservations(uid).get().get();
        List<Map<String, Object>> result = new ArrayList<>();
        for (QueryDocumentSnapshot document : snapshot.getDocuments()) {
            result.add(FirestoreJson.document(document));
        }
        result.sort((first, second) -> String.valueOf(second.get("dataHoraReserva"))
                .compareTo(String.valueOf(first.get("dataHoraReserva"))));
        return result;
    }

    @PostMapping
    public Map<String, Object> create(
            @PathVariable String uid,
            HttpServletRequest request,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        String vehicleId = FirestoreJson.requiredText(body, "veiculoId");
        String zoneId = FirestoreJson.requiredText(body, "zonaId");
        int duration = FirestoreJson.requiredInt(body, "duracaoHoras");
        if (duration < 1 || duration > 12) {
            throw new IllegalArgumentException("A duração deve estar entre 1 e 12 horas.");
        }

        DocumentSnapshot vehicle = firestore.collection("usuarios").document(uid)
                .collection("veiculos").document(vehicleId).get().get();
        if (!vehicle.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado.");

        DocumentReference zoneReference = firestore.collection("zonas_estacionamento").document(zoneId);
        DocumentSnapshot zone = zoneReference.get().get();
        if (!zone.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Zona não encontrada.");
        if (!Boolean.TRUE.equals(zone.getBoolean("isOpen"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta zona está fechada.");
        }

        Object availableValue = zone.get("vagasDisponiveis");
        Object hourlyValue = zone.get("valorPorHora");
        int available = availableValue instanceof Number availableNumber ? availableNumber.intValue() : 0;
        double hourlyPrice = hourlyValue instanceof Number hourlyNumber ? hourlyNumber.doubleValue() : 0;
        if (available <= 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Não há vagas disponíveis nesta zona.");

        CollectionReference reservations = userReservations(uid);
        DocumentReference reservationReference = reservations.document();
        Map<String, Object> reservationData = new HashMap<>();
        reservationData.put("veiculoId", vehicleId);
        reservationData.put("placaVeiculo", vehicle.getString("placa"));
        reservationData.put("tipoVeiculo", vehicle.getString("tipo"));
        reservationData.put("zonaId", zoneId);
        reservationData.put("nomeZona", zone.getString("nome"));
        reservationData.put("enderecoZona", zone.getString("endereco"));
        reservationData.put("duracaoHoras", duration);
        reservationData.put("valorHora", hourlyPrice);
        reservationData.put("valorEstimado", hourlyPrice * duration);
        reservationData.put("dataHoraReserva", Timestamp.now());
        reservationData.put("status", "confirmada");

        firestore.runTransaction(transaction -> {
            DocumentSnapshot currentZone = transaction.get(zoneReference).get();
            if (!currentZone.exists() || !Boolean.TRUE.equals(currentZone.getBoolean("isOpen"))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta zona não está disponível.");
            }
            Object currentAvailableValue = currentZone.get("vagasDisponiveis");
            int currentAvailable = currentAvailableValue instanceof Number currentAvailableNumber
                    ? currentAvailableNumber.intValue()
                    : 0;
            if (currentAvailable <= 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Não há vagas disponíveis nesta zona.");
            }
            transaction.update(zoneReference, "vagasDisponiveis", currentAvailable - 1);
            transaction.set(reservationReference, reservationData);
            return null;
        }).get();

        return FirestoreJson.document(reservationReference.get().get());
    }

    @PutMapping("/{reservationId}")
    public Map<String, Object> updateStatus(
            @PathVariable String uid,
            @PathVariable String reservationId,
            HttpServletRequest request,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        String status = FirestoreJson.requiredText(body, "status");
        DocumentReference reference = userReservations(uid).document(reservationId);
        if (!reference.get().get().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva não encontrada.");
        }
        reference.update("status", status).get();
        return FirestoreJson.document(reference.get().get());
    }

    @DeleteMapping("/{reservationId}")
    public Map<String, String> delete(
            @PathVariable String uid,
            @PathVariable String reservationId,
            HttpServletRequest request
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        DocumentReference reference = userReservations(uid).document(reservationId);
        if (!reference.get().get().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva não encontrada.");
        }
        reference.delete().get();
        return Map.of("message", "Reserva removida do histórico.");
    }

    @DeleteMapping
    public Map<String, String> clear(
            @PathVariable String uid,
            HttpServletRequest request
    ) throws Exception {
        authorization.requireOwnerOrAdmin(request, uid);
        QuerySnapshot snapshot = userReservations(uid).get().get();
        for (QueryDocumentSnapshot document : snapshot.getDocuments()) {
            document.getReference().delete().get();
        }
        return Map.of("message", "Histórico removido com sucesso.");
    }

    private CollectionReference userReservations(String uid) {
        return firestore.collection("usuarios").document(uid).collection("reservas");
    }
}
