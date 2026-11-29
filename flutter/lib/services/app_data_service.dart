import '../models/app_user.dart';
import '../models/reservation.dart';
import '../models/vehicle.dart';
import 'api_client.dart';

class AppDataService {
  AppDataService._();

  static String _userPath(AppUser user) =>
      '/usuarios/${Uri.encodeComponent(user.uid)}';

  static Future<List<Vehicle>> vehiclesFor(AppUser user) async {
    final data = await ApiClient.get('${_userPath(user)}/veiculos') as List<dynamic>;
    return data
        .map((item) => Vehicle.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  static Future<void> addVehicle(AppUser user, Vehicle vehicle) async {
    await ApiClient.post('${_userPath(user)}/veiculos', {
      'placa': vehicle.plate,
      'tipo': vehicle.type,
    });
  }

  static Future<void> removeVehicle(AppUser user, String vehicleId) async {
    await ApiClient.delete(
      '${_userPath(user)}/veiculos/${Uri.encodeComponent(vehicleId)}',
    );
  }

  static Future<List<Reservation>> reservationsFor(AppUser user) async {
    final data = await ApiClient.get('${_userPath(user)}/reservas') as List<dynamic>;
    return data
        .map((item) => Reservation.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  static Future<Reservation> addReservation({
    required AppUser user,
    required Vehicle vehicle,
    required String zoneId,
    required int durationHours,
  }) async {
    final data = await ApiClient.post('${_userPath(user)}/reservas', {
      'veiculoId': vehicle.id,
      'zonaId': zoneId,
      'duracaoHoras': durationHours,
    }) as Map<String, dynamic>;
    return Reservation.fromJson(data);
  }

  static Future<void> clearReservations(AppUser user) async {
    await ApiClient.delete('${_userPath(user)}/reservas');
  }
}
