import '../models/app_user.dart';
import 'auth_service.dart';

class AuthSession {
  AuthSession._();

  static AppUser? currentUser;
  static final AuthService _auth = AuthService();

  static bool get isAuthenticated => currentUser != null;

  static void start(AppUser user) {
    currentUser = user;
  }

  static Future<void> end() async {
    currentUser = null;
    await _auth.logout();
  }
}
