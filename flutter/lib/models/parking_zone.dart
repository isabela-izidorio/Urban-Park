import 'package:flutter/material.dart';

class ParkingZone {
  final String id;
  final String name;
  final String address;
  final String description;
  final int availableSpots;
  final int totalSpots;
  final double hourlyPrice;
  final IconData icon;
  final double latitude;
  final double longitude;
  final bool isOpen;

  const ParkingZone({
    required this.id,
    required this.name,
    required this.address,
    required this.description,
    required this.availableSpots,
    required this.totalSpots,
    required this.hourlyPrice,
    required this.icon,
    this.latitude = -22.9056,
    this.longitude = -47.0608,
    this.isOpen = true,
  });

  double get occupancy {
    if (totalSpots == 0) return 0;
    return (totalSpots - availableSpots) / totalSpots;
  }

  bool get isAvailable => availableSpots > 0;

  factory ParkingZone.fromJson(Map<String, dynamic> json) {
    final location = json['localizacao'] is Map
        ? json['localizacao'] as Map
        : const <String, dynamic>{};
    return ParkingZone(
      id: (json['id'] ?? '').toString(),
      name: (json['nome'] ?? '').toString(),
      address: (json['endereco'] ?? '').toString(),
      description: (json['descricao'] ?? '').toString(),
      totalSpots: (json['totalVagas'] as num?)?.toInt() ?? 0,
      availableSpots: (json['vagasDisponiveis'] as num?)?.toInt() ?? 0,
      hourlyPrice: (json['valorPorHora'] as num?)?.toDouble() ?? 0,
      latitude: (location['latitude'] as num?)?.toDouble() ?? -22.9056,
      longitude: (location['longitude'] as num?)?.toDouble() ?? -47.0608,
      isOpen: json['isOpen'] == true,
      icon: _iconForName((json['nome'] ?? '').toString()),
    );
  }

  Map<String, dynamic> toJson() => {
        'nome': name,
        'endereco': address,
        'descricao': description,
        'totalVagas': totalSpots,
        'vagasDisponiveis': availableSpots,
        'valorPorHora': hourlyPrice,
        'localizacao': {'latitude': latitude, 'longitude': longitude},
        'isOpen': isOpen,
      };

  ParkingZone copyWith({
    String? name,
    String? address,
    String? description,
    int? availableSpots,
    int? totalSpots,
    double? hourlyPrice,
    IconData? icon,
    double? latitude,
    double? longitude,
    bool? isOpen,
  }) {
    return ParkingZone(
      id: id,
      name: name ?? this.name,
      address: address ?? this.address,
      description: description ?? this.description,
      availableSpots: availableSpots ?? this.availableSpots,
      totalSpots: totalSpots ?? this.totalSpots,
      hourlyPrice: hourlyPrice ?? this.hourlyPrice,
      icon: icon ?? this.icon,
      latitude: latitude ?? this.latitude,
      longitude: longitude ?? this.longitude,
      isOpen: isOpen ?? this.isOpen,
    );
  }

  static IconData _iconForName(String name) {
    final value = name.toLowerCase();
    if (value.contains('shopping')) return Icons.shopping_bag;
    if (value.contains('terminal')) return Icons.directions_bus;
    if (value.contains('rua')) return Icons.storefront;
    return Icons.location_city;
  }
}
