# Time Scaling for Earth-Sun Orbital Simulation

## Objective

Scale the Earth-Sun system to complete a full orbit in **2 minutes** (120 seconds) instead of the real 365.25 days (31,557,600 seconds), while maintaining physical fidelity.

## Scaling Factor

**Time scale factor**: `τ = 31,557,600 / 120 = 263,130`

This means 1 second of simulation time represents 263,130 seconds (≈3.05 days) of real time.

## Physical Principles

To maintain physical fidelity, we must preserve the dimensionless quantities that govern orbital mechanics. The key relationship is **Kepler's Third Law**:

```
T² ∝ r³ / (G·M)
```

Where:

- `T` = orbital period
- `r` = orbital radius (semi-major axis)
- `G` = gravitational constant
- `M` = mass of the central body

## Scaling Strategy

We have three options to maintain orbital dynamics:

### Option 1: Scale Time Only (Increase G)

If we keep distances and masses constant but speed up time by factor `τ`, we need to adjust `G` to compensate.

Since `T² ∝ 1/G`, to reduce `T` by factor `τ`, we need:

```
G_scaled = G_real × τ²
```

**New parameters:**

- `G = 6.67430e-11 × (263,130)² = 4.618e0 = 4.618 N·m²/kg²`
- Distances: **unchanged**
- Masses: **unchanged**
- Velocities: **scale by τ** (to maintain v = 2πr/T)

### Option 2: Scale Everything Proportionally (Recommended)

Keep `G` constant but scale spatial dimensions and adjust velocities proportionally.

**Scaling rules:**

- Time: `t_sim = t_real / τ`
- Distance: `r_sim = r_real / τ^(2/3)`
- Velocity: `v_sim = v_real / τ^(1/3)`
- Mass: **unchanged**
- G: **unchanged**

This maintains the physical ratio and is numerically more stable.

### Option 3: Unit System Change (Cleanest)

Use astronomical units naturally scaled to the problem.

**New unit system:**

- Time unit: 120 seconds = 1 "scaled year"
- Distance unit: 1 AU (Earth-Sun distance)
- Mass unit: Solar mass

**Conversion:**

- `G_new = 39.478 AU³/(M_sun·year²)` in real astronomical units
- Adapted: `G_scaled = 39.478 × (2π)² ≈ 1.556e3` in our scaled units


## Complete Parameter Sets for All Options

### OPTION 1: Scale Time Only (Increase G) - SIMPLEST

This keeps your current code structure intact and only modifies constants.

#### For 2-Minute Orbit (τ = 263,130)

```java
private static final Double G = 4.618e0;  // Scaled from 6.67430e-11 × τ²
private static final Double H = 0.01;     // Unchanged

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        696_340_000.0,    // Radius unchanged (meters)
        1.989e30);        // Mass unchanged (kg)

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(147_098_074_000.0, 0.0, 0.0),    // Distance unchanged (meters)
        new Vector3D(0.0, 7_969_398_700.0, 0.0),      // Velocity: 30,290 × 263,130
        6_371_000.0,      // Radius unchanged (meters)
        5.972e24);        // Mass unchanged (kg)

private static Integer simulationTimeDuration = 120;  // 2 minutes
private static Double dt = 0.001;  // 1 millisecond (120,000 steps)
```

**Key Values:**

- G = 4.618 N·m²/kg²
- Earth velocity = 7.969e9 m/s
- Time step = 0.001 s
- Total steps = 120,000

#### For 3-Minute Orbit (τ = 175,320)

```java
private static final Double G = 2.053e0;  // Scaled from 6.67430e-11 × τ²
private static final Double H = 0.01;     // Unchanged

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        696_340_000.0,    // Radius unchanged (meters)
        1.989e30);        // Mass unchanged (kg)

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(147_098_074_000.0, 0.0, 0.0),    // Distance unchanged (meters)
        new Vector3D(0.0, 5_312_932_800.0, 0.0),      // Velocity: 30,290 × 175,320
        6_371_000.0,      // Radius unchanged (meters)
        5.972e24);        // Mass unchanged (kg)

private static Integer simulationTimeDuration = 180;  // 3 minutes
private static Double dt = 0.0015;  // 1.5 milliseconds (120,000 steps)
```

