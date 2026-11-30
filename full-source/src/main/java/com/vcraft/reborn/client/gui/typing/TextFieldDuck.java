package com.vcraft.reborn.client.gui.typing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TextFieldDuck {
    FieldState vcraft$fieldState();
}
