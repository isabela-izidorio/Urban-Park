import 'dart:convert';

import 'package:firebase_auth/firebase_auth.dart';
import 'package:http/http.dart' as http;

///configurado para rodar o backend em servidor, para rodar localmente, use: flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080/api
class ApiClient {
  ApiClient._();

  static const String baseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'https://urban-park-api.onrender.com/api',
  );

  static Future<Map<String, String>> _headers() async {
    final firebaseUser = FirebaseAuth.instance.currentUser;
    if (firebaseUser == null) {
      throw const ApiException('Faça login para continuar.');
    }

    final token = await firebaseUser.getIdToken();
    if (token == null || token.isEmpty) {
      throw const ApiException('Não foi possível obter o token de autenticação.');
    }
    return {
      'Content-Type': 'application/json; charset=UTF-8',
      'Accept': 'application/json',
      'Authorization': 'Bearer $token',
    };
  }

  static Future<dynamic> get(String path) async {
    final response = await http
        .get(Uri.parse('$baseUrl$path'), headers: await _headers())
        .timeout(const Duration(seconds: 90));
    return _decode(response);
  }

  static Future<dynamic> post(String path, Map<String, dynamic> body) async {
    final response = await http
        .post(
          Uri.parse('$baseUrl$path'),
          headers: await _headers(),
          body: jsonEncode(body),
        )
        .timeout(const Duration(seconds: 90));
    return _decode(response);
  }

  static Future<dynamic> put(String path, Map<String, dynamic> body) async {
    final response = await http
        .put(
          Uri.parse('$baseUrl$path'),
          headers: await _headers(),
          body: jsonEncode(body),
        )
        .timeout(const Duration(seconds: 90));
    return _decode(response);
  }

  static Future<dynamic> delete(String path) async {
    final response = await http
        .delete(Uri.parse('$baseUrl$path'), headers: await _headers())
        .timeout(const Duration(seconds: 90));
    return _decode(response);
  }

  static dynamic _decode(http.Response response) {
    final content = response.body.isEmpty ? null : jsonDecode(response.body);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      final message = content is Map<String, dynamic>
          ? content['message']?.toString()
          : null;
      throw ApiException(
        message ?? 'Erro HTTP ${response.statusCode}.',
        statusCode: response.statusCode,
      );
    }
    return content;
  }
}

class ApiException implements Exception {
  final String message;
  final int? statusCode;

  const ApiException(this.message, {this.statusCode});

  @override
  String toString() => message;
}
