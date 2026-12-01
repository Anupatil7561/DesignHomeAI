# Design Home AI — Architectural Planning Build

Android Studio / Java / XML residential planning app.

## Architectural engine
- Rectangular plots in feet/inches.
- Automatic planning setbacks.
- Five deterministic architectural strategies.
- User bedroom/bathroom counts are totals for the whole building.
- Bedrooms and bathrooms are distributed flexibly across floors.
- Ground floor contains the kitchen.
- Dog-leg/two-flight staircase representation.
- No artificial maximum floor count.
- Geometry is planned in feet and normalized only for rendering.
- Hard validation rejects positive-area room overlaps and infeasible programs.
- Budget is accepted by the existing UI but intentionally ignored by the planner.
- Road/front orientation remains SOUTH as defined by the current app flow.

## Drawing viewer
- Ground/upper floor plan selection.
- Front elevation.
- Section A-A.
- Pinch zoom, pan and zoom controls.

## Important
Planning defaults are architectural-program defaults for the application. They are not a substitute for local statutory approval, structural design, soil/foundation design, fire rules, or a licensed architect's construction drawings.

## Build
Open the `DesignHomeAI` folder in Android Studio and run the app module. The repository includes the Gradle wrapper configuration.
