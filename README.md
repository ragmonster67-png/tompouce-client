# SP Cheat Client (Fabric, Minecraft 26.4)

Een **client-side** Fabric-mod met een cheat-menu voor **singleplayer**.

## Functies

| Module | Wat het doet |
|---|---|
| **ESP Boxes** | Kader + naam + afstand om entiteiten heen |
| **ESP Glow** | Vanilla "glowing"-omtrek, zichtbaar door muren |
| **Tracers** | Lijnen vanaf je crosshair naar entiteiten (ook als ze achter je staan) |
| **NoFall** | Geen valschade |
| **Flight** | Vliegen in survival (snelheid instelbaar) |
| **AutoSprint** | Automatisch rennen |

ESP/Tracers kunnen filteren op spelers, vijandige mobs, passieve mobs en items, met een instelbaar bereik.

**Alleen singleplayer:** alle modules controleren of je de host van een lokale wereld bent. Op een multiplayer-server staat alles automatisch uit en het menu opent niet.

## Gebruik

- Druk **Right Shift** om het cheat-menu te openen (aanpasbaar onder *Opties > Besturing > SP Cheat Client*).
- Sluit het menu met **Escape** of de Close-knop.
- Instellingen worden bewaard in `config/spcheats.properties`.

## Installeren

1. Installeer **Fabric Loader 0.20.1 of nieuwer** voor Minecraft **26.4**.
2. Zet **Fabric API 0.169.4+26.4** in je `mods`-map.
3. Zet `spcheats-1.0.0.jar` (zie hieronder) ook in `mods`.

## Zelf bouwen

Vereist **JDK 25**.

```
./gradlew build          (Windows: gradlew.bat build)
```

Het resultaat staat in `build/libs/spcheats-1.0.0.jar` (niet de `-sources.jar`).

Direct testen zonder installeren: `./gradlew runClient`

## Opmerkingen

- ESP Boxes en Tracers zijn berekend voor **first-person**. In third person staan ze niet goed; **ESP Glow** werkt in elk camerastand.
- ESP Boxes volgen de FOV uit je opties; tijdelijke FOV-effecten (sprinten, snelheidseffect) worden niet meegerekend, dus de kaders kunnen dan een fractie afwijken.
- Open je wereld voor LAN, dan blijven de cheats alleen voor jou gelden, maar je bent dan wel de host.

## Als het bouwen faalt

Deze mod is geschreven tegen de 26.4-API's, maar is niet in deze omgeving gecompileerd. Als `gradlew build` toch een fout geeft:

- `Screen(Component)` niet gevonden in `CheatMenuScreen`: vervang `super(Component.literal("SP Cheat Menu"));` door
  `super(net.minecraft.client.Minecraft.getInstance(), net.minecraft.client.Minecraft.getInstance().font, Component.literal("SP Cheat Menu"));`
- De ESP Glow-mixin is optioneel: als `isCurrentlyGlowing` ooit hernoemd wordt, laadt de mod gewoon door zonder glow.
