package dev.violet.module.impl;

import dev.violet.event.*;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Highlights chosen blocks. Extra block ids go in violet-blocks.txt, one per line. */
public class BlockEsp extends Module {
    private final Map<Setting.Bool, List<String>> choices = new LinkedHashMap<>();
    private final Setting.Slider radius = add(new Setting.Slider("Radius (chunks)", 2, 1, 6, 1));
    private final List<BlockPos> found = new ArrayList<>();
    private final Set<String> custom = new HashSet<>();
    private int ticks;

    public BlockEsp() {
        super("Block ESP", Category.RENDER);
        choice("Diamonds", true, "diamond_ore", "deepslate_diamond_ore");
        choice("Ancient debris", true, "ancient_debris");
        choice("Spawners", true, "spawner", "trial_spawner");
        choice("Portals", false, "nether_portal", "end_portal", "end_portal_frame");
        choice("Beacons", false, "beacon");
        choice("Obsidian", false, "obsidian");
        choice("Emeralds", false, "emerald_ore", "deepslate_emerald_ore");
        choice("Gold", false, "gold_ore", "deepslate_gold_ore", "nether_gold_ore");
        choice("Iron", false, "iron_ore", "deepslate_iron_ore");
        choice("Redstone", false, "redstone_ore", "deepslate_redstone_ore");
        choice("Lapis", false, "lapis_ore", "deepslate_lapis_ore");
        choice("Coal", false, "coal_ore", "deepslate_coal_ore");
        choice("Copper", false, "copper_ore", "deepslate_copper_ore");
        choice("Quartz", false, "nether_quartz_ore");
        choice("Chests", false, "chest", "trapped_chest", "ender_chest", "barrel");
        choice("Shulkers", false, "shulker_box", "white_shulker_box", "orange_shulker_box", "magenta_shulker_box", "light_blue_shulker_box", "yellow_shulker_box", "lime_shulker_box", "pink_shulker_box", "gray_shulker_box", "light_gray_shulker_box", "cyan_shulker_box", "purple_shulker_box", "blue_shulker_box", "brown_shulker_box", "green_shulker_box", "red_shulker_box", "black_shulker_box");
        choice("Redstone builds", false, "redstone_wire", "repeater", "comparator", "piston", "sticky_piston", "observer", "hopper");
        listen(TickEvent.class, e -> { if (ticks++ % 40 == 0) scan(e.mc()); });
        listen(WorldEvent.class, e -> {
            for (BlockPos pos : found)
                Gizmos.cuboid(new AABB(pos), GizmoStyle.stroke(0xFF33FFCC)).setAlwaysOnTop();
        });
    }

    private void choice(String name, boolean on, String... ids) {
        choices.put(add(new Setting.Bool(name, on)), Arrays.stream(ids).map(id -> "minecraft:" + id).toList());
    }

    @Override protected void onEnable() {
        ticks = 0;
        custom.clear();
        var file = FabricLoader.getInstance().getGameDir().resolve("violet-blocks.txt");
        try {
            if (Files.notExists(file)) Files.writeString(file, "");
            for (String line : Files.readAllLines(file)) {
                String id = line.trim();
                if (!id.isEmpty()) custom.add(id.contains(":") ? id : "minecraft:" + id);
            }
        } catch (IOException ignored) {
            // the built-in choices still work without the file
        }
    }

    @Override protected void onDisable() { found.clear(); }

    private void scan(Minecraft mc) {
        found.clear();
        Set<String> wanted = new HashSet<>(custom);
        choices.forEach((setting, ids) -> { if (setting.value) wanted.addAll(ids); });
        if (wanted.isEmpty()) return;
        java.util.function.Predicate<BlockState> match =
            s -> wanted.contains(BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString());

        int r = (int) radius.value, cx = mc.player.getBlockX() >> 4, cz = mc.player.getBlockZ() >> 4;
        List<int[]> order = new ArrayList<>();
        for (int x = -r; x <= r; x++)
            for (int z = -r; z <= r; z++) order.add(new int[]{x, z});
        order.sort(Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));
        for (int[] o : order) {
                int dx = o[0], dz = o[1];
                var chunk = mc.level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) continue;
                var sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    var section = sections[i];
                    if (section.hasOnlyAir() || !section.maybeHas(match)) continue;
                    int baseY = (chunk.getMinSectionY() + i) << 4;
                    for (int n = 0; n < 4096; n++) {
                        int x = n & 15, z = n >> 4 & 15, y = n >> 8;
                        if (!match.test(section.getBlockState(x, y, z))) continue;
                        found.add(new BlockPos(((cx + dx) << 4) + x, baseY + y, ((cz + dz) << 4) + z));
                        if (found.size() >= 2000) return; // keep the frame rate usable
                    }
                }
            }
    }
}
