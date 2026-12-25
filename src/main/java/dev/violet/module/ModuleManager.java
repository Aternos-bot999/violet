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
            new TriggerBot(), new SwordBot(), new ChatMacro());
    }

    public List<Module> all() { return modules; }
    public List<Module> in(Category c) { return modules.stream().filter(m -> m.category == c).toList(); }
}
