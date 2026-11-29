enum UserRole { admin, standard }

class AppUser {
  final String uid;
  final String name;
  final String email;
  final UserRole role;

  const AppUser({
    required this.uid,
    required this.name,
    required this.email,
    required this.role,
  });

  factory AppUser.fromJson(Map<String, dynamic> json) {
    final profile = (json['perfil'] ?? json['profile'] ?? 'comum')
        .toString()
        .toLowerCase();
    return AppUser(
      uid: (json['uid'] ?? json['id'] ?? '').toString(),
      name: (json['nome'] ?? json['name'] ?? '').toString(),
      email: (json['email'] ?? '').toString(),
      role: profile == 'admin' || profile == 'administrador'
          ? UserRole.admin
          : UserRole.standard,
    );
  }

  AppUser copyWith({
    String? uid,
    String? name,
    String? email,
    UserRole? role,
  }) {
    return AppUser(
      uid: uid ?? this.uid,
      name: name ?? this.name,
      email: email ?? this.email,
      role: role ?? this.role,
    );
  }
}
