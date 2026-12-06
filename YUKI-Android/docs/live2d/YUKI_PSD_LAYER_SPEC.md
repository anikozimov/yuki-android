# YUKI — Official Live2D Cubism PSD/PSB Layer & Rigging Specification

## 1. Character Identity Lock
- **Name:** YUKI
- **Reference Art:** `docs/character/yuki_official_design_ref.jpg`
- **Hair:** Long silky silver-white hair (`#ECEFF4` base, `#D8E2EE` mid-shadow, `#B0C4DE` deep shadow) with soft separated front bangs, side locks, and flowing back strands.
- **Eyes:** Large expressive icy-blue eyes (`#64B5F6` -> `#1E88E5` gradient, crisp white specular highlights, delicate dark-slate eyelashes).
- **Face:** Naturally proportioned anime face, subtle rose cheek blush (`#F48FB1`), delicate nose and expressive mouth.
- **Outfit:** Oversized white & icy-blue cable-knit winter sweater dress, silver snowflake brooch & belt ribbon, dark sheer tights, white-and-ice-blue fur-trimmed winter boots, snowflake earrings & hairpins.
- **Canvas Size:** `2048 x 2800 px` @ 300 DPI, sRGB, 8-bit/channel, PSD/PSB.

---

## 2. Mandatory Layered PSD/PSB Hierarchy

Every layer below must be rasterized cleanly with **zero clipped transparency artifacts** and **2–4 px margin** for mesh deformation:

```text
YUKI_Root/
├── [Group] Accessories_Top
│   ├── Hairpin_Snowflake_L
│   ├── Hairpin_Snowflake_R
│   ├── Hair_Ribbon_L
│   └── Earring_Snowflake_L / R
├── [Group] Hair_Front
│   ├── Bangs_Center
│   ├── Bangs_Side_L1 / L2 / L3
│   ├── Bangs_Side_R1 / R2 / R3
│   └── Ahoge_Top (optional bounce strand)
├── [Group] Hair_Side
│   ├── SideLock_L_Upper / Lower
│   └── SideLock_R_Upper / Lower
├── [Group] Head_Facial
│   ├── Eyebrow_L
│   ├── Eyebrow_R
│   ├── Eye_L/
│   │   ├── Eyelash_Upper_L
│   │   ├── Eyelid_Upper_Skin_L
│   │   ├── Eyelash_Lower_L
│   │   ├── Eyelid_Lower_Skin_L
│   │   ├── Iris_L
│   │   ├── Pupil_L
│   │   ├── Highlight_L_Main / Sub
│   │   └── Sclera_EyeWhite_L
│   ├── Eye_R/ (exact mirror structure of Eye_L)
│   ├── Blush_Cheek_L
│   ├── Blush_Cheek_R
│   ├── Nose_Line
│   ├── Nose_Shadow
│   ├── Mouth/
│   │   ├── Mouth_Line_Upper
│   │   ├── Mouth_Line_Lower
│   │   ├── Mouth_Inside_Shadow
│   │   ├── Tongue
│   │   └── Teeth_Upper
│   ├── Face_Base_Skin
│   ├── Ear_L
│   └── Ear_R
├── [Group] Neck_And_Head_Shadow
│   ├── Neck_Shadow
│   └── Neck_Base
├── [Group] Outfit_Upper
│   ├── Collar_Fur_Trim
│   ├── Brooch_Snowflake_Center
│   ├── Belt_Ribbon_Bow
│   ├── Sweater_Torso_Main
│   └── Sweater_Hem_Skirt
├── [Group] Arms_And_Hands
│   ├── Arm_L_Upper / Forearm / Sleeve_Cuff / Hand_Default / Hand_Wave
│   └── Arm_R_Upper / Forearm / Sleeve_Cuff / Hand_Default / Hand_Point
├── [Group] Body_Base
│   ├── Torso_Under
│   ├── Tights_Leg_L_Upper / Lower
│   ├── Tights_Leg_R_Upper / Lower
│   ├── Boot_L
│   └── Boot_R
└── [Group] Hair_Back
    ├── Hair_Back_Main
    ├── Hair_Back_Strand_L1 / L2 / L3
    └── Hair_Back_Strand_R1 / R2 / R3
```

---

## 3. Deformer & Mesh Hierarchy

