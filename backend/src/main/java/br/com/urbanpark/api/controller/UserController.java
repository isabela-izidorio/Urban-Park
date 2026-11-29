package br.com.urbanpark.api.controller;

import br.com.urbanpark.api.security.AuthorizationService;
import br.com.urbanpark.api.security.FirebaseAuthFilter;
import br.com.urbanpark.api.util.FirestoreJson;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.Timestamp;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UserController {
    private final Firestore firestore;
    private final FirebaseApp firebaseApp;
    private final AuthorizationService authorization;

    public UserController(Firestore firestore, FirebaseApp firebaseApp, AuthorizationService authorization) {
        this.firestore = firestore;
        this.firebaseApp = firebaseApp;
        this.authorization = authorization;
    }

    @PostMapping
    public Map<String, Object> createProfile(
            @RequestAttribute(FirebaseAuthFilter.UID_ATTRIBUTE) String uid,
            @RequestAttribute(value = FirebaseAuthFilter.EMAIL_ATTRIBUTE, required = false) String tokenEmail,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        DocumentReference reference = firestore.collection("usuarios").document(uid);
        if (reference.get().get().exists()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O perfil deste usuário já existe.");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("nome", FirestoreJson.requiredText(body, "nome"));
        data.put("email", tokenEmail == null ? FirestoreJson.requiredText(body, "email") : tokenEmail);
        data.put("perfil", "comum");
        data.put("dataCadastro", Timestamp.now());
        reference.set(data).get();

        return FirestoreJson.document(reference.get().get());
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentProfile(
            @RequestAttribute(FirebaseAuthFilter.UID_ATTRIBUTE) String uid
    ) throws Exception {
        DocumentSnapshot document = firestore.collection("usuarios").document(uid).get().get();
        if (!document.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil não encontrado.");
        }
        return FirestoreJson.document(document);
    }

    @GetMapping
    public List<Map<String, Object>> listUsers(HttpServletRequest request) throws Exception {
        authorization.requireAdmin(request);
        QuerySnapshot snapshot = firestore.collection("usuarios").get().get();
        List<Map<String, Object>> result = new ArrayList<>();
        for (QueryDocumentSnapshot document : snapshot.getDocuments()) {
            result.add(FirestoreJson.document(document));
        }
        return result;
    }

    @GetMapping("/{uid}")
    public Map<String, Object> getUser(
            @PathVariable String uid,
            HttpServletRequest request
    ) throws Exception {
        authorization.requireAdmin(request);
        DocumentSnapshot document = firestore.collection("usuarios").document(uid).get().get();
        if (!document.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        return FirestoreJson.document(document);
    }

    @PutMapping("/{uid}/perfil")
    public Map<String, Object> updateRole(
            @PathVariable String uid,
            HttpServletRequest request,
            @RequestBody Map<String, Object> body
    ) throws Exception {
        authorization.requireAdmin(request);
        if (authorization.currentUid(request).equals(uid)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é permitido alterar o próprio perfil.");
        }

        String profile = FirestoreJson.requiredText(body, "perfil").toLowerCase();
        if (!profile.equals("admin") && !profile.equals("comum")) {
            throw new IllegalArgumentException("O perfil deve ser 'admin' ou 'comum'.");
        }

        DocumentReference reference = firestore.collection("usuarios").document(uid);
        if (!reference.get().get().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        reference.update("perfil", profile).get();
        return FirestoreJson.document(reference.get().get());
    }

    @DeleteMapping("/{uid}")
    public Map<String, String> deleteUser(@PathVariable String uid, HttpServletRequest request) throws Exception {
        authorization.requireAdmin(request);
        if (authorization.currentUid(request).equals(uid)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é permitido excluir a própria conta.");
        }

        DocumentReference userReference = firestore.collection("usuarios").document(uid);
        if (!userReference.get().get().exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }

        deleteSubcollection(userReference.collection("veiculos"));
        deleteSubcollection(userReference.collection("reservas"));
        FirebaseAuth.getInstance(firebaseApp).deleteUser(uid);
        userReference.delete().get();
        return Map.of("message", "Usuário excluído com sucesso.");
    }

    private void deleteSubcollection(CollectionReference collection) throws Exception {
        QuerySnapshot documents = collection.get().get();
        for (QueryDocumentSnapshot document : documents.getDocuments()) {
            document.getReference().delete().get();
        }
    }
}
