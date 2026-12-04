package com.testvisuals.core;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String description, String defaultMode, String... modes) {
        super(name, description, defaultMode);
        this.modes = Arrays.asList(modes);
        if (!this.modes.contains(defaultMode) && !this.modes.isEmpty()) {
            this.value = this.modes.get(0);
        }
    }

    public List<String> getModes() {
        return modes;
    }

    @Override
    public void setValue(String value) {
        if (value != null && modes.contains(value)) {
            this.value = value;
        }
    }

    public void cycle() {
        if (modes.isEmpty()) return;
        int idx = modes.indexOf(value);
        this.value = modes.get((idx + 1) % modes.size());
    }

    public boolean is(String mode) {
        return value != null && value.equalsIgnoreCase(mode);
    }
}
