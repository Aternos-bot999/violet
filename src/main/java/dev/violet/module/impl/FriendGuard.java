package dev.violet.module.impl;

import dev.violet.module.*;
import dev.violet.module.Module;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** While on, combat modules skip the names listed in violet-friends.txt. */
public class FriendGuard extends Module {
    private static final Set<String> names = new HashSet<>();
    private static boolean active;

    public FriendGuard() { super("Friend guard", Category.PLAYER); }

    static boolean isFriend(Entity e) {
        return active && e instanceof Player p && names.contains(p.getName().getString().toLowerCase(Locale.ROOT));
    }

    @Override protected void onEnable() {
        active = true;
        names.clear();
        var file = FabricLoader.getInstance().getGameDir().resolve("violet-friends.txt");
        try {
            if (Files.notExists(file)) Files.writeString(file, "");
            for (String line : Files.readAllLines(file))
                if (!line.isBlank()) names.add(line.trim().toLowerCase(Locale.ROOT));
        } catch (IOException ex) {
            active = false;
        }
    }

    @Override protected void onDisable() { active = false; }
}
