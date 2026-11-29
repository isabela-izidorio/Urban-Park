package br.com.urbanpark.api.security;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthorizationService {
    private final Firestore firestore;

    public AuthorizationService(Firestore firestore) {
        this.firestore = firestore;
    }

    public String currentUid(HttpServletRequest request) {
        Object uid = request.getAttribute(FirebaseAuthFilter.UID_ATTRIBUTE);
        if (uid == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado.");
        }
        return uid.toString();
    }

    public boolean isAdmin(String uid) {
        try {
            DocumentSnapshot user = firestore.collection("usuarios").document(uid).get().get();
            if (!user.exists()) return false;
            String profile = user.getString("perfil");
            return "admin".equalsIgnoreCase(profile)
                    || "administrador".equalsIgnoreCase(profile);
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Não foi possível consultar as permissões do usuário."
            );
        }
    }

    public void requireAdmin(HttpServletRequest request) {
        if (!isAdmin(currentUid(request))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas administradores podem realizar esta operação.");
        }
    }

    public void requireOwnerOrAdmin(HttpServletRequest request, String targetUid) {
        String currentUid = currentUid(request);
        if (!currentUid.equals(targetUid) && !isAdmin(currentUid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar estes dados.");
        }
    }
}