| Deformer ID | Type | Bound ArtMeshes / Children | Purpose |
| :--- | :--- | :--- | :--- |
| `Deformer_Root` | Warp | All child deformers | Global scale & breathing offset |
| `Deformer_Body` | Warp | Torso, Outfit, Legs | `ParamBodyAngleX/Y/Z`, `ParamBreath` |
| `Deformer_Head_Rot` | Rotation | Head, Neck_Shadow, Hair_Front, Hair_Side | `ParamAngleX`, `ParamAngleY`, `ParamAngleZ` |
| `Deformer_Eye_L / R` | Warp | Eyelashes, Eyelids, Sclera | `ParamEyeLOpen`, `ParamEyeROpen`, `ParamEyeLSmile` |
| `Deformer_Iris_L / R` | Warp | Iris, Pupil, Highlights | `ParamEyeBallX`, `ParamEyeBallY` (clipped to Sclera) |
| `Deformer_Mouth` | Warp | Mouth layers | `ParamMouthForm`, `ParamMouthOpenY` |
| `Deformer_Hair_Front` | Warp | Bangs_Center, Bangs_Side_* | `ParamHairFront` physics sway |
| `Deformer_Hair_Side` | Warp | SideLock_L/R_* | `ParamHairSide` physics sway |
| `Deformer_Hair_Back` | Warp | Hair_Back_* | `ParamHairBack` physics sway |
| `Deformer_Skirt` | Warp | Sweater_Hem_Skirt, Belt_Ribbon_Bow | `ParamSkirt` sway during Walk/Jump |
| `Deformer_Arm_L / R` | Rotation | Arm_Upper, Forearm, Hand | `ParamArmLA`, `ParamArmRA` |
| `Deformer_Leg_L / R` | Rotation | Leg_Upper, Lower, Boot | `ParamLegL`, `ParamLegR` (Walk/Run/Sit) |

---

## 4. Standard Live2D Parameter Table

| Parameter ID | Min | Default | Max | Driven By |
| :--- | :---: | :---: | :---: | :--- |
| `ParamAngleX` | -30 | 0 | 30 | Look around, drag, idle sway |
| `ParamAngleY` | -30 | 0 | 30 | Look around, shy/happy/sad tilt |
| `ParamAngleZ` | -30 | 0 | 30 | Playful head tilt, sleeping |
| `ParamEyeLOpen` | 0 | 1 | 1.2 | Auto-blink, sleepy, wink, surprised |
| `ParamEyeROpen` | 0 | 1 | 1.2 | Auto-blink, sleepy, wink, surprised |
| `ParamEyeBallX` | -1 | 0 | 1 | Looking around, touch tracking |
| `ParamEyeBallY` | -1 | 0 | 1 | Looking around, shy glance |
| `ParamBrowLY` | -1 | 0 | 1 | Angry, sad, surprised, happy |
| `ParamBrowRY` | -1 | 0 | 1 | Angry, sad, surprised, happy |
| `ParamMouthForm` | -1 | 0.2 | 1 | Smile (+1) vs Frown/Pout (-1) |
| `ParamMouthOpenY` | 0 | 0 | 1 | Laughing, Surprised, TTS lip-sync |
| `ParamCheek` | 0 | 0.25 | 1 | Shy reaction, head-pat blush |
| `ParamBreath` | 0 | 0 | 1 | Continuous breathing sine wave |
| `ParamHairFront` | -1 | 0 | 1 | Physics pendulum (gravity + head motion) |
| `ParamHairSide` | -1 | 0 | 1 | Physics pendulum |
| `ParamHairBack` | -1 | 0 | 1 | Physics pendulum |
| `ParamBodyAngleX` | -10 | 0 | 10 | Drag inertia, walk lean |
| `ParamBodyAngleY` | -10 | 0 | 10 | Jump, sit, crouch |
| `ParamBodyAngleZ` | -10 | 0 | 10 | Sway, wave |
| `ParamArmLA` | -30 | 0 | 45 | Wave, jump, shy pose |
| `ParamArmRA` | -30 | 0 | 45 | Wave, jump, idle |
| `ParamLegL` | -30 | 0 | 30 | Walking, running, sitting |
| `ParamLegR` | -30 | 0 | 30 | Walking, running, sitting |
| `ParamSkirt` | -1 | 0 | 1 | Physics sway |
