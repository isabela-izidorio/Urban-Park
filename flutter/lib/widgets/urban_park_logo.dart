import 'package:flutter/material.dart';

import '../theme/app_theme.dart';

class UrbanParkLogo extends StatelessWidget {
  final double size;

  const UrbanParkLogo({super.key, this.size = 120});

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      decoration: BoxDecoration(
        color: AppTheme.primary.withValues(alpha: .10),
        borderRadius: BorderRadius.circular(size * .22),
      ),
      child: Icon(
        Icons.local_parking_rounded,
        color: AppTheme.primary,
        size: size * .68,
      ),
    );
  }
}
