package com.yogur.gui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class ModMenuImpl implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() { return ConfigScreen::new; }
}
