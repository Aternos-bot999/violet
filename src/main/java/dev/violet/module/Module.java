package dev.violet.module;

import dev.violet.Violet;
import dev.violet.setting.Setting;
import java.util.*;
import java.util.function.Consumer;

/** Base class. Subscriptions made with listen() are only active while enabled. */
public abstract class Module {
    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    private final List<Runnable> on = new ArrayList<>(), off = new ArrayList<>();
    private boolean enabled;
    public int key = -1;

    protected Module(String name, Category category) { this.name = name; this.category = category; }

    protected <S extends Setting> S add(S setting) { settings.add(setting); return setting; }

    protected <T> void listen(Class<T> type, Consumer<T> listener) {
        on.add(() -> Violet.BUS.subscribe(type, listener));
        off.add(() -> Violet.BUS.unsubscribe(type, listener));
    }

    public boolean isEnabled() { return enabled; }

    public void toggle() {
        enabled = !enabled;
        (enabled ? on : off).forEach(Runnable::run);
        if (enabled) onEnable(); else onDisable();
    }

    protected void onEnable() {}
    protected void onDisable() {}
}
