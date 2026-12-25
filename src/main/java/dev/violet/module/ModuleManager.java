package dev.violet.module;

import dev.violet.module.impl.*;
import java.util.*;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    /** Register your own modules here. */
    public void init() {
        Collections.addAll(modules, new Fullbright(), new AutoSprint(), new FpsHud(),
            new CoordsHud(), new ArmorHud(), new HudEditorModule(),
            new Fly(), new Esp(), new KillAura(), new BaseFinder(),
            new FightBot(), new AntiAfk(), new PlayerAlert(),
            new AutoTotem(), new AutoCrystal(), new SpamCrystal(),
            new TriggerBot(), new SwordBot(), new ChatMacro(), new Freecam(), new ModuleListHud(),
            new BlockEsp(), new Panic(),
            new HitboxExpander(), new AimAssist(), new NameProtect(), new CustomFov(),
            new SusChunks(), new RegionMap(), new FriendGuard(),
            new Speed(), new Spider(), new Step(), new HighJump(),
            new AutoEat(), new AutoWalk(), new DeathPoint(), new ElytraWarning(), new AutoRocket(), new ElytraControl());
    }

    public List<Module> all() { return modules; }
    public List<Module> in(Category c) { return modules.stream().filter(m -> m.category == c).toList(); }
}
