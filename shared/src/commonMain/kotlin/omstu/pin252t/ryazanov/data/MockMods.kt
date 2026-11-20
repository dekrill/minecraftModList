package omstu.pin252t.ryazanov.data

import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.model.ModDependency

class MockModRepository : ModRepository {
    override suspend fun getMods(): List<Mod> {
        return mockMods
    }

    override suspend fun getModById(id: String): Mod? {
        return mockMods.find { it.id == id }
    }
}

val mockMods: List<Mod> = listOf(
    Mod(
        id = "P7dR8mSH",
        slug = "fabric-api",
        title = "Fabric API",
        description = "Core library inter-mod compatibility hooks for the Fabric toolchain.",
        body = "Fabric API is the library for essential hooks and inter-compatibility between mods utilizing the Fabric loader. It provides standard hooks for rendering, registries, networking, and item groups.",
        author = "FabricMC",
        iconUrl = "https://cdn.modrinth.com/data/P7dR8mSH/icon.png",
        downloads = 85400000L,
        follows = 120000L,
        loaders = listOf("fabric", "quilt"),
        gameVersions = listOf("1.21.4", "1.21.3", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "AANobbMI",
        slug = "sodium",
        title = "Sodium",
        description = "A modern rendering engine and client-side performance mod for Minecraft.",
        body = "Sodium is a free and open-source rendering engine replacement for the Minecraft client which greatly improves frame rates, reduces micro-stutter, and fixes many graphical issues in Minecraft.",
        author = "jellysquid3",
        iconUrl = "https://cdn.modrinth.com/data/AANobbMI/295862f4724dc3f78df3447ad6072b2dcd3ef0c9_96.webp",
        downloads = 45200000L,
        follows = 98000L,
        loaders = listOf("fabric", "quilt", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "YL57xq9U",
        slug = "iris",
        title = "Iris Shaders",
        description = "A modern shaders mod for Minecraft compatible with Sodium.",
        body = "Iris is a modern shader mod for Minecraft intended to be compatible with the existing OptiFine shader pack ecosystem, while also providing high performance through tight integration with Sodium.",
        author = "coderbot",
        iconUrl = "https://cdn.modrinth.com/data/YL57xq9U/18d0e7f076d3d6ed5bedd472b853909aac5da202_96.webp",
        downloads = 32100000L,
        follows = 76000L,
        loaders = listOf("fabric", "quilt", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "AANobbMI", name = "Sodium"),
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "mOgUt4GM",
        slug = "modmenu",
        title = "Mod Menu",
        description = "Adds a screen for viewing a list of installed mods.",
        body = "Mod Menu provides a clean in-game interface to view, configure, and search through installed mods. It includes links to mod websites, issue trackers, and licenses.",
        author = "Prospector",
        iconUrl = "https://cdn.modrinth.com/data/mOgUt4GM/fbb8f28fa5d5e56e4eb30740a6e00ca36e9fffa2_96.webp",
        downloads = 41300000L,
        follows = 89000L,
        loaders = listOf("fabric", "quilt"),
        gameVersions = listOf("1.21.4", "1.21.3", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "gvQqBUqZ",
        slug = "lithium",
        title = "Lithium",
        description = "A general-purpose physics, chunk generation and AI optimization mod for Minecraft.",
        body = "Lithium is a modern, highly optimized physics engine and general-purpose performance enhancement mod. It works entirely on the server side and client side without changing vanilla behavior.",
        author = "jellysquid3",
        iconUrl = "https://cdn.modrinth.com/data/gvQqBUqZ/19d28bcad9ba798fc1a711bd40905e94ee1a9668_96.webp",
        downloads = 38900000L,
        follows = 81000L,
        loaders = listOf("fabric", "quilt", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "fQEb0iXm",
        slug = "ferrite-core",
        title = "FerriteCore",
        description = "Memory usage optimizations for Minecraft.",
        body = "FerriteCore reduces the RAM usage of Minecraft drastically by optimizing memory allocations, state storage, and internal data caches.",
        author = "malte0811",
        iconUrl = "https://cdn.modrinth.com/data/fQEb0iXm/5bc49372986a4e768ba2f6c0db46077ff752d5e7_96.webp",
        downloads = 29500000L,
        follows = 62000L,
        loaders = listOf("fabric", "quilt", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "51fdsqRR",
        slug = "continuity",
        title = "Continuity",
        description = "A Fabric mod that brings connected textures to Minecraft.",
        body = "Continuity is a Fabric mod that adds connected textures support through the OptiFine/MCPatcher format and the Continuity format. Fully compatible with Iris and Sodium.",
        author = "PepperCode1",
        iconUrl = "https://cdn.modrinth.com/data/51fdsqRR/e0df07e2c918ff9398f5ae223c2a04874ddbf762_96.webp",
        downloads = 18700000L,
        follows = 45000L,
        loaders = listOf("fabric", "quilt"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "Orvt0mRa",
        slug = "indium",
        title = "Indium",
        description = "Sodium addon providing support for the Fabric Rendering API.",
        body = "Indium is an addon mod for Sodium that implements the Fabric Rendering API (FRAPI). It is required for mods like Continuity and Create to work alongside Sodium.",
        author = "comp500",
        iconUrl = "https://cdn.modrinth.com/data/Orvt0mRa/021aaae8f5b4d752aa1529141be12543df5e9e04_96.webp",
        downloads = 25400000L,
        follows = 53000L,
        loaders = listOf("fabric", "quilt"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "AANobbMI", name = "Sodium"),
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "uXXizFIs",
        slug = "entityculling",
        title = "Entity Culling",
        description = "Using async path-tracing to skip rendering non-visible entities and tile entities.",
        body = "Entity Culling skips the rendering of block entities and entities that are blocked by solid walls, resulting in significant FPS improvements in dense bases.",
        author = "tr7zw",
        iconUrl = "https://cdn.modrinth.com/data/uXXizFIs/18e5a32ec6ae006ea194fbe8cb1f41539fcb9bbd_96.webp",
        downloads = 21000000L,
        follows = 48000L,
        loaders = listOf("fabric", "quilt", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "1bokaNcj",
        slug = "krypton",
        title = "Krypton",
        description = "A mod that optimizes the Minecraft networking stack.",
        body = "Krypton optimizes the Minecraft network stack, dramatically reducing server CPU usage caused by networking and improving performance on slow connections.",
        author = "Tux",
        iconUrl = "https://cdn.modrinth.com/data/1bokaNcj/93dd5b9c5957d9f95cb047ba308cc38be45d2e38_96.webp",
        downloads = 16300000L,
        follows = 37000L,
        loaders = listOf("fabric", "quilt"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "lhGA9TYQ",
        slug = "immediatelyfast",
        title = "ImmediatelyFast",
        description = "Speed up immediate mode rendering in Minecraft.",
        body = "ImmediatelyFast optimizes immediate mode rendering of the HUD, GUI, texts, particles, and block entities, providing substantial rendering speedups.",
        author = "RaphiMC",
        iconUrl = "https://cdn.modrinth.com/data/lhGA9TYQ/b2ff07823f993717ea11cbceb99118c8942a033f_96.webp",
        downloads = 14200000L,
        follows = 34000L,
        loaders = listOf("fabric", "quilt", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "LNytGWDc",
        slug = "create",
        title = "Create",
        description = "Welcome to Create, a mod offering a variety of tools and blocks for Building, Decoration and Aesthetic Automation.",
        body = "Create offers aesthetic automation with kinetic energy. Build rotational networks using shafts, cogs, gearboxes, belts, and moving contraptions such as trains and factories.",
        author = "simibubi",
        iconUrl = "https://cdn.modrinth.com/data/LNytGWDc/0ec462f8546b5a7ddda3b0625aee30f0f42bca00_96.webp",
        downloads = 22800000L,
        follows = 95000L,
        loaders = listOf("fabric", "forge", "neoforge"),
        gameVersions = listOf("1.21.1", "1.20.1", "1.19.2", "1.18.2"),
        dependencies = emptyList()
    ),
    Mod(
        id = "sitA5s6a",
        slug = "jei",
        title = "Just Enough Items (JEI)",
        description = "JEI is an item and recipe viewing mod for Minecraft.",
        body = "Just Enough Items is the gold standard for recipe viewers. It lets you view recipes, ingredients, potion brewing, furnace fuels, and item uses directly in-game.",
        author = "mezz",
        iconUrl = "https://cdn.modrinth.com/data/sitA5s6a/798ec4e542ec9a37e1ba7b6da3e51240369804bc_96.webp",
        downloads = 51200000L,
        follows = 110000L,
        loaders = listOf("fabric", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "u6dDxUn5",
        slug = "rei",
        title = "Roughly Enough Items (REI)",
        description = "Clean and customizable alternative to Just Enough Items.",
        body = "Roughly Enough Items is a clean, extensible, and feature-packed recipe viewer. It provides favorites, bookmarks, fluid recipes, and extensive mod integrations.",
        author = "shedaniel",
        iconUrl = "https://cdn.modrinth.com/data/u6dDxUn5/icon.png",
        downloads = 33700000L,
        follows = 71000L,
        loaders = listOf("fabric", "quilt", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "fALzjRMS",
        slug = "appleskin",
        title = "AppleSkin",
        description = "Adds food value information to tooltips, HUD visualization of saturation and exhaustion.",
        body = "AppleSkin adds useful food saturation and hunger info to Minecraft. It visualizes potential health gain and exhaustion levels directly on the HUD.",
        author = "squeek502",
        iconUrl = "https://cdn.modrinth.com/data/fALzjRMS/3f55050f14660ebdf28eb99a4c8fcf5fc5a4ee96_96.webp",
        downloads = 36100000L,
        follows = 68000L,
        loaders = listOf("fabric", "quilt", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "gvQqBUq1",
        slug = "xaeros-minimap",
        title = "Xaero's Minimap",
        description = "Displays a smooth, clean minimap with waypoints and entity radar.",
        body = "Xaero's Minimap retains the aesthetic of vanilla Minecraft while adding waypoint markers, cave mapping, entity radar, and seamless death coordinates.",
        author = "xaero96",
        iconUrl = "https://cdn.modrinth.com/data/1bokaNcj/93dd5b9c5957d9f95cb047ba308cc38be45d2e38_96.webp",
        downloads = 27800000L,
        follows = 59000L,
        loaders = listOf("fabric", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "8Bsb5Es7",
        slug = "cloth-config",
        title = "Cloth Config v15",
        description = "Config screen library for Fabric, Quilt, and NeoForge.",
        body = "Cloth Config provides a standard, feature-rich configuration GUI library used by hundreds of client-side mods across the Minecraft modding ecosystem.",
        author = "shedaniel",
        iconUrl = "https://cdn.modrinth.com/data/8Bsb5Es7/icon.png",
        downloads = 48600000L,
        follows = 84000L,
        loaders = listOf("fabric", "quilt", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "H8CaAYZC",
        slug = "modonomicon",
        title = "Modonomicon",
        description = "In-game documentation mod inspired by Patchouli.",
        body = "Modonomicon offers rich, interactive in-game guidebooks with multi-page entries, quest progressions, recipe lookups, and visual book page layouts.",
        author = "klikli-dev",
        iconUrl = "https://cdn.modrinth.com/data/H8CaAYZC/3081e74f17972750f56d0130f14691763ef8082a_96.webp",
        downloads = 8300000L,
        follows = 19000L,
        loaders = listOf("forge", "neoforge"),
        gameVersions = listOf("1.21.1", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "BVzZfTc1",
        slug = "better-f3",
        title = "BetterF3",
        description = "BetterF3 replaces Minecraft's debug HUD with a highly customizable and readable interface.",
        body = "BetterF3 organizes the cluttered debug screen into color-coded modules. You can reorder, hide, and customize every section to fit your playstyle.",
        author = "compmaster",
        iconUrl = "https://cdn.modrinth.com/data/BVzZfTc1/26352932aa9c06fa99e4c1fb70c1fc82bcf2e7c9_96.webp",
        downloads = 15900000L,
        follows = 31000L,
        loaders = listOf("fabric", "quilt", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = listOf(
            ModDependency(id = "P7dR8mSH", name = "Fabric API")
        )
    ),
    Mod(
        id = "AANobbM2",
        slug = "ambient-sounds",
        title = "AmbientSounds 6",
        description = "Adds high-quality ambient soundscapes to Minecraft biomes.",
        body = "AmbientSounds introduces dynamic environment audio tailored to every biome: birds chirping in forests, wind howling on mountains, and eerie underground echoes.",
        author = "CreativeMD",
        iconUrl = "https://cdn.modrinth.com/data/AANobbMI/295862f4724dc3f78df3447ad6072b2dcd3ef0c9_96.webp",
        downloads = 19400000L,
        follows = 42000L,
        loaders = listOf("fabric", "forge", "neoforge"),
        gameVersions = listOf("1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    ),
    Mod(
        id = "W1TH0UT0",
        slug = "sound-physics-remastered",
        title = "Sound Physics Remastered",
        description = "Realistic sound attenuation, reverberation, and absorption through blocks.",
        body = "Sound Physics Remastered provides real-time acoustic simulation for Minecraft. Sounds echo in deep caves, muffle behind thick walls, and resonate in cathedrals.",
        author = "sonicether",
        iconUrl = "https://cdn.modrinth.com/data/51fdsqRR/e0df07e2c918ff9398f5ae223c2a04874ddbf762_96.webp",
        downloads = 23100000L,
        follows = 51000L,
        loaders = listOf("fabric", "forge", "neoforge"),
        gameVersions = listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1"),
        dependencies = emptyList()
    )
)