**Key Values:**

- G = 2.053 N·m²/kg²
- Earth velocity = 5.313e9 m/s
- Time step = 0.0015 s
- Total steps = 120,000

---

### OPTION 2: Scale Everything Proportionally (Most Physically Natural)

Scale spatial dimensions by τ^(2/3), velocities by τ^(1/3), keep G constant.

#### For 2-Minute Orbit (τ = 263,130)

**Scaling factors:**

- Distance scale: τ^(2/3) = 4,146.8
- Velocity scale: τ^(1/3) = 64.07
- Time scale: τ = 263,130

```java
private static final Double G = 6.67430e-11;  // UNCHANGED - real value
private static final Double H = 0.01 / 4146.8;  // Scaled with distance: 2.411e-6

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        696_340_000.0 / 4146.8,  // Radius scaled: 167,922 m
        1.989e30);               // Mass unchanged (kg)

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(147_098_074_000.0 / 4146.8, 0.0, 0.0),  // Distance scaled: 35,473,816,800 m
        new Vector3D(0.0, 30_290.0 * 64.07, 0.0),            // Velocity scaled: 1,940,680 m/s
        6_371_000.0 / 4146.8,    // Radius scaled: 1,536 m
        5.972e24);               // Mass unchanged (kg)

private static Integer simulationTimeDuration = 120;  // 2 minutes
private static Double dt = 0.001;  // 1 millisecond (120,000 steps)
```

**Key Values:**

- G = 6.67430e-11 N·m²/kg² (real value!)
- Earth distance = 3.547e10 m
- Earth velocity = 1.941e6 m/s
- Time step = 0.001 s

**JWST at L2 (Third Body):**

```java
// L2 offset from Earth = 1.5e9 m (real) → 1.5e9 / 4146.8 = 361,752 m (scaled)
private static final Particle<Vector3D> JWST = new Particle<>(
        2,
        new Vector3D(35_473_816_800.0 + 361_752.0, 0.0, 0.0),  // Earth + L2 offset
        new Vector3D(0.0, 1_940_680.0, 1_940_680.0 * 0.1),     // Earth velocity + 10% Z for halo
        10.0 / 4146.8,   // Size scaled: 0.0024 m
        6_200.0);        // Mass unchanged (kg)
```

#### For 3-Minute Orbit (τ = 175,320)

**Scaling factors:**

- Distance scale: τ^(2/3) = 3,253.0
- Velocity scale: τ^(1/3) = 55.98
- Time scale: τ = 175,320

```java
private static final Double G = 6.67430e-11;  // UNCHANGED - real value
private static final Double H = 0.01 / 3253.0;  // Scaled with distance: 3.074e-6

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        696_340_000.0 / 3253.0,  // Radius scaled: 214,048 m
        1.989e30);               // Mass unchanged (kg)

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(147_098_074_000.0 / 3253.0, 0.0, 0.0),  // Distance scaled: 45,218,524,900 m
        new Vector3D(0.0, 30_290.0 * 55.98, 0.0),            // Velocity scaled: 1,695,634 m/s
        6_371_000.0 / 3253.0,    // Radius scaled: 1,958 m
        5.972e24);               // Mass unchanged (kg)

private static Integer simulationTimeDuration = 180;  // 3 minutes
private static Double dt = 0.0015;  // 1.5 milliseconds (120,000 steps)
```

**Key Values:**

- G = 6.67430e-11 N·m²/kg² (real value!)
- Earth distance = 4.522e10 m
- Earth velocity = 1.696e6 m/s
- Time step = 0.0015 s

**JWST at L2 (Third Body):**

