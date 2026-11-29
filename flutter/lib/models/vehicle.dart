class Vehicle {
  final String id;
  final String plate;
  final String type;
  final DateTime? createdAt;

  const Vehicle({
    required this.id,
    required this.plate,
    required this.type,
    this.createdAt,
  });

  factory Vehicle.fromJson(Map<String, dynamic> json) {
    return Vehicle(
      id: (json['id'] ?? '').toString(),
      plate: (json['placa'] ?? '').toString(),
      type: (json['tipo'] ?? '').toString(),
      createdAt: DateTime.tryParse((json['dataCadastro'] ?? '').toString()),
    );
  }
}
