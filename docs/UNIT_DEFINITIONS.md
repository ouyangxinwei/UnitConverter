# Unit Definitions

## Purpose

This document defines the initial categories and representative units for V1.0. The implementation should use stable IDs and centralized definitions. Localized labels must not be used as IDs.

The exact initial catalog may be adjusted during implementation, but every supported unit must have a clear conversion rule and symbol.

## 1. Length

Canonical base unit: meter (`m`).

Suggested initial units:

| ID | Unit | Symbol | Factor to meter |
|---|---|---:|---:|
| millimeter | Millimeter | mm | 0.001 |
| centimeter | Centimeter | cm | 0.01 |
| meter | Meter | m | 1 |
| kilometer | Kilometer | km | 1000 |
| inch | Inch | in | 0.0254 |
| foot | Foot | ft | 0.3048 |
| yard | Yard | yd | 0.9144 |
| mile | Mile | mi | 1609.344 |

Example: 1 m = 100 cm.

## 2. Weight / mass

Canonical base unit: kilogram (`kg`).

| ID | Unit | Symbol | Factor to kilogram |
|---|---|---:|---:|
| milligram | Milligram | mg | 0.000001 |
| gram | Gram | g | 0.001 |
| kilogram | Kilogram | kg | 1 |
| tonne | Metric tonne | t | 1000 |
| ounce | Ounce | oz | 0.028349523125 |
| pound | Pound | lb | 0.45359237 |

## 3. Area

Canonical base unit: square meter (`m²`).

| ID | Unit | Symbol | Factor to square meter |
|---|---|---:|---:|
| square centimeter | Square centimeter | cm² | 0.0001 |
| square meter | Square meter | m² | 1 |
| hectare | Hectare | ha | 10000 |
| square kilometer | Square kilometer | km² | 1000000 |
| square foot | Square foot | ft² | 0.09290304 |
| acre | Acre | ac | 4046.8564224 |

## 4. Temperature

Temperature uses offset-aware formulas, not a simple multiplier.

| ID | Unit | Symbol |
|---|---|---:|
| celsius | Celsius | °C |
| fahrenheit | Fahrenheit | °F |
| kelvin | Kelvin | K |

Formulas:

- °C → °F: `F = C × 9 / 5 + 32`
- °F → °C: `C = (F - 32) × 5 / 9`
- °C → K: `K = C + 273.15`
- K → °C: `C = K - 273.15`
- °F → K: convert through Celsius or use an equivalent direct formula.
- K → °F: convert through Celsius or use an equivalent direct formula.

Values below absolute zero are physically invalid and should be rejected or clearly marked invalid.

## 5. Conversion implementation rules

- Linear categories convert through the canonical base unit.
- Temperature uses a dedicated conversion strategy.
- Unit ID, category, symbol, localized name key, and conversion parameters should be centralized.
- Display formatting is not part of the unit factor.
- Avoid accidental category mixing.
- Add tests for conversion factors and representative examples when test execution resumes.

## 6. Planned later categories

Not part of the V1.0 catalog:

- Volume
- Speed
- Time
- Digital storage

Currency is not a fixed unit-factor category. It requires exchange-rate data and update metadata, and is planned for a later version.
