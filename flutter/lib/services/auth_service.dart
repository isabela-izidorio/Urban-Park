import 'package:firebase_auth/firebase_auth.dart';

import '../models/app_user.dart';
import 'api_client.dart';

class AuthService {
  final FirebaseAuth _firebaseAuth = FirebaseAuth.instance;

  Future<AppUser> login(String email, String password) async {
    final credential = await _firebaseAuth.signInWithEmailAndPassword(
      email: email.trim(),
      password: password,
    );

    try {
      try {
        final data = await ApiClient.get('/usuarios/me') as Map<String, dynamic>;
        return AppUser.fromJson(data);
      } on ApiException catch (error) {
        // Se a conta do Firebase existir sem documento no Firestore, cria o perfil.
        // Outros erros (401, 403 ou falha do servidor) não devem tentar cadastrar.
        if (error.statusCode != 404) rethrow;
        await ApiClient.post('/usuarios', {
          'nome': credential.user?.displayName ?? email.split('@').first,
          'email': email.trim(),
        });
        final data = await ApiClient.get('/usuarios/me') as Map<String, dynamic>;
        return AppUser.fromJson(data);
      }
    } catch (error) {
      await _firebaseAuth.signOut();
      rethrow;
    }
  }

  Future<bool> register(String name, String email, String password) async {
    UserCredential? credential;
    try {
      credential = await _firebaseAuth.createUserWithEmailAndPassword(
        email: email.trim(),
        password: password,
      );
      await credential.user?.updateDisplayName(name.trim());
      await ApiClient.post('/usuarios', {
        'nome': name.trim(),
        'email': email.trim(),
      });
      await _firebaseAuth.signOut();
      return true;
    } on FirebaseAuthException catch (error) {
      if (error.code == 'email-already-in-use') return false;
      rethrow;
    } catch (_) {
      // A conta do Firebase já pode ter sido criada; o próximo login recupera
      // o perfil. A sessão é encerrada para manter o fluxo da tela de cadastro.
      if (credential?.user != null) await _firebaseAuth.signOut();
      rethrow;
    }
  }

  Future<List<AppUser>> listUsers() async {
    final data = await ApiClient.get('/usuarios') as List<dynamic>;
    return data
        .map((item) => AppUser.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  Future<void> updateRole(String uid, UserRole role) async {
    await ApiClient.put('/usuarios/${Uri.encodeComponent(uid)}/perfil', {
      'perfil': role == UserRole.admin ? 'admin' : 'comum',
    });
  }

  Future<void> deleteUser(String uid) async {
    await ApiClient.delete('/usuarios/${Uri.encodeComponent(uid)}');
  }

  Future<void> logout() => _firebaseAuth.signOut();
}
