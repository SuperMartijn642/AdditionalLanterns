package com.supermartijn642.additionallanterns.data;

import com.supermartijn642.additionallanterns.LanternColor;
import com.supermartijn642.additionallanterns.LanternMaterial;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.TagGenerator;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Created 8/5/2021 by SuperMartijn642
 */
public class LanternTagGenerator extends TagGenerator {

    public LanternTagGenerator(ResourceCache cache){
        super("additionallanterns", cache);
    }

    @Override
    public void generate(){
        // Mineable tags
        for(LanternMaterial material : LanternMaterial.values()){
            this.blockMineableWithPickaxe().add(material.getLanternBlock());
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values())
                    this.blockMineableWithPickaxe().add(material.getLanternBlock(color));
            }
            if(material.hasChains)
                this.blockMineableWithPickaxe().add(material.getChainBlock());
        }

        // Convention and compatibility tags
        TagBuilder<Block> commonChainBlocks = this.blockTag("c", "chains");
        TagBuilder<Item> commonChainItems = this.itemTag("c", "chains");
        TagBuilder<Item> accessoriesBeltItems = this.itemTag("accessories", "belt");
        TagBuilder<Item> curiosBeltItems = this.itemTag("curios", "belt");
        for(LanternMaterial material : LanternMaterial.values()){
            if(material != LanternMaterial.NORMAL){
                accessoriesBeltItems.add(material.getLanternBlock().asItem());
                curiosBeltItems.add(material.getLanternBlock().asItem());
            }
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values()){
                    accessoriesBeltItems.add(material.getLanternBlock(color).asItem());
                    curiosBeltItems.add(material.getLanternBlock(color).asItem());
                }
            }
            if(material.hasChains){
                commonChainBlocks.add(material.getChainBlock());
                commonChainItems.add(material.getChainBlock().asItem());
            }
        }

        // Tags for recipes
        for(LanternMaterial material : LanternMaterial.values())
            if(material.canBeColored)
                this.addMaterialTag(material);

        // Compatibility tags for Dynamic Lights mod
        for(LanternMaterial material : LanternMaterial.values()){
            if(material.getVanillaLanternBlock() == null)
                this.itemTag("dynamiclights", "light_level/15").add(material.getLanternBlock().asItem());
            if(material.canBeColored){
                for(LanternColor color : LanternColor.values())
                    this.itemTag("dynamiclights", "light_level/15").add(material.getLanternBlock(color).asItem());
            }
        }
    }

    private void addMaterialTag(LanternMaterial material){
        TagBuilder<Item> tag = this.itemTag(material.getSuffix() + "_lanterns");
        if(material == LanternMaterial.NORMAL)
            tag.add(Items.LANTERN);
        else
            tag.add(material.getLanternBlock().asItem());
        if(material.canBeColored){
            for(LanternColor color : LanternColor.values())
                tag.add(material.getLanternBlock(color).asItem());
        }
    }
}
