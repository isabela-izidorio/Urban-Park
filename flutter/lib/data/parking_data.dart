import '../models/parking_zone.dart';
import '../services/api_client.dart';

/// Cache simples para as telas que exibem as zonas no mapa e nas listas.
/// A fonte oficial dos dados é a coleção Firestore acessada pela API REST.
class ParkingData {
  ParkingData._();

  static List<ParkingZone> zones = [];

  static Future<void> load() async {
    final data = await ApiClient.get('/zonas_estacionamento') as List<dynamic>;
    zones = data
        .map((item) => ParkingZone.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  static ParkingZone? findById(String id) {
    for (final zone in zones) {
      if (zone.id == id) return zone;
    }
    return null;
  }

  static Future<void> add(ParkingZone zone) async {
    final data = await ApiClient.post('/zonas_estacionamento', zone.toJson())
        as Map<String, dynamic>;
    zones.add(ParkingZone.fromJson(data));
  }

  static Future<void> update(ParkingZone updatedZone) async {
    final data = await ApiClient.put(
      '/zonas_estacionamento/${Uri.encodeComponent(updatedZone.id)}',
      updatedZone.toJson(),
    ) as Map<String, dynamic>;
    final updated = ParkingZone.fromJson(data);
    final index = zones.indexWhere((zone) => zone.id == updatedZone.id);
    if (index < 0) {
      zones.add(updated);
    } else {
      zones[index] = updated;
    }
  }

  static Future<void> remove(String id) async {
    await ApiClient.delete('/zonas_estacionamento/${Uri.encodeComponent(id)}');
    zones.removeWhere((zone) => zone.id == id);
  }
}
