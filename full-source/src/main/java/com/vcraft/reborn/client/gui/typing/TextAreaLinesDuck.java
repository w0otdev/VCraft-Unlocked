package com.vcraft.reborn.client.gui.typing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TextAreaLinesDuck {
    int[] vcraft$lineStarts();

    int vcraft$lineStartCount();
}
