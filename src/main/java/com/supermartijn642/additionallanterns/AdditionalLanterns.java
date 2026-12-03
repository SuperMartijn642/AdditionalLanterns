package com.supermartijn642.additionallanterns;

import com.supermartijn642.additionallanterns.data.*;
import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.core.item.CreativeItemGroup;
import com.supermartijn642.core.registry.GeneratorRegistrationHandler;
import com.supermartijn642.core.registry.RegistrationHandler;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.Logger;

import java.util.Random;

/**
 * Created 7/7/2020 by SuperMartijn642
 */
@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.MOD_VERSION, dependencies = "required-after:forge@" + Tags.FORGE_DEPENDENCY + ";required-after:supermartijn642corelib@" + Tags.CORE_LIBRARY_DEPENDENCY)
public class AdditionalLanterns {

    public static final CreativeItemGroup GROUP = CreativeItemGroup.create("additionallanterns", AdditionalLanterns::randomLantern)
        .filler(items -> {
            for(LanternMaterial material : LanternMaterial.values()){
                items.accept(new ItemStack(material.getLanternBlock()));
                for(LanternColor color : LanternColor.values())
                    items.accept(new ItemStack(material.getLanternBlock(color)));
                if(material.hasChains)
                    items.accept(new ItemStack(material.getChainBlock()));
            }
        });
    public static final Logger LOGGER = CommonUtils.getLogger("additionallanterns");

    private static final Random RANDOM = new Random();

    private static Block randomLantern(){
        LanternMaterial material = LanternMaterial.values()[RANDOM.nextInt(LanternMaterial.values().length)];
        int colorIndex = RANDOM.nextInt(LanternColor.values().length + 1);
        LanternColor color = colorIndex < LanternColor.values().length ? LanternColor.values()[colorIndex] : null;
        return material.getLanternBlock(color);
    }

    public AdditionalLanterns(){
        register();
        if(CommonUtils.getEnvironmentSide().isClient())
            AdditionalLanternsClient.register();
        registerGenerators();
    }

    private static void register(){
        RegistrationHandler handler = RegistrationHandler.get("additionallanterns");
        for(LanternMaterial material : LanternMaterial.values()){
            handler.registerBlockCallback(material::registerBlocks);
            handler.registerItemCallback(material::registerItems);
        }
    }

    private static void registerGenerators(){
        GeneratorRegistrationHandler handler = GeneratorRegistrationHandler.get("additionallanterns");
        handler.addGenerator(LanternBlockModelGenerator::new);
        handler.addGenerator(LanternItemModelGenerator::new);
        handler.addGenerator(LanternBlockStateGenerator::new);
        handler.addGenerator(LanternLanguageGenerator::new);
        handler.addGenerator(LanternLootTableGenerator::new);
        handler.addGenerator(LanternRecipeGenerator::new);
    }
}