```java
// L2 offset from Earth = 1.5e9 m (real) → 1.5e9 / 3253.0 = 461,143 m (scaled)
private static final Particle<Vector3D> JWST = new Particle<>(
        2,
        new Vector3D(45_218_524_900.0 + 461_143.0, 0.0, 0.0),  // Earth + L2 offset
        new Vector3D(0.0, 1_695_634.0, 1_695_634.0 * 0.1),     // Earth velocity + 10% Z for halo
        10.0 / 3253.0,   // Size scaled: 0.0031 m
        6_200.0);        // Mass unchanged (kg)
```

---

### OPTION 3: Astronomical Units (Cleanest for Display)

Use natural astronomical units where AU = Earth-Sun distance, M☉ = solar mass.

#### For 2-Minute Orbit (τ = 263,130)

```java
private static final Double G = 1.0;  // Normalized G in custom units
private static final Double H = 6.8e-11;  // Scaled to AU units

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        4.73e-3,          // Radius in AU (696,340 km / 147,098,074 km)
        1.0);             // Mass in solar masses

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(1.0, 0.0, 0.0),  // Distance: 1 AU
        new Vector3D(0.0, 0.0523599, 0.0),  // Velocity: 2π/120 AU per second
        4.33e-5,          // Radius in AU (6,371 km / 147,098,074 km)
        3.0e-6);          // Mass in solar masses (5.972e24 / 1.989e30)

private static Integer simulationTimeDuration = 120;  // 2 minutes
private static Double dt = 0.001;  // 1 millisecond (120,000 steps)
```

**Key Values (in custom units):**

- G = 1.0 (normalized)
- Distance unit = 1 AU = 147,098,074,000 m
- Earth velocity = 2π/120 ≈ 0.0524 AU/s
- Time step = 0.001 s

**JWST at L2 (Third Body):**

```java
// L2 offset = 1.5e9 m = 0.0102 AU (1.5e9 / 147.098e9)
private static final Particle<Vector3D> JWST = new Particle<>(
        2,
        new Vector3D(1.0102, 0.0, 0.0),         // 1 AU + 0.0102 AU
        new Vector3D(0.0, 0.0523599, 0.00523599), // Earth velocity + 10% Z for halo
        6.8e-11,        // Size in AU (10 m / 147.098e9 m)
        3.12e-27);      // Mass in solar masses (6200 / 1.989e30)
```

#### For 3-Minute Orbit (τ = 175,320)

```java
private static final Double G = 1.0;  // Normalized G in custom units
private static final Double H = 6.8e-11;  // Scaled to AU units

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        4.73e-3,          // Radius in AU
        1.0);             // Mass in solar masses

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(1.0, 0.0, 0.0),  // Distance: 1 AU
        new Vector3D(0.0, 0.0349066, 0.0),  // Velocity: 2π/180 AU per second
        4.33e-5,          // Radius in AU
        3.0e-6);          // Mass in solar masses

private static Integer simulationTimeDuration = 180;  // 3 minutes
private static Double dt = 0.0015;  // 1.5 milliseconds (120,000 steps)
```

**Key Values (in custom units):**

- G = 1.0 (normalized)
- Distance unit = 1 AU = 147,098,074,000 m
- Earth velocity = 2π/180 ≈ 0.0349 AU/s
- Time step = 0.0015 s

**JWST at L2 (Third Body):**

```java
// L2 offset = 1.5e9 m = 0.0102 AU
private static final Particle<Vector3D> JWST = new Particle<>(
        2,
        new Vector3D(1.0102, 0.0, 0.0),         // 1 AU + 0.0102 AU
        new Vector3D(0.0, 0.0349066, 0.00349066), // Earth velocity + 10% Z for halo
        6.8e-11,        // Size in AU
        3.12e-27);      // Mass in solar masses
```

---

## Comparison Summary

