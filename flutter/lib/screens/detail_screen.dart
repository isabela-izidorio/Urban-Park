
import 'package:flutter/material.dart';

import '../models/parking_zone.dart';
import '../theme/app_theme.dart';
import '../data/parking_data.dart';

class DetailScreen extends StatefulWidget {
  final ParkingZone zone;

  const DetailScreen({super.key, required this.zone});

  @override
  State<DetailScreen> createState() => _DetailScreenState();
}

class _DetailScreenState extends State<DetailScreen> {

  Future<void> _openVehicles(ParkingZone zone) async {
    final result = await Navigator.pushNamed(
      context,
      '/vehicles',
      arguments: zone,
    );

    if (result == true) {
      await ParkingData.load();

      if (!mounted) return;

      setState(() {});
    }
  }

  @override
  Widget build(BuildContext context) {
    final zone = ParkingData.findById(widget.zone.id) ?? widget.zone;

    final bool available = zone.isAvailable && zone.isOpen;

    return Scaffold(
      appBar: AppBar(title: const Text('Detalhes da zona')),
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            return SingleChildScrollView(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Container(
                    height: constraints.maxWidth > 700 ? 300 : 220,
                    width: double.infinity,

                    // BACKGROUND DA IMAGEM/ILUSTRAÇÃO DOS DETALHES:
                    // Altere aqui o fundo da área superior da tela.
                    decoration: BoxDecoration(
                      color: AppTheme.primary,
                      borderRadius: BorderRadius.circular(26),
                    ),

                    child: Icon(zone.icon, size: 100, color: Colors.white),
                  ),
                  const SizedBox(height: 24),
                  Text(
                    zone.name,
                    style: const TextStyle(
                      fontSize: 27,
                      fontWeight: FontWeight.bold,
                      color: AppTheme.textPrimary,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Row(
                    children: [
                      const Icon(
                        Icons.location_on_outlined,
                        size: 18,
                        color: AppTheme.textSecondary,
                      ),
                      const SizedBox(width: 6),
                      Expanded(
                        child: Text(
                          zone.address,
                          style: const TextStyle(
                            color: AppTheme.textSecondary,
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 22),
                  Row(
                    children: [
                      Expanded(
                        child: _InfoBox(
                          icon: Icons.local_parking,
                          title: 'Disponíveis',
                          value: '${zone.availableSpots}',
                          color: available
                              ? AppTheme.available
                              : AppTheme.occupied,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: _InfoBox(
                          icon: Icons.attach_money,
                          title: 'Por hora',
                          value: 'R\$ ${zone.hourlyPrice.toStringAsFixed(2)}',
                          color: AppTheme.primary,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Container(
                    padding: const EdgeInsets.all(14),
                    decoration: BoxDecoration(
                      color: (zone.isOpen
                              ? AppTheme.available
                              : AppTheme.occupied)
                          .withValues(alpha: .10),
                      borderRadius: BorderRadius.circular(14),
                    ),
                    child: Row(
                      children: [
                        Icon(
                          zone.isOpen ? Icons.check_circle : Icons.cancel,
                          color: zone.isOpen
                              ? AppTheme.available
                              : AppTheme.occupied,
                        ),
                        const SizedBox(width: 9),
                        Text(
                          zone.isOpen
                              ? 'Estacionamento aberto'
                              : 'Estacionamento fechado',
                          style: TextStyle(
                            color: zone.isOpen
                                ? AppTheme.available
                                : AppTheme.occupied,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 24),
                  const Text(
                    'Sobre esta zona',
                    style: TextStyle(
                      fontSize: 19,
                      fontWeight: FontWeight.bold,
                      color: AppTheme.textPrimary,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    zone.description,
                    style: const TextStyle(
                      color: AppTheme.textSecondary,
                      height: 1.5,
                    ),
                  ),
                  const SizedBox(height: 28),
                  ElevatedButton.icon(
                    onPressed: available
                        ? () => _openVehicles(zone)
                        : null,
                    icon: const Icon(Icons.directions_car),
                    label: const Text('Reservar'),
                  ),
                ],
              ),
            );
          },
        ),
      ),
    );
  }
}

class _InfoBox extends StatelessWidget {
  final IconData icon;
  final String title;
  final String value;
  final Color color;

  const _InfoBox({
    required this.icon,
    required this.title,
    required this.value,
    required this.color,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),

      // BACKGROUND DOS QUADROS DE INFORMAÇÃO:
      // Altere Colors.white para outra cor se quiser mudar os cards.
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(18),
      ),

      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, color: color),
          const SizedBox(height: 10),
          Text(
            title,
            style: const TextStyle(
              color: AppTheme.textSecondary,
              fontSize: 12,
            ),
          ),
          const SizedBox(height: 3),
          Text(
            value,
            style: const TextStyle(
              color: AppTheme.textPrimary,
              fontSize: 18,
              fontWeight: FontWeight.bold,
            ),
          ),
        ],
      ),
    );
  }
}
