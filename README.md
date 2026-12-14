# Abyssal Dread (Minecraft 1.20.1, Forge 47.x)

## Get the jar (no installs): GitHub Actions
1. Create a new empty GitHub repo, upload everything in this folder (keep the `.github` folder).
2. Open the repo's **Actions** tab; the "Build mod jar" workflow runs on push (about 5 min).
3. Open the finished run, download the **abyssal-dread-jar** artifact, unzip it. The `.jar` inside is your mod.

## Or build locally
Install JDK 17 and Gradle 8.1.1, then run `gradle build`. Jar appears in `build/libs/`.

## Play
Modrinth App: make a Forge 1.20.1 profile, drag the jar into it.
Create World -> World Type -> **Abyssal Dread**. Spawn is on the beach. Dive. Wait for night.
Spawn eggs and plants are in the "Abyssal Dread" creative tab.
