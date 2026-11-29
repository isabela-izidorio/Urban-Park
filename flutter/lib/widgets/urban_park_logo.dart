import 'package:flutter/material.dart';

class UrbanParkLogo extends StatelessWidget {
  final double size;

  const UrbanParkLogo({
    super.key,
    this.size = 120,
  });

  @override
  Widget build(BuildContext context) {
    return Image.asset(
      'assets/images/urban_park_logo.png',
      width: size,
      fit: BoxFit.contain,
    );
  }
}