| Option             | Pros                                   | Cons                                       | Best For                    |
| ------------------ | -------------------------------------- | ------------------------------------------ | --------------------------- |
| **Option 1** | Minimal code changes, keeps real units | Very large G and velocities                | Quick implementation        |
| **Option 2** | Uses real G, balanced scaling          | Intermediate values, all parameters change | Physical realism            |
| **Option 3** | Clean normalized units                 | Requires output conversion                 | Visualization & readability |

## Recommended Choice

**Option 1** is currently implemented and recommended for:

- Easiest to implement (already done!)
- Maintains real-world units for distances and masses
- Direct compatibility with existing code

**Option 2** would be better if:

- You want to keep the real gravitational constant
- You're concerned about numerical precision with very large values
- You plan to compare with other physics simulations

**Option 3** is ideal if:

- You're creating visualizations or animations
- You want clean, normalized output data
- You're building an educational simulation

## Physical Fidelity Maintained

✓ Orbital shape (ellipse) unchanged
✓ Kepler's laws still apply
✓ Energy and angular momentum conserved
✓ Gravitational force proportions identical
✓ Multi-body interactions scale correctly

The simulation is physically equivalent to the real system, just running in "fast-forward" mode.

---

## James Webb Space Telescope at L2 Lagrange Point

### Physical Configuration

For simulating JWST's halo orbit around the Sun-Earth L2 Lagrange point, we need to consider:

