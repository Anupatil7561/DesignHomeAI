# Design Home AI — Virtual Home Experience Upgrade

This release upgrades the 3D walkthrough into an interactive virtual-home simulation built from the selected `LayoutModel` plus the selected exterior and interior styles.

## What is new

- Real plot dimensions are used instead of a fixed 20×16 house.
- Every generated room is rendered on its actual generated floor.
- Multi-floor layouts are supported with a floor selector.
- Walls are generated from room boundaries with collision segments.
- Interior openings/doors are represented and nearby doors can be interacted with.
- Generated windows are rendered from the layout window metadata.
- Furniture is procedural and room-type aware:
  - living/lounge
  - bedrooms
  - dining
  - kitchen
  - bathroom
  - foyer
  - passage
  - staircase
- Exterior style changes facade/material language.
- Interior style changes flooring, furniture, soft finishes and lighting.
- Landscape, driveway/path, trees and front approach are added to create an arrival sequence.
- Room information is shown when the player approaches a room.
- Mobile controls use a movement joystick plus look pad.
- Desktop controls support WASD, mouse look and E interaction.
- Floor shortcuts 1–9 are supported.
- Immersive landscape mode is used for the walkthrough.
- The renderer keeps the existing lightweight WebView + Three.js approach for smooth mobile performance.

## Important architecture rule

The generated `LayoutModel` remains the source of truth. The virtual world is derived from that model instead of using a generic fixed house.

`LayoutModel → room/floor geometry → furniture → style/materials → lighting → player simulation`

## Validation performed in the packaging environment

The Java architecture core was compiled with Java 11-compatible `javac` and representative layouts were generated and checked for room overlap.

Verified examples:

- 40×60 ft, 1 floor, 4 bedrooms, 3 bathrooms
- 40×60 ft, 2 floors, 4 bedrooms, 3 bathrooms
- 50×80 ft, 3 floors, 8 bedrooms, 5 bathrooms
- 60×100 ft, 5 floors, 10 bedrooms, 6 bathrooms

Each generated configuration produced five layouts and passed the overlap checks used by the test harness.

A full Android Gradle build was not executed in this packaging environment because the Gradle 9.6.0 distribution was not available locally and outbound network access was unavailable. Android Studio should therefore perform the normal Gradle sync/build on the developer machine.

## 3D dependency

The walkthrough currently loads Three.js 0.160.0 from the existing remote module URL. The Android app therefore needs network access when the walkthrough first loads Three.js. The Android manifest already declares INTERNET permission.

## Design / engineering disclaimer

The generated house is an architectural visualization and interactive design prototype. It is not a structural, fire, electrical, plumbing, soil, or local building-code approval system. Final construction drawings and approvals require qualified professionals and local regulations.
