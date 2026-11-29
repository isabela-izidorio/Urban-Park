class Reservation {
  final String id;
  final String vehicleId;
  final String vehiclePlate;
  final String vehicleType;
  final String zoneId;
  final String zoneName;
  final String zoneAddress;
  final double amount;
  final double hourlyPrice;
  final int durationHours;
  final DateTime reservedAt;
  final String status;

  const Reservation({
    required this.id,
    this.vehicleId = '',
    required this.vehiclePlate,
    required this.vehicleType,
    required this.zoneId,
    required this.zoneName,
    this.zoneAddress = '',
    required this.amount,
    this.hourlyPrice = 0,
    required this.durationHours,
    required this.reservedAt,
    this.status = 'confirmada',
  });

  factory Reservation.fromJson(Map<String, dynamic> json) {
    return Reservation(
      id: (json['id'] ?? '').toString(),
      vehicleId: (json['veiculoId'] ?? '').toString(),
      vehiclePlate: (json['placaVeiculo'] ?? '').toString(),
      vehicleType: (json['tipoVeiculo'] ?? '').toString(),
      zoneId: (json['zonaId'] ?? '').toString(),
      zoneName: (json['nomeZona'] ?? '').toString(),
      zoneAddress: (json['enderecoZona'] ?? '').toString(),
      amount: (json['valorEstimado'] as num?)?.toDouble() ?? 0,
      hourlyPrice: (json['valorHora'] as num?)?.toDouble() ?? 0,
      durationHours: (json['duracaoHoras'] as num?)?.toInt() ?? 0,
      reservedAt: (DateTime.tryParse((json['dataHoraReserva'] ?? '').toString()) ?? DateTime.now()).toLocal(),
      status: (json['status'] ?? 'confirmada').toString(),
    );
  }
}