**L2 Position**: Located approximately **1.5 million km beyond Earth** (opposite from the Sun)
- Distance from Earth: ~1,500,000 km = 1.5e9 m
- Distance from Sun: ~148.6e9 m (Earth's distance + L2 offset)

**JWST Orbit**: Halo orbit with ~250,000 km to 800,000 km amplitude around L2
- Orbital period around L2: ~6 months
- JWST mass: ~6,200 kg
- JWST dimensions: ~10 m (for collision radius)

### Three-Body Dynamics: Which Bodies Should Interact?

**RECOMMENDED: All Three Bodies Interact (Full Three-Body Problem)**

```
Sun ←→ Earth
Sun ←→ JWST
Earth ←→ JWST
```

**Why?** The L2 Lagrange point exists precisely because of the combined gravitational fields of both the Sun and Earth. To accurately simulate JWST's halo orbit, you need:

1. **Sun's gravity on JWST**: Dominant force, provides the primary centripetal acceleration
2. **Earth's gravity on JWST**: Creates the perturbation that establishes L2 as a pseudo-stable point
3. **Sun's gravity on Earth**: Maintains Earth's orbit (though Earth's mass is too small to significantly affect the Sun)
4. **Earth's gravity on Sun**: Negligible but included for consistency

**Alternative: Simplified Co-rotating Frame (Not Recommended for Your Code)**

In specialized Lagrange point simulations, you can work in a rotating frame where Sun and Earth are fixed, and only JWST moves. However, this requires:
- Transforming to a rotating reference frame
- Adding fictitious forces (Coriolis, centrifugal)
- More complex mathematics

For your current `ThreeBodyProblem` implementation, **keeping all bodies dynamic is simpler and more accurate**.

### JWST Parameters for Scaled Simulation

#### Option 1: 2-Minute Orbit (τ = 263,130)

```java
// L2 point calculation (approximate)
// L2 is at distance: r_L2 = r_Earth × (1 + (M_Earth / (3×M_Sun))^(1/3))
// L2 offset from Earth ≈ 1.5e9 m

private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        696_340_000.0,
        1.989e30);

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(147_098_074_000.0, 0.0, 0.0),
        new Vector3D(0.0, 7_969_398_700.0, 0.0),  // Scaled velocity
        6_371_000.0,
        5.972e24);

// JWST starts at L2, moving with Earth but slightly offset
// Initial position: Earth + 1.5e9 m in X direction
// Initial velocity: Same as Earth (co-rotating) + small perpendicular component for halo orbit
private static final Particle<Vector3D> JWST = new Particle<>(
        2,
        new Vector3D(148_598_074_000.0, 0.0, 0.0),  // Earth position + 1.5e9 m
        new Vector3D(0.0, 7_969_398_700.0, 0.0),    // Same as Earth initially (or add small Y component)
        10.0,           // JWST size ~10 m
        6_200.0);       // JWST mass 6,200 kg

private static Integer simulationTimeDuration = 120;  // 2 minutes = 1 Earth orbit
private static Double dt = 0.001;
```

**For Halo Orbit**: Add a small perpendicular velocity component to JWST:

```java
// Add ~10% of Earth's velocity in Y direction for halo orbit
new Vector3D(0.0, 7_969_398_700.0 * 1.0, 7_969_398_700.0 * 0.1)
```

#### Option 1: 3-Minute Orbit (τ = 175,320)

```java
private static final Particle<Vector3D> SUN = new Particle<>(
        0,
        new Vector3D(0.0, 0.0, 0.0),
        new Vector3D(0.0, 0.0, 0.0),
        696_340_000.0,
        1.989e30);

private static final Particle<Vector3D> EARTH = new Particle<>(
        1,
        new Vector3D(147_098_074_000.0, 0.0, 0.0),
        new Vector3D(0.0, 5_312_932_800.0, 0.0),
        6_371_000.0,
        5.972e24);

private static final Particle<Vector3D> JWST = new Particle<>(
        2,
        new Vector3D(148_598_074_000.0, 0.0, 0.0),
        new Vector3D(0.0, 5_312_932_800.0, 0.0),  // Or with halo: (0.0, 5.31e9, 5.31e8)
        10.0,
        6_200.0);

private static Integer simulationTimeDuration = 180;  // 3 minutes
private static Double dt = 0.0015;
```

### Updated ThreeBodyProblem Constructor

**Current Issue**: Your `ThreeBodyProblem` class only includes `firstParticle` and `secondParticle` in the particles list, ignoring `thirdParticle`!

```java
// CURRENT (WRONG):
this.particles = List.of(
        firstParticle,
        secondParticle);  // thirdParticle is ignored!

// SHOULD BE:
this.particles = List.of(
        firstParticle,
        secondParticle,
        thirdParticle);
```

**This needs to be fixed in ThreeBodyProblem.java for JWST simulation to work!**

### Interaction Summary Table

| Body Pair       | Force Magnitude (Relative) | Why Important?                                      |
| --------------- | -------------------------- | --------------------------------------------------- |
| Sun ↔ Earth     | 1.0 (reference)            | Maintains Earth's orbit                             |
| Sun ↔ JWST      | ~0.001                     | Primary force on JWST, creates circular motion      |
| Earth ↔ JWST    | ~0.0001                    | Creates L2 pseudo-stability, enables halo orbit     |
| Earth ↔ Sun     | 1.0 (Newton's 3rd)         | Reaction force (negligible effect on Sun)           |
| JWST ↔ Sun      | ~0.001 (Newton's 3rd)      | Reaction force (negligible effect on Sun)           |
| JWST ↔ Earth    | ~0.0001 (Newton's 3rd)     | Reaction force (negligible effect on Earth)         |

### Expected Behavior

With all three bodies interacting and JWST initialized near L2:

1. **Earth**: Completes one elliptical orbit around the Sun in 2-3 minutes
2. **Sun**: Remains nearly stationary (tiny wobble from Earth's gravity)
3. **JWST**: 
   - If initialized exactly at L2 with Earth's velocity: Drifts away slowly (L2 is unstable)
   - If initialized with perpendicular velocity: Traces a halo/Lissajous orbit around L2
   - Period around L2: ~60 seconds (half the simulation time for 6-month real orbit)

### Recommendations

1. **Fix ThreeBodyProblem.java**: Add `thirdParticle` to the particles list
2. **Use Option 1 parameters**: Simplest for JWST simulation
3. **Enable all interactions**: Don't artificially fix the Sun
4. **Add perpendicular velocity**: For visible halo orbit, add 5-10% of Earth's velocity in Z direction
5. **Longer simulation**: Run for 240 seconds (2 orbits) to see JWST's complete halo pattern
