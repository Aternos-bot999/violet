package dev.violet.setting;

import java.util.List;

/** One class per setting type; the GUI switches on these. */
public abstract sealed class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }

    public static final class Bool extends Setting {
        public boolean value;
        public Bool(String name, boolean def) { super(name); value = def; }
    }

    public static final class Slider extends Setting {
        public final double min, max, step;
        public double value;
        public Slider(String name, double def, double min, double max, double step) {
            super(name); value = def; this.min = min; this.max = max; this.step = step;
        }
        /** t is the mouse position along the bar, 0..1. */
        public void set(double t) {
            double raw = min + Math.clamp(t, 0, 1) * (max - min);
            value = Math.clamp(Math.round(raw / step) * step, min, max);
        }
    }

    public static final class Mode extends Setting {
        public final List<String> options;
        private int index;
        public Mode(String name, String... options) { super(name); this.options = List.of(options); }
        public String get() { return options.get(index); }
        public void next() { index = (index + 1) % options.size(); }
    }
}
