package com.supermartijn642.additionallanterns;

import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Created 7/5/2021 by SuperMartijn642
 */
public enum LanternColor {

    WHITE(DyeColor.WHITE, "White", 0xf9fffe),
    ORANGE(DyeColor.ORANGE, "Orange", 0xf9801d),
    MAGENTA(DyeColor.MAGENTA, "Magenta", 0xc74ebd),
    LIGHT_BLUE(DyeColor.LIGHT_BLUE, "Light Blue", 0x3ab3da),
    YELLOW(DyeColor.YELLOW, "Yellow", 0xfed83d),
    LIME(DyeColor.LIME, "Lime", 0x80c71f),
    PINK(DyeColor.PINK, "Pink", 0xf38baa),
    GRAY(DyeColor.GRAY, "Gray", 0x474f52),
    LIGHT_GRAY(DyeColor.LIGHT_GRAY, "Light Gray", 0x9d9d97),
    CYAN(DyeColor.CYAN, "Cyan", 0x169c9c),
    PURPLE(DyeColor.PURPLE, "Purple", 0x8932b8),
    BLUE(DyeColor.BLUE, "Blue", 0x3c44aa),
    BROWN(DyeColor.BROWN, "Brown", 0x835432),
    GREEN(DyeColor.GREEN, "Green", 0x5e7c16),
    RED(DyeColor.RED, "Red", 0xb02e26),
    BLACK(DyeColor.BLACK, "Black", 0x1d1d21);

    @SuppressWarnings("Java9CollectionFactory")
    private static final List<LanternColor> VALUES_AND_NULL = Collections.unmodifiableList(Arrays.asList(Arrays.copyOf(values(), values().length + 1)));

    public static List<LanternColor> colorsAndNull(){
        return VALUES_AND_NULL;
    }

    public final DyeColor dyeColor;
    public final String englishTranslation;

    public final int sparkColor;

    LanternColor(DyeColor dyeColor, String englishTranslation, int sparkColor){
        this.dyeColor = dyeColor;
        this.englishTranslation = englishTranslation;
        this.sparkColor = sparkColor;
    }

    public String getSuffix(){
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static LanternColor fromDyeColor(DyeColor dyeColor){
        for(LanternColor lanternColor : values())
            if(lanternColor.dyeColor == dyeColor)
                return lanternColor;
        return null;
    }
}
