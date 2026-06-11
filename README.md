# Realistic-Minecraft – Eat Everything Mod

A Minecraft Forge mod that makes **every item in the game edible**.

## What it does

Right-click and hold with any item that is not already a food to eat it.
The eating animation plays (hand moves to mouth) and, once the 32-tick animation
finishes, one item is consumed and a small amount of hunger is restored
(equivalent to one drumstick – 2 food points with slight saturation).

Items that are already food work exactly as they always have.

### Coverage

| Category | Edible? | Notes |
|---|---|---|
| Vanilla food items | ✅ (unchanged) | Handled by vanilla |
| Vanilla non-food items (stone, dirt, sticks, ingots, …) | ✅ | Via this mod |
| Blocks in item form (BlockItem) | ✅ | Via this mod |
| Tools and weapons (sword, pickaxe, …) | ✅ | Via this mod |
| Most modded items | ✅ | Works for any item that doesn't override `Item#use()` |
| Items with a custom right-click action (Bow, Shield, Bucket, …) | ⚠️ | Their primary action takes priority; they cannot be eaten |

## Requirements

- Minecraft **1.20.1**
- Minecraft Forge **47.2.0** or later (for 1.20.1)
- Java **17**

## Building from source

1. Make sure you have **Java 17** installed and `JAVA_HOME` set.
2. Clone the repository.
3. Run the setup command once to decompile Minecraft sources:

   ```bash
   ./gradlew genSources   # Linux / macOS
   gradlew.bat genSources  # Windows
   ```

4. Build the mod JAR:

   ```bash
   ./gradlew build
   ```

   The output JAR will be located at `build/libs/eateverything-1.0.0.jar`.

## Installation

1. Install [Minecraft Forge 47.2.0](https://files.minecraftforge.net/) for Minecraft 1.20.1.
2. Copy the built JAR into your `.minecraft/mods/` folder.
3. Launch Minecraft with the Forge profile.

## How it works (technical)

The mod uses **Mixins** to inject into the base `net.minecraft.world.item.Item` class at four points:

| Injected method | Purpose |
|---|---|
| `getUseDuration` | Returns 32 ticks (normal eating time) for non-food items |
| `getUseAnimation` | Returns `UseAnim.EAT` so the hand animation plays |
| `use` | Starts the eating action when the player right-clicks (only when the item has no other use behaviour) |
| `finishUsingItem` | Gives 2 food points + saturation and consumes one item from the stack |

Because the injection targets the **base** `Item` class, it applies to every item that does not override these methods in its own class – covering almost all vanilla non-food items and the majority of modded items.

## License

MIT